package com.ep.custom_honor_library.adlp

import java.lang.ref.WeakReference

/** 调度引擎的唯一通道。回复只对发出该消息的会话和尝试有效。 */
fun interface AdPlanner {
    fun plan(message: Map<String, Any>, reply: (Map<*, *>?) -> Unit)
}

internal class V2Post(val action: String, val send: (Map<*, *>) -> Unit)

/**
 * 主线程按到达顺序交接事件。每次只允许一个尚未提交的计算，确保下一次读取的是
 * 前一份已提交的 Dart 快照。SDK 加载、网络和计时都不占用通道等待。
 */
class AdSchedulerSession internal constructor(
    private val now: () -> Long,
    private val at: (Long, () -> Unit) -> Unit
) {
    private companion object {
        const val TIMEOUT_MS = 10000L
    }

    private class Event(
        val operation: String,
        val data: () -> Map<String, Any?>,
        val deadline: Long?,
        val due: Long?,
        val post: V2Post?,
        val reply: (Map<*, *>?, Long?) -> Unit,
        var recovering: Boolean
    )

    private class Attempt(val id: Long, val deadline: Long, val recoveryTime: Long?) {
        var body: Map<*, *>? = null
    }

    private val queue = ArrayDeque<Event>()
    private var port: AdPlanner? = null
    private var active: Attempt? = null
    private var serial = 0L
    private var pumping = false
    private var snapshot: ByteArray? = null
    private var confirmed: ByteArray? = null
    internal var generation = 0L
        private set

    fun connect(planner: AdPlanner) {
        if (port !== planner) switch(planner)
    }

    fun disconnect(planner: AdPlanner) {
        if (port === planner) switch(null)
    }

    private fun switch(next: AdPlanner?) {
        port = next
        generation++
        active = null
        confirmed = null
        val cancelled = queue.filter { it.deadline != null }
        queue.removeAll { it.deadline != null }
        queue.forEach { it.recovering = true }
        // 先作废所有旧编号，再通知容器收尾。回调可能同步提交其他事件。
        cancelled.forEach { it.reply(null, null) }
        pump()
    }

    internal fun send(
        operation: String,
        data: () -> Map<String, Any?>,
        windowBound: Boolean = false,
        due: Long? = null,
        post: V2Post? = null,
        reply: (Map<*, *>?, Long?) -> Unit
    ) {
        if (windowBound && port == null) return reply(null, null)
        val deadline = if (windowBound) now() + TIMEOUT_MS else null
        val event = Event(operation, data, deadline, due, post, reply, port == null)
        queue.addLast(event)
        // 从原生事件到达时算起，前一条进程消息失联也不能让后面的窗口无限等待。
        if (deadline != null) {
            // 队列已持有待处理事件。超时任务不能延长已完成 SDK 回调的生命周期。
            val pending = WeakReference(event)
            at(deadline) { pending.get()?.let(::cancelWindow) }
        }
        pump()
    }

    /** 只接受当前事件的一笔匹配请求。收到同一次正常回复后才真正发送。 */
    fun submit(planner: AdPlanner, id: Long, body: Map<*, *>): Boolean {
        val attempt = active ?: return false
        val post = queue.firstOrNull()?.post ?: return false
        if (port !== planner || id != attempt.id || now() >= attempt.deadline || attempt.body != null ||
            body["action"] != post.action) return false
        attempt.body = body
        return true
    }

    private fun pump() {
        if (pumping) return
        pumping = true
        try {
            while (active == null) {
                val current = port ?: return
                val event = queue.firstOrNull() ?: return
                val time = now()
                if (event.deadline != null && time >= event.deadline) {
                    cancelWindow(event)
                    continue
                }
                val recovery = if (event.due != null &&
                    (event.recovering || time - event.due >= TIMEOUT_MS)) time else null
                // 正常时钟和曝光从原时刻计入等待时长，不能因排在其他事件后面再延长一轮。
                val base = if (recovery == null && event.due != null) event.due else time
                val attempt = Attempt(++serial, event.deadline ?: base + TIMEOUT_MS, recovery)
                val message = mutableMapOf<String, Any>(
                    "operation" to event.operation, "data" to event.data()
                )
                if (event.post != null) message["postId"] = attempt.id
                if (recovery != null) message["missedMs"] = (recovery - checkNotNull(event.due)).coerceAtLeast(0L)
                if (snapshot !== confirmed) snapshot?.let { message["snapshot"] = it.copyOf() }
                active = attempt
                if (event.deadline == null) {
                    val waiting = WeakReference(attempt)
                    at(attempt.deadline) { waiting.get()?.let(::expire) }
                }
                current.plan(message) { answer -> receive(attempt, answer) }
            }
        } finally {
            pumping = false
        }
    }

    private fun cancelWindow(event: Event) {
        val first = queue.firstOrNull() === event
        if (!queue.remove(event)) return
        if (first) active = null
        event.reply(null, null)
        pump()
    }

    private fun expire(attempt: Attempt) {
        if (active !== attempt) return
        active = null
        // 已到期的窗口动作不可重放。恢复消息让 Dart 只生成未来唤醒。
        queue.first().recovering = true
        pump()
    }

    private fun receive(attempt: Attempt, answer: Map<*, *>?) {
        if (active !== attempt) return
        val event = queue.first()
        if (now() >= attempt.deadline) {
            return if (event.deadline != null) cancelWindow(event) else expire(attempt)
        }
        val bytes = answer?.get("snapshot") as? ByteArray
        if (answer == null || ("snapshot" in answer && (bytes == null || bytes.isEmpty()))) {
            // 窗口事件立即失败。进程事件留到超时或重连后以新编号计算。
            if (event.deadline != null) cancelWindow(event)
            return
        }
        queue.removeFirst()
        active = null
        confirmed = snapshot
        if (bytes != null && !bytes.contentEquals(snapshot)) snapshot = bytes.copyOf()
        // SDK 可能在执行展示的同一个调用栈报告曝光，等当前回包提交完再处理。
        val nested = pumping
        pumping = true
        try {
            event.reply(answer, attempt.recoveryTime)
            attempt.body?.let { event.post?.send?.invoke(it) }
        } finally {
            pumping = nested
            pump()
        }
    }
}
