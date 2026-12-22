import 'package:flutter/services.dart';

import 'src/ad_api.dart';
import 'src/ad_session.dart';
import 'src/ad_timers.dart';
import 'src/info_switch_utils.dart';

export 'src/scheduler.dart' show resumeSchedule;

const _channel = MethodChannel('jingyao/ad_schedule');

/// 每次引擎就绪都从空状态开始，首个事件可携带同一进程已提交的快照。
Future<void> bindAdScheduler() async {
  var session = const AdSession();
  // 定时由 Dart 持有，每次绑定重建计时器，旧引擎的任务不再延续。
  adTimers = adTimersFactory();
  _channel.setMethodCallHandler((call) async {
    if (call.method == 'credentials') {
      final args = call.arguments as Map?;
      return sdkCredentials(args?['package'] as String? ?? '');
    }
    if (call.method != 'business') throw MissingPluginException(call.method);
    final message = call.arguments as Map;
    if (message.containsKey('snapshot')) {
      session = AdSession.restore(message['snapshot']);
    }
    return const AdApi(_channel).handle(message, session);
  });
  await _channel.invokeMethod<void>('ready');
}
