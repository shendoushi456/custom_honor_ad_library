import 'package:flutter_ad_scheduler/src/ad_timers.dart';

/// 不依赖真实时间的计时器：登记时记下到期时刻，由测试推进时钟并按到期顺序触发。
class FakeAdTimers {
  final _entries = <({int at, int seq, void Function() run})>[];
  var _now = 0;
  var _seq = 0;

  /// 消息到达后已经过去的毫秒数，由测试设置。
  var passed = 0;

  late final AdTimers timers = AdTimers(
    starter: _start,
    canceller: _cancel,
    elapsed: () => Duration(milliseconds: passed),
  );

  Object? _start(Duration duration, void Function() callback) {
    final entry = (
      at: _now + duration.inMilliseconds,
      seq: _seq++,
      run: callback,
    );
    _entries.add(entry);
    return entry;
  }

  void _cancel(Object? handle) {
    _entries.remove(handle);
  }

  /// 推进 [milliseconds]，按到期顺序触发期间的计时器，同一时刻按登记顺序。
  void elapse(int milliseconds) {
    final end = _now + milliseconds;
    while (true) {
      final due = _entries.where((entry) => entry.at <= end).toList()
        ..sort(
          (a, b) =>
              a.at == b.at ? a.seq.compareTo(b.seq) : a.at.compareTo(b.at),
        );
      if (due.isEmpty) break;
      final next = due.first;
      _entries.remove(next);
      _now = next.at;
      next.run();
    }
    _now = end;
  }

  /// 尚未触发的计时器的剩余毫秒数，按到期顺序。
  List<int> get left =>
      _entries.map((entry) => entry.at - _now).toList()..sort();
}
