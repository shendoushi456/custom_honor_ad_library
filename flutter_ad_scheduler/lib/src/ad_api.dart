import 'dart:async';

import 'package:flutter/services.dart';

import 'ad_policy.dart';
import 'ad_requests.dart';
import 'ad_session.dart';
import 'ad_timers.dart';
import 'ad_transport.dart';
import 'scheduler.dart';

typedef _Reply = Map<String, Object?>;

/// 每条已提交消息只产生一次应答。主机只执行本次允许的窗口、SDK、存储和传输操作。
class AdApi {
  const AdApi(this._channel);

  final MethodChannel _channel;

  Future<_Reply> handle(Map message, AdSession session) async {
    adTimers.onFire = _fire;
    // 每条消息都先把计时器重置到它携带的已确认状态，再处理本条消息。
    final uptime = message['uptime'];
    adTimers.markArrival(uptime is int ? uptime : null);
    final origin = _resetTimers(message, session);
    final pending = <({String action, Map<String, Object?> body})>[];
    try {
      final reply = Map<String, Object?>.of(
        await _dispatch(message, session, pending),
      );
      // 快照整体替换，普通任务有变化而回包未带快照时补一份，否则任务会丢失。
      if (!reply.containsKey('snapshot') &&
          !sameAdTasks(origin, adTimers.pending)) {
        reply['snapshot'] = session.snapshot(pending: adTimers.pending);
      }
      return reply;
    } on Object {
      // 任一消息处理失败都丢弃本次已排队的请求。
      pending.clear();
      rethrow;
    } finally {
      if (pending.isNotEmpty) _flush(pending);
    }
  }

  /// 按本条消息携带的快照重置计时器，返回起点处的普通任务。
  /// 回包被原生拒绝或超时重发时，未确认的任务会被撤掉，已触发的任务不会重复执行。
  List<AdTask> _resetTimers(Map message, AdSession session) {
    // 原生总会携带 uptime，缺失时不恢复也不登记任务。
    if (adTimers.uptime == null) return adTimers.pending;
    final expired = adTimers.reset(
      message.containsKey('snapshot') ? session.pending : null,
    );
    final origin = adTimers.pending;
    for (final task in expired) {
      // 引擎重建期间已经到期：调度任务换算成未来的任务，其余目标立即补发。
      if (task.target == 'schedule') {
        _schedule(session, task.event, adTimers.uptime! - task.due);
      } else {
        adTimers.markFired(task);
        unawaited(_fire(task));
      }
    }
    return origin;
  }

  Future<_Reply> _dispatch(
    Map message,
    AdSession session,
    List<({String action, Map<String, Object?> body})> pending,
  ) async {
    final data = message['data'] as Map;
    final missed = message['missedMs'] as int?;
    final generation = message['generation'];
    // 操作名不用 switch 标签比较，标签里的字符串不会进入编码计划。
    final operation = message['operation'];
    if (operation == 'initialize') {
      return {'oaid': true};
    } else if (operation == 'configRetry') {
      return {'oaid': false};
    } else if (operation == 'oaid') {
      final plan = planConfigRequest(data);
      if (plan['request'] case final Map request) {
        _post(pending, request);
      }
      // 对应原生的检查：重试只在标识回调的分支登记。
      if (plan['retryMs'] case final int delay) {
        _job('configRetry', delay, {});
      }
      return {};
    } else if (operation == 'configResponse') {
      return session.configure(data, pending: adTimers.pending);
    } else if (operation == 'idle') {
      _logState();
      if (session.policy == null || session.started) return {};
      // 先登记并初始化原生的页面跳转能力，返回后才启动广告逻辑。
      await _prepare();
      final lifetime = await _lifetime(pending, session, data, 'start');
      if (lifetime == null) return {};
      final first = _schedule(
        session,
        {'kind': 'start'},
        missed,
        first: true,
      );
      return {
        ...first,
        ...lifetime,
        'enableWindows': true,
        'snapshot': session.snapshot(
          started: true,
          pending: adTimers.pending,
        ),
      };
    } else if (operation == 'lifetime') {
      if (!session.started || data['phase'] == 'start') return {};
      return await _lifetime(pending, session, data, data['phase']) ?? {};
    } else if (operation == 'schedule') {
      _logState();
      // 启动仅来自首次 idle，连播只由实际曝光推进。
      if (!session.started ||
          data['kind'] == 'start' ||
          data['kind'] == 'shown') {
        return {};
      }
      return _schedule(session, data, missed);
    } else if (operation == 'select') {
      if (!session.started || missed != null) return {'action': 'finish'};
      return _select(session, data);
    } else if (operation == 'delivery') {
      return _delivery(
        pending,
        session,
        data,
        missed != null,
        generation is int ? generation : null,
      );
    } else if (operation == 'wallpaper') {
      final body = buildAdEvent({...data, 'format': 'wallpaper'});
      if (body.isNotEmpty) _post(pending, body);
      return {};
    } else {
      throw MissingPluginException('未知广告业务操作');
    }
  }

