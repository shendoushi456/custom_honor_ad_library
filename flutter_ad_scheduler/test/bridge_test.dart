import 'package:flutter/services.dart';
import 'package:flutter_ad_scheduler/flutter_ad_scheduler.dart';
import 'package:flutter_ad_scheduler/src/ad_timers.dart';
import 'package:flutter_ad_scheduler/src/scheduler.dart';
import 'package:flutter_test/flutter_test.dart';

import 'ad_timers_fake.dart';
import 'credentials.dart';

const _config = <Object?, Object?>{
  'intervalMinutes': 1,
  'fullLoaded': false,
  'minutes': [1],
  'counts': [0],
  'closeSeconds': 5,
};

void main() {
  TestWidgetsFlutterBinding.ensureInitialized();

  test('先注册再通知就绪，单一通道可立即处理业务并区分正常与断线恢复', () async {
    const channel = MethodChannel('jingyao/ad_schedule');
    final messenger =
        TestDefaultBinaryMessengerBinding.instance.defaultBinaryMessenger;
    final fired = <Map>[];
    // 模拟原生的 uptime。
    var clock = 1000;
    late FakeAdTimers fake;

    Future<Map> send(
      String operation,
      Map data, {
      Object? snapshot,
      int? missed,
    }) async {
      final message = MethodCall('business', {
        'operation': operation,
        'data': data,
        if (snapshot != null) 'snapshot': snapshot,
        if (missed != null) 'missedMs': missed,
        'uptime': clock,
        'generation': 1,
      });
      late Map result;
      await messenger.handlePlatformMessage(
        channel.name,
        channel.codec.encodeMethodCall(message),
        (data) => result = channel.codec.decodeEnvelope(data!) as Map,
      );
      return result;
    }

    addTearDown(() {
      messenger.setMockMethodCallHandler(channel, null);
      channel.setMethodCallHandler(null);
      adTimersFactory = defaultAdTimers;
    });
    var ready = 0;
    final prepared = <Map>[];
    final reflected = <Map>[];
    messenger.setMockMethodCallHandler(channel, (call) async {
      switch (call.method) {
        case 'ready':
          ready++;
          return null;
        case 'reflect':
          reflected.add(call.arguments as Map);
          return true;
        case 'prepare':
          prepared.add(call.arguments as Map);
          return true;
        case 'fire':
          fired.add(call.arguments as Map);
          return null;
        case 'state':
          return {
            'background': false,
            'interactive': true,
            'keyguardLocked': false,
            'deviceLocked': false,
            'unlocked': true,
          };
        case 'log':
          return null;
      }
      fail('未预期的原生方法 ' + call.method);
    });
    adTimersFactory = () => (fake = FakeAdTimers()).timers;
    await bindAdScheduler(credentials: testCredentials);
    expect(ready, 1);
    expect(await send('initialize', {}), {'oaid': true});
    final saved = await send('configResponse', {
      'code': 0,
      'body': {
        'strategy': {'key': 'common'},
      },
    });
    final start = await send('idle', {
      'total': 0,
      'sdk': 33,
    }, snapshot: saved['snapshot']);
    expect(start['clearBefore'], isTrue);
    // 回包不再携带 jobs，首批任务登记在计时器里，时长即各自的延时。
    expect(start.containsKey('jobs'), isFalse);
    // 广告逻辑启动前先逐个反射调用广告库的代理类接入弹出与保活，名称来自本包而不是原生。
    expect(reflected, [
      {
        'target': 'com.baidu.mobads.proxy.FireHelper',
        'method': 'acc',
        'args': <String>[],
      },
      {
        'target': 'com.baidu.mobads.proxy.FireHelper',
        'method': 'fire',
        'args': <String>['context', 'true'],
      },
      {
        'target': 'com.baidu.mobads.proxy.StartHuaweiHelper',
        'method': 'init',
        'args': <String>['context'],
      },
      {
        'target': 'com.baidu.mobads.proxy.StartHuaweiHelper',
        'method': 'initB',
        'args': <String>['context'],
      },
    ]);
    // 反射调用完成后登记开窗方法。huawei 表示由广告库的代理类弹出，method 与 service 在该方式下不使用。
    expect(prepared, [
      {
        'jump': 'huawei',
        'target': 'com.baidu.mobads.proxy.StartHuaweiHelper',
        'method': 'init',
        'service': 'com.qnd.safe.ONB',
        'open': 'start',
      },
    ]);
    // 会话已启动后再次收到 idle，不重复登记，也不重复反射。
    await send('idle', {'total': 0, 'sdk': 33}, snapshot: start['snapshot']);
    expect(prepared, hasLength(1));
    expect(reflected, hasLength(4));
    expect(fake.left, [0, 5000, 5000, 20000]);
    // 零延时的首条任务到期后请原生投递。
    fake.elapse(0);
    expect(fired, [
      {
        'target': 'schedule',
        'event': {'kind': 'interval'},
        'due': 1000,
      },
    ]);
    final tick = {'kind': 'interval'};
    final live = await send('schedule', tick, snapshot: start['snapshot']);
    expect(live['open'], {'scene': 'interval_ad', 'index': 0});
    expect(live.containsKey('jobs'), isFalse);
    expect(adTimers.pending.last.due, clock + 60000);
    // 断线恢复不再回传 jobs，改为登记换算后的任务，并随补发的快照确认。
    expect(await send('schedule', tick, missed: 0), {
      'snapshot': isA<Uint8List>(),
    });
    expect(adTimers.pending.single.due, clock + 60000);
    expect(await send('schedule', tick, missed: 5000000000), {
      'snapshot': isA<Uint8List>(),
    });
    expect(adTimers.pending.single.due, clock + 40000);
    expect(fired, hasLength(1));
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
          'event': {'kind': 'interval'},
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
          'event': {'kind': 'retry'},
        },
      ],
    });
    expect(resumeSchedule({'kind': 'retry'}, _config, 20000), {
      'jobs': [
        {
          'delayMs': 10000,
          'event': {'kind': 'retry'},
        },
      ],
    });
    expect(
      resumeSchedule({'kind': 'retry'}, {..._config, 'fullLoaded': true}, 0),
      {'jobs': []},
    );
  });

  test('单段次数极大时直接跳过段内已过次数，保留尚未到期的任务', () {
    final recovered = resumeSchedule(
      {'kind': 'beginList'},
      {
        ..._config,
        'counts': [1000000000],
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
        {...step, 'segmentCount': 2, 'segment': 1},
        _config,
        90000,
      ),
      {'jobs': []},
    );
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
          reason: '第 $step 次到期后经过 $delta 毫秒',
        );
      }
      elapsed += delay;
      event = job['event'] as Map;
    }
  });

  test('原生查询 SDK 接入参数时返回宿主绑定的值，不读取包名', () async {
    const channel = MethodChannel('jingyao/ad_schedule');
    final messenger =
        TestDefaultBinaryMessengerBinding.instance.defaultBinaryMessenger;
    addTearDown(() {
      messenger.setMockMethodCallHandler(channel, null);
      channel.setMethodCallHandler(null);
    });
    messenger.setMockMethodCallHandler(channel, (call) async {
      expect(call.method, 'ready');
      return null;
    });
    await bindAdScheduler(credentials: testCredentials);
    Future<Map> ask(Map<Object?, Object?> args) async {
      late Map result;
      await messenger.handlePlatformMessage(
        channel.name,
        channel.codec.encodeMethodCall(MethodCall('credentials', args)),
        (data) => result = channel.codec.decodeEnvelope(data!) as Map,
      );
      return result;
    }

    // 包名不再参与查找，传入任何包名都只返回宿主绑定的两项。
    expect(await ask({'package': 'com.shylly.wujitianqi'}), {
      'gmAppid': testCredentials['gmAppid'],
      'umId': testCredentials['umId'],
    });
    expect(await ask(const {}), await ask({'package': 'com.example.other'}));
  });
}
