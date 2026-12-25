import 'dart:convert';

import 'package:flutter/services.dart';
import 'package:flutter_ad_scheduler/flutter_ad_scheduler.dart';
import 'package:flutter_ad_scheduler/src/ad_timers.dart';
import 'package:flutter_ad_scheduler/src/ad_transport.dart';
import 'package:flutter_test/flutter_test.dart';

import 'ad_timers_fake.dart';
import 'credentials.dart';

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
// 曝光时刻与消息到达的 uptime 相同，事件排队的时间另行在用例里设置。
const _exposed = {
  'event': 'exposed',
  'current': false,
  'foreground': false,
  'ownsExposure': true,
  'exposedAt': 1000,
  'time': _now,
  'uuid': '测试编号',
};

/// 按快照格式列出任务，便于断言。
Map<String, Object?> _view(AdTask task) => {
  'target': task.target,
  'event': task.event,
  'due': task.due,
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
  // 原生收到的 fire 调用与日志文本。
  final fired = <Map<String, Object?>>[];
  final logs = <String>[];
  var responses = <String, V2Response?>{};
  // 模拟原生的 uptime，测试按需推进。
  var clock = 1000;
  var stateFails = false;
  late FakeAdTimers fake;

  // 仅在模拟原生主机已提交上次应答时，才将候选快照带到下一条消息。
  Future<Map> send(
    String operation,
    Map data, {
    Object? snapshot,
    int? missed,
    int? uptime,
    int generation = 1,
  }) async {
    final arguments = {
      'operation': operation,
      'data': data,
      if (snapshot != null) 'snapshot': snapshot,
      if (missed != null) 'missedMs': missed,
      'uptime': uptime ?? clock,
      'generation': generation,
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

  /// 当前普通任务，due 换算成距当前 uptime 的毫秒数。
  List<Map<String, Object?>> pending() => [
    for (final task in adTimers.pending)
      {..._view(task), 'due': task.due - clock},
  ];

  /// 解码快照里的普通任务。
  List<Object?> savedPending(Uint8List snapshot) =>
      (jsonDecode(utf8.decode(snapshot)) as Map)['pending'] as List;

  Future<Map> start({Map storage = _storage, int? missed}) async {
    final config = await send('configResponse', _response(2));
    final idle = await send(
      'idle',
      storage,
      snapshot: config['snapshot'],
      missed: missed,
    );
    // 零延时的首条调度任务在下一轮事件循环就会触发。
    fake.elapse(0);
    return idle;
  }

  Future<Map> selectFirst() async {
    final first = await start();
    return send('select', _first, snapshot: first['snapshot']);
  }

  setUp(() async {
    requests.clear();
    requests.clear();
    results.clear();
    fired.clear();
    logs.clear();
    clock = 1000;
    stateFails = false;
    responses = {};
    messenger.setMockMethodCallHandler(channel, (call) async {
      switch (call.method) {
        case 'v2Result':
          results.add(Map<String, Object?>.from(call.arguments as Map));
          return null;
        case 'fire':
          fired.add(Map<String, Object?>.from(call.arguments as Map));
          return null;
        case 'state':
          if (stateFails) throw PlatformException(code: '离线');
          return {
            'background': false,
            'interactive': true,
            'keyguardLocked': false,
            'deviceLocked': false,
            'unlocked': true,
          };
        case 'log':
          logs.add((call.arguments as Map)['text'] as String);
          return null;
      }
      expect(call.method, 'ready');
      return null;
    });
    v2ClientFactory = (channel) => _FakeClient(channel, requests, responses);
    adTimersFactory = () => (fake = FakeAdTimers()).timers;
    await bindAdScheduler(credentials: testCredentials);
  });

  tearDown(() {
    v2ClientFactory = defaultV2Client;
    adTimersFactory = defaultAdTimers;
    messenger.setMockMethodCallHandler(channel, null);
    channel.setMethodCallHandler(null);
  });

  test('启动只请求一次标识，首次缺失时请求配置，仍为空只安排下一次检查', () async {
    expect(await send('initialize', {}), {'oaid': true});
    for (final first in [true, false]) {
      // 任务不再随回包下发，改为登记在计时器里并随补发的快照确认。
      final reply = await send('oaid', {'hasOaid': false, 'first': first});
      expect(reply.keys, ['snapshot']);
      expect(pending(), [
        {'target': 'configRetry', 'event': <Object?, Object?>{}, 'due': 5000},
      ]);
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
    // 回包不再携带 jobs，首批任务登记在计时器里，并随同一回包的快照确认。
    expect(idle.containsKey('jobs'), isFalse);
    expect(pending(), [
      {
        'target': 'lifetime',
        'event': {'phase': 'first'},
        'due': 5000,
      },
      {
        'target': 'schedule',
        'event': {'kind': 'interval'},
        'due': 0,
      },
      {
        'target': 'schedule',
        'event': {'kind': 'beginList'},
        'due': 20000,
      },
      {
        'target': 'schedule',
        'event': {'kind': 'retry'},
        'due': 5000,
      },
    ]);
    expect(
      (savedPending(
        idle['snapshot'] as Uint8List,
      )).map((item) => (item as Map)['target']),
      ['lifetime', 'schedule', 'schedule', 'schedule'],
    );
    // 零延时的首条任务到期后请原生投递，不带 owner。
    fake.elapse(0);
    expect(fired, [
      {
        'target': 'schedule',
        'event': {'kind': 'interval'},
        'due': 1000,
      },
    ]);
    expect(await send('schedule', {'kind': 'interval'}), isEmpty);
    // 已确认的快照恢复剩余任务，已触发的首条任务不会再次计时。
    expect(await send('idle', _storage, snapshot: idle['snapshot']), isEmpty);
    expect(pending().map((task) => task['due']), [5000, 20000, 5000]);
    expect(fake.left, [5000, 5000, 20000]);
    expect(await send('schedule', {'kind': 'start'}), isEmpty);
    expect(await send('schedule', {'kind': 'shown', ..._first}), isEmpty);
    expect(await send('lifetime', {'phase': 'start', ..._storage}), isEmpty);
    // 配置确认的快照同样带上全部普通任务。
    final update = await send(
      'configResponse',
      _response(3),
      snapshot: idle['snapshot'],
    );
    expect(update['configured'], isTrue);
    expect(update.containsKey('idle'), isFalse);
    expect(savedPending(update['snapshot'] as Uint8List), hasLength(3));
  });

  test('时钟、选位、加载、曝光、上报与下一条同一通道完成，重试不撤销连播', () async {
    final idle = await start();
    final interval = await send('schedule', {
      'kind': 'interval',
    }, snapshot: idle['snapshot']);
    expect(interval.containsKey('jobs'), isFalse);
    expect(interval['open'], _first);
    // 普通任务有变化而回包未带快照时补发一份，快照里是全部普通任务。
    expect(interval['snapshot'], isA<Uint8List>());
    expect(savedPending(interval['snapshot'] as Uint8List), hasLength(4));
    expect(pending().last, {
      'target': 'schedule',
      'event': {'kind': 'interval'},
      'due': 120000,
    });
    final selected = await send('select', interval['open'] as Map);
    expect(selected['action'], 'load');
    expect(selected['format'], 'full');
    expect(selected['slot'], '01');
    expect(selected.containsKey('page'), isFalse);
    final loaded = await send('delivery', {
      ..._loaded,
      'request': selected['request'],
    }, snapshot: interval['snapshot']);
    expect(loaded['action'], 'show');
    expect(loaded['request'], isA<Uint8List>());
    expect(loaded['snapshot'], isA<Uint8List>());
    // 加载确认的快照同样带上全部普通任务。
    expect(savedPending(loaded['snapshot'] as Uint8List), hasLength(4));
    final retry = await send('schedule', {'kind': 'retry'});
    expect(retry['open'], _first);
    expect(pending(), [
      {
        'target': 'schedule',
        'event': {'kind': 'retry'},
        'due': 10000,
      },
    ]);
    final exposed = await send('delivery', {
      ..._exposed,
      'request': loaded['request'],
      'manager': true,
      'ecpm': {'value': '110.5', 'sdk': '渠道', 'slot': 'sdk-1', 'bidding': 2},
    }, snapshot: loaded['snapshot']);
    expect(exposed['action'], 'expose');
    expect(exposed.containsKey('request'), isFalse);
    expect(exposed.containsKey('jobs'), isFalse);
    final report = requests.single;
    expect(report['action'], 'ad');
    expect(report['page'], 'interval_ad:首页:full_video');
    expect(report['ad_time'], _now.toString());
    expect(jsonDecode(report['info'])['ecpm'], '1.105');

    // 连播任务绑定本条消息的代次，随回包的快照确认，快照里带上 owner。
    final next = adTimers.bound.single;
    final advance = {
      'target': 'schedule',
      'event': {'kind': 'advance', ..._first},
      'due': 1000 + 5000,
    };
    expect(_view(next), advance);
    expect(next.owner, 1);
    final savedItems = savedPending(exposed['snapshot'] as Uint8List);
    expect(savedItems.last, {...advance, 'owner': 1});
    // 后续消息确认该快照：绑定代次的任务保留，到期后带 owner 触发。
    final later = await send(
      'schedule',
      {'kind': 'interval'},
      snapshot: exposed['snapshot'],
    );
    expect(later['open'], _first);
    expect(adTimers.bound.single.owner, 1);
    fake.elapse(5000);
    expect(fired.last, {
      'target': 'schedule',
      'event': {'kind': 'advance', ..._first},
      'due': 6000,
      'owner': 1,
    });
    final opened = await send('schedule', next.event);
    expect(opened['clearBefore'], isTrue);
    final splash = await send('select', opened['open'] as Map);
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
    expect(previous.containsKey('jobs'), isFalse);
    expect(pending().single['due'], 120000);
    final current = await send('schedule', {
      'kind': 'interval',
    }, snapshot: update['snapshot']);
    expect(current.containsKey('jobs'), isFalse);
    expect(pending().single['due'], 180000);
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
    expect((await send('schedule', {'kind': 'retry'}))['open'], _first);
    expect(pending().single['event'], {'kind': 'retry'});
    final exposed = await deliver(duplicate, {..._exposed, 'manager': true});
    expect(exposed['action'], 'expose');
    expect(exposed.containsKey('jobs'), isFalse);
    expect(adTimers.bound.single.event, {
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
    expect(idle.containsKey('jobs'), isFalse);
    expect(pending().map((task) => task['target']).toList(), [
      'lifetime',
      'schedule',
      'schedule',
      'schedule',
    ]);
    expect(pending().first, {
      'target': 'lifetime',
      'event': {'phase': 'first'},
      'due': 5000,
    });
    expect(pending().every((task) => task['due'] as int > 0), isTrue);
    final selected = await send('select', _first, snapshot: idle['snapshot']);
    final segment = await send('schedule', {'kind': 'beginList'});
    expect(segment.containsKey('jobs'), isFalse);
    expect(pending().single['due'], 300000);
    final loaded = await send('delivery', {
      ..._loaded,
      'request': selected['request'],
    }, snapshot: segment['snapshot']);
    final saved = loaded['snapshot'] as Uint8List;
    expect(savedPending(saved), hasLength(1));
    await bindAdScheduler(credentials: testCredentials);
    // 冷启动：新引擎的计时器为空，直到消息带来已确认的快照。
    expect(adTimers.tasks, isEmpty);
    expect(await send('schedule', {'kind': 'interval'}), isEmpty);
    expect(await send('select', _first), {'action': 'finish'});
    expect(await send('select', _first, snapshot: saved), selected);
    // 快照里的任务按剩余时长恢复。
    expect(pending(), [
      {
        'target': 'schedule',
        'event': {
          'kind': 'listStep',
          'segmentCount': 1,
          'segment': 0,
          'played': 0,
        },
        'due': 300000,
      },
    ]);
    expect(fake.left, [300000]);
    final resumed = await send('schedule', {'kind': 'beginList'});
    expect(resumed.keys, ['snapshot']);
    expect(pending().single['due'], 300000);
    expect(await send('idle', _storage), isEmpty);
    expect(await send('schedule', {'kind': 'retry'}), {'open': _first});
    final recovered = await send('schedule', {
      'kind': 'interval',
    }, missed: 135000);
    expect(recovered.containsKey('jobs'), isFalse);
    expect(pending().single['due'], 105000);
    // 连播不跨引擎恢复：恢复结果为空，回包也不再带 jobs 字段。
    expect(
      await send('schedule', {'kind': 'advance', ..._first}, missed: 0),
      isEmpty,
    );
    expect(pending(), isEmpty);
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
        'pending',
      ]),
    );
    expect(valid['version'], 3);
    final policy = valid['config'] as Map;
    final v2 = {...valid}..remove('pending');
    for (final broken in [
      '非字节数据',
      Uint8List.fromList([255]),
      utf8.encode('{'),
      utf8.encode(jsonEncode({...valid, 'version': -1})),
      // 第 2 版快照没有 pending() 字段。
      utf8.encode(jsonEncode({...v2, 'version': 2})),
      utf8.encode(jsonEncode({...v2, 'version': 3})),
      utf8.encode(jsonEncode({...valid, 'started': false})),
      utf8.encode(jsonEncode({...valid, 'lastTime': '0'})),
      // pending 结构不合法：非数组、字段数不对、类型不对、到期时刻为负、
      // 目标不在允许范围内、第 4 个字段不是整数 owner。
      for (final bad in [
        <Object?, Object?>{},
        'x',
        [<Object?, Object?>{}],
        [
          [1, 2, 3],
        ],
        [
          {'target': 1, 'event': <Object?, Object?>{}, 'due': 1},
        ],
        [
          {'target': 'other', 'event': <Object?, Object?>{}, 'due': 1},
        ],
        [
          {
            'target': 'schedule',
            'event': <Object?, Object?>{},
            'due': 1,
            'extra': 1,
          },
        ],
        [
          {
            'target': 'schedule',
            'event': <Object?, Object?>{},
            'due': 1,
            'owner': '1',
          },
        ],
        [
          {'target': 'schedule', 'event': 'x', 'due': 1},
        ],
        [
          {'target': 'schedule', 'event': <Object?, Object?>{}, 'due': -1},
        ],
        [
          {'target': 'schedule', 'event': <Object?, Object?>{}, 'due': '1'},
        ],
        [
          {
            'target': 'schedule',
            'event': <Object?, Object?>{},
            'due': 1,
            'extra': 1,
          },
        ],
      ])
        utf8.encode(jsonEncode({...valid, 'pending': bad})),
      // 没有策略的快照只允许携带配置重试任务。
      for (final bad in [
        {'target': 'schedule', 'event': <Object?, Object?>{}, 'due': 1},
        {'target': 'lifetime', 'event': <Object?, Object?>{}, 'due': 1},
      ])
        utf8.encode(
          jsonEncode({
            ...valid,
            'config': null,
            'started': false,
            'fullLoaded': false,
            'lastTime': 0,
            'pending': [bad],
          }),
        ),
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
    // 存活任务登记在计时器里，并随同一回包的快照确认。
    expect(pending().last, {
      'target': 'lifetime',
      'event': {'phase': 'tick'},
      'due': 30000,
    });
    expect(
      savedPending(first['snapshot'] as Uint8List),
      hasLength(pending().length),
    );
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
    await bindAdScheduler(credentials: testCredentials);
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

  test('冷启动没有快照时计时器为空，任务随消息登记', () async {
    expect(adTimers.tasks, isEmpty);
    expect(await send('idle', _storage), isEmpty);
    expect(adTimers.tasks, isEmpty);
    await start();
    // 首批四个任务里的零延时任务已经触发，剩余三个在计时器里。
    expect(fired, hasLength(1));
    expect(adTimers.tasks, hasLength(3));
    expect(adTimers.bound, isEmpty);
  });

  test('state 查询只经 log 输出，不参与回包判断，查询失败时忽略', () async {
    expect(logs, isEmpty);
    final idle = await start();
    expect(await send('schedule', {'kind': 'start'}), isEmpty);
    await settle();
    final states = logs.where((text) => text.startsWith('前台状态 ')).toList();
    expect(states, hasLength(2));
    // 原生返回的值按 toString 输出，不参与判断。
    expect(states.last, contains('background: false'));
    expect(states.last, contains('keyguardLocked: false'));
    expect(idle['enableWindows'], isTrue);
    stateFails = true;
    expect(await send('schedule', {'kind': 'start'}), isEmpty);
    await settle();
    expect(logs.where((text) => text.startsWith('前台状态 ')), hasLength(2));
  });

  test('引擎重建后已到期的调度任务交给 resumeSchedule，存活与配置重试任务立即 fire', () async {
    final idle = await start();
    // 旧引擎自己触发的首条任务不计入下文。
    fired.clear();
    // 已确认的快照：首批任务加上一条配置重试任务。
    final saved =
        jsonDecode(utf8.decode(idle['snapshot'] as Uint8List))
            as Map<String, Object?>;
    saved['pending'] = [
      ...saved['pending'] as List,
      {'target': 'configRetry', 'event': <Object?, Object?>{}, 'due': 1500},
    ];
    final bytes = utf8.encode(jsonEncode(saved));
    // 新引擎在 20 秒后收到该快照：interval、retry、存活首报与配置重试已到期，beginList 尚未到期。
    await bindAdScheduler(credentials: testCredentials);
    clock = 20000;
    final reply = await send('initialize', {}, snapshot: bytes);
    expect(reply['oaid'], isTrue);
    // 已到期的存活与配置重试任务立即触发并带上原到期时刻。
    expect(fired, [
      {
        'target': 'lifetime',
        'event': {'phase': 'first'},
        'due': 6000,
      },
      {'target': 'configRetry', 'event': <Object?, Object?>{}, 'due': 1500},
    ]);
    // 已到期的调度任务换算成未来的任务，未到期的按剩余时长恢复。
    expect(pending(), [
      {
        'target': 'schedule',
        'event': {'kind': 'beginList'},
        'due': 1000,
      },
      {
        'target': 'schedule',
        'event': {'kind': 'interval'},
        'due': 101000,
      },
      {
        'target': 'schedule',
        'event': {'kind': 'retry'},
        'due': 6000,
      },
    ]);
    expect(fake.left, [1000, 6000, 101000]);
    // 起点处没有普通任务，补发的快照记录换算后的任务。
    expect(savedPending(reply['snapshot'] as Uint8List), hasLength(3));
    // 再次收到同一快照时，已触发的任务不会重复 fire。
    await send('initialize', {}, snapshot: bytes);
    expect(fired, hasLength(2));
  });

  test('回包被拒时下一条消息按较旧的已确认快照撤掉未确认任务，已触发的任务不重复', () async {
    final idle = await start();
    // 本条回包未被原生确认。
    final live = await send('schedule', {
      'kind': 'interval',
    }, snapshot: idle['snapshot']);
    expect(live['snapshot'], isA<Uint8List>());
    expect(pending(), hasLength(4));
    // 原生重发并携带较旧的快照：未确认的任务被撤掉，已触发的首条任务不再计时。
    final again = await send('select', _first, snapshot: idle['snapshot']);
    expect(again['action'], 'load');
    expect(pending().map((task) => task['event']).toList(), [
      {'phase': 'first'},
      {'kind': 'beginList'},
      {'kind': 'retry'},
    ]);
    expect(fake.left, isNot(contains(0)));
    expect(fired, hasLength(1));
    fake.elapse(0);
    expect(fired, hasLength(1));
  });

  // 曝光回包后绑定代次的连播任务：返回曝光回包、加载回包的快照与任务表示。
  Future<({Map exposed, Map loaded, Map advance})> exposeWithAdvance({
    int generation = 7,
  }) async {
    final idle = await start();
    final selected = await send('select', _first, snapshot: idle['snapshot']);
    final loaded = await send('delivery', {
      ..._loaded,
      'request': selected['request'],
    });
    final exposed = await send('delivery', {
      ..._exposed,
      'request': loaded['request'],
      'manager': true,
    }, generation: generation);
    return (
      exposed: exposed,
      loaded: loaded,
      advance: {
        'target': 'schedule',
        'event': {'kind': 'advance', ..._first},
        'due': 6000,
      },
    );
  }

  List<Map<String, Object?>> ownerFired() =>
      fired.where((item) => item.containsKey('owner')).toList();

  test('连播任务写入曝光回包的快照并带 owner，确认后按原代次触发', () async {
    final state = await exposeWithAdvance();
    expect(adTimers.bound.single.owner, 7);
    expect(savedPending(state.exposed['snapshot'] as Uint8List).last, {
      ...state.advance,
      'owner': 7,
    });
    // 下一条消息确认该快照：绑定代次的任务保留，并继续写入新的快照。
    final interval = await send(
      'schedule',
      {'kind': 'interval'},
      snapshot: state.exposed['snapshot'],
    );
    expect(_view(adTimers.bound.single), state.advance);
    expect(
      savedPending(interval['snapshot'] as Uint8List).any(
        (item) => (item as Map)['owner'] == 7,
      ),
      isTrue,
    );
    // 触发时带 owner，原生据此判断代次是否仍然有效。
    fake.elapse(5000);
    expect(fired.last, {...state.advance, 'owner': 7});
    expect(adTimers.bound, isEmpty);
  });

  test('曝光回包被拒后，下一条消息带来不含连播任务的快照时撤掉该任务', () async {
    final state = await exposeWithAdvance();
    expect(adTimers.bound.single.owner, 7);
    // 原生带来较旧的已确认快照：未确认的连播任务与普通任务一样被撤掉。
    final again = await send('schedule', {
      'kind': 'interval',
    }, snapshot: state.loaded['snapshot']);
    expect(again['open'], _first);
    expect(adTimers.bound, isEmpty);
    expect(
      savedPending(again['snapshot'] as Uint8List).any(
        (item) => (item as Map).containsKey('owner'),
      ),
      isFalse,
    );
    fake.elapse(5000);
    expect(ownerFired(), isEmpty);
  });

  test('新引擎的第一条消息即使快照里有连播任务也不恢复', () async {
    final state = await exposeWithAdvance();
    await bindAdScheduler(credentials: testCredentials);
    expect(adTimers.tasks, isEmpty);
    final reply = await send(
      'schedule',
      {'kind': 'interval'},
      snapshot: state.exposed['snapshot'],
    );
    expect(adTimers.bound, isEmpty);
    expect(adTimers.pending.map((task) => task.event['kind']), isNot(
      contains('advance'),
    ));
    // 补发的快照同样不再包含该任务。
    final saved = reply.containsKey('snapshot')
        ? reply['snapshot']
        : state.exposed['snapshot'];
    expect(
      savedPending(saved as Uint8List).any(
        (item) => (item as Map).containsKey('owner'),
      ),
      isFalse,
    );
    fake.elapse(5000);
    expect(ownerFired(), isEmpty);
  });

  test('连播延时从曝光时刻起算，事件排队的时间照常扣除', () async {
    final idle = await start();
    final selected = await send('select', _first, snapshot: idle['snapshot']);
    final loaded = await send('delivery', {
      ..._loaded,
      'request': selected['request'],
    });
    // 曝光发生在 uptime 8000，消息在 uptime 10000 到达，到达后又过去 500 毫秒。
    clock = 10000;
    fake.passed = 500;
    await send('delivery', {
      ..._exposed,
      'exposedAt': 8000,
      'request': loaded['request'],
      'manager': true,
    }, generation: 2);
    expect(adTimers.bound.single.due, 8000 + 5000);
    expect(fake.left, contains(3000 - 500));
    fake.elapse(2500);
    expect(ownerFired().single, {
      'target': 'schedule',
      'event': {'kind': 'advance', ..._first},
      'due': 13000,
      'owner': 2,
    });
  });

  test('零延时任务尚未触发时来了其他消息，不算错过，仍照常触发并开窗', () async {
    final config = await send('configResponse', _response(2));
    final idle = await send('idle', _storage, snapshot: config['snapshot']);
    // 不推进假计时器，模拟排队的壁纸事件先于零延时任务到达。
    expect(
      await send('wallpaper', {
        'event': '原事件',
        'time': _now,
        'uuid': '编号',
      }, snapshot: idle['snapshot']),
      isEmpty,
    );
    expect(
      adTimers.pending.map((task) => task.event['kind']),
      contains('interval'),
    );
    fake.elapse(0);
    expect(fired, [
      {
        'target': 'schedule',
        'event': {'kind': 'interval'},
        'due': 1000,
      },
    ]);
    // 绑定代次的任务同样只是重新计时，不会被丢弃。
    final selected = await send('select', _first, snapshot: idle['snapshot']);
    final loaded = await send('delivery', {
      ..._loaded,
      'request': selected['request'],
    }, snapshot: idle['snapshot']);
    final exposed = await send('delivery', {
      ..._exposed,
      'request': loaded['request'],
      'manager': true,
    }, generation: 3);
    // 绑定代次的任务到期时刻已过但尚未触发时，同样只是立即重新计时。
    clock = 7000;
    await send('wallpaper', {
      'event': '原事件',
      'time': _now,
      'uuid': '编号',
    }, snapshot: exposed['snapshot']);
    expect(adTimers.bound.single.owner, 3);
    fake.elapse(0);
    expect(fired.last, {
      'target': 'schedule',
      'event': {'kind': 'advance', ..._first},
      'due': 6000,
      'owner': 3,
    });
    // 原生投递对应的 schedule 消息时，回包里仍有开窗指令。
    final live = await send('schedule', {'kind': 'interval'});
    expect(live['open'], _first);
  });

  test('配置下发前的重试任务写入快照，引擎重建后按剩余时长恢复或立即触发', () async {
    final reply = await send('oaid', {'hasOaid': false, 'first': true});
    final saved = reply['snapshot'] as Uint8List;
    final decoded = jsonDecode(utf8.decode(saved)) as Map;
    expect(decoded['config'], isNull);
    expect(decoded['pending'], [
      {'target': 'configRetry', 'event': <Object?, Object?>{}, 'due': 6000},
    ]);
    // 新引擎在 3 秒后收到该快照：按剩余时长恢复。
    await bindAdScheduler(credentials: testCredentials);
    clock = 3000;
    expect((await send('initialize', {}, snapshot: saved))['oaid'], isTrue);
    expect(fake.left, [3000]);
    expect(fired, isEmpty);
    // 已到期时在第一条消息上立即触发，带上原到期时刻。
    await bindAdScheduler(credentials: testCredentials);
    clock = 20000;
    expect((await send('initialize', {}, snapshot: saved))['oaid'], isTrue);
    expect(fired, [
      {'target': 'configRetry', 'event': <Object?, Object?>{}, 'due': 6000},
    ]);
    expect(adTimers.tasks, isEmpty);
  });
}
