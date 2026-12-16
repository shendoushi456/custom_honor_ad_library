import 'dart:convert';

/// V2 的 data、strategy、config 和列表字段都可能已经解码，也可能是 JSON 字符串。
Object? _decode(Object? value) {
  if (value is! String) return value;
  try {
    return jsonDecode(value);
  } on FormatException {
    return null;
  }
}

Map _object(Object? value) {
  final decoded = _decode(value);
  return decoded is Map ? decoded : const {};
}

int? _integer(Object? value, {bool truncate = false}) {
  // num.tryParse 还接受十六进制，旧 JSONObject.getInt 不接受这种整数表达。
  final number = value is String ? double.tryParse(value) : value;
  if (number is! num ||
      !number.isFinite ||
      number < -2147483648 ||
      number > 2147483647 ||
      (!truncate && number != number.toInt())) {
    return null;
  }
  return number.toInt();
}

List<int>? _timers(Object? value) {
  final list = _decode(value);
  if (list is! List) return null;
  final result = <int>[];
  for (final raw in list) {
    final item = _integer(raw);
    // 不能删除单个坏值，否则次数与分钟会匹配到不同段。
    if (item == null) return null;
    result.add(item);
  }
  return result;
}

String? _text(Object? value) =>
    value is String || value is num && value.isFinite ? value.toString() : null;

Map<String, Object?> _sceneItem(String scene, Map item) {
  if (item.isEmpty) return {};
  final type = _text(item['type']);
  final key = _text(item['key']);
  return {
    'type': type,
    'slot': _text(item['gm_id']),
    // 与原 Java 字符串拼接一致，缺失 key 时仍保留字面值 null。
    'page': '$scene:$key:$type',
  };
}

Map<String, Object?> _scenes(Object? raw) {
  final list = _decode(raw);
  final scenes = <String, Object?>{};
  if (list is! List) return scenes;
  for (final entry in list) {
    if (entry is! Map) return {};
    final name = entry['scene_key'];
    if (name is! String || name.trim().isEmpty) continue;
    final items = entry['ad_list_beans'];
    // Gson 只在 ad_key 这一层接受 JSON 字符串，不能将异常的字符串条目提升成可投放广告。
    if (items is! List || items.any((item) => item is! Map)) return {};
    // 不过滤无效广告，索引仍与下发顺序一致。同名场景由最后一条覆盖。
    scenes[name] = [
      for (final item in items) _sceneItem(name, item),
    ];
  }
  return scenes;
}

/// 返回一次完整配置快照，只有成功的 common 策略允许替换缓存。
Map<String, Object?> parseAdPolicy(Map data) {
  if (data['code'] is! int || data['code'] != 0) return {};
  final body = _object(data['body']);
  if (_object(body['strategy'])['key'] != 'common') return {};

  final previous = _object(data['previous']);
  final config = _object(body['config']);
  final priorInterval = _integer(previous['intervalMinutes']) ?? 0;
  final snapshot = <String, Object?>{
    'intervalMinutes': priorInterval > 0 ? priorInterval : 1,
    // 原版未启用远端 adAutoCloseTime。
    'closeSeconds': 5,
    'counts': _timers(previous['counts']) ?? <int>[],
    'minutes': _timers(previous['minutes']) ?? <int>[],
    'scenes': _object(previous['scenes']),
  };
  final result = {'config': snapshot};

  // common 已通过外层校验。旧版依次读取 hour_turn_time、ad_key，
  // 必填字段缺失时停止后续更新，但不会回滚此前已生效的间隔。
  final interval = _integer(config['hour_turn_time'], truncate: true);
  if (interval == null) return result;
  if (interval > 0) snapshot['intervalMinutes'] = interval;
  if (!body.containsKey('ad_key')) return result;
  if (body['ad_key'] == null) {
    snapshot['scenes'] = <String, Object?>{};
    return result;
  }
  final counts = _timers(config['timerCount'] ?? snapshot['counts']);
  final minutes = _timers(config['timerMinute'] ?? snapshot['minutes']);
  // 旧解析器在 timer 反序列化异常时不会写入后面的场景。
  if (counts == null || minutes == null) return result;
  snapshot['counts'] = counts;
  snapshot['minutes'] = minutes;
  snapshot['scenes'] = _scenes(body['ad_key']);
  return result;
}

