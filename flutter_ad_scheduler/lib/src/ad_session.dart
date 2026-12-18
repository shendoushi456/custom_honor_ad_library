import 'dart:convert';
import 'dart:typed_data';

import 'ad_policy.dart';

/// 只持有已提交的进程状态。计时任务、窗口、SDK 对象及单次请求均不进入快照。
class AdSession {
  const AdSession._(this.policy, this.started, this.fullLoaded, this.lastTime);
  const AdSession() : this._(null, false, false, 0);

  static const _version = 2;
  final Map<String, Object?>? policy;
  final bool started;
  final bool fullLoaded;
  final int lastTime;

  /// 原生端按请求编号、会话及超时规则提交后才回传。候选不能修改当前状态。
  Uint8List snapshot({
    Map<String, Object?>? config,
    bool? started,
    bool? fullLoaded,
    int? lastTime,
  }) => utf8.encode(
    jsonEncode({
      'version': _version,
      'config': config ?? policy,
      'started': started ?? this.started,
      'fullLoaded': fullLoaded ?? this.fullLoaded,
      'lastTime': lastTime ?? this.lastTime,
    }),
  );

  Map<String, Object?> configure(Map data) {
    final config = parseAdPolicy({
      'code': data['code'],
      'body': data['body'],
      'previous': policy,
    })['config'];
    if (config is! Map<String, Object?>) return {};
    return {
      'snapshot': snapshot(config: config),
      'configured': true,
      if (!started) 'idle': true,
    };
  }

  factory AdSession.restore(Object? snapshot) {
    // 收到损坏或版本不匹配的快照时，禁止继续使用被替换的策略。
    final saved = _decode(snapshot);
    if (saved == null ||
        saved.length != 5 ||
        saved['version'] is! int ||
        saved['version'] != _version) {
      return const AdSession();
    }
    final config = saved['config'];
    final started = saved['started'];
    final fullLoaded = saved['fullLoaded'];
    final lastTime = saved['lastTime'];
    if (config is! Map<String, Object?> ||
        !_valid(config) ||
        started is! bool ||
        fullLoaded is! bool ||
        lastTime is! int ||
        (!started && (fullLoaded || lastTime != 0))) {
      return const AdSession();
    }
    return AdSession._(config, started, fullLoaded, lastTime);
  }

  Map<String, Object?> get schedule => {...?policy, 'fullLoaded': fullLoaded};

  static bool _integer(Object? value) =>
      value is int && value >= -2147483648 && value <= 2147483647;

  // 与 parseAdPolicy 的输出一致。列表可以分批更新，保持无效段与空广告的原索引。
  static bool _valid(Map config) {
    final interval = config['intervalMinutes'];
    final scenes = config['scenes'];
    final minutes = config['minutes'];
    final counts = config['counts'];
    if (config.length != 5 ||
        !_integer(interval) ||
        interval <= 0 ||
        config['closeSeconds'] is! int ||
        config['closeSeconds'] != 5 ||
        minutes is! List ||
        !minutes.every(_integer) ||
        counts is! List ||
        !counts.every(_integer) ||
        scenes is! Map) {
      return false;
    }
    for (final entry in scenes.entries) {
      final name = entry.key;
      final items = entry.value;
      if (name is! String || name.trim().isEmpty || items is! List) {
        return false;
      }
      for (final item in items) {
        if (item is! Map) return false;
        if (item.isEmpty) continue;
        if (item.length != 3 ||
            item['page'] is! String ||
            !item.containsKey('slot') ||
            item['slot'] is! String? ||
            !item.containsKey('type') ||
            item['type'] is! String?) {
          return false;
        }
      }
    }
    return true;
  }
}

/// 仅由当前原生请求携带，配置更新不能覆盖在途展示的广告位归属。
class DeliveryRequest {
  const DeliveryRequest(
    this.scene,
    this.index,
    this.format,
    this.page,
    this.state,
  );

  final String scene;
  final int index;
  final String format;
  final String page;
  final String state;

  Uint8List encode([String? next]) => utf8.encode(
    jsonEncode({
      'scene': scene,
      'index': index,
      'format': format,
      'page': page,
      'state': next ?? state,
    }),
  );

  static DeliveryRequest? restore(Object? bytes) {
    final saved = _decode(bytes);
    if (saved == null || saved.length != 5) return null;
    final scene = saved['scene'];
    final index = saved['index'];
    final format = saved['format'];
    final page = saved['page'];
    final state = saved['state'];
    if (scene is! String ||
        scene.trim().isEmpty ||
        index is! int ||
        index < 0 ||
        index > 2147483647 ||
        format is! String ||
        (format != 'full' && format != 'splash') ||
        page is! String ||
        !page.startsWith('$scene:') ||
        state is! String ||
        (state != 'loading' && state != 'showing')) {
      return null;
    }
    return DeliveryRequest(scene, index, format, page, state);
  }
}

Map<String, Object?>? _decode(Object? bytes) {
  if (bytes is! Uint8List) return null;
  try {
    final saved = jsonDecode(utf8.decode(bytes));
    return saved is Map<String, Object?> ? saved : null;
  } on FormatException {
    return null;
  }
}
