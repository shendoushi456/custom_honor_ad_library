import 'dart:convert';
import 'dart:io';

import 'package:flutter/services.dart';

import 'info_switch_utils.dart';
import 'v2_crypto.dart';

/// 一次 V2 请求的结果。code 为服务端业务码，body 为解密后的响应正文，无载荷时为 null。
class V2Response {
  const V2Response(this.code, this.body);

  final int code;
  final String? body;
}

/// HTTP 发送函数：向指定地址 POST JSON，任意状态码都返回响应体文本，失败抛出异常。
typedef V2Sender = Future<String> Function(Uri uri, String body);

/// 当前毫秒时间戳的来源，便于测试注入。
typedef V2Clock = int Function();

/// 通过 dart:io 发送 JSON 请求，连接、读取、写入超时均为 15 秒。
Future<String> v2HttpSender(Uri uri, String body) async {
  final client = HttpClient()..connectionTimeout = const Duration(seconds: 15);
  try {
    final request = await client
        .postUrl(uri)
        .timeout(const Duration(seconds: 15));
    request.headers.contentType = ContentType.json;
    request.write(body);
    final response = await request.close().timeout(const Duration(seconds: 15));
    final text = await response
        .transform(utf8.decoder)
        .join()
        .timeout(const Duration(seconds: 15));
    // 与原 OkHttp 实现一致：任意状态码都解析响应体。
    return text;
  } finally {
    client.close();
  }
}

/// 协议 V2 客户端：负责组包、加密、签名、发送与响应验签解密。
class V2Client {
  V2Client({
    required this.channel,
    V2Sender? sender,
    V2Clock? clock,
    this.nonce = newNonce,
    Map<String, String>? credentials,
  }) : _sender = sender ?? v2HttpSender,
       _clock = clock ?? (() => DateTime.now().millisecondsSinceEpoch),
       _credentials = credentials;

  final MethodChannel channel;
  final V2Sender _sender;
  final V2Clock _clock;
  final String Function() nonce;
  final Map<String, String>? _credentials;

  /// 发送一次业务请求。网络、验签或解密失败时返回 null。
  Future<V2Response?> request(String action, Map<String, Object?> body) async {
    try {
      final device = await channel.invokeMethod<Map<dynamic, dynamic>>(
        'device',
        action == 'config' ? {'from': body['from']} : null,
      );
      if (device == null) return null;
      final credentials =
          _credentials ?? v2Credentials(device['package'] as String? ?? '');
      final merged = <String, Object?>{
        ...body,
        'version': device['version'],
        'model': device['model'],
        'vendor': device['vendor'],
        'os_sdk_version': 'android_${device['sdk']}',
        'oaid': device['oaid'],
        'channel': device['channel'],
        'androidid': device['androidid'],
        if (device['from'] case final String from) 'from': from,
      }..removeWhere((_, value) => value == null);
      final keys = V2Keys.derive(credentials['ssk']!);
      final payload = encryptV2(utf8.encode(jsonEncode(merged)), keys.encKey);
      final params = {
        'appid': credentials['appid']!,
        'timestamp': (_clock() ~/ 1000).toString(),
        'nonce': nonce(),
        'payload': payload,
      };
      final wire = jsonEncode({...params, 'sign': signV2(params, keys.macKey)});
      return _parse(
        await _sender(Uri.https(credentials['host']!, '/r'), wire),
        keys,
      );
    } on Exception {
      return null;
    } on Error {
      return null;
    }
  }

  /// 解析响应：无 payload 字段时返回业务码，否则先验签再解密。
  V2Response? _parse(String text, V2Keys keys) {
    try {
      final obj = jsonDecode(text);
      if (obj is! Map) return null;
      // 与原 optInt("code", -1) 一致：数字或数字字符串可用，其余按 -1 处理。
      final raw = obj['code'];
      final code = switch (raw) {
        int value => value,
        num value => value.toInt(),
        String value => int.tryParse(value) ?? -1,
        _ => -1,
      };
      final msg = obj['msg'] is String ? obj['msg'] as String : '';
      if (!obj.containsKey('payload')) return V2Response(code, null);
      final verify = {
        'code': code.toString(),
        'msg': msg,
        'nonce': obj['nonce'] is String ? obj['nonce'] as String : '',
        'payload': obj['payload'] is String ? obj['payload'] as String : '',
      };
      final sign = obj['sign'] is String ? obj['sign'] as String : '';
      if (!verifyV2(verify, keys.macKey, sign)) return null;
      final plain = decryptV2(verify['payload']!, keys.encKey);
      if (plain == null) return null;
      return V2Response(code, utf8.decode(plain));
    } on FormatException {
      return null;
    }
  }
}

/// 让 ad_api 能注入传输实现，默认按设备返回的包名取凭据并直连。
typedef V2ClientFactory = V2Client Function(MethodChannel channel);

/// 当前传输工厂。测试可替换为不访问网络的实现，生产环境保持默认。
V2ClientFactory v2ClientFactory = defaultV2Client;

V2Client defaultV2Client(MethodChannel channel) => V2Client(channel: channel);
