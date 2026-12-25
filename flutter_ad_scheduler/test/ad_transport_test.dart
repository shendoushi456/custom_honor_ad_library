import 'dart:convert';
import 'dart:io';

import 'package:flutter/services.dart';
import 'package:flutter_ad_scheduler/src/ad_transport.dart';
import 'package:flutter_ad_scheduler/src/v2_crypto.dart';
import 'package:flutter_test/flutter_test.dart';

// 仅用于本地测试的标识和密钥，不是任何环境的真实凭据。
const _testPackage = 'com.example.test';
const _secret =
    '0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef';
const _appid = 'test-app-id';
const _cred = {'host': 'example.test', 'appid': _appid, 'ssk': _secret};

void main() {
  TestWidgetsFlutterBinding.ensureInitialized();
  const channel = MethodChannel('jingyao/ad_schedule');
  final messenger =
      TestDefaultBinaryMessengerBinding.instance.defaultBinaryMessenger;
  final keys = V2Keys.derive(_secret);
  late HttpServer server;
  late Uri uri;
  late List<Map> received;
  late Map<String, Object?> reply;
  late int status;
  final deviceCalls = <Map<dynamic, dynamic>?>[];
  final logs = <String>[];

  String sign(Map<Object?, Object?> wire) => signV2({
    for (final key in ['appid', 'timestamp', 'nonce', 'payload'])
      key: wire[key] as String,
  }, keys.macKey);

  Map<String, String> sealed(Map<Object?, Object?> body, {String? nonce}) => {
    'code': '${body['code']}',
    'msg': '${body['msg']}',
    'nonce': nonce ?? '00112233445566778899aabbccddeeff',
    'payload': encryptV2(
      utf8.encode(jsonEncode(body)),
      keys.encKey,
      iv: hexDecode('0a0b0c0d0e0f101112131415'),
    ),
  };

  setUp(() async {
    // 测试框架默认把 HttpClient 替换为返回 400 的模拟实现，本地服务端需要真实网络。
    HttpOverrides.global = null;
    received = [];
    deviceCalls.clear();
    logs.clear();
    status = 200;
    reply = {'code': 0, 'msg': 'ok'};
    server = await HttpServer.bind(InternetAddress.loopbackIPv4, 0);
    server.listen((request) async {
      final text = await utf8.decoder.bind(request).join();
      received.add({
        'path': request.uri.path,
        'type': request.headers.contentType?.mimeType,
        'body': jsonDecode(text) as Map<String, Object?>,
      });
      final payload = sealed(reply);
      final wire = {
        'code': reply['code'],
        'msg': reply['msg'],
        'nonce': payload['nonce'],
        'payload': payload['payload'],
        'sign': signV2(payload, keys.macKey),
      };
      request.response
        ..statusCode = status
        ..write(jsonEncode(wire));
      await request.response.close();
    });
    uri = Uri.parse('http://${server.address.host}:${server.port}/r');
    messenger.setMockMethodCallHandler(channel, (call) async {
      // 排查日志经原生通道打印，这里只收集内容。
      if (call.method == 'log') {
        logs.add((call.arguments as Map)['text'] as String);
        return null;
      }
      expect(call.method, 'device');
      deviceCalls.add(call.arguments as Map<dynamic, dynamic>?);
      return {
        'version': '1.0',
        'model': '测试机型',
        'vendor': '测试厂商',
        'sdk': 33,
        'oaid': null,
        'channel': '渠道',
        'androidid': '设备号',
        'package': _testPackage,
        if (call.arguments?['from'] is String) 'from': '原生修正',
      };
    });
  });

  tearDown(() async {
    messenger.setMockMethodCallHandler(channel, null);
    await server.close();
  });

  Future<V2Response?> send(
    Map<String, Object?> body, {
    int now = 1700000000123,
    String? nonce,
  }) => V2Client(
    channel: channel,
    sender: (target, text) => v2HttpSender(uri, text),
    clock: () => now,
    nonce: nonce == null ? newNonce : () => nonce,
    credentials: _cred,
  ).request(body['action'] as String, body);

  test('线上格式：appid、秒级时间戳、32 位十六进制 nonce、payload 与 sign', () async {
    final response = await send({
      'action': 'active',
      'time': '61',
    }, nonce: 'a1b2c3d4e5f60718293a4b5c6d7e8f90');
    expect(response?.code, 0);
    expect(response?.body, jsonEncode(reply));
    final wire = received.single['body'] as Map;
    expect(
      wire.keys,
      unorderedEquals(['appid', 'timestamp', 'nonce', 'payload', 'sign']),
    );
    expect(wire['appid'], _appid);
    expect(wire['timestamp'], '1700000000');
    expect(RegExp(r'^\d{10}$').hasMatch(wire['timestamp'] as String), isTrue);
    expect(wire['nonce'], 'a1b2c3d4e5f60718293a4b5c6d7e8f90');
    expect(RegExp(r'^[0-9a-f]{32}$').hasMatch(wire['nonce'] as String), isTrue);
    expect(wire['sign'], sign(wire));
    expect(received.single['path'], '/r');
    expect(received.single['type'], 'application/json');
  });

  test('公共字段合并后丢弃 null 键，from 由原生返回值覆盖', () async {
    await send({'action': 'config', 'from': 'from_delay'});
    final wire = received.single['body'] as Map;
    final plain = jsonDecode(
      utf8.decode(decryptV2(wire['payload'] as String, keys.encKey)!),
    );
    expect(plain, {
      'action': 'config',
      'from': '原生修正',
      'version': '1.0',
      'model': '测试机型',
      'vendor': '测试厂商',
      'os_sdk_version': 'android_33',
      'channel': '渠道',
      'androidid': '设备号',
    });
    expect(plain.containsKey('oaid'), isFalse);
    expect(deviceCalls.single, {'from': 'from_delay'});
  });

  test('有载荷的响应先验签再解密，篡改后视为失败', () async {
    reply = {
      'code': 0,
      'msg': 'ok',
      'data': {'k': 'v'},
    };
    final response = await send({'action': 'config', 'from': 'from_delay'});
    expect(response?.code, 0);
    expect(response?.body, jsonEncode(reply));
    // 篡改正文后沿用原签名，必须因验签失败而被拒绝。
    final good = sealed(reply);
    final tampered = Map<String, Object?>.from(good);
    tampered['msg'] = 'changed';
    expect(
      await V2Client(
        channel: channel,
        sender: (_, _) async =>
            jsonEncode({...tampered, 'sign': signV2(good, keys.macKey)}),
        credentials: _cred,
      ).request('config', {'from': 'x'}),
      isNull,
    );
  });

  test('生产地址由凭据主机与固定路径拼成', () async {
    Uri? target;
    await V2Client(
      channel: channel,
      sender: (uri, text) {
        target = uri;
        return v2HttpSender(uri, text);
      },
      credentials: _cred,
    ).request('active', {});
    expect(target, Uri.https('example.test', '/r'));
  });

  test('缺少 payload 的响应只返回业务码，nonce 与 msg 缺省为空', () async {
    final response = await V2Client(
      channel: channel,
      sender: (_, _) async => jsonEncode({'code': 7}),
      credentials: _cred,
    ).request('active', {});
    expect(response?.code, 7);
    expect(response?.body, isNull);
  });

  test('排查日志经原生通道输出：OAID、响应原文和解密结果', () async {
    reply = {'code': 0, 'msg': 'ok', 'data': {'k': 'v'}};
    final response = await send({'action': 'config'});
    expect(response?.code, 0);
    expect(logs, hasLength(3));
    // 请求用到的 oaid 来自原生返回的设备参数。
    expect(logs[0], '请求参数 oaid=null action=config');
    expect(logs[1], startsWith('+respJson==='));
    expect(jsonDecode(logs[1].substring('+respJson==='.length))['code'], 0);
    expect(logs[2], 'String(plain, Charsets.UTF_8)===${jsonEncode(reply)}');
  });

  test('验签失败、解密失败与网络异常统一返回 null，并输出失败原因', () async {
    final good = sealed({'code': 0, 'msg': 'ok'});
    final badSign = <String, Object?>{...good, 'sign': '0' * 64};
    final badPayload = <String, Object?>{...good, 'payload': 'AAAA'};
    final badSign2 = <String, Object?>{
      ...badPayload,
      'sign': signV2(badPayload.cast<String, String>(), keys.macKey),
    };
    const reasons = ['响应验签失败', '响应解密失败', '响应不是合法的 JSON'];
    for (final (index, text) in [
      jsonEncode(badSign),
      jsonEncode(badSign2),
      'not json',
    ].indexed) {
      logs.clear();
      expect(
        await V2Client(
          channel: channel,
          sender: (_, _) async => text,
          credentials: _cred,
        ).request('active', {}),
        isNull,
        reason: text,
      );
      expect(logs.last, startsWith(reasons[index]), reason: text);
    }
    logs.clear();
    expect(
      await V2Client(
        channel: channel,
        sender: (_, _) async => throw const SocketException('断网'),
        credentials: _cred,
      ).request('active', {}),
      isNull,
    );
    expect(logs.last, startsWith('请求异常 action=active'));
  });

  test('非 2xx 状态码仍解析响应体', () async {
    status = 503;
    final response = await send({'action': 'active'});
    expect(response?.code, 0);
  });

  test('接入参数只来自宿主绑定，缺项或空值被拒绝', () async {
    expect(
      () => bindCredentials({..._cred, 'gmAppid': '1'}),
      throwsA(
        isA<ArgumentError>().having(
          (error) => error.message,
          'message',
          contains('umId'),
        ),
      ),
    );
    expect(
      () => bindCredentials({..._cred, 'gmAppid': ' ', 'umId': '2'}),
      throwsA(isA<ArgumentError>()),
    );
    bindCredentials({..._cred, 'gmAppid': '1000000', 'umId': 'test-um-id'});
    expect(currentCredentials.keys, credentialKeys);
    expect(sdkCredentials(), {
      'gmAppid': '1000000',
      'umId': 'test-um-id',
    });
    // 绑定后不可被调用方改动，默认传输与原生查询读取的是同一份参数。
    expect(
      () => currentCredentials['host'] = 'changed.test',
      throwsUnsupportedError,
    );
  });

  test('业务码沿用原 optInt 语义：数字字符串可解析，缺失或非数字按 -1', () async {
    reply = {'code': '0', 'msg': 'ok'};
    final response = await send({'action': 'active'});
    expect(response?.code, 0);
    expect(response?.body, jsonEncode(reply));
    for (final text in [
      jsonEncode({'code': 'abc'}),
      jsonEncode({'msg': 'no code'}),
    ]) {
      final result = await V2Client(
        channel: channel,
        sender: (_, _) async => text,
        credentials: _cred,
      ).request('active', {});
      expect(result?.code, -1, reason: text);
      expect(result?.body, isNull, reason: text);
    }
  });
}
