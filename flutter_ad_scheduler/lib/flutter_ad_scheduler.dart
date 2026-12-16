import 'package:flutter/services.dart';

import 'src/ad_api.dart';
import 'src/scheduler.dart';

const _channel = MethodChannel('jingyao/ad_schedule');

/// 注册不触发广告。授权和初始化门槛由宿主保留，配置通过后才启动时钟。
Future<void> bindAdScheduler() async {
  _channel.setMethodCallHandler((call) async {
    if (call.method == 'business') {
      return const AdApi(_channel).handle(call.arguments as Map);
    }
    if (call.method != 'plan') throw MissingPluginException(call.method);
    final data = call.arguments as Map;
    final event = data['event'] as Map;
    final config = data['config'] as Map;
    final missed = data['missedMs'] as int?;
    if (missed == null) return planAdStep(event, config);
    return resumeSchedule(event, config, missed);
  });
  await _channel.invokeMethod<void>('ready');
}

/// Flutter 宿主已经销毁时不额外启动引擎。恢复后只保留未来时钟，
/// 不执行离开期间的清理、开窗和连播，避免返回应用后补展示。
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
