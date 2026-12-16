import 'package:flutter/services.dart';

import 'ad_policy.dart';
import 'ad_requests.dart';

/// 业务请求和响应处理入口。原生插件只向固定 V2 接口投递已获授权的请求，
/// 设备参数、密钥、验签和解密留在 Android。投递确认不代表服务端成功。
class AdApi {
  const AdApi(this._channel);

  final MethodChannel _channel;

  Future<Map<String, Object?>> handle(Map message) async {
    final data = message['data'] as Map;
    switch (message['operation']) {
      case 'configRequest':
        return _submitPlan(message, planConfigRequest(data));
      case 'configResponse':
        return parseAdPolicy(data);
      case 'report':
        final body = buildAdEvent(data);
        if (body.isNotEmpty) await _post(message, body);
        return {};
      case 'lifetime':
        return _submitPlan(message, planLifetime(data));
      case 'select':
        return selectAd(data);
      case 'delivery':
        return decideDelivery(data);
      default:
        throw MissingPluginException('未知广告业务操作');
    }
  }

  Future<Map<String, Object?>> _submitPlan(
    Map message,
    Map<String, Object?> plan,
  ) async {
    final body = plan.remove('request');
    if (body is Map) await _post(message, body);
    return plan;
  }

  Future<void> _post(Map message, Map body) async {
    final id = message['postId'];
    if (id is! int) throw StateError('缺少业务请求编号');
    final accepted = await _channel.invokeMethod<bool>('postV2', {
      'postId': id,
      'body': body,
    });
    if (accepted != true) throw StateError('业务请求已失效');
  }
}
