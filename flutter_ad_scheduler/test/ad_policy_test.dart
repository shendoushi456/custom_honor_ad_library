import 'dart:convert';

import 'package:flutter_ad_scheduler/src/ad_policy.dart';
import 'package:flutter_test/flutter_test.dart';

const _strategy = {'key': 'common'};
const _full = {'gm_id': '812', 'type': 'inter_full', 'key': 'home'};
const _splash = {'gm_id': '913', 'type': 'splash', 'key': 'launch'};

Map _config({
  Object? config = const {'hour_turn_time': 1},
  Object? scenes,
  Map? previous,
}) {
  return parseAdPolicy({
        'code': 0,
        'body': jsonEncode({
          'strategy': jsonEncode(_strategy),
          'config': config,
          if (scenes != null) 'ad_key': scenes,
        }),
        'previous': previous,
      })['config']
      as Map;
}

Map _scene(List items) => {'scene_key': 'interval_ad', 'ad_list_beans': items};

Map _select(Map config, int index, {String scene = 'interval_ad'}) =>
    selectAd({'config': config, 'scene': scene, 'index': index});

Map _delivery(
  String state,
  String event, {
  String format = 'full',
  bool current = true,
  bool foreground = true,
  bool ownsExposure = true,
}) => decideDelivery({
  'state': state,
  'event': event,
  'format': format,
  'current': current,
  'foreground': foreground,
  'ownsExposure': ownsExposure,
});

const _event = {
  'format': 'full',
  'page': 'interval_ad:home:inter_full',
  'uuid': 'request-1',
  'time': 1700000000123,
  'manager': true,
};

Map _info(Map event) => jsonDecode(event['info'] as String) as Map;

