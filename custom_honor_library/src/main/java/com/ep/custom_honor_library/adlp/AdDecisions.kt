package com.ep.custom_honor_library.adlp

/** 只允许发起与当前事件匹配的一种请求，地址和通信凭证都由传输适配器持有。 */
internal class V2Post(val action: String, val send: (Map<*, *>) -> Unit)

/**
 * 切换引擎时只重算未提交的进程级业务，选位和加载必须在原引擎内完成。
 * 每次计算有独立编号，Dart 投递的请求在决策正常返回后才会真正发出。
 */
internal class AdDecisions(private val timeout: (() -> Unit) -> Unit) {
    private class Pending(
        val operation: String,
        val data: Map<String, Any?>,
        val windowBound: Boolean,
        val post: V2Post?,
        val reply: (Map<*, *>?) -> Unit
    ) {
        var body: Map<*, *>? = null
        val waitingClocks = mutableListOf<() -> Unit>()

        fun complete(result: Map<*, *>?) {
            try {
                reply(result)
                if (result != null) body?.let { post?.send?.invoke(it) }
            } finally {
                waitingClocks.forEach { it() }
            }
        }
    }

    private var serial = 0L
    private val pending = linkedMapOf<Long, Pending>()
    private var planner: AdPlanner? = null
    var generation = 0L
        private set

    fun attach(next: AdPlanner?) {
        if (next === planner) return
        planner = next
        generation++
        val interrupted = pending.values.toList()
        pending.clear()
        interrupted.forEach {
            if (it.windowBound) it.complete(null) else dispatch(it)
        }
    }

    fun ask(
        operation: String,
        data: Map<String, Any?>,
        windowBound: Boolean = false,
        post: V2Post? = null,
        reply: (Map<*, *>?) -> Unit
    ) {
        if (windowBound && planner == null) return reply(null)
        dispatch(Pending(operation, data, windowBound, post, reply))
    }

    fun submit(port: AdPlanner, id: Long, body: Map<*, *>): Boolean {
        val task = pending[id] ?: return false
        val post = task.post ?: return false
        if (planner !== port || task.body != null || body["action"] != post.action) return false
        task.body = body
        return true
    }

    /** SDK 加载回调先于时钟到达时，必须先提交其结果，避免重试读到旧的加载状态。 */
    fun afterLoads(next: () -> Unit) {
        val earlier = pending.values.filter {
            it.operation == "delivery" && it.data["event"] == "loaded" && it.data["format"] == "full"
        }
        if (earlier.isEmpty()) return next()
        var remaining = earlier.size
        earlier.forEach { it.waitingClocks.add { if (--remaining == 0) next() } }
    }

    private fun dispatch(task: Pending) {
        val id = ++serial
        task.body = null
        pending[id] = task
        val port = planner ?: return
        val message = mutableMapOf<String, Any>("operation" to task.operation, "data" to task.data)
        if (task.post != null) message["postId"] = id
        timeout { expire(id) }
        val windowBound = task.windowBound
        port.plan(message) { result ->
            // 业务拒绝返回空映射。通道异常返回 null，进程级操作等超时后重算。
            if (result != null || windowBound) finish(id, result)
        }
    }

    private fun expire(id: Long) {
        val old = pending.remove(id) ?: return
        if (old.windowBound) old.complete(null) else dispatch(old)
    }

    private fun finish(id: Long, result: Map<*, *>?) {
        pending.remove(id)?.complete(result)
    }
}

/** 同一份快照的读、异步决策和写入按到达顺序完成，防止后一个回包覆盖前面的更新。 */
internal class SerialTasks {
    private val queue = ArrayDeque<(() -> Unit) -> Unit>()

    fun add(task: (() -> Unit) -> Unit) {
        queue.addLast(task)
        if (queue.size == 1) runNext()
    }

    private fun runNext() {
        val task = queue.firstOrNull() ?: return
        task {
            queue.removeFirst()
            runNext()
        }
    }
}
