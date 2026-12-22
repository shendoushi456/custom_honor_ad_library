/// 首次标识回调即发请求，即使结果为空。缺失时约定下次检查时间，标识留在原生侧。
Map<String, Object?> planConfigRequest(Map<Object?, Object?> data) {
  final first = data['first'];
  final hasOaid = data['hasOaid'];
  if (first is! bool || hasOaid is! bool) return {};
  return {
    if (first || hasOaid) 'request': {'action': 'config', 'from': 'from_delay'},
    if (!hasOaid) 'retryMs': int.parse('5000'),
  };
}

/// 时间均为系统时钟毫秒。lastTime 只保存在进程内，其他变更由宿主写回 MMKV。
Map<String, Object?> planLifetime(Map<Object?, Object?> data) {
  final phase = data['phase'];
  final now = data['now'];
  final newUuid = data['newUuid'];

  // 存活接口返回正常响应即成功，无需判断业务码。异常回调不清空未报累计。
  if (phase == 'success') {
    if (now is! int || newUuid is! String || newUuid.isEmpty) return {};
    return {'lastReport': now, 'uuid': newUuid, 'total': 0};
  }

  final total = data['total'];
  final uuid = data['uuid'];
  final sdk = data['sdk'];
  if (total is! int || (uuid != null && uuid is! String) || sdk is! int) {
    return {};
  }

  Map<String, Object?> request(int duration) => {
    'action': 'active',
    'time': duration.toString(),
    'uuid': uuid,
    'os_sdk_version': 'android_$sdk',
  };

  // 进程启动先尝试补报上次累计，无需等满十分钟。
  if (phase == 'start') {
    return {
      'delayMs': int.parse('5000'),
      'next': 'first',
      if (total > 0) 'request': request(total),
    };
  }

  final lastReport = data['lastReport'];
  if (now is! int || lastReport is! int) return {};
  final plan = <String, Object?>{
    'lastTime': now,
    'delayMs': int.parse('30000'),
    'next': 'tick',
  };
  var accumulated = total;
  if (phase == 'first') {
    // 首次仅记录起点，不计入启动等待的五秒。
    if (total <= 0 && (uuid == null || uuid == '')) {
      if (newUuid is! String || newUuid.isEmpty) return {};
      plan['uuid'] = newUuid;
    }
  } else if (phase == 'tick') {
    final lastTime = data['lastTime'];
    if (lastTime is! int) return {};
    // 保留跨日和系统时间回拨的实际差值，不按固定步长或自然日计算。
    accumulated += now - lastTime;
    plan['total'] = accumulated;
  } else {
    return {};
  }

  if (lastReport <= 0) {
    plan['lastReport'] = now;
  } else if (now - lastReport >= int.parse('600000') && accumulated > 0) {
    plan['request'] = request(accumulated);
  }
  return plan;
}
