import 'dart:convert';
import 'dart:typed_data';

import 'ad_policy.dart';
import 'ad_timers.dart';

/// 只持有已提交的进程状态与待执行的普通任务。窗口、SDK 对象及单次请求均不进入快照。
class AdSession {
  const AdSession._(
    this.policy,
    this.started,
    this.fullLoaded,
    this.lastTime,
    this.pending,
  );
  const AdSession() : this._(null, false, false, 0, const []);

  static const _version = 3;
  final Map<String, Object?>? policy;
  final bool started;
  final bool fullLoaded;
  final int lastTime;

  /// 快照里携带的待执行任务，引擎重建后由 AdApi 恢复。其中带代次的任务不跨引擎恢复。
  final List<AdTask> pending;

  /// 原生端按请求编号、会话及超时规则提交后才回传。候选不能修改当前状态。
  /// 快照整体替换，因此每一份都必须带上当前的全部普通任务。
  Uint8List snapshot({
    Map<String, Object?>? config,
    bool? started,
    bool? fullLoaded,
    int? lastTime,
    List<AdTask>? pending,
  }) => utf8.encode(
    jsonEncode({
      'version': _version,
      'config': config ?? policy,
      'started': started ?? this.started,
      'fullLoaded': fullLoaded ?? this.fullLoaded,
      'lastTime': lastTime ?? this.lastTime,
      'pending': [
        for (final task in pending ?? this.pending) _encodeTask(task),
      ],
    }),
  );

  // 快照里单个任务的表示：目标、事件与到期时刻，绑定代次的任务多一个 owner。
  static Map<String, Object?> _encodeTask(AdTask task) => {
    'target': task.target,
    'event': task.event,
    'due': task.due,
    if (task.owner != null) 'owner': task.owner,
  };

  Map<String, Object?> configure(Map data, {List<AdTask>? pending}) {
    final config = parseAdPolicy({
      'code': data['code'],
      'body': data['body'],
      'previous': policy,
    })['config'];
    if (config is! Map<String, Object?>) return {};
    return {
      'snapshot': snapshot(config: config, pending: pending),
      'configured': true,
      if (!started) 'idle': true,
    };
  }

  factory AdSession.restore(Object? snapshot) {
    // 收到损坏或版本不匹配的快照时，禁止继续使用被替换的策略。
    final saved = _decode(snapshot);
    if (saved == null ||
        saved.length != 6 ||
        saved['version'] is! int ||
        saved['version'] != _version) {
      return const AdSession();
    }
    final config = saved['config'];
    final started = saved['started'];
    final fullLoaded = saved['fullLoaded'];
    final lastTime = saved['lastTime'];
    final pending = saved['pending'];
    // 配置下发前的快照没有策略，只允许携带尚未启动的空会话，其余情况一律拒绝。
    if (started is! bool ||
        fullLoaded is! bool ||
        lastTime is! int ||
        (!started && (fullLoaded || lastTime != 0)) ||
        (config == null && (started || fullLoaded || lastTime != 0)) ||
        (config != null &&
            (config is! Map<String, Object?> || !_valid(config))) ||
        pending is! List ||
        !_validPending(pending, config != null)) {
      return const AdSession();
    }
    return AdSession._(
      config as Map<String, Object?>?,
      started,
      fullLoaded,
      lastTime,
      [
        for (final item in pending)
          AdTask(
            item['target'] as String,
            Map<String, Object?>.from(item['event'] as Map),
            item['due'] as int,
            owner: item['owner'] as int?,
          ),
      ],
    );
  }

  Map<String, Object?> get schedule => {...?policy, 'fullLoaded': fullLoaded};

  static bool _integer(Object? value) =>
      value is int && value >= -2147483648 && value <= 2147483647;

  // 本文件列入混淆工具的凭据文件，目标名不放在 const 里，使其进入编码计划。
  static final _targets = {'schedule', 'lifetime', 'configRetry'};

  // 快照第 3 版新增的任务：每项恰好三个字段，绑定代次的任务多一个整数 owner，
  // 事件键全为字符串，到期时刻非负，目标只允许三个已知值。
  // 到期时刻是 uptime 毫秒，可能超过 32 位，因此不沿用 _integer 的范围。
  // 配置下发之前只有配置重试会登记，因此没有策略的快照不得携带其他任务。
  static bool _validPending(List<Object?> pending, bool configured) {
    for (final item in pending) {
      if (item is! Map || (item.length != 3 && item.length != 4)) {
        return false;
      }
      final event = item['event'];
      final due = item['due'];
      if (item['target'] is! String ||
          !_targets.contains(item['target']) ||
          event is! Map ||
          event.keys.any((key) => key is! String) ||
          due is! int ||
          due < 0 ||
          (item.length == 4 &&
              (!item.containsKey('owner') || item['owner'] is! int)) ||
          (!configured && item['target'] != 'configRetry')) {
        return false;
      }
    }
    return true;
  }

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
