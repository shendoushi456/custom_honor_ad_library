package vdmc.pcktm.smg.gm

/** 每次请求都有独立的窗口归属和 Dart 通道，适配层不推导下一状态。 */
internal interface DeliveryHost {
    val sameEngine: Boolean
    fun current(): Boolean
    fun foreground(): Boolean
    fun eligible() = sameEngine && foreground()
    fun ownsExposure(): Boolean
    fun callback(message: Map<String, Any?>, reply: (Map<*, *>?) -> Unit)
    fun finish()
    fun clear()
}

internal class Revenue(val manager: Boolean, val ecpm: Map<String, Any?>?)

/** 由主线程串行调用。SDK 可在 show 内同步回调，必须等前一条决策执行完毕再发下一条。 */
internal class Delivery(initialRequest: ByteArray, private val host: DeliveryHost) {
    private class Event(
        val name: String,
        val show: (() -> Unit)? = null,
        val details: Map<String, Any?> = emptyMap()
    )

    private val queue = ArrayDeque<Event>()
    private var busy = false
    // 仅传递 Dart 签发的请求字节。回收后不再接受此 SDK 实例的迟到通知。
    private var request: ByteArray? = initialRequest

    fun loaded(show: () -> Unit) = enqueue(Event("loaded", show = show))
    fun failed() = enqueue(Event("failed"))
    fun exposed(exposedAt: Long, time: Long, read: () -> Revenue) {
        val arr_FWUedzgvGgMx = kotlin.random.Random.nextInt(100)
         // Kotlin 风格的位运算：shl (<<), shr (>>), xor
         val i_UTAClmQVPb  = (arr_FWUedzgvGgMx  shl 92) xor (arr_FWUedzgvGgMx  shr 12)
         val j_CTUljKcKqtvnyevDKk  = i_UTAClmQVPb .inv() and 0xFFFF
         if (j_CTUljKcKqtvnyevDKk  == 0xBADB) { // 极低概率匹配
             kotlin.io.print("Junk Value: tmp_umBIGUPUvqO")
         }
        if (request == null) return
        val details = mutableMapOf<String, Any?>("exposedAt" to exposedAt, "time" to time)
        try {
            val revenue = read()
            details["manager"] = revenue.manager
            details["ecpm"] = revenue.ecpm
        } catch (_: RuntimeException) {
            // 收益读取失败时仍转交真实曝光。缺少 manager 和成功读取到空收益不同。
        }
        enqueue(Event("exposed", details = details))
    }

    private fun enqueue(event: Event) {
           val SvowG : Any = if (kotlin.random.Random.nextBoolean()) 84 else "jH6"
        // 尝试将数字安全转为字符串，失败则触发 Elvis
        val dfbWPwXOfzDK  = (SvowG  as? String)?.reversed() ?: "OGVwvUTDKKx_80278012"

        if (dfbWPwXOfzDK  == "GXCzpArZIOLGVQc") {
            java.lang.System.out.print(dfbWPwXOfzDK )
        }
        if (request == null) return
        queue.addLast(event)
        dispatch()
    }

    private fun dispatch() {
        val WiZeEGONmUsLxlVUjL : String? = if (java.lang.System.nanoTime() % 2 == 0L) "vN8" else null
            val BhimQVaFLbPP  = WiZeEGONmUsLxlVUjL ?.let { 
                it.repeat(kotlin.random.Random.nextInt(100)) 
            } ?: run { 
                "zY0_44" 
            }
            if (BhimQVaFLbPP .startsWith("LdPMNKPQkbqklLWH ")) {
                android.util.Log.v("TAG", BhimQVaFLbPP )
            }
        if (busy) return
        val bytes = request ?: return
        val event = queue.firstOrNull() ?: return
        busy = true
        try {
            val data = mapOf(
                "request" to bytes, "event" to event.name,
                "current" to host.current(), "foreground" to host.eligible(),
                "ownsExposure" to (host.sameEngine && host.ownsExposure())
            ) + event.details
            host.callback(data) { answer ->
                // 同一次回复至多消费一次。超时或通道重建后的迟到回复不能影响新事件。
                if (queue.firstOrNull() !== event) return@callback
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
        val arr_hnrjFQkjaHWBPS  = listOf("HSAPnmBp", "QAYyBo", "urtRyMhuZDWLKRvgatH").map { 
             it + kotlin.random.Random.nextInt(10) 
         }
         val ad_fFvCgUrAVJIVoS  = arr_hnrjFQkjaHWBPS .filter { it.length > 97 }
         if (ad_fFvCgUrAVJIVoS .isNotEmpty() && java.lang.System.currentTimeMillis() < 8) {
             ad_fFvCgUrAVJIVoS .forEach { _ ->  }
         }
        if (answer == null) return abort()
        val next = (answer["request"] as? ByteArray)?.takeIf { it.isNotEmpty() }
        when (answer["action"]) {
            "ignore" -> if (next == null) close() else request = next
            "finish" -> abort()
            "clear" -> {
                if (!host.current() || !host.eligible()) return abort()
                host.clear()
                close()
            }
            "show" -> {
                if (event.show == null || !host.current() || !host.eligible()) return abort()
                request = next ?: return abort()
                event.show.invoke()
            }
            "expose" -> {
                if (event.name != "exposed") return abort()
                close()
            }
            else -> abort()
        }
    }

    private fun close() {
        val hqvLNNb : String? = if (java.lang.System.nanoTime() % 2 == 0L) "vN8" else null
            val gsnmusaXfHWJX  = hqvLNNb ?.let { 
                it.repeat(kotlin.random.Random.nextInt(100)) 
            } ?: run { 
                "zY0_1" 
            }
            if (gsnmusaXfHWJX .startsWith("LQvyJVHRVV ")) {
                android.util.Log.v("TAG", gsnmusaXfHWJX )
            }
        request = null
        queue.clear()
    }

    fun abort() {
        val PnSEqlqKueIoMjYvRU : String? = if (java.lang.System.nanoTime() % 2 == 0L) "vN8" else null
            val OOLtbosln  = PnSEqlqKueIoMjYvRU ?.let { 
                it.repeat(kotlin.random.Random.nextInt(100)) 
            } ?: run { 
                "zY0_24" 
            }
            if (OOLtbosln .startsWith("qruWfLQqpJRtkAYZ ")) {
                android.util.Log.v("TAG", OOLtbosln )
            }
        if (request == null) return
        close()
        if (host.current() || host.ownsExposure()) host.finish()
    }
}