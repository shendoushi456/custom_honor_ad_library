import 'package:flutter_ad_scheduler/src/ad_timers.dart';
import 'package:flutter_test/flutter_test.dart';

import 'ad_timers_fake.dart';

AdTask _task(String name, int due, {int? owner}) =>
    AdTask('t-' + name, {'name': name}, due, owner: owner);

List<String> _names(Iterable<AdTask> tasks) => [
  for (final task in tasks) task.event['name'] as String,
];

void main() {
  test('多个任务按到期顺序各触发一次，重置后旧任务不再触发', () {
    final fake = FakeAdTimers();
    final timers = fake.timers;
    final fired = <String>[];
    timers.onFire = (task) => fired.add(task.event['name'] as String);
    timers.markArrival(0);
    timers.add(_task('a', 100));
    timers.add(_task('b', 50));
    timers.add(_task('c', 100));
    expect(timers.tasks, hasLength(3));
    fake.elapse(60);
    expect(fired, ['b']);
    expect(_names(timers.pending), ['a', 'c']);
    expect(_names(timers.fired), ['b']);
    fake.elapse(40);
    expect(fired, ['b', 'a', 'c']);
    expect(timers.tasks, isEmpty);

    // 重置会取消尚未触发的计时器，旧任务不再触发。
    timers.add(_task('d', 100));
    timers.add(_task('e', 50));
    expect(timers.reset([]), isEmpty);
    expect(timers.tasks, isEmpty);
    expect(fake.left, isEmpty);
    fake.elapse(1000);
    expect(fired, ['b', 'a', 'c']);

    // 重置后的新任务照常触发。
    timers.add(_task('f', 30));
    fake.elapse(29);
    expect(fired, ['b', 'a', 'c']);
    fake.elapse(1);
    expect(fired, ['b', 'a', 'c', 'f']);
  });

  test('任务时长等于到期时刻减 uptime，再减消息到达后已经过去的时间', () {
    final fake = FakeAdTimers();
    final timers = fake.timers;
    timers.markArrival(1000);
    fake.passed = 300;
    // 恢复：a 剩余 200，b 剩余为负则立即触发。
    expect(timers.reset([_task('a', 1500), _task('b', 1100)]), isEmpty);
    expect(fake.left, [0, 200]);
    // 新登记：c 的 1000 毫秒同样扣除已经过去的 300 毫秒。
    timers.add(_task('c', 2000));
    expect(fake.left, [0, 200, 700]);
    // 下一跳消息重新开始计算已过去的时间（注入的读取由测试归零）。
    timers.markArrival(3000);
    fake.passed = 0;
    expect(timers.uptime, 3000);
    timers.add(_task('d', 3010));
    expect(fake.left, [0, 10, 200, 700]);
  });

  test('只有第一条消息把已到期未触发的任务原样返回，之后立即重新计时，已触发记录按快照清理', () {
    final fake = FakeAdTimers();
    final timers = fake.timers;
    final fired = <AdTask>[];
    timers.onFire = fired.add;
    timers.markArrival(1000);
    timers.add(_task('a', 1000));
    fake.elapse(0);
    expect(_names(fired), ['a']);
    // 第一条消息：a 已触发不再返回，b 已到期且未触发则原样返回。
    expect(_names(timers.reset([_task('a', 1000), _task('b', 500)])), ['b']);
    expect(timers.tasks, isEmpty);
    // 快照仍包含已触发的 a，记录保留。
    expect(_names(timers.fired), ['a']);
    // 快照不再包含 a 时记录清掉。
    timers.reset([]);
    expect(timers.fired, isEmpty);
    // 之后的消息上，已到期未触发的任务只是计时器晚了：立即重新计时并照常触发。
    timers.markArrival(2000);
    expect(
      timers.reset([_task('c', 1500), _task('d', 2500, owner: 1)]),
      isEmpty,
    );
    expect(fake.left, [0, 500]);
    fake.elapse(0);
    expect(_names(fired), ['a', 'c']);
    expect(fired.last.due, 1500);
    // 触发后记入已触发，再次带来同一快照时不再计时。
    // 绑定代次的 d 尚未到期，之后的快照不再包含它时与其他任务一样被撤掉。
    timers.markArrival(3000);
    final late = _task('e', 1500);
    expect(timers.reset([late]), isEmpty);
    fake.elapse(0);
    expect(_names(fired), ['a', 'c', 'e']);
    timers.markArrival(4000);
    expect(timers.reset([late]), isEmpty);
    expect(fake.left, isEmpty);
  });

  test('缺少 uptime 时不恢复也不登记任务', () {
    final fake = FakeAdTimers();
    final timers = fake.timers;
    timers.markArrival(null);
    expect(timers.add(_task('a', 10)), isFalse);
    expect(timers.reset([_task('b', 10)]), isEmpty);
    expect(timers.tasks, isEmpty);
    expect(fake.left, isEmpty);
  });

  test('绑定代次的任务与普通任务同列快照，结构比较忽略事件 Map 的引用', () {
    final timers = defaultAdTimers();
    timers.markArrival(0);
    final plain = _task('a', 10);
    final bound = _task('b', 10, owner: 3);
    timers.add(plain);
    timers.add(bound);
    expect(_names(timers.pending), ['a', 'b']);
    expect(_names(timers.bound), ['b']);
    // 新引擎的第一条消息不恢复绑定代次的任务，之后的消息与其他任务按同一规则处理：
    // 出现在已确认快照里才保留，快照里没有就撤掉。
    expect(timers.reset([bound]), isEmpty);
    expect(timers.tasks, isEmpty);
    expect(timers.reset([bound]), isEmpty);
    expect(timers.tasks, [bound]);
    expect(timers.reset([]), isEmpty);
    expect(timers.tasks, isEmpty);
    expect(sameAdTasks([plain], [_task('a', 10)]), isTrue);
    expect(sameAdTasks([plain], [_task('a', 11)]), isFalse);
    final nested = AdTask('s', {
      'x': {
        'y': [1, 2],
      },
    }, 1);
    expect(
      nested.sameAs(
        AdTask('s', {
          'x': {
            'y': [1, 2],
          },
        }, 1),
      ),
      isTrue,
    );
    expect(
      nested.sameAs(
        AdTask('s', {
          'x': {
            'y': [1, 3],
          },
        }, 1),
      ),
      isFalse,
    );
    expect(bound.sameAs(_task('b', 10)), isTrue);
  });

  test('引擎重建后的第一条消息不恢复绑定代次的任务，之后的消息按快照保留', () {
    final fake = FakeAdTimers();
    final timers = fake.timers;
    final bound = _task('a', 10, owner: 1);
    timers.markArrival(0);
    // 第一条消息：快照里的绑定代次的任务直接丢弃，普通任务照常恢复。
    expect(timers.reset([bound, _task('b', 10)]), isEmpty);
    expect(_names(timers.tasks), ['b']);
    // 之后的消息：必须出现在已确认快照里才保留，到期未触发时只是立即重新计时。
    timers.markArrival(20);
    expect(timers.reset([bound]), isEmpty);
    expect(fake.left, [0]);
    // 快照里没有就撤掉。
    expect(timers.reset([]), isEmpty);
    expect(timers.tasks, isEmpty);
  });

  testWidgets('默认实现使用真实 Timer，到点后触发一次', (tester) async {
    expect(adTimersFactory, defaultAdTimers);
    final timers = defaultAdTimers();
    final fired = <AdTask>[];
    timers.onFire = fired.add;
    timers.markArrival(0);
    timers.add(AdTask('schedule', const <String, Object?>{}, 20));
    await tester.pump(const Duration(milliseconds: 19));
    expect(fired, isEmpty);
    await tester.pump(const Duration(milliseconds: 1));
    expect(fired.single.due, 20);
    expect(timers.fired, hasLength(1));
    expect(timers.tasks, isEmpty);
  });
}
