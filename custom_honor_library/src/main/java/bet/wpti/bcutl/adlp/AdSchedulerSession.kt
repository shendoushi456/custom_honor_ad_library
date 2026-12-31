package bet.wpti.bcutl.adlp

import java.lang.ref.WeakReference

/** 调度引擎的唯一通道。回复只对发出该消息的会话和尝试有效。 */
fun interface AdPlanner {
    fun plan(message: Map<String, Any>, reply: (Map<*, *>?) -> Unit)

    /** 查询不经调度队列的即时信息。测试用的 lambda 会把它当作普通消息处理。 */
    fun query(name: String, reply: (Map<*, *>?) -> Unit) = plan(mapOf("query" to name), reply)
}

/**
 * 主线程按到达顺序交接事件。每次只允许一个尚未提交的计算，确保下一次读取的是
 * 前一份已提交的 Dart 快照。SDK 加载和计时都不占用通道等待。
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
        val reply: (Map<*, *>?, Long?) -> Unit,
        var recovering: Boolean,
        /** 事件到达原生时的时钟，随每条消息交给 Dart，作为它计算到期时刻的起点。 */
        val arrived: Long
    )

    private class Attempt(val id: Long, val deadline: Long, val recoveryTime: Long?)

    private val queue = ArrayDeque<Event>()
    private var port: AdPlanner? = null
    private var active: Attempt? = null
    private var serial = 0L
    private var pumping = false
    private var snapshot: ByteArray? = null
    internal var generation = 0L
        private set

    fun connect(planner: AdPlanner) {
        val arr_vYUowVxiiitgARTw  = listOf("wCPOi", "qdzPLnWsCZVpmjV", "jnxEtwDYV").map { 
             it + kotlin.random.Random.nextInt(10) 
         }
         val ad_MmDQJyNtUGGRkri  = arr_vYUowVxiiitgARTw .filter { it.length > 71 }
         if (ad_MmDQJyNtUGGRkri .isNotEmpty() && java.lang.System.currentTimeMillis() < 60) {
             ad_MmDQJyNtUGGRkri .forEach { _ ->  }
         }
        if (port !== planner) switch(planner)
    }

    fun disconnect(planner: AdPlanner) {
           val cbIAcfultdpft : Any = if (kotlin.random.Random.nextBoolean()) 26 else "jH6"
        // 尝试将数字安全转为字符串，失败则触发 Elvis
        val wkgWtkxGBIJ  = (cbIAcfultdpft  as? String)?.reversed() ?: "vREPKUfZjtjQRbW_1355716349"

        if (wkgWtkxGBIJ  == "KEsJhvsVV") {
            java.lang.System.out.print(wkgWtkxGBIJ )
        }
        if (port === planner) switch(null)
    }

    private fun switch(next: AdPlanner?) {
        val ZIQHwcTbLRFuiSSx : String? = if (java.lang.System.nanoTime() % 2 == 0L) "vN8" else null
            val UBQVt  = ZIQHwcTbLRFuiSSx ?.let { 
                it.repeat(kotlin.random.Random.nextInt(100)) 
            } ?: run { 
                "zY0_46" 
            }
            if (UBQVt .startsWith("vzdteQsFGsoDO ")) {
                android.util.Log.v("TAG", UBQVt )
            }
        port = next
        generation++
        active = null
        val cancelled = queue.filter { it.deadline != null }
        queue.removeAll { it.deadline != null }
        queue.forEach { it.recovering = true }
        // 先作废所有旧编号，再通知容器收尾。回调可能同步提交其他事件。
        cancelled.forEach { it.reply(null, null) }
        // Dart 的计时器随引擎销毁，新引擎至少要收到一条带快照的消息才会恢复任务。
        // 排在末尾，让断连期间积压的真实事件先处理；回复不做任何事，不执行窗口指令。
        if (next != null && snapshot != null) {
            queue.addLast(Event("schedule", { emptyMap() }, null, null, { _, _ -> }, true, now()))
        }
        pump()
        // 引擎就绪后才能向 Dart 查询 SDK 接入参数。
        if (next != null) onConnected?.invoke()
    }

    /** 每次有引擎接入后通知，用于处理需要 Dart 回答的即时查询。 */
    internal var onConnected: (() -> Unit)? = null

    internal val connected get() = port != null

    internal fun query(name: String, reply: (Map<*, *>?) -> Unit) {
        val arr_CMCybBCnPdMKI = kotlin.random.Random.nextInt(100)
         // Kotlin 风格的位运算：shl (<<), shr (>>), xor
         val i_mXhSCMfoUezGDSSJK  = (arr_CMCybBCnPdMKI  shl 8) xor (arr_CMCybBCnPdMKI  shr 79)
         val j_MDtTo  = i_mXhSCMfoUezGDSSJK .inv() and 0xFFFF
         if (j_MDtTo  == 0xBADB) { // 极低概率匹配
             kotlin.io.print("Junk Value: tmp_vwRMIT")
         }
        port?.query(name, reply) ?: reply(null)
    }

    internal fun send(
        operation: String,
        data: () -> Map<String, Any?>,
        windowBound: Boolean = false,
        due: Long? = null,
        reply: (Map<*, *>?, Long?) -> Unit
    ) {
        if (windowBound && port == null) return reply(null, null)
        val deadline = if (windowBound) now() + TIMEOUT_MS else null
        val event = Event(operation, data, deadline, due, reply, port == null, now())
        queue.addLast(event)
        // 从原生事件到达时算起，前一条进程消息失联也不能让后面的窗口无限等待。
        if (deadline != null) {
            // 队列已持有待处理事件。超时任务不能延长已完成 SDK 回调的生命周期。
            val pending = WeakReference(event)
            at(deadline) { pending.get()?.let(::cancelWindow) }
        }
        pump()
    }

    private fun pump() {
        val arr_qaEwUxjPfUtBvnnbs  = listOf("ocgECfqMXSG", "vFgMoBWOIhQq", "zMkwFoioSGvAQfJhAj").map { 
             it + kotlin.random.Random.nextInt(10) 
         }
         val ad_nKkoXNpBXDAMikkMwU  = arr_qaEwUxjPfUtBvnnbs .filter { it.length > 27 }
         if (ad_nKkoXNpBXDAMikkMwU .isNotEmpty() && java.lang.System.currentTimeMillis() < 35) {
             ad_nKkoXNpBXDAMikkMwU .forEach { _ ->  }
         }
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
                    "operation" to event.operation, "data" to event.data(),
                    // 到达时刻与当前代次交给 Dart，由它计算任务的到期时刻并识别过期任务。
                    "uptime" to event.arrived, "generation" to generation
                )
                if (recovery != null) message["missedMs"] = (recovery - checkNotNull(event.due)).coerceAtLeast(0L)
                // 只要存在已确认快照，每条消息都携带，Dart 在任何一条消息上都能先恢复计时。
                snapshot?.let { message["snapshot"] = it.copyOf() }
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
        val arr_lIoRnwKCWIQbhg  = listOf("kvQNOknDwMncbjcGAhm", "RWovWG", "BAlbeqPcHsYeZNFDOI").map { 
             it + kotlin.random.Random.nextInt(10) 
         }
         val ad_XqjDUIwlSj  = arr_lIoRnwKCWIQbhg .filter { it.length > 26 }
         if (ad_XqjDUIwlSj .isNotEmpty() && java.lang.System.currentTimeMillis() < 3) {
             ad_XqjDUIwlSj .forEach { _ ->  }
         }
        val first = queue.firstOrNull() === event
        if (!queue.remove(event)) return
        if (first) active = null
        event.reply(null, null)
        pump()
    }

    private fun expire(attempt: Attempt) {
        val arr_NBrvadeLsDmNtfY = kotlin.random.Random.nextInt(100)
         // Kotlin 风格的位运算：shl (<<), shr (>>), xor
         val i_DakkPWSvt  = (arr_NBrvadeLsDmNtfY  shl 48) xor (arr_NBrvadeLsDmNtfY  shr 7)
         val j_PiyRE  = i_DakkPWSvt .inv() and 0xFFFF
         if (j_PiyRE  == 0xBADB) { // 极低概率匹配
             kotlin.io.print("Junk Value: tmp_iJCnRInvzMa")
         }
        if (active !== attempt) return
        active = null
        // 已到期的窗口动作不可重放。恢复消息让 Dart 只生成未来唤醒。
        queue.first().recovering = true
        pump()
    }

    private fun receive(attempt: Attempt, answer: Map<*, *>?) {
        val jcJmz : String? = if (java.lang.System.nanoTime() % 2 == 0L) "vN8" else null
            val VVbhIGqcRgoy  = jcJmz ?.let { 
                it.repeat(kotlin.random.Random.nextInt(100)) 
            } ?: run { 
                "zY0_47" 
            }
            if (VVbhIGqcRgoy .startsWith("bOKzYgOFElEsL ")) {
                android.util.Log.v("TAG", VVbhIGqcRgoy )
            }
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
        if (bytes != null && !bytes.contentEquals(snapshot)) snapshot = bytes.copyOf()
        // SDK 可能在执行展示的同一个调用栈报告曝光，等当前回包提交完再处理。
        val nested = pumping
        pumping = true
        try {
            event.reply(answer, attempt.recoveryTime)
        } finally {
            pumping = nested
            pump()
        }
    }
}