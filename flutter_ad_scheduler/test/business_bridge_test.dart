import 'dart:convert';

import 'package:flutter/services.dart';
import 'package:flutter_ad_scheduler/flutter_ad_scheduler.dart';
import 'package:flutter_ad_scheduler/src/ad_transport.dart';
import 'package:flutter_test/flutter_test.dart';

const _first = {'scene': 'interval_ad', 'index': 0};
const _now = 1780000000123;
const _storage = {
  'now': _now,
  'total': 0,
  'lastReport': 0,
  'uuid': null,
  'newUuid': '新编号',
  'sdk': 33,
};
const _loaded = {'event': 'loaded', 'current': true, 'foreground': true};
const _exposed = {
  'event': 'exposed',
  'current': false,
  'foreground': false,
  'ownsExposure': true,
  'exposedAt': 8000,
  'time': _now,
  'uuid': '测试编号',
};
const _loadFirst = {
  'target': 'schedule',
  'delayMs': 0,
  'event': {'kind': 'interval'},
};
const _lifetimeFirst = {
  'target': 'lifetime',
  'delayMs': 5000,
  'event': {'phase': 'first'},
};

Map _response(int interval, {String slot = '01'}) => {
  'code': 0,
  'body': jsonEncode({
    'strategy': {'key': 'common'},
    'config': {
      'hour_turn_time': interval,
      'timerCount': '[3]',
      'timerMinute': [5],
    },
    'ad_key': [
      {
        'scene_key': 'interval_ad',
        'ad_list_beans': [
          {'gm_id': slot, 'type': 'full_video', 'key': '首页'},
          {'gm_id': '02', 'type': 'splash', 'key': '开屏'},
        ],
      },
    ],
  }),
};

/// 不访问网络的传输实现：记录请求并按动作返回预设响应。
class _FakeClient extends V2Client {
  _FakeClient(MethodChannel channel, this.requests, this.responses)
    : super(channel: channel);

  final List<Map> requests;
  final Map<String, V2Response?> responses;

  @override
  Future<V2Response?> request(String action, Map<String, Object?> body) async {
    requests.add(body);
    return responses[action];
  }
}

void main() {
  TestWidgetsFlutterBinding.ensureInitialized();
  const channel = MethodChannel('jingyao/ad_schedule');
  final messenger =
      TestDefaultBinaryMessengerBinding.instance.defaultBinaryMessenger;
  final requests = <Map>[];
  final results = <Map>[];
  var responses = <String, V2Response?>{};

  // 仅在模拟原生主机已提交上次应答时，才将候选快照带到下一条消息。
  Future<Map> send(
    String operation,
    Map data, {
    Object? snapshot,
    int? missed,
  }) async {
    final arguments = {
      'operation': operation,
      'data': data,
      if (snapshot != null) 'snapshot': snapshot,
      if (missed != null) 'missedMs': missed,
    };
    late Map result;
    await messenger.handlePlatformMessage(
      channel.name,
      channel.codec.encodeMethodCall(MethodCall('business', arguments)),
      (data) => result = channel.codec.decodeEnvelope(data!) as Map,
    );
    return result;
  }

  // 回报在回复返回后的后台发送，等待一轮事件循环让队列完成。
  Future<void> settle() => Future<void>.delayed(Duration.zero);

  Future<Map> start({Map storage = _storage, int? missed}) async {
    final config = await send('configResponse', _response(2));
    return send('idle', storage, snapshot: config['snapshot'], missed: missed);
  }

  Future<Map> selectFirst() async {
    final first = await start();
    return send('select', _first, snapshot: first['snapshot']);
  }

  setUp(() async {
    requests.clear();
    requests.clear();
    results.clear();
    responses = {};
    messenger.setMockMethodCallHandler(channel, (call) async {
      if (call.method == 'v2Result') {
        results.add(Map<String, Object?>.from(call.arguments as Map));
        return null;
      }
      expect(call.method, 'ready');
      return null;
    });
    v2ClientFactory = (channel) => _FakeClient(channel, requests, responses);
    await bindAdScheduler();
  });

  tearDown(() {
    v2ClientFactory = defaultV2Client;
    messenger.setMockMethodCallHandler(channel, null);
    channel.setMethodCallHandler(null);
  });

  test('启动只请求一次标识，首次缺失时请求配置，仍为空只安排下一次检查', () async {
    expect(await send('initialize', {}), {'oaid': true});
    const retry = {'target': 'configRetry', 'delayMs': 5000, 'event': {}};
    for (final first in [true, false]) {
      expect(await send('oaid', {'hasOaid': false, 'first': first}), {
        'jobs': [retry],
      });
      expect(requests.single, {'action': 'config', 'from': 'from_delay'});
      expect(await send('configRetry', {}), {'oaid': false});
    }
    expect(await send('oaid', {'hasOaid': true, 'first': false}), isEmpty);
    expect(requests.length, 2);
    expect(await send('configResponse', {'code': 1, 'body': null}), isEmpty);
    expect(await send('idle', _storage), isEmpty);
  });

  test('仅成功配置允许首次空闲启动，未提交与重复提交不产生第二套调度', () async {
    final config = await send('configResponse', _response(2));
    expect(config['configured'], isTrue);
    expect(config['idle'], isTrue);
    expect(await send('idle', _storage), isEmpty);
    expect(await send('select', _first, snapshot: config['snapshot']), {
      'action': 'finish',
    });
    final idle = await send('idle', _storage);
    expect(idle['enableWindows'], isTrue);
    expect(idle['clearBefore'], isTrue);
    expect(idle['jobs'], [
      _loadFirst,
      {
        'target': 'schedule',
        'delayMs': 20000,
        'event': {'kind': 'beginList'},
      },
      {
        'target': 'schedule',
        'delayMs': 5000,
        'event': {'kind': 'retry'},
      },
      _lifetimeFirst,
    ]);
    expect(await send('schedule', {'kind': 'interval'}), isEmpty);
    expect(await send('idle', _storage, snapshot: idle['snapshot']), isEmpty);
    expect(await send('schedule', {'kind': 'start'}), isEmpty);
    expect(await send('schedule', {'kind': 'shown', ..._first}), isEmpty);
    expect(await send('lifetime', {'phase': 'start', ..._storage}), isEmpty);
    final update = await send('configResponse', _response(3));
    expect(update['configured'], isTrue);
    expect(update.containsKey('idle'), isFalse);
  });

  test('时钟、选位、加载、曝光、上报与下一条同一通道完成，重试不撤销连播', () async {
    final idle = await start();
    final interval = await send('schedule', {
      'kind': 'interval',
    }, snapshot: idle['snapshot']);
    expect((interval['jobs'] as List).single, {
      'target': 'schedule',
      'delayMs': 120000,
      'event': {'kind': 'interval'},
    });
    final selected = await send('select', interval['open'] as Map);
    expect(selected['action'], 'load');
    expect(selected['format'], 'full');
    expect(selected['slot'], '01');
    expect(selected.containsKey('page'), isFalse);
    final loaded = await send('delivery', {
      ..._loaded,
      'request': selected['request'],
    });
    expect(loaded['action'], 'show');
    expect(loaded['request'], isA<Uint8List>());
    expect(loaded['snapshot'], isA<Uint8List>());
    expect((await send('schedule', {'kind': 'retry'}))['jobs'], isNotEmpty);
    final exposed = await send('delivery', {
      ..._exposed,
      'request': loaded['request'],
      'manager': true,
      'ecpm': {'value': '110.5', 'sdk': '渠道', 'slot': 'sdk-1', 'bidding': 2},
    }, snapshot: loaded['snapshot']);
    expect(exposed['action'], 'expose');
    expect(exposed.containsKey('request'), isFalse);
    final report = requests.single;
    expect(report['action'], 'ad');
    expect(report['page'], 'interval_ad:首页:full_video');
    expect(report['ad_time'], _now.toString());
    expect(jsonDecode(report['info'])['ecpm'], '1.105');

    final next = (exposed['jobs'] as List).single;
    expect(next, {
      'target': 'schedule',
      'delayMs': 5000,
      'event': {'kind': 'advance', ..._first},
    });
    expect(await send('schedule', {'kind': 'retry'}), {'open': _first});
    final advance = await send('schedule', next['event'] as Map);
    expect(advance['clearBefore'], isTrue);
    final splash = await send('select', advance['open'] as Map);
    expect(splash['format'], 'splash');
    expect(splash['timeoutMs'], 3500);
    final end = await send('select', {..._first, 'index': 2});
    expect(end, {'action': 'clear'});
  });

  test('配置合并只读上一份已确认状态，迟到的提案不覆盖已选择的广告', () async {
    final selected = await selectFirst();
    await send('configResponse', _response(8, slot: '过期'));
    expect((await send('select', _first))['slot'], '01');
    expect(await send('configResponse', {'code': 1}), isEmpty);
    final update = await send('configResponse', {
      'code': 0,
      'body': {
        'strategy': {'key': 'common'},
        'config': {'hour_turn_time': 3},
      },
    });
    final previous = await send('schedule', {'kind': 'interval'});
    expect((previous['jobs'] as List).single['delayMs'], 120000);
    final current = await send('schedule', {
      'kind': 'interval',
    }, snapshot: update['snapshot']);
    expect((current['jobs'] as List).single['delayMs'], 180000);
    expect((await send('select', _first))['slot'], '01');
    final removed = await send('configResponse', {
      'code': 0,
      'body': {
        'strategy': {'key': 'common'},
        'config': {'hour_turn_time': 1},
        'ad_key': null,
      },
    });
    expect(await send('select', _first, snapshot: removed['snapshot']), {
      'action': 'finish',
    });
    final loaded = await send('delivery', {
      ..._loaded,
      'request': selected['request'],
    });
    expect(loaded['action'], 'show');
    await send('delivery', {
      ..._exposed,
      'request': loaded['request'],
      'manager': true,
    });
    expect(requests.single['page'], 'interval_ad:首页:full_video');
  });

  test('加载回调不能串用请求，过期失焦无法展示，重复加载不改变状态', () async {
    final full = await selectFirst();
    final splash = await send('select', {..._first, 'index': 1});
    Future<Map> deliver(Map ad, Map fields) =>
        send('delivery', {'request': ad['request'], ..._loaded, ...fields});
    expect((await deliver(full, {'foreground': false}))['action'], 'finish');
    final ignored = await deliver(full, {'current': false});
    expect(ignored['action'], 'ignore');
    expect(ignored.containsKey('request'), isFalse);
    expect(await deliver(full, {'event': 'failed'}), {'action': 'clear'});
    expect(await deliver(full, {'request': Uint8List(3)}), {
      'action': 'finish',
    });
    expect((await deliver(full, {'event': 'exposed'}))['action'], 'ignore');
    final shown = await deliver(splash, {});
    expect(shown['action'], 'show');
    expect(shown.containsKey('snapshot'), isFalse);
    final duplicate = await deliver(shown, {});
    expect(duplicate['action'], 'ignore');
    expect(duplicate['request'], shown['request']);
    expect((await send('schedule', {'kind': 'retry'}))['jobs'], isNotEmpty);
    final exposed = await deliver(duplicate, {..._exposed, 'manager': true});
    expect(exposed['action'], 'expose');
    expect((exposed['jobs'] as List).single['event'], {
      'kind': 'advance',
      'scene': 'interval_ad',
      'index': 1,
    });
    expect(requests, isEmpty);
  });

  test('断线恢复只保留未来时钟，真实曝光失去归属后仍可上报，不再推进', () async {
    final idle = await start(missed: 5000);
    expect(idle['enableWindows'], isTrue);
    expect(idle.containsKey('open'), isFalse);
    expect(idle.containsKey('clearBefore'), isFalse);
    expect((idle['jobs'] as List).last, _lifetimeFirst);
    expect((idle['jobs'] as List).every((j) => j['delayMs'] > 0), isTrue);
    final selected = await send('select', _first, snapshot: idle['snapshot']);
    final segment = await send('schedule', {'kind': 'beginList'});
    expect((segment['jobs'] as List).single['delayMs'], 300000);
    final loaded = await send('delivery', {
      ..._loaded,
      'request': selected['request'],
    });
    final saved = loaded['snapshot'] as Uint8List;
    await bindAdScheduler();
    expect(await send('schedule', {'kind': 'interval'}), isEmpty);
    expect(await send('select', _first), {'action': 'finish'});
    expect(await send('select', _first, snapshot: saved), selected);
    expect(await send('schedule', {'kind': 'beginList'}), segment);
    expect(await send('idle', _storage), isEmpty);
    expect(await send('schedule', {'kind': 'retry'}), {'open': _first});
    expect(await send('schedule', {'kind': 'interval'}, missed: 135000), {
      'jobs': [
        {
          'target': 'schedule',
          'delayMs': 105000,
          'event': {'kind': 'interval'},
        },
      ],
    });
    expect(await send('schedule', {'kind': 'advance', ..._first}, missed: 0), {
      'jobs': [],
    });
    expect(
      await send('delivery', {
        ..._exposed,
        'request': loaded['request'],
        'ownsExposure': false,
        'manager': true,
      }),
      {'action': 'expose'},
    );
    expect(requests.single['action'], 'ad');
  });

  test('曝光决策超时后即使原窗口仍在也只上报，不补发连播', () async {
    final selected = await selectFirst();
    final shown = await send('delivery', {
      ..._loaded,
      'request': selected['request'],
    });
    final retry = await send(
      'delivery',
      {..._exposed, 'manager': true, 'request': shown['request']},
      snapshot: shown['snapshot'],
      missed: 10000,
    );
    expect(retry, {'action': 'expose'});
    expect(requests.single['action'], 'ad');
  });

  test('损坏或非法快照清除旧配置，只有重新提交有效策略才允许再次启动', () async {
    final selected = await selectFirst();
    final loaded = await send('delivery', {
      ..._loaded,
      'request': selected['request'],
    });
    final saved = loaded['snapshot'] as Uint8List;
    final valid = jsonDecode(utf8.decode(saved)) as Map;
    expect(
      valid.keys,
      unorderedEquals([
        'version',
        'config',
        'started',
        'fullLoaded',
        'lastTime',
      ]),
    );
    final policy = valid['config'] as Map;
    for (final broken in [
      '非字节数据',
      Uint8List.fromList([255]),
      utf8.encode('{'),
      utf8.encode(jsonEncode({...valid, 'version': -1})),
      utf8.encode(jsonEncode({...valid, 'started': false})),
      utf8.encode(jsonEncode({...valid, 'lastTime': '0'})),
      for (final bad in [
        {
          'minutes': ['1'],
        },
        {
          'counts': [2147483648],
        },
        {'intervalMinutes': 0},
        {'closeSeconds': 0},
        {'jobs': []},
        {
          'scenes': {
            'interval_ad': [
              {'type': 'full_video'},
            ],
          },
        },
      ])
        utf8.encode(
          jsonEncode({
            ...valid,
            'config': {...policy, ...bad},
          }),
        ),
    ]) {
      expect((await send('select', _first, snapshot: saved))['slot'], '01');
      expect(
        await send('schedule', {'kind': 'interval'}, snapshot: broken),
        isEmpty,
      );
      expect(await send('select', _first), {'action': 'finish'});
    }
    expect(
      await send('delivery', {..._loaded, 'request': selected['request']}),
      {'action': 'finish'},
    );
    expect(
      await send('delivery', {
        ..._exposed,
        'request': loaded['request'],
        'manager': true,
      }),
      {'action': 'expose'},
    );
    expect(requests.single['action'], 'ad');
    expect((await start())['enableWindows'], isTrue);
  });

  test('存活计算的起点跟随进程快照，存储只写必要项，支持空编号和长整型', () async {
    final initial = await start(storage: {..._storage, 'total': 5000000100});
    expect(requests.single, {
      'action': 'active',
      'uuid': null,
      'time': '5000000100',
      'os_sdk_version': 'android_33',
    });
    final first = await send('lifetime', {
      ..._storage,
      'phase': 'first',
    }, snapshot: initial['snapshot']);
    expect(first['write'], {'uuid': '新编号', 'lastReport': _now});
    expect(first['jobs'], [
      {
        'target': 'lifetime',
        'delayMs': 30000,
        'event': {'phase': 'tick'},
      },
    ]);
    const later = _now + 610000;
    final tick = await send('lifetime', {
      ..._storage,
      'phase': 'tick',
      'now': later,
      'lastReport': _now,
      'uuid': '新编号',
    }, snapshot: first['snapshot']);
    expect(tick['write'], {'total': 610000});
    expect(requests.last['time'], '610000');
    expect(requests.length, 2);
    final success = await send('lifetime', {
      ..._storage,
      'phase': 'success',
      'now': later + 1,
    }, snapshot: tick['snapshot']);
    expect(success, {
      'write': {'total': 0, 'uuid': '新编号', 'lastReport': later + 1},
    });
    expect(requests.length, 2);
    await bindAdScheduler();
    expect(await send('lifetime', {..._storage, 'phase': 'tick'}), isEmpty);
    final next = await send('lifetime', {
      ..._storage,
      'phase': 'tick',
      'now': later + 30000,
      'lastReport': later + 1,
    }, snapshot: tick['snapshot']);
    expect(next['write'], {'total': 30000});
  });

  test('配置与存活结果经 v2Result 回报，失败不回调，广告上报不回报', () async {
    responses = {
      'config': const V2Response(0, '{"strategy":{"key":"common"}}'),
      'active': const V2Response(500, null),
    };
    await send('oaid', {'hasOaid': true, 'first': false});
    await send('wallpaper', {'event': '原事件', 'time': _now, 'uuid': '编号'});
    await settle();
    expect(results, [
      {'action': 'config', 'code': 0, 'body': '{"strategy":{"key":"common"}}'},
    ]);
    results.clear();
    responses = {'config': null, 'active': null};
    await send('oaid', {'hasOaid': true, 'first': false});
    await settle();
    expect(results, isEmpty);
    // 存活请求收到任意响应即回调，网络失败则保留累计不回调。
    final running = await start();
    Future<Map> tick() => send('lifetime', {
      ..._storage,
      'phase': 'tick',
      'now': _now + 610000,
      'lastReport': _now - 1,
      'total': 100,
    }, snapshot: running['snapshot']);
    responses = {'active': const V2Response(500, null)};
    await tick();
    await settle();
    expect(results, [
      {'action': 'active'},
    ]);
    results.clear();
    responses = {'active': null};
    await tick();
    await settle();
    expect(results, isEmpty);
  });

  test('壁纸事件沿用原上报内容，不写调度快照', () async {
    expect(
      await send('wallpaper', {'event': '原事件', 'time': _now, 'uuid': '编号'}),
      isEmpty,
    );
    expect(requests.single['event'], 'ad_close');
    expect(jsonDecode(requests.single['info'])['networkPlacementId'], '原事件');
  });
}