/// 空场景或错误位置只结束当前容器，正常连播越过非空列表末尾才整体清理。
Map<String, Object?> selectAd(Map data) {
  const finish = <String, Object?>{'action': 'finish'};
  final scene = data['scene'];
  final index = data['index'];
  if (scene is! String || scene.trim().isEmpty || index is! int || index < 0) {
    return finish;
  }
  final config = data['config'];
  if (config is! Map) return finish;
  final scenes = config['scenes'];
  if (scenes is! Map) return finish;
  final items = scenes[scene];
  if (items is! List || items.isEmpty) return finish;
  if (index >= items.length) return {'action': 'clear'};

  final item = items[index];
  if (item is! Map) return finish;
  final slot = item['slot'];
  final page = item['page'];
  if (slot is! String || slot.trim().isEmpty || page is! String) return finish;
  final type = item['type'];
  final full = type == 'inter' || type == 'full_video' || type == 'inter_full';
  if (!full && type != 'splash') return finish;
  return {
    'action': 'load',
    'format': full ? 'full' : 'splash',
    'slot': slot,
    'page': page,
    if (full) ...{'muted': false, 'volume': 0.6, 'bidNotify': true} else
      'timeoutMs': 3500,
  };
}

/// 每个请求独立推进。是否能操作窗口由 Android 在执行动作前再次检查。
Map<String, Object?> decideDelivery(Map data) {
  final state = data['state'];
  final event = data['event'];
  final format = data['format'];
  final current = data['current'] == true;
  final foreground = data['foreground'] == true;
  Map<String, Object?> result(String next, String action,
          {bool fullLoaded = false, bool advance = false}) =>
      {
        'state': next,
        'action': action,
        'fullLoaded': fullLoaded,
        'advance': advance,
      };

  if (state != 'loading' && state != 'showing') {
    return result(state == 'shown' ? 'shown' : 'failed', 'ignore');
  }
  if (event == 'failed') {
    return result(
        'failed',
        !current
            ? 'ignore'
            : foreground
                ? 'clear'
                : 'finish');
  }
  if (state == 'loading' && event == 'loaded') {
    final supported = format == 'full' || format == 'splash';
    final show = current && foreground && supported;
    return result(
      show ? 'showing' : 'failed',
      show
          ? 'show'
          : current
              ? 'finish'
              : 'ignore',
      fullLoaded: format == 'full',
    );
  }
  if (state == 'showing' && event == 'exposed') {
    // SDK 子 Activity 会暂停容器，真实曝光仍上报，连播须归属同一个请求。
    return result('shown', 'expose', advance: data['ownsExposure'] == true);
  }
  return result(state as String, 'ignore');
}

// 保留 Java Double.toString 在很小、很大金额时使用的科学计数形式。
String _amount(double value) {
  if (value == 0 || (value.abs() >= 0.001 && value.abs() < 1e7)) {
    return value.toString();
  }
  final parts = value.toStringAsExponential().split('e');
  final base = parts.first.contains('.') ? parts.first : '${parts.first}.0';
  return '${base}E${int.parse(parts.last)}';
}

String _fallback(Object? text, String fallback) =>
    text is String && text.isNotEmpty ? text : fallback;

// 与 Gson 默认字符串转义保持一致，避免内层 JSON 在二次封装时发生字节差异。
String _encodeInfo(Map<String, Object> info) =>
    jsonEncode(info).replaceAllMapped(
      RegExp("[<>&='\\u2028\\u2029]"),
      (match) =>
          '\\u${match[0]!.codeUnitAt(0).toRadixString(16).padLeft(4, '0')}',
    );

/// 仅组装业务请求体。收益缺失和收益格式错误均不影响曝光后的调度。
Map<String, Object?> buildAdEvent(Map data) {
  final format = data['format'];
  final wallpaper = format == 'wallpaper';
  final page = wallpaper ? 'activity_app_wallpaper' : data['page'];
  final uuid = data['uuid'];
  final time = data['time'];
  if (page is! String || uuid is! String || time is! int) return {};

  var sdk = '';
  var slot = '';
  var price = '';
  var bidding = 0;
  if (wallpaper) {
    slot = _fallback(data['event'], '');
  } else {
    if (data['manager'] != true || (format != 'full' && format != 'splash')) {
      return {};
    }
    final ecpm = data['ecpm'];
    if (ecpm == null) {
      if (format == 'splash') return {};
    } else {
      if (ecpm is! Map) return {};
      final raw = _text(ecpm['value']);
      final value = double.tryParse(raw == null || raw.isEmpty ? '0' : raw);
      if (value == null || !value.isFinite) return {};
      price = _amount(value / 100);
      sdk = _fallback(ecpm['sdk'], 'sdkname');
      slot = _fallback(ecpm['slot'], '01');
      bidding = _integer(ecpm['bidding']) ?? 0;
    }
  }
  return {
    'action': 'ad',
    'event': wallpaper ? 'ad_close' : 'ad_show',
    'uuid': uuid,
    'page': page,
    'ad_time': time.toString(),
    'info': _encodeInfo({
      'adNetworkPlatformName': sdk,
      'networkPlacementId': slot,
      'ecpm': price,
      'biddingType': bidding,
    }),
  };
}
