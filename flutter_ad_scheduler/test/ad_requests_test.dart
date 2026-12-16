import 'package:flutter_ad_scheduler/src/ad_requests.dart';
import 'package:flutter_test/flutter_test.dart';

void main() {
  group('配置请求', () {
    const request = {'action': 'config', 'from': 'from_delay'};
    Map<String, Object?> plan(bool first, bool hasOaid) => planConfigRequest({
          'first': first,
          'hasOaid': hasOaid,
        });

    test('首次缺失 OAID 先请求并等待五秒，后续仅轮询直到取得标识', () {
      expect(plan(true, false), {'request': request, 'retryMs': 5000});
      expect(plan(false, false), {'retryMs': 5000});
      expect(plan(false, true), {'request': request});
    });

    test('首次已有 OAID 只请求一次，不再轮询', () {
      expect(plan(true, true), {'request': request});
    });
  });

  group('存活时间', () {
    const origin = 1700000000000;
    const snapshot = {
      'now': origin,
      'lastTime': 0,
      'total': 0,
      'lastReport': 0,
      'uuid': null,
      'newUuid': '新编号',
      'sdk': 33,
    };
    const tick = {'delayMs': 30000, 'next': 'tick'};

    test('启动无累计时只排首轮，五秒后建立起点和首次上报基准', () {
      expect(planLifetime({...snapshot, 'phase': 'start'}), {
        'delayMs': 5000,
        'next': 'first',
      });
      expect(
          planLifetime({...snapshot, 'phase': 'first', 'now': origin + 5000}), {
        ...tick,
        'lastTime': origin + 5000,
        'lastReport': origin + 5000,
        'uuid': '新编号',
      });
    });

    test('已有未报累计时启动立即补报，即使未满十分钟或旧编号缺失', () {
      for (final uuid in ['旧编号', '', null]) {
        final saved = {
          ...snapshot,
          'total': 17,
          'lastReport': origin - 1,
          'uuid': uuid,
        };
        expect(planLifetime({...saved, 'phase': 'start'}), {
          'delayMs': 5000,
          'next': 'first',
          'request': {
            'action': 'active',
            'time': '17',
            'uuid': uuid,
            'os_sdk_version': 'android_33',
          },
        });
        expect(planLifetime({...saved, 'phase': 'first'}), {
          ...tick,
          'lastTime': origin,
        });
      }
    });

    test('首次检查只在累计非正且编号为空时写入新编号', () {
      for (final uuid in [null, '', '旧编号']) {
        expect(
            planLifetime({
              ...snapshot,
              'phase': 'first',
              'total': -1,
              'uuid': uuid,
              'lastReport': origin - 600000,
            }),
            {
              ...tick,
              'lastTime': origin,
              if (uuid == null || uuid.isEmpty) 'uuid': '新编号',
            });
      }
    });

    test('首次检查也遵守十分钟阈值，未成功时不提前归零', () {
      final result = planLifetime({
        ...snapshot,
        'phase': 'first',
        'total': 123,
        'lastReport': origin - 600000,
        'uuid': '旧编号',
      });
      expect(result, {
        ...tick,
        'lastTime': origin,
        'request': {
          'action': 'active',
          'time': '123',
          'uuid': '旧编号',
          'os_sdk_version': 'android_33',
        },
      });
    });

    test('整十分钟含边界，失败后下一次仍按相同编号和最新累计上报', () {
      for (final elapsed in [599999, 600000, 630000]) {
        final response = planLifetime({
          ...snapshot,
          'phase': 'tick',
          'lastTime': origin + elapsed - 30000,
          'lastReport': origin,
          'total': elapsed - 30000,
          'now': origin + elapsed,
          'uuid': '同一编号',
          'sdk': 26,
        });
        expect(response, {
          ...tick,
          'lastTime': origin + elapsed,
          'total': elapsed,
          if (elapsed >= 600000)
            'request': {
              'action': 'active',
              'time': elapsed.toString(),
              'uuid': '同一编号',
              'os_sdk_version': 'android_26',
            },
        });
      }
      expect(planLifetime({...snapshot, 'phase': 'failure'}), isEmpty);
    });

    test('跨日使用真实时间差，上报基准缺失时只建立基准', () {
      final midnight = DateTime.utc(2026, 1, 1).millisecondsSinceEpoch;
      expect(
          planLifetime({
            ...snapshot,
            'phase': 'tick',
            'lastTime': midnight - 15000,
            'now': midnight + 19000,
            'total': 500,
          }),
          {
            ...tick,
            'lastTime': midnight + 19000,
            'lastReport': midnight + 19000,
            'total': 34500,
          });
    });

    test('时钟回拨保留负差值，非正累计不发请求', () {
      expect(
          planLifetime({
            ...snapshot,
            'phase': 'tick',
            'lastReport': origin - 600000,
            'lastTime': origin + 2000,
            'total': 100,
          }),
          {
            ...tick,
            'lastTime': origin,
            'total': -1900,
          });
    });

    test('正常响应只更新上报时间、编号及累计，不重置计时起点或另开定时', () {
      expect(
          planLifetime({
            ...snapshot,
            'phase': 'success',
            'total': 620000,
            'uuid': '旧编号',
          }),
          {
            'lastReport': origin,
            'uuid': '新编号',
            'total': 0,
          });
    });
  });
}
