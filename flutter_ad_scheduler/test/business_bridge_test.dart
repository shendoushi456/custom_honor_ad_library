import 'dart:convert';

import 'package:flutter/services.dart';
import 'package:flutter_ad_scheduler/flutter_ad_scheduler.dart';
import 'package:flutter_test/flutter_test.dart';

void main() {
  TestWidgetsFlutterBinding.ensureInitialized();
  const channel = MethodChannel('jingyao/ad_schedule');
  final messenger =
      TestDefaultBinaryMessengerBinding.instance.defaultBinaryMessenger;

  Future<Map> invoke(String method, Map arguments) async {
    late Map result;
    await messenger.handlePlatformMessage(
      channel.name,
      channel.codec.encodeMethodCall(MethodCall(method, arguments)),
      (data) => result = channel.codec.decodeEnvelope(data!) as Map,
    );
    return result;
  }

  final requests = <Map>[];
  var ticket = 3000000000;

  Future<Map> business(String operation, Map data) => invoke(
      'business', {'operation': operation, 'data': data, 'postId': ++ticket});

  setUp(() async {
    requests.clear();
    messenger.setMockMethodCallHandler(channel, (call) async {
      if (call.method == 'postV2') {
        expect(call.arguments['postId'], ticket);
        requests.add(call.arguments['body'] as Map);
        return true;
      }
      expect(call.method, 'ready');
      return null;
    });
    await bindAdScheduler();
  });

  tearDown(() {
    messenger.setMockMethodCallHandler(channel, null);
    channel.setMethodCallHandler(null);
  });

  test('同一通道走完策略、选位、加载、曝光、收益和下一条广告', () async {
    final config = (await business('configResponse', {
      'previous': {},
      'code': 0,
      'body': jsonEncode({
        'strategy': {'key': 'common'},
        'config': {
          'hour_turn_time': 2,
          'timerCount': '[3]',
          'timerMinute': [5]
        },
        'ad_key': [
          {
            'scene_key': 'interval_ad',
            'ad_list_beans': [
              {'gm_id': '01', 'type': 'full_video', 'key': '首页'},
              {'gm_id': '02', 'type': 'splash', 'key': '开屏'},
            ]
          }
        ]
      })
    }))['config'] as Map;
    final interval = await invoke('plan', {
      'event': {'kind': 'interval'},
      'config': config,
    });
    expect((interval['jobs'] as List).single['delayMs'], 120000);
    final first = interval['open'] as Map;
    final ad = await business('select', {'config': config, ...first});
    expect(ad['format'], 'full');
    expect(ad['slot'], '01');
    final loaded = await business('delivery', {
      'event': 'loaded',
      'format': ad['format'],
      'state': 'loading',
      'current': true,
      'foreground': true,
    });
    expect(loaded['action'], 'show');
    expect(loaded['fullLoaded'], true);
    final exposed = await business('delivery', {
      'event': 'exposed',
      'format': ad['format'],
      'state': loaded['state'],
      'current': false,
      'foreground': false,
      'ownsExposure': true,
    });
    expect(exposed['action'], 'expose');
    expect(exposed['advance'], true);
    await business('report', {
      'format': ad['format'],
      'manager': true,
      'page': ad['page'],
      'uuid': '测试编号',
      'time': 1780000000123,
      'ecpm': {'value': '110.5', 'sdk': '渠道', 'slot': 'sdk-1', 'bidding': 2},
    });
    final report = requests.single;
    expect(report['page'], 'interval_ad:首页:full_video');
    expect(report['ad_time'], '1780000000123');
    expect(jsonDecode(report['info'])['ecpm'], '1.105');

    final shown = await invoke('plan', {
      'event': {'kind': 'shown', ...first},
      'config': config,
    });
    final next = (shown['jobs'] as List).single;
    expect(next['delayMs'], 5000);
    final advance =
        await invoke('plan', {'event': next['event'], 'config': config});
    final second =
        await business('select', {'config': config, ...advance['open'] as Map});
    expect(second['format'], 'splash');
    expect(second['timeoutMs'], 3500);
    final end =
        await business('select', {'config': config, ...first, 'index': 2});
    expect(end, {'action': 'clear'});
  });

  test('配置与存活任务通过标准编解码保留空编号和长整型', () async {
    final request =
        await business('configRequest', {'hasOaid': false, 'first': true});
    expect(request['retryMs'], 5000);
    expect(requests.single, {'action': 'config', 'from': 'from_delay'});
    final active = await business('lifetime', {
      'phase': 'start',
      'total': 5000000100,
      'uuid': null,
      'sdk': 33,
    });
    expect(active['delayMs'], 5000);
    expect(requests.length, 2);
    expect(requests.last, {
      'action': 'active',
      'uuid': null,
      'time': '5000000100',
      'os_sdk_version': 'android_33',
    });
    expect(
        await business('configResponse', {'code': 1, 'body': null}), isEmpty);
  });

  test('OAID 后续等待、无收益开屏与存活成功回包均不触发多余请求', () async {
    expect(await business('configRequest', {'hasOaid': false, 'first': false}),
        {'retryMs': 5000});
    await business('report', {
      'format': 'splash',
      'manager': true,
      'uuid': '编号',
      'time': 1,
      'page': '首页'
    });
    final writes = await business('lifetime',
        {'phase': 'success', 'now': 1800000000000, 'newUuid': '新编号'});
    expect(writes['total'], 0);
    expect(requests, isEmpty);
  });
}
