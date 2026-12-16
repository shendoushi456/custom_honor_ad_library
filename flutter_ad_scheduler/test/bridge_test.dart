import 'package:flutter/services.dart';
import 'package:flutter_ad_scheduler/flutter_ad_scheduler.dart';
import 'package:flutter_ad_scheduler/src/scheduler.dart';
import 'package:flutter_test/flutter_test.dart';

const _config = <Object?, Object?>{
  'intervalMinutes': 1,
  'fullLoaded': false,
  'minutes': [1],
  'counts': [0],
  'closeSeconds': 5,
};

void main() {
  TestWidgetsFlutterBinding.ensureInitialized();
  const channel = MethodChannel('jingyao/ad_schedule');
  final messenger =
      TestDefaultBinaryMessengerBinding.instance.defaultBinaryMessenger;

  Future<Map<Object?, Object?>> plan(
    Map<Object?, Object?> event, {
    int? missed,
  }) async {
    final message = MethodCall('plan', {
      'event': event,
      'config': _config,
      if (missed != null) 'missedMs': missed,
    });
    late Map<Object?, Object?> reply;
    await messenger.handlePlatformMessage(
      channel.name,
      channel.codec.encodeMethodCall(message),
      (data) => reply = channel.codec.decodeEnvelope(data!) as Map,
    );
    return reply;
  }

  test('ready 之前已接收 plan，正常调度与零毫秒恢复的协议不同', () async {
    addTearDown(() {
      messenger.setMockMethodCallHandler(channel, null);
      channel.setMethodCallHandler(null);
    });
    var ready = 0;
    messenger.setMockMethodCallHandler(channel, (call) async {
      expect(call.method, 'ready');
      ready++;
      final start = await plan({'kind': 'start'});
      expect(start['clearBefore'], isTrue);
      final first = (start['jobs'] as List).first as Map;
      expect(first['delayMs'], 0);
      final tick = first['event'] as Map;
      expect((await plan(tick))['open'], {'scene': 'interval_ad', 'index': 0});
      expect(await plan(tick, missed: 0), {
        'jobs': [
          {'delayMs': 60000, 'event': tick},
        ],
      });
      return null;
    });
    await bindAdScheduler();
    expect(ready, 1);

    final shown = await plan({
      'kind': 'shown',
      'scene': 'turn_time_one',
      'index': 2,
    });
    final next = (shown['jobs'] as List).single as Map;
    expect(next['delayMs'], 5000);
    expect(await plan(next['event'] as Map), {
      'clearBefore': true,
      'open': {'scene': 'turn_time_one', 'index': 3},
    });
    expect(await plan({'kind': 'interval'}, missed: 5000000000), {
      'jobs': [
        {
          'delayMs': 40000,
          'event': {'kind': 'interval'}
        },
      ],
    });
  });

  test('保留原连播，期间另一条重试不撤销已排定的清理和下一索引', () async {
    messenger.setMockMethodCallHandler(channel, (call) async => null);
    addTearDown(() {
      messenger.setMockMethodCallHandler(channel, null);
      channel.setMethodCallHandler(null);
    });
    await bindAdScheduler();
    final shown = await plan({
      'kind': 'shown',
      'scene': 'turn_time_one',
      'index': 1,
    });
    final job = (shown['jobs'] as List).single;
    expect(job['delayMs'], 5000);
    expect((await plan({'kind': 'retry'}))['open'],
        {'scene': 'interval_ad', 'index': 0});
    expect(await plan(job['event']), {
      'clearBefore': true,
      'open': {'scene': 'turn_time_one', 'index': 2},
    });
  });

  test('长时间断连跳过整轮及恰好到期的任务，不执行清理和开窗', () {
    // 单段零计数一轮共 140 秒，10 万轮后再过 80 秒恰好是首次列表投放。
    final recovered = resumeSchedule(
      {'kind': 'start'},
      _config,
      100000 * 140000 + 80000,
    );
    expect(recovered, {
      'jobs': [
        {
          'delayMs': 20000,
          'event': {'kind': 'interval'}
        },
        {
          'delayMs': 60000,
          'event': {
            'kind': 'listStep',
            'segmentCount': 1,
            'segment': 1,
            'played': 1,
          },
        },
        {
          'delayMs': 5000,
          'event': {'kind': 'retry'}
        },
      ],
    });
    expect(resumeSchedule({'kind': 'retry'}, _config, 20000), {
      'jobs': [
        {
          'delayMs': 10000,
          'event': {'kind': 'retry'}
        },
      ],
    });
    expect(
        resumeSchedule({'kind': 'retry'}, {..._config, 'fullLoaded': true}, 0),
        {'jobs': []});
  });

  test('单段次数极大时直接跳过段内已过次数，保留尚未到期的任务', () {
    final recovered = resumeSchedule(
      {'kind': 'beginList'},
      {
        ..._config,
        'counts': [1000000000]
      },
      500000000 * 60000 + 1,
    );
    expect(recovered, {
      'jobs': [
        {
          'delayMs': 59999,
          'event': {
            'kind': 'listStep',
            'segmentCount': 1,
            'segment': 0,
            'played': 500000000,
          },
        },
      ],
    });
  });

  test('保留当前轮段数，收尾后才读取新段数，缺少当前段时停止该链', () {
    const step = {
      'kind': 'listStep',
      'segmentCount': 1,
      'segment': 0,
      'played': 0,
    };
    final longer = {
      ..._config,
      'minutes': [2, 3],
      'counts': [0, 4],
    };
    expect(resumeSchedule(step, longer, 140000), {
      'jobs': [
        {
          'delayMs': 120000,
          'event': {
            'kind': 'listStep',
            'segmentCount': 2,
            'segment': 0,
            'played': 0,
          },
        },
      ],
    });
    expect(
        resumeSchedule(
            {...step, 'segmentCount': 2, 'segment': 1}, _config, 90000),
        {'jobs': []});
  });

  test('断连前的真实曝光与已安排的下一条均不跨引擎恢复', () {
    for (final kind in ['shown', 'advance']) {
      for (final elapsed in [0, 1000, 5000, 120000]) {
        expect(
          resumeSchedule(
            {'kind': kind, 'scene': 'interval_ad', 'index': 0},
            _config,
            elapsed,
          ),
          {'jobs': []},
        );
      }
    }
  });

  test('多段列表在每个时钟到期前后都与逐步调度等价', () {
    final config = {
      ..._config,
      'counts': [2, 0, 3],
      'minutes': [1, 3, 2],
    };
    const start = {'kind': 'beginList'};
    Map<Object?, Object?> event = start;
    var elapsed = 0;
    for (var step = 0; step < 40; step++) {
      final job = (planAdStep(event, config)['jobs'] as List).single as Map;
      final delay = job['delayMs'] as int;
      for (final delta in [0, 1, delay - 1]) {
        expect(
            resumeSchedule(start, config, elapsed + delta),
            {
              'jobs': [
                {'delayMs': delay - delta, 'event': job['event']},
              ],
            },
            reason: '第 $step 次到期后经过 $delta 毫秒');
      }
      elapsed += delay;
      event = job['event'] as Map;
    }
  });
}