  /// 登记一个在 [delay] 毫秒后投递的任务。[owner] 非空表示绑定代次的任务。
  /// [base] 是计算到期时刻的基准，默认取本条消息的 uptime，曝光回包以曝光时刻为基准。
  void _job(String target, int delay, Map event, {int? owner, int? base}) {
    final uptime = adTimers.uptime;
    if (uptime == null) return;
    adTimers.add(
      AdTask(
        target,
        Map<String, Object?>.from(event),
        (base ?? uptime) + delay,
        owner: owner,
      ),
    );
  }

  _Reply _schedule(
    AdSession session,
    Map event,
    int? missed, {
    bool first = false,
    int? owner,
    int? base,
  }) {
    final plan = missed == null
        ? planAdStep(event, session.schedule)
        : resumeSchedule(event, session.schedule, missed);
    if (plan.remove('jobs') case final List jobs) {
      // 对应原生的检查：只有已启动的会话才登记调度任务，
      // 例外是首次 idle 回包本身登记首批任务，并在同一条回包里置位 started。
      if (first || session.started) {
        for (final Map job in jobs) {
          final task = job['event'] as Map;
          // 由曝光回包安排的连播任务绑定本条消息的代次。
          _job(
            'schedule',
            job['delayMs'] as int,
            task,
            owner: task['kind'] == 'advance' ? owner : null,
            base: task['kind'] == 'advance' ? base : null,
          );
        }
      }
    }
    return plan;
  }

  /// 存活计划为空时返回 null，表示本条消息不产生任何动作。
  Future<_Reply?> _lifetime(
    List<({String action, Map<String, Object?> body})> pending,
    AdSession session,
    Map data,
    Object? phase,
  ) async {
    final plan = planLifetime({
      ...data,
      'phase': phase,
      'lastTime': session.lastTime,
    });
    if (plan.isEmpty) return null;
    if (plan['request'] case final Map request) _post(pending, request);
    final write = {
      for (final key in ['total', 'lastReport', 'uuid'])
        if (plan.containsKey(key)) key: plan[key],
    };
    // 对应原生的检查：存活任务只在 idle 与 lifetime 分支登记。
    if (plan['delayMs'] case final int delay) {
      _job('lifetime', delay, {'phase': plan['next']});
    }
    return {
      if (write.isNotEmpty) 'write': write,
      if (plan['lastTime'] case final int time)
        'snapshot': session.snapshot(lastTime: time, pending: adTimers.pending),
    };
  }

  _Reply _select(AdSession session, Map data) {
    final result = selectAd({...data, 'config': session.policy});
    if (result['action'] == 'load') {
      final request = DeliveryRequest(
        data['scene'],
        data['index'],
        result['format'] as String,
        result.remove('page') as String,
        'loading',
      );
      result['request'] = request.encode();
    }
    return result;
  }

  Future<_Reply> _delivery(
    List<({String action, Map<String, Object?> body})> pending,
    AdSession session,
    Map data,
    bool recovering,
    int? generation,
  ) async {
    final request = DeliveryRequest.restore(data['request']);
    final active = session.started && !recovering;
    // 旧会话可以补交已经发生的真实曝光，不能启动展示或推进下一条。
    if (request == null || (!active && data['event'] != 'exposed')) {
      return {'action': 'finish'};
    }
    final plan = decideDelivery({
      ...data,
      'state': request.state,
      'format': request.format,
      'ownsExposure': active && data['ownsExposure'] == true,
    });
    final next = plan['state'];
    // 快照放在最后生成，确保连播任务也写入本条回包的快照。
    final result = <String, Object?>{
      'action': plan['action'],
      if (next == 'loading' || next == 'showing')
        'request': request.encode(next as String),
    };
    final exposedAt = data['exposedAt'];
    if (plan['action'] == 'expose') {
      final body = buildAdEvent({
        ...data,
        'format': request.format,
        'page': request.page,
      });
      if (body.isNotEmpty) _post(pending, body);
      // 连播延时与旧实现一致，从曝光时刻起算，事件排队的时间照常扣除。
      if (plan['advance'] == true && exposedAt is int) {
        result.addAll(
          _schedule(
            session,
            {'kind': 'shown', 'scene': request.scene, 'index': request.index},
            null,
            owner: generation,
            base: exposedAt,
          ),
        );
      }
    }
    if (plan['fullLoaded'] == true && !session.fullLoaded) {
      result['snapshot'] = session.snapshot(
        fullLoaded: true,
        pending: adTimers.pending,
      );
    }
    return result;
  }