void main() {
  test('仅成功 common 策略更新配置，错误响应不返回新配置', () {
    for (final body in [
      null,
      '',
      '{',
      [],
      {},
      {'strategy': 'bad'},
      {
        'strategy': {'key': 'other'},
      },
    ]) {
      expect(parseAdPolicy({'code': 0, 'body': body}), isEmpty);
    }
    expect(
      parseAdPolicy({
        'code': 1,
        'body': {'strategy': _strategy},
      }),
      isEmpty,
    );
    expect(
      parseAdPolicy({
        'code': 0,
        'body': {'strategy': _strategy},
      }),
      {
        'config': {
          'intervalMinutes': 1,
          'closeSeconds': 5,
          'counts': [],
          'minutes': [],
          'scenes': {},
        },
      },
    );
  });

  test('嵌套 JSON 兼容数字字符串、增量列表与关闭时间旧约定', () {
    final first = _config(
      config: jsonEncode({
        'hour_turn_time': '3',
        'timerCount': '[0,"2"]',
        'timerMinute': [1, 5],
        'adAutoCloseTime': 30,
      }),
      scenes: jsonEncode([
        _scene([_full]),
      ]),
    );
    expect(first['intervalMinutes'], 3);
    expect(first['closeSeconds'], 5);
    expect(first['counts'], [0, 2]);
    expect(first['minutes'], [1, 5]);
    final next = _config(
      previous: first,
      scenes: [
        _scene([_full]),
      ],
      config: {
        'hour_turn_time': -1,
        'timerCount': [4],
        'timerMinute': null,
      },
    );
    expect(next['intervalMinutes'], 3);
    expect(next['counts'], [4]);
    expect(next['minutes'], [1, 5]);
    expect(_select(next, 0)['slot'], '812');
    expect(first['counts'], [0, 2]);
    final empty = _config(
      previous: next,
      config: {'hour_turn_time': 0, 'timerMinute': '[]'},
      scenes: '',
    );
    expect(empty['minutes'], isEmpty);
    expect(empty['counts'], [4]);
    expect(empty['scenes'], isEmpty);
  });

  test('缺少有效间隔不更新任何字段，缺失 ad_key 仅更新间隔', () {
    final previous = _config(
      config: {
        'hour_turn_time': 2,
        'timerCount': [1],
        'timerMinute': [2],
      },
      scenes: [
        _scene([_full]),
      ],
    );
    for (final bad in [
      null,
      {},
      'null',
      'oops',
      {
        'timerCount': [3],
      },
      for (final raw in [null, 'bad', '0x20', false, [], {}])
        {
          'hour_turn_time': raw,
          'timerMinute': [8],
        },
    ]) {
      expect(
        _config(
          previous: previous,
          config: bad,
          scenes: [
            _scene([_splash]),
          ],
        ),
        previous,
      );
    }
    for (final hour in [4.8, '4.8']) {
      final changed = _config(
        previous: previous,
        config: {
          'hour_turn_time': hour,
          'timerCount': [9],
          'timerMinute': [9],
        },
      );
      expect(changed, {...previous, 'intervalMinutes': 4});
    }
    final cleared =
        parseAdPolicy({
              'code': 0,
              'previous': previous,
              'body': {
                'strategy': _strategy,
                'config': {'hour_turn_time': 0},
                'ad_key': null,
              },
            })['config']
            as Map;
    expect(cleared['scenes'], isEmpty);
    expect(previous['scenes'], isNotEmpty);
  });

  test('非法 timer 不允许后续新场景生效，不把错误类型提升成可选广告', () {
    for (final raw in [
      'not-a-list',
      [1, null, 3],
      [1.5],
      {},
    ]) {
      final invalid = _config(
        config: {'hour_turn_time': '3', 'timerCount': raw},
        scenes: [
          _scene([_splash]),
        ],
      );
      expect(invalid['intervalMinutes'], 3);
      expect(invalid['counts'], isEmpty);
      expect(_select(invalid, 0)['action'], 'finish');
    }
    for (final raw in [
      'null',
      [
        jsonEncode(_scene([_full])),
      ],
      [
        {
          'scene_key': 'interval_ad',
          'ad_list_beans': jsonEncode([_full]),
        },
      ],
      [
        _scene([jsonEncode(_full)]),
      ],
      [
        _scene([null, _full]),
      ],
      [
        _scene([
          {..._full, 'gm_id': true},
        ]),
      ],
    ]) {
      final invalid = _config(scenes: raw);
      expect(_select(invalid, 0)['action'], 'finish');
    }
  });

  test('三种全屏、开屏保留 SDK 参数和旧全名，重复场景最后一项覆盖', () {
    final config = _config(
      scenes: [
        _scene([_splash]),
        _scene([
          for (final type in ['inter', 'full_video', 'inter_full'])
            {..._full, 'type': type, 'allName': '不可信'},
          _splash,
        ]),
      ],
    );
    for (var index = 0; index < 3; index++) {
      final type = ['inter', 'full_video', 'inter_full'][index];
      expect(_select(config, index), {
        'action': 'load',
        'format': 'full',
        'slot': '812',
        'page': 'interval_ad:home:$type',
        'muted': false,
        'volume': 0.6,
        'bidNotify': true,
      });
    }
    expect(_select(config, 3), {
      'action': 'load',
      'format': 'splash',
      'slot': '913',
      'page': 'interval_ad:launch:splash',
      'timeoutMs': 3500,
    });
  });

  test('无效条目保留原索引，仅越过非空列表末尾清理', () {
    final config = _config(
      scenes: [
        _scene([
          {},
          {..._full, 'gm_id': '  '},
          {..._full, 'type': 'reward_video'},
          {'gm_id': 123, 'type': 'inter'},
        ]),
      ],
    );
    for (final index in [-1, 0, 1, 2]) {
      expect(_select(config, index), {'action': 'finish'});
    }
    expect(_select(config, 3)['page'], 'interval_ad:null:inter');
    expect(_select(config, 3)['slot'], '123');
    expect(_select(config, 4), {'action': 'clear'});
    expect(_select(config, 0, scene: 'absent'), {'action': 'finish'});
    expect(_select(_config(scenes: [_scene([])]), 0), {'action': 'finish'});
  });

  test('全屏首个加载才停止重试，过期或失焦的请求不得展示', () {
    expect(_delivery('loading', 'loaded'), {
      'state': 'showing',
      'action': 'show',
      'fullLoaded': true,
      'advance': false,
    });
    expect(_delivery('loading', 'loaded', current: false), {
      'state': 'failed',
      'action': 'ignore',
      'fullLoaded': true,
      'advance': false,
    });
    expect(
      _delivery('loading', 'loaded', foreground: false)['action'],
      'finish',
    );
    expect(
      _delivery('loading', 'loaded', format: 'splash')['fullLoaded'],
      false,
    );
    for (final state in ['showing', 'shown', 'failed']) {
      expect(_delivery(state, 'loaded')['fullLoaded'], false);
      expect(_delivery(state, 'loaded')['action'], 'ignore');
    }
  });

  test('失败只在请求仍有效且前台时清理，终态忽略后续回调', () {
    for (final state in ['loading', 'showing']) {
      expect(_delivery(state, 'failed')['action'], 'clear');
      expect(_delivery(state, 'failed', current: false)['action'], 'ignore');
      expect(_delivery(state, 'failed', foreground: false)['action'], 'finish');
    }
    for (final state in ['shown', 'failed']) {
      for (final event in ['loaded', 'exposed', 'failed']) {
        expect(_delivery(state, event), {
          'state': state,
          'action': 'ignore',
          'fullLoaded': false,
          'advance': false,
        });
      }
    }
  });

  test('保留旧处理，开屏展示后暂停再收到渲染失败时不主动关闭容器', () {
    final decision = _delivery(
      'showing',
      'failed',
      format: 'splash',
      current: false,
      foreground: false,
      ownsExposure: true,
    );
    expect(decision['state'], 'failed');
    expect(decision['action'], 'ignore');
    expect(decision['advance'], false);
  });

  test('只有展示后的曝光可上报，失去归属仍上报但不连播', () {
    expect(_delivery('loading', 'exposed')['action'], 'ignore');
    expect(_delivery('showing', 'exposed', current: false, foreground: false), {
      'state': 'shown',
      'action': 'expose',
      'fullLoaded': false,
      'advance': true,
    });
    expect(_delivery('showing', 'exposed', ownsExposure: false), {
      'state': 'shown',
      'action': 'expose',
      'fullLoaded': false,
      'advance': false,
    });
  });

  test('上报业务字段与旧版一致，金额除以 100，时间和 info 为字符串', () {
    final event = buildAdEvent({
      ..._event,
      'ecpm': {'sdk': 'network', 'slot': '11', 'value': '123.4', 'bidding': 4},
    });
    expect(event, {
      'action': 'ad',
      'event': 'ad_show',
      'page': _event['page'],
      'uuid': 'request-1',
      'ad_time': '1700000000123',
      'info': jsonEncode({
        'adNetworkPlatformName': 'network',
        'networkPlacementId': '11',
        'ecpm': '1.234',
        'biddingType': 4,
      }),
    });
    expect(
      _info(
        buildAdEvent({
          ..._event,
          'ecpm': {'value': '0.01'},
        }),
      )['ecpm'],
      '1.0E-4',
    );
    expect(
      _info(
        buildAdEvent({
          ..._event,
          'ecpm': {'value': ''},
        }),
      ),
      {
        'adNetworkPlatformName': 'sdkname',
        'networkPlacementId': '01',
        'ecpm': '0.0',
        'biddingType': 0,
      },
    );
  });

  test('无 manager 不上报，空收益区分全屏和开屏，异常收益不影响曝光推进', () {
    expect(buildAdEvent({..._event, 'manager': false}), isEmpty);
    expect(buildAdEvent({..._event, 'format': 'splash'}), isEmpty);
    expect(_info(buildAdEvent(_event)), {
      'adNetworkPlatformName': '',
      'networkPlacementId': '',
      'ecpm': '',
      'biddingType': 0,
    });
    for (final bad in ['bad', 'NaN', 'Infinity']) {
      expect(
        buildAdEvent({
          ..._event,
          'ecpm': {'value': bad},
        }),
        isEmpty,
      );
    }
    expect(_delivery('showing', 'exposed')['advance'], true);
  });

  test('上报内层 JSON 与 Gson 默认 HTML 字符转义一致', () {
    final event = buildAdEvent({
      ..._event,
      'ecpm': {'sdk': "<>&='"},
    });
    expect(event['info'], contains(r'\u003c\u003e\u0026\u003d\u0027'));
    expect(_info(event)['adNetworkPlatformName'], "<>&='");
  });

  test('壁纸事件沿用旧关闭上报字段', () {
    final event = buildAdEvent({
      ..._event,
      'format': 'wallpaper',
      'event': '原事件',
    });
    expect(event['page'], 'activity_app_wallpaper');
    expect(event['event'], 'ad_close');
    expect(_info(event), {
      'adNetworkPlatformName': '',
      'networkPlacementId': '原事件',
      'ecpm': '',
      'biddingType': 0,
    });
  });
}
