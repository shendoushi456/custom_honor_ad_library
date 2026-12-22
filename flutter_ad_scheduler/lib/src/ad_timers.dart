import 'dart:async';

/// 启动一个计时器，在 [duration] 后调用 [callback]，返回用于取消的句柄。
typedef AdTimerStarter =
    Object? Function(Duration duration, void Function() callback);

/// 取消 [AdTimerStarter] 返回的句柄。
typedef AdTimerCanceller = void Function(Object? handle);

/// 读取某个起点之后已经过去的时长。
typedef AdElapsedReader = Duration Function();

/// 默认计时器：基于 dart:async 的 Timer。
Object? _startTimer(Duration duration, void Function() callback) =>
    Timer(duration, callback);

/// 默认取消：取消 Timer。
void _cancelTimer(Object? handle) {
  (handle as Timer?)?.cancel();
}

/// 一个待执行任务。[due] 是原生的 uptime 毫秒。
/// [owner] 非空表示绑定代次的任务：随快照携带，但只在本引擎内保留，不跨引擎恢复。
class AdTask {
  AdTask(this.target, Map<String, Object?> event, this.due, {this.owner})
    : event = Map<String, Object?>.unmodifiable(event);

  final String target;
  final Map<String, Object?> event;
  final int due;
  final int? owner;

  bool get bound => owner != null;

  /// 结构比较：目标、到期时刻与事件内容都相同即同一个任务。
  bool sameAs(AdTask other) =>
      target == other.target && due == other.due && _same(event, other.event);

  @override
  String toString() => [target, due, owner, event].toString();
}

/// 两组普通任务按结构比较是否相同，不关心顺序。
bool sameAdTasks(List<AdTask> a, List<AdTask> b) =>
    a.length == b.length &&
    a.every((task) => b.any(task.sameAs)) &&
    b.every((task) => a.any(task.sameAs));

bool _same(Object? a, Object? b) {
  if (a is Map && b is Map) {
    return a.length == b.length &&
        a.entries.every(
          (entry) =>
              b.containsKey(entry.key) && _same(entry.value, b[entry.key]),
        );
  }
  if (a is List && b is List) {
    if (a.length != b.length) return false;
    for (var i = 0; i < a.length; i++) {
      if (!_same(a[i], b[i])) return false;
    }
    return true;
  }
  return a == b;
}

/// 持有当前引擎的全部待执行任务并管理计时器。
/// 不解释任务含义，也不接触通道：到期后只回调 [onFire]。
class AdTimers {
  AdTimers({
    AdTimerStarter? starter,
    AdTimerCanceller? canceller,
    AdElapsedReader? elapsed,
  }) : _starter = starter ?? _startTimer,
       _canceller = canceller ?? _cancelTimer,
       _elapsed = elapsed;

  final AdTimerStarter _starter;
  final AdTimerCanceller _canceller;
  final AdElapsedReader? _elapsed;
  final Stopwatch _watch = Stopwatch();
  final List<AdTask> _tasks = [];
  final List<Object?> _handles = [];
  final List<AdTask> _fired = [];
  // 是否尚未处理过带 uptime 的消息，每次绑定重建时为 true。
  bool _first = true;
  int _epoch = 0;
  int? _uptime;

  /// 计时器到期时的回调，由持有通道的一方设置。
  void Function(AdTask task)? onFire;

  /// 本条消息到达时的 uptime，缺失时为 null。
  int? get uptime => _uptime;

  /// 全部待执行任务，按登记顺序。
  List<AdTask> get tasks => List.unmodifiable(_tasks);

  /// 全部待执行任务，按登记顺序，整体写入快照。
  List<AdTask> get pending => List.unmodifiable(_tasks);

  /// 其中绑定代次的任务。
  List<AdTask> get bound => [
    for (final t in _tasks)
      if (t.bound) t,
  ];

  /// 本引擎已经触发过的任务。
  List<AdTask> get fired => List.unmodifiable(_fired);

  Duration get _passed => _elapsed != null ? _elapsed() : _watch.elapsed;

  /// 一条消息到达：记下 uptime，并从此时起计算消息到达后过去的时间。
  void markArrival(int? uptime) {
    _uptime = uptime;
    _watch
      ..reset()
      ..start();
  }

  /// 把计时器重置到本条消息携带的已确认状态。
  /// [confirmed] 是快照中的任务，不带快照时传 null，此时起点为空。
  /// 绑定代次的任务与普通任务按同一规则处理：必须出现在已确认快照里且尚未触发才保留，
  /// 否则撤掉。例外是新引擎的第一条消息不恢复绑定代次的任务（连播不跨引擎）。
  /// 本引擎已触发的任务不再计时，快照里不再包含的已触发记录随之清掉。
  /// 只在本引擎的第一条消息上，把已到期但未触发的任务视为引擎重建期间错过，
  /// 原样返回由调用方补发；之后的消息上这类任务只是计时器晚了，立即重新计时并照常触发。
  List<AdTask> reset(List<AdTask>? confirmed) {
    // 原生总会携带 uptime，缺失时不恢复也不登记任务。
    if (_uptime == null) return const [];
    _clear();
    if (confirmed != null) {
      _fired.removeWhere((task) => !confirmed.any(task.sameAs));
    }
    final expired = <AdTask>[];
    final base = <AdTask>[
      if (confirmed != null)
        for (final task in confirmed)
          if ((!_first || !task.bound) && !_fired.any(task.sameAs)) task,
    ];
    for (final task in base) {
      if (task.due > _uptime!) {
        _arm(task, task.due - _uptime! - _passed.inMilliseconds);
      } else if (_first) {
        expired.add(task);
      } else {
        _arm(task, 0);
      }
    }
    _first = false;
    return expired;
  }

  /// 登记一个新任务，按 [task.due] 距本条消息 uptime 的时长计时。
  /// 到期时刻是绝对的，因此以更早的时刻为基准算出的到期时间同样扣除消息到达后已经过去的时间。
  /// 缺少 uptime 时不登记并返回 false。
  bool add(AdTask task) {
    final uptime = _uptime;
    if (uptime == null) return false;
    _arm(task, task.due - uptime - _passed.inMilliseconds);
    return true;
  }

  /// 未经计时器直接触发的任务也记入已触发，避免重复执行。
  void markFired(AdTask task) {
    if (!_fired.any(task.sameAs)) _fired.add(task);
  }

  void _arm(AdTask task, int left) {
    final epoch = _epoch;
    _tasks.add(task);
    _handles.add(
      _starter(left <= 0 ? Duration.zero : Duration(milliseconds: left), () {
        // 重置前启动的计时器即使未能取消也不再有效。
        if (epoch != _epoch) return;
        _run(task);
      }),
    );
  }

  void _run(AdTask task) {
    _tasks.remove(task);
    markFired(task);
    onFire?.call(task);
  }

  void _clear() {
    _epoch++;
    for (final handle in _handles) {
      _canceller(handle);
    }
    _handles.clear();
    _tasks.clear();
  }
}

/// 让每次引擎绑定都重建计时器，测试可替换为不依赖真实时间的实现。
typedef AdTimersFactory = AdTimers Function();

/// 当前计时器工厂。测试可替换，生产环境保持默认。
AdTimersFactory adTimersFactory = defaultAdTimers;

AdTimers defaultAdTimers() => AdTimers();

/// 当前引擎的计时器，每次绑定重建。
AdTimers adTimers = AdTimers();
