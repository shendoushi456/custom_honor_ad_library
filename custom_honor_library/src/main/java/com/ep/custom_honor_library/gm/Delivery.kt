package com.ep.custom_honor_library.gm

/** 每次请求都有独立的窗口归属和 Dart 通道，适配层不推导下一状态。 */
internal interface DeliveryHost {
    val sameEngine: Boolean
    fun current(): Boolean
    fun foreground(): Boolean
    fun eligible() = sameEngine && foreground()
    fun ownsExposure(): Boolean
    fun decide(message: Map<String, Any?>, reply: (Map<*, *>?) -> Unit)
    fun fullLoaded()
    fun finish()
    fun clear()
    fun advance(exposedAt: Long)
}

internal class Revenue(val manager: Boolean, val ecpm: Map<String, Any?>?)

/** 由主线程串行调用。SDK 可在 show 内同步回调，必须等前一条决策执行完毕再发下一条。 */
internal class Delivery(private val format: String, private val host: DeliveryHost) {
    private class Event(
        val name: String,
        val show: (() -> Unit)? = null,
        val exposedAt: Long = 0,
        val report: (() -> Unit)? = null
    )

    private val queue = ArrayDeque<Event>()
    private var busy = false
    private var closed = false
    private var state = "loading"

    fun loaded(show: () -> Unit) = enqueue(Event("loaded", show = show))
    fun failed() = enqueue(Event("failed"))
    fun exposed(exposedAt: Long, read: () -> Revenue, report: (Revenue) -> Unit) {
        if (closed) return
        // 立即提取快照，队列中只保留基础字段。读取异常不能当成空收益上报。
        val revenue = try {
            read()
        } catch (_: RuntimeException) {
            null
        }
        enqueue(Event("exposed", exposedAt = exposedAt, report = {
            if (revenue != null) report(revenue)
        }))
    }

    private fun enqueue(event: Event) {
        if (closed) return
        queue.addLast(event)
        dispatch()
    }

    private fun dispatch() {
        if (busy || queue.isEmpty()) return
        busy = true
        val event = queue.first()
        try {
            val data = mapOf(
                "format" to format, "state" to state, "event" to event.name,
                "current" to host.current(), "foreground" to host.eligible(),
                "ownsExposure" to (host.sameEngine && host.ownsExposure())
            )
            host.decide(data) { answer ->
                // 同一次回复至多消费一次。超时或通道重建后的迟到回复不能影响新事件。
                if (queue.firstOrNull() !== event) return@decide
                queue.removeFirst()
                try {
                    apply(event, answer)
                } catch (_: RuntimeException) {
                    abort()
                }
                busy = false
                dispatch()
            }
        } catch (_: RuntimeException) {
            if (queue.firstOrNull() === event) abort()
        }
    }

    private fun apply(event: Event, answer: Map<*, *>?) {
        if (answer == null) return abort()
        state = answer["state"] as? String ?: return abort()
        if (answer["fullLoaded"] == true && host.sameEngine) host.fullLoaded()
        when (answer["action"]) {
            "ignore" -> Unit
            "finish" -> abort()
            "clear" -> {
                if (!host.current() || !host.eligible()) return abort()
                host.clear()
                close()
            }
            "show" -> {
                if (event.show == null || !host.current() || !host.eligible()) return abort()
                event.show.invoke()
            }
            "expose" -> {
                val report = event.report ?: return abort()
                close()
                try {
                    report()
                } catch (_: RuntimeException) {
                    // 收益读取、上报失败不能丢掉真实曝光。
                }
                if (answer["advance"] == true && host.sameEngine && host.ownsExposure()) {
                    host.advance(event.exposedAt)
                }
            }
            else -> abort()
        }
    }

    private fun close() {
        closed = true
        queue.clear()
    }

    fun abort() {
        if (closed) return
        close()
        if (host.current() || host.ownsExposure()) host.finish()
    }
}