  /// 计时器到期后请原生照旧投递 business 消息。[owner] 仅由绑定代次的任务携带。
  Future<void> _fire(AdTask task) async {
    try {
      await _channel.invokeMethod<void>('fire', {
        'target': task.target,
        'event': task.event,
        'due': task.due,
        if (task.owner != null) 'owner': task.owner,
      });
    } on PlatformException {
      // 原生拒绝该次触发，继续处理后续任务。
    } on MissingPluginException {
      // 引擎已分离，同上。
    }
  }

  /// 广告逻辑启动前接入页面弹出与保活能力，再登记开窗的方法并等待原生登记完成。
  /// 这里已经晚于广告生效时间（原生在那之前不会创建引擎）和归因（配置回包通过 common 校验后才会进入 idle）。
  /// 代理类的类名与方法名直接写成字面量，使名称进入字符串编码计划。
  /// 任一调用失败都不影响后续调度，只是原生不会打开广告页面。
  ///
  /// [jump] 选择接入方式：huawei 只登记广告库代理类的开窗方法，safe 沿用原生库的登记方法。
  Future<void> _prepare() async {
    await _reflect('com.baidu.mobads.proxy.FireHelper', 'acc', <String>[]);
    await _reflect(
      'com.baidu.mobads.proxy.FireHelper',
      'fire',
      <String>['context', 'true'],
    );
    await _reflect(
      'com.baidu.mobads.proxy.StartHuaweiHelper',
      'init',
      <String>['context'],
    );
    await _reflect(
      'com.baidu.mobads.proxy.StartHuaweiHelper',
      'initB',
      <String>['context'],
    );
    try {
      // 页面跳转能力的原生目标直接写成 Map 的值，使名称进入字符串编码计划。
      await _channel.invokeMethod<bool>('prepare', {
        'jump': 'huawei',
        'target': 'com.baidu.mobads.proxy.StartHuaweiHelper',
        'method': 'init',
        'service': 'com.qnd.safe.ONB',
        'open': 'start',
      });
    } on PlatformException {
      // 原生拒绝或初始化失败，继续后续调度。
    } on MissingPluginException {
      // 引擎已分离，同上。
    }
  }

  /// 按名称反射调用原生的静态方法。[args] 是参数描述，context 表示应用上下文，true 表示布尔值。
  /// 原生拒绝或返回失败时忽略，继续后续调用。
  Future<void> _reflect(String target, String method, List<String> args) async {
    try {
      await _channel.invokeMethod<bool>('reflect', {
        'target': target,
        'method': method,
        'args': args,
      });
    } on PlatformException {
      // 原生拒绝该次调用，继续。
    } on MissingPluginException {
      // 引擎已分离，同上。
    }
  }

  /// 查询原生的窗口与锁屏状态并输出到日志，只用于排查，不参与任何判断。
  void _logState() {
    unawaited(() async {
      try {
        final state = await _channel.invokeMethod<Map<dynamic, dynamic>>(
          'state',
        );
        // 原生返回的值不经 JSON 编码，避免无法编码的值抛出异常。
        v2Log(_channel, '前台状态 ' + state.toString());
      } on Exception {
        // 引擎已分离或原生拒绝查询时忽略。
      }
    }());
  }

  /// 只暂存已授权请求。回复成功返回后才真正发送，回复抛异常时丢弃。
  void _post(
    List<({String action, Map<String, Object?> body})> pending,
    Map body,
  ) {
    pending.add((
      action: body['action'] as String,
      body: Map<String, Object?>.from(body),
    ));
  }

  /// 回复成功后依次发送队列中的请求，并把结果回报给原生。
  void _flush(List<({String action, Map<String, Object?> body})> pending) {
    final client = v2ClientFactory(_channel);
    final requests = List.of(pending);
    pending.clear();
    unawaited(() async {
      for (final item in requests) {
        final response = await client.request(item.action, item.body);
        try {
          if (item.action == 'config') {
            if (response == null) continue;
            await _channel.invokeMethod<void>('v2Result', {
              'action': 'config',
              'code': response.code,
              'body': response.body,
            });
          } else if (item.action == 'active') {
            if (response == null) continue;
            await _channel.invokeMethod<void>('v2Result', {'action': 'active'});
          }
        } on PlatformException {
          // 引擎已分离或原生拒绝该结果，继续处理后续请求。
        } on MissingPluginException {
          // 同上。
        }
      }
    }());
  }
}
