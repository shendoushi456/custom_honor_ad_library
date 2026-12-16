package com.ep.custom_honor_library.adlp

/** 共享现有 Flutter 引擎。只传标准编解码器支持的值，不传 Activity 或 SDK 对象。 */
fun interface AdPlanner {
    fun plan(message: Map<String, Any>, reply: (Map<*, *>?) -> Unit)
}

internal class AdClock(
    private val now: () -> Long,
    private val at: (Long, () -> Unit) -> Unit,
    private val configuration: () -> Map<String, Any>,
    private val ticket: () -> Long?,
    private val apply: (Long?, Map<*, *>) -> Unit,
    private val onPlannerChanged: (AdPlanner?) -> Unit = {},
    private val afterLoads: (() -> Unit) -> Unit = { it() }
) {
    private class Due(
        val event: Map<*, *>,
        val time: Long,
        val sessionOnly: Boolean,
        val window: Long?
    ) {
        var attempt = 0L
    }
    private val pending = linkedSetOf<Due>()
    private val engines = linkedSetOf<AdPlanner>()
    private val planner: AdPlanner? get() = engines.lastOrNull()
    private var connection = 0L

    fun connect(port: AdPlanner) {
        if (engines.add(port)) switchEngine()
    }

    private fun switchEngine() {
        connection++
        pending.removeAll { it.sessionOnly }
        onPlannerChanged(planner)
        // Flutter 宿主重建后，由 Dart 计算剩余等待时间，不重启整组定时器。
        pending.toList().forEach { dispatch(it, recovering = true) }
    }

    fun disconnect(port: AdPlanner) {
        val active = planner === port
        if (engines.remove(port) && active) switchEngine()
    }

    fun submit(event: Map<*, *>, sessionOnly: Boolean = false, origin: Long = now()) =
        enqueue(event, sessionOnly, ticket(), origin)

    private fun enqueue(event: Map<*, *>, sessionOnly: Boolean, window: Long?, origin: Long = now()) {
        if (sessionOnly && planner == null) return
        val due = Due(event, origin, sessionOnly, window)
        pending.add(due)
        dispatch(due, recovering = false)
    }

    private fun dispatch(due: Due, recovering: Boolean) {
        if (planner == null) return
        val engine = connection
        val attempt = ++due.attempt
        // 等待之前已到达的 SDK 回调，仍以原时刻和原窗口为准。切换宿主会另行恢复。
        afterLoads {
            if (engine == connection && due in pending && attempt == due.attempt) {
                sendPlan(due, recovering, attempt)
            }
        }
    }

    private fun sendPlan(due: Due, recovering: Boolean, attempt: Long) {
        val port = planner ?: return
        val generation = connection
        val origin = if (recovering) now() else due.time
        val data = mutableMapOf<String, Any>("event" to due.event, "config" to configuration())
        if (recovering) data["missedMs"] = (origin - due.time).coerceAtLeast(0)
        fun active() = generation == connection && attempt == due.attempt && due in pending
        // 通道失联时只尝试重算未来的时钟，禁止重发已到期的展示命令。
        at(now() + 10000L) {
            if (active()) {
                if (due.sessionOnly) pending.remove(due) else dispatch(due, recovering = true)
            }
        }
        port.plan(data) { plan ->
            // 被替换的引擎可能晚返回，不得重复执行同一任务。
            if (!active() || plan == null) return@plan
            pending.remove(due)
            if (!recovering) apply(due.window, plan)
            val jobs = plan["jobs"] as? List<*> ?: return@plan
            for (job in jobs) {
                if (job !is Map<*, *>) continue
                val delay = (job["delayMs"] as? Number)?.toLong() ?: continue
                val event = job["event"] as? Map<*, *> ?: continue
                if (delay >= 0) at(origin + delay) {
                    if (!due.sessionOnly || generation == connection) {
                        // 零延时沿用原到期窗口，不能借通道往返期间新恢复的页面补弹。
                        val window = if (delay == 0L) due.window else ticket()
                        enqueue(event, due.sessionOnly, window)
                    }
                }
            }
        }
    }
}
