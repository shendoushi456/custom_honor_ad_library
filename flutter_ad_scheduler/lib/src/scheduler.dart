// 本文件列入混淆工具的凭据文件：字符串不放在 const 里，时间数值写成字符串后解析，
// 使其进入字符串编码计划。
final _intervalScene = 'interval_ad';
final _listScene = 'turn_time_one';
final _minute = int.parse('60000');

typedef _Plan = Map<String, Object?>;
typedef _Data = Map<Object?, Object?>;

_Plan _job(
  int delayMs,
  String kind, [
  Map<String, Object?> fields = const {},
]) => {
  'delayMs': delayMs,
  'event': {'kind': kind, ...fields},
};

_Plan _open(String scene, [int index = 0]) => {'scene': scene, 'index': index};

/// 一次调用只规划一个事件，不持有时钟、广告对象或其他进程状态。
/// 宿主依次执行清理、尝试展示、后置清理和投递任务。只有真实曝光才产生 shown。
Map<String, Object?> planAdStep(
  Map<Object?, Object?> event,
  Map<Object?, Object?> config,
) {
  // 事件类型不用 switch 标签比较，标签里的字符串不会进入编码计划。
  final kind = event['kind'];
  if (kind == 'start') {
    return {
      'clearBefore': config['fullLoaded'] != true,
      'jobs': [
        _job(0, 'interval'),
        _job(int.parse('20000'), 'beginList'),
        _job(int.parse('5000'), 'retry'),
      ],
    };
  } else if (kind == 'interval') {
    final minutes = config['intervalMinutes'];
    return {
      'open': _open(_intervalScene),
      if (minutes is int && minutes > 0)
        'jobs': [_job(minutes * _minute, 'interval')],
    };
  } else if (kind == 'retry') {
    // 即便已经加载，本次仍先尝试展示，只停止后续重试。
    final retry = config['fullLoaded'] != true;
    return {
      'open': _open(_intervalScene),
      if (retry) 'clearAfter': true,
      if (retry) 'jobs': [_job(int.parse('10000'), 'retry')],
    };
  } else if (kind == 'beginList' || kind == 'listStep') {
    return _listPlan(event, config);
  } else if (kind == 'shown' || kind == 'advance') {
    final scene = event['scene'];
    final index = event['index'];
    if (scene is! String || scene.isEmpty || index is! int || index < 0) {
      return {};
    }
    if (event['kind'] == 'advance') {
      return {'clearBefore': true, 'open': _open(scene, index + 1)};
    }
    final seconds = config['closeSeconds'];
    if (seconds is! int || seconds < 0) return {};
    return {
      'jobs': [
        _job(seconds * int.parse('1000'), 'advance', {
          'scene': scene,
          'index': index,
        }),
      ],
    };
  } else {
    return {};
  }
}

_Plan _listPlan(_Data event, _Data config) {
  final minutes = config['minutes'];
  final counts = config['counts'];
  final begin = event['kind'] == 'beginList';
  final segment = begin ? 0 : event['segment'];
  final played = begin ? 0 : event['played'];
  // 原计时器每轮开始时记录段数，运行途中只重读各段的分钟和次数。
  final liveSize = minutes is List ? minutes.length : 0;
  final size = begin ? liveSize : event['segmentCount'] ?? liveSize;
  if (size is! int ||
      size <= 0 ||
      segment is! int ||
      segment < 0 ||
      played is! int ||
      played < 0) {
    return {};
  }

  // 末段越界后还有一次已排定的展示。此时不访问列表，下一轮才读取新长度。
  final open = _open(_listScene);
  if (segment >= size) {
    return {
      'open': open,
      'jobs': [_job(int.parse('20000'), 'beginList')],
    };
  }

  if (minutes is! List || counts is! List) return {};
  bool validMinute(int i) {
    if (i >= minutes.length) return false;
    final delay = minutes[i];
    return delay is int && delay > 0;
  }

  bool valid(int i) {
    if (!validMinute(i) || i >= counts.length) return false;
    final count = counts[i];
    return count is int && count >= 0;
  }

  _Plan next(int segment, int played, int delay) => _job(
    delay * _minute,
    'listStep',
    {'segmentCount': size, 'segment': segment, 'played': played},
  );

  if (begin) {
    for (var i = 0; i < size; i++) {
      if (!valid(i)) return {};
    }
    return {
      'jobs': [next(0, 0, minutes.first)],
    };
  }

  // 配置分批下发时，不因后续段暂缺而中断仍有效的当前段。
  if (!valid(segment)) return {};
  final move = played >= counts[segment];
  final target = move ? segment + 1 : segment;
  if (move && target < size && !validMinute(target)) return {'open': open};
  final delay = target < size ? minutes[target] : minutes[segment];
  // 换段时原计数先清零，随后统一加一，因此新段从一开始。
  return {
    'open': open,
    'jobs': [next(target, move ? 1 : played + 1, delay)],
  };
}

/// 宿主重建后只保留未来时钟，不执行离开期间的清理、开窗和连播。
Map<String, Object?> resumeSchedule(
  Map<Object?, Object?> event,
  Map<Object?, Object?> config,
  int missedMs,
) {
  final jobs = <Map<String, Object?>>[];
  final pending = <({Map<Object?, Object?> event, int elapsed})>[
    (event: event, elapsed: missedMs < 0 ? 0 : missedMs),
  ];
  int? previousBegin;
  while (pending.isNotEmpty) {
    final current = pending.removeLast();
    final step = current.event;
    final kind = step['kind'];
    var elapsed = current.elapsed;
    // 曝光与下一条属于原容器，当前引擎不接管，即便连播等待尚未结束。
    if (kind == 'shown' || kind == 'advance') continue;
    if (elapsed < 0) {
      jobs.add({'delayMs': -elapsed, 'event': step});
      continue;
    }

    if (kind == 'beginList') {
      // 同一次恢复的配置固定，两次轮首之间的耗时即完整周期。
      if (previousBegin != null) {
        final period = previousBegin - elapsed;
        if (period > 0) elapsed %= period;
      }
      previousBegin = elapsed;
    }

    final plan = planAdStep(step, config);
    final next = plan['jobs'] as List? ?? const [];
    // 逆序入栈，保持与正常调度相同的投递顺序。
    for (final job in next.cast<Map>().reversed) {
      final delay = job['delayMs'] as int;
      final task = job['event'] as Map;
      if (delay > 0 &&
          task['kind'] == kind &&
          (kind == 'interval' || kind == 'retry')) {
        jobs.add({'delayMs': delay - elapsed % delay, 'event': task});
        continue;
      }

      if (kind == 'listStep' &&
          task['kind'] == kind &&
          task['segment'] == step['segment'] &&
          delay > 0 &&
          elapsed >= delay) {
        // 只有调度器确认仍在同一段时才跳过重复计数。抵达边界后由原规则换段，
        // 保留首段从零计、后续段从一计以及最后的额外一次。
        final played = step['played'] as int;
        final limit = (config['counts'] as List)[step['segment'] as int] as int;
        final due = elapsed ~/ delay;
        final skip = due < limit - played ? due : limit - played;
        pending.add((
          event: {...task, 'played': played + skip},
          elapsed: elapsed - skip * delay,
        ));
        continue;
      }
      pending.add((event: task, elapsed: elapsed - delay));
    }
  }
  return {'jobs': jobs};
}
