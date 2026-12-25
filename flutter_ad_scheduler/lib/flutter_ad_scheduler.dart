import 'package:flutter/services.dart';

import 'src/ad_api.dart';
import 'src/ad_session.dart';
import 'src/ad_timers.dart';
import 'src/ad_transport.dart';

export 'src/scheduler.dart' show resumeSchedule;

const _channel = MethodChannel('jingyao/ad_schedule');

/// 每次引擎就绪都从空状态开始，首个事件可携带同一进程已提交的快照。
///
/// [credentials] 是宿主当前产品的接入参数。原生询问 SDK 接入信息时，直接从中
/// 取出穿山甲与友盟的应用标识，广告包不按包名保存任何参数。
Future<void> bindAdScheduler({required Map<String, String> credentials}) async {
  bindCredentials(credentials);
  var session = const AdSession();
  // 定时由 Dart 持有，每次绑定重建计时器，旧引擎的任务不再延续。
  adTimers = adTimersFactory();
  _channel.setMethodCallHandler((call) async {
    if (call.method == 'credentials') return sdkCredentials();
    if (call.method != 'business') throw MissingPluginException(call.method);
    final message = call.arguments as Map;
    if (message.containsKey('snapshot')) {
      session = AdSession.restore(message['snapshot']);
    }
    return const AdApi(_channel).handle(message, session);
  });
  await _channel.invokeMethod<void>('ready');
}
