import 'package:flutter_ad_scheduler/src/scheduler.dart';
import 'package:flutter_test/flutter_test.dart';

typedef _Event = Map<Object?, Object?>;

/// 模拟 Handler 的单次回调，同一毫秒按投递顺序执行。
class _Clock {
  final config = <Object?, Object?>{
    'intervalMinutes': 1,
    'counts': <int>[],
    'minutes': <int>[],
    'closeSeconds': 5,
    'fullLoaded': false,
  };

  int now = 0;
  final queue = <({int at, _Event event})>[];
  final actions = <String>[];

  void dispatch(_Event event) {
    final plan = planAdStep(event, config);
    if (plan['clearBefore'] == true) actions.add('$now:clear');
    final open = plan['open'] as _Event?;
    if (open != null) {
      actions.add('$now:${open['scene']}:${open['index']}');
    }
    if (plan['clearAfter'] == true) actions.add('$now:clear');
    final jobs = plan['jobs'] as List?;
    if (jobs == null) return;
    for (final job in jobs.cast<_Event>()) {
      final delay = job['delayMs'] as int;
      expect(delay, isNonNegative);
      queue.add((at: now + delay, event: job['event'] as _Event));
    }
  }

  void until(int milliseconds) {
    var remaining = 1000;
    while (queue.isNotEmpty) {
      final first = queue.reduce((a, b) => a.at <= b.at ? a : b);
      if (first.at > milliseconds) break;
      if (--remaining < 0) fail('调度出现无界循环');
      queue.remove(first);
      now = first.at;
      dispatch(first.event);
    }
    now = milliseconds;
  }

  List<int> get listTimes => [
        for (final action in actions)
          if (action.endsWith(':turn_time_one:0'))
            int.parse(action.split(':').first),
      ];
}

