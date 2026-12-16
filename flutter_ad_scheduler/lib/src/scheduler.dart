const _intervalScene = 'interval_ad';
const _listScene = 'turn_time_one';
const _minute = 60000;

typedef _Plan = Map<String, Object?>;
typedef _Data = Map<Object?, Object?>;

_Plan _job(int delayMs, String kind,
        [Map<String, Object?> fields = const {}]) =>
    {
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
  switch (event['kind']) {
    case 'start':
      return {
        'clearBefore': config['fullLoaded'] != true,
        'jobs': [
          _job(0, 'interval'),
          _job(20000, 'beginList'),
          _job(5000, 'retry'),
        ],
      };
    case 'interval':
      final minutes = config['intervalMinutes'];
      return {
        'open': _open(_intervalScene),
        if (minutes is int && minutes > 0)
          'jobs': [_job(minutes * _minute, 'interval')],
      };
    case 'retry':
      // 即便已经加载，本次仍先尝试展示，只停止后续重试。
      final retry = config['fullLoaded'] != true;
      return {
        'open': _open(_intervalScene),
        if (retry) 'clearAfter': true,
        if (retry) 'jobs': [_job(10000, 'retry')],
      };
    case 'beginList':
    case 'listStep':
      return _listPlan(event, config);
    case 'shown':
    case 'advance':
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
          _job(seconds * 1000, 'advance', {'scene': scene, 'index': index}),
        ],
      };
    default:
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
      'jobs': [_job(20000, 'beginList')],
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

  _Plan next(int segment, int played, int delay) =>
      _job(delay * _minute, 'listStep', {
        'segmentCount': size,
        'segment': segment,
        'played': played,
      });

  if (begin) {
    for (var i = 0; i < size; i++) {
      if (!valid(i)) return {};
    }
    return {
      'jobs': [next(0, 0, minutes.first)]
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
