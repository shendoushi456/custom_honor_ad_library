import 'dart:async';

import 'package:flutter/services.dart';

import 'ad_policy.dart';
import 'ad_requests.dart';
import 'ad_session.dart';
import 'ad_transport.dart';
import 'scheduler.dart';

typedef _Reply = Map<String, Object?>;

/// 每条已提交消息只产生一次应答。主机只执行本次允许的窗口、SDK、存储和传输操作。
class AdApi {
  const AdApi(this._channel, {V2Client Function(MethodChannel)? transport})
    : _transport = transport;

  final MethodChannel _channel;
  final V2Client Function(MethodChannel)? _transport;

  Future<_Reply> handle(Map message, AdSession session) async {
    final pending = <({String action, Map<String, Object?> body})>[];
    try {
      return await _dispatch(message, session, pending);
    } on Object {
      // 任一消息处理失败都丢弃本次已排队的请求。
      pending.clear();
      rethrow;
    } finally {
      if (pending.isNotEmpty) _flush(pending);
    }
  }

  Future<_Reply> _dispatch(
    Map message,
    AdSession session,
    List<({String action, Map<String, Object?> body})> pending,
  ) async {
    final data = message['data'] as Map;
    final missed = message['missedMs'] as int?;
    switch (message['operation']) {
      case 'initialize':
        return {'oaid': true};
      case 'configRetry':
        return {'oaid': false};
      case 'oaid':
        final plan = planConfigRequest(data);
        if (plan['request'] case final Map request) {
          _post(pending, request);
        }
        return {
          if (plan['retryMs'] case final int delay)
            'jobs': [_job('configRetry', delay, {})],
        };
      case 'configResponse':
        return session.configure(data);
      case 'idle':
        if (session.policy == null || session.started) return {};
        final lifetime = await _lifetime(pending, session, data, 'start');
        if (lifetime.isEmpty) return {};
        final first = _schedule(session, {'kind': 'start'}, missed);
        return {
          ...first,
          ...lifetime,
          'enableWindows': true,
          'snapshot': session.snapshot(started: true),
          'jobs': [...first['jobs'] as List, ...lifetime['jobs'] as List],
        };
      case 'lifetime':
        if (!session.started || data['phase'] == 'start') return {};
        return _lifetime(pending, session, data, data['phase']);
      case 'schedule':
        // 启动仅来自首次 idle，连播只由实际曝光推进。
        if (!session.started ||
            data['kind'] == 'start' ||
            data['kind'] == 'shown') {
          return {};
        }
        return _schedule(session, data, missed);
      case 'select':
        if (!session.started || missed != null) return {'action': 'finish'};
        return _select(session, data);
      case 'delivery':
        return _delivery(pending, session, data, missed != null);
      case 'wallpaper':
        final body = buildAdEvent({...data, 'format': 'wallpaper'});
        if (body.isNotEmpty) _post(pending, body);
        return {};
      default:
        throw MissingPluginException('未知广告业务操作');
    }
  }

  _Reply _job(String target, int delay, Map event) => {
    'target': target,
    'delayMs': delay,
    'event': event,
  };

  _Reply _schedule(AdSession session, Map event, int? missed) {
    final plan = missed == null
        ? planAdStep(event, session.schedule)
        : resumeSchedule(event, session.schedule, missed);
    if (plan['jobs'] case final List jobs) {
      plan['jobs'] = [
        for (final job in jobs) _job('schedule', job['delayMs'], job['event']),
      ];
    }
    return plan;
  }

  Future<_Reply> _lifetime(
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
    if (plan['request'] case final Map request) _post(pending, request);
    final write = {
      for (final key in ['total', 'lastReport', 'uuid'])
        if (plan.containsKey(key)) key: plan[key],
    };
    return {
      if (write.isNotEmpty) 'write': write,
      if (plan['lastTime'] case final int time)
        'snapshot': session.snapshot(lastTime: time),
      if (plan['delayMs'] case final int delay)
        'jobs': [
          _job('lifetime', delay, {'phase': plan['next']}),
        ],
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
    final result = <String, Object?>{
      'action': plan['action'],
      if (next == 'loading' || next == 'showing')
        'request': request.encode(next as String),
      if (plan['fullLoaded'] == true && !session.fullLoaded)
        'snapshot': session.snapshot(fullLoaded: true),
    };
    if (plan['action'] == 'expose') {
      final body = buildAdEvent({
        ...data,
        'format': request.format,
        'page': request.page,
      });
      if (body.isNotEmpty) _post(pending, body);
      if (plan['advance'] == true && data['exposedAt'] is int) {
        result.addAll(
          _schedule(session, {
            'kind': 'shown',
            'scene': request.scene,
            'index': request.index,
          }, null),
        );
      }
    }
    return result;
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
    final client = (_transport ?? v2ClientFactory)(_channel);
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
            await _channel.invokeMethod<void>('v2Result', {
              'action': 'active',
            });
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