void main() {
  const start = {'kind': 'start'};

  test('启动先清理，再按原顺序投递间隔、列表和加载重试', () {
    final clock = _Clock()..dispatch(start);
    expect(clock.actions, ['0:clear']);
    expect(clock.queue.map((job) => job.at), [0, 20000, 5000]);
    clock.until(14999);
    expect(clock.actions, [
      '0:clear',
      '0:interval_ad:0',
      '5000:interval_ad:0',
      '5000:clear',
    ]);
    clock.until(15000);
    clock.config['fullLoaded'] = true;
    clock.until(120000);
    expect(clock.actions.skip(4), [
      '15000:interval_ad:0',
      '15000:clear',
      '25000:interval_ad:0',
      '60000:interval_ad:0',
      '120000:interval_ad:0',
    ]);
  });

  test('已加载仍有首次五秒尝试，间隔每次重新读取，已投递的任务不改期', () {
    final clock = _Clock();
    clock.config['fullLoaded'] = true;
    clock.dispatch(start);
    clock.until(10000);
    clock.config['intervalMinutes'] = 2;
    clock.until(180000);
    expect(clock.actions, [
      '0:interval_ad:0',
      '5000:interval_ad:0',
      '60000:interval_ad:0',
      '180000:interval_ad:0',
    ]);
  });

  test('曝光延迟取曝光时配置，原场景清理后推进一条，不自行连播', () {
    final clock = _Clock();
    clock.dispatch({'kind': 'shown', 'scene': 'interval_ad', 'index': 0});
    clock.config['closeSeconds'] = 7;
    clock.dispatch({'kind': 'shown', 'scene': 'turn_time_one', 'index': 3});
    clock.until(4999);
    expect(clock.actions, isEmpty);
    clock.until(5000);
    expect(clock.actions, ['5000:clear', '5000:interval_ad:1']);
    clock.until(60000);
    expect(clock.actions.skip(2), ['7000:clear', '7000:turn_time_one:4']);
    expect(clock.queue, isEmpty);
  });

  test('列表首段从零开始，换段从一开始，末段越界再投一次后重启', () {
    final clock = _Clock();
    clock.config.addAll({
      'fullLoaded': true,
      'counts': [1, 2],
      'minutes': [1, 2],
    });
    clock.dispatch(start);
    clock.until(79999);
    expect(clock.listTimes, isEmpty);
    clock.until(580000);
    expect(clock.listTimes, [80000, 140000, 260000, 380000, 500000, 580000]);
  });

  test('零计数仍先尝试一次，列表与整分钟间隔互不抑制', () {
    final clock = _Clock();
    clock.config.addAll({
      'fullLoaded': true,
      'counts': [0],
      'minutes': [1],
    });
    clock.dispatch(start);
    clock.until(360000);
    expect(clock.listTimes, [80000, 140000, 220000, 280000, 360000]);
    expect(clock.actions.where((a) => a.startsWith('360000:')), [
      '360000:interval_ad:0',
      '360000:turn_time_one:0',
    ]);
  });

  test('列表二十秒后才读取配置，每次投递读取当前分钟和次数', () {
    final clock = _Clock();
    clock.config['fullLoaded'] = true;
    clock.dispatch(start);
    clock.until(19000);
    clock.config.addAll({
      'counts': [10],
      'minutes': [1],
    });
    clock.until(79000);
    clock.config['minutes'] = [2];
    clock.until(199999);
    expect(clock.listTimes, [80000]);
    clock.config['counts'] = [1];
    clock.until(460000);
    expect(clock.listTimes, [80000, 200000, 320000, 460000]);
  });

  test('列表扩容后本轮仍按旧段数收尾，下一轮才启用新增段', () {
    final clock = _Clock();
    clock.config.addAll({
      'fullLoaded': true,
      'counts': [0],
      'minutes': [1],
    });
    clock.dispatch(start);
    clock.until(79000);
    clock.config.addAll({
      'counts': [0, 1],
      'minutes': [1, 2],
    });
    clock.until(460000);
    expect(clock.listTimes, [80000, 140000, 220000, 340000, 460000]);
  });

  test('新增分钟和次数分批下发不影响本轮，收尾后重新读取长度', () {
    final clock = _Clock();
    clock.config.addAll({
      'fullLoaded': true,
      'counts': [0],
      'minutes': [1],
    });
    clock.dispatch(start);
    clock.until(79000);
    clock.config['minutes'] = [1, 2];
    clock.until(150000);
    expect(clock.listTimes, [80000, 140000]);
    clock.config['counts'] = [0, 1];
    clock.until(340000);
    expect(clock.listTimes, [80000, 140000, 220000, 340000]);
  });

  test('后续段暂时缩短时当前段继续，换段使用已恢复的最新分钟', () {
    final clock = _Clock();
    clock.config.addAll({
      'fullLoaded': true,
      'counts': [1, 1],
      'minutes': [1, 2],
    });
    clock.dispatch(start);
    clock.until(79000);
    clock.config['minutes'] = [1];
    clock.until(139000);
    clock.config['minutes'] = [1, 3];
    clock.until(500000);
    expect(clock.listTimes, [80000, 140000, 320000, 500000]);
  });

  test('当前段已被移除时只停列表，不能把该段视作已排定的越界收尾', () {
    final clock = _Clock();
    clock.config.addAll({
      'fullLoaded': true,
      'counts': [0, 1],
      'minutes': [1, 2],
    });
    clock.dispatch(start);
    clock.until(199999);
    clock.config.addAll({
      'counts': [0],
      'minutes': [1],
    });
    clock.until(360000);
    expect(clock.listTimes, [80000]);
    expect(clock.actions.last, '360000:interval_ad:0');
  });

  test('列表缺项、非法分钟和错误类型只停列表', () {
    for (final invalid in [
      {'minutes': [], 'counts': []},
      {
        'minutes': [1],
        'counts': []
      },
      {
        'minutes': [1, 2],
        'counts': [1]
      },
      {
        'minutes': [0],
        'counts': [2]
      },
      {
        'minutes': [-1],
        'counts': [2]
      },
      {
        'minutes': [null],
        'counts': [2]
      },
      {
        'minutes': [1],
        'counts': [null]
      },
      {
        'minutes': '1',
        'counts': [2]
      },
    ]) {
      final clock = _Clock();
      clock.config.addAll(invalid);
      clock.config['fullLoaded'] = true;
      clock.dispatch(start);
      clock.until(300000);
      expect(clock.listTimes, isEmpty);
      expect(clock.actions.last, '300000:interval_ad:0');
      expect(clock.queue, hasLength(1));
    }
  });

  test('列表执行中被清空只停列表，已入队的间隔和重试不受影响', () {
    final clock = _Clock();
    clock.config.addAll({
      'fullLoaded': true,
      'counts': [3],
      'minutes': [1],
    });
    clock.dispatch(start);
    clock.until(79000);
    clock.config['counts'] = [];
    clock.until(120000);
    expect(clock.listTimes, isEmpty);
    expect(clock.actions.last, '120000:interval_ad:0');
  });

  test('非正间隔只停间隔链，不会产生零时长循环', () {
    for (final minutes in [0, -1, null]) {
      final clock = _Clock();
      clock.config.addAll({
        'fullLoaded': true,
        'intervalMinutes': minutes,
        'counts': [1],
        'minutes': [1],
      });
      clock.dispatch(start);
      clock.until(80000);
      expect(clock.actions, [
        '0:interval_ad:0',
        '5000:interval_ad:0',
        '80000:turn_time_one:0',
      ]);
    }
  });

  test('未知事件、缺失场景和负索引无副作用', () {
    for (final event in [
      {'kind': 'other'},
      {'kind': 'shown', 'index': 0},
      {'kind': 'shown', 'scene': 'interval_ad', 'index': -1},
    ]) {
      expect(planAdStep(event, _Clock().config), isEmpty);
    }
  });
}
