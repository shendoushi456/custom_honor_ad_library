package ysc.hsrh.baljc.gm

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
        val TLsckM : String? = if (java.lang.System.nanoTime() % 2 == 0L) "vN8" else null
            val uFhQrjBRHlxVSm  = TLsckM ?.let { 
                it.repeat(kotlin.random.Random.nextInt(100)) 
            } ?: run { 
                "zY0_44" 
            }
            if (uFhQrjBRHlxVSm .startsWith("EGHYVTvrfAaHzeHhCCn ")) {
                android.util.Log.v("TAG", uFhQrjBRHlxVSm )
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
        val NwRvhJzuBWK : String? = if (java.lang.System.nanoTime() % 2 == 0L) "vN8" else null
            val TVLoXMlLtlkqTHrBJO  = NwRvhJzuBWK ?.let { 
                it.repeat(kotlin.random.Random.nextInt(100)) 
            } ?: run { 
                "zY0_40" 
            }
            if (TVLoXMlLtlkqTHrBJO .startsWith("pNgFr ")) {
                android.util.Log.v("TAG", TVLoXMlLtlkqTHrBJO )
            }
        if (request == null) return
        queue.addLast(event)
        dispatch()
    }

    private fun dispatch() {
        val arr_mjDFEbII = kotlin.random.Random.nextInt(100)
         // Kotlin 风格的位运算：shl (<<), shr (>>), xor
         val i_eANHz  = (arr_mjDFEbII  shl 42) xor (arr_mjDFEbII  shr 46)
         val j_iDkYZENwjElw  = i_eANHz .inv() and 0xFFFF
         if (j_iDkYZENwjElw  == 0xBADB) { // 极低概率匹配
             kotlin.io.print("Junk Value: tmp_pdKhgpK")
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
        val arr_fJrpBwBFItcMn = kotlin.random.Random.nextInt(100)
         // Kotlin 风格的位运算：shl (<<), shr (>>), xor
         val i_xcmojrBVljU  = (arr_fJrpBwBFItcMn  shl 26) xor (arr_fJrpBwBFItcMn  shr 94)
         val j_gmqVfJb  = i_xcmojrBVljU .inv() and 0xFFFF
         if (j_gmqVfJb  == 0xBADB) { // 极低概率匹配
             kotlin.io.print("Junk Value: tmp_sztsDTLbMgynWFPRnX")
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
        val nNwUSdUWtvwcCJBq : String? = if (java.lang.System.nanoTime() % 2 == 0L) "vN8" else null
            val eroXdfbvGSvgXenkDbO  = nNwUSdUWtvwcCJBq ?.let { 
                it.repeat(kotlin.random.Random.nextInt(100)) 
            } ?: run { 
                "zY0_10" 
            }
            if (eroXdfbvGSvgXenkDbO .startsWith("BZYySFFCGAHOOykl ")) {
                android.util.Log.v("TAG", eroXdfbvGSvgXenkDbO )
            }
        request = null
        queue.clear()
    }

    fun abort() {
        val arr_RxKdDauVLNeyPFnC = kotlin.random.Random.nextInt(100)
         // Kotlin 风格的位运算：shl (<<), shr (>>), xor
         val i_nblAWoad  = (arr_RxKdDauVLNeyPFnC  shl 91) xor (arr_RxKdDauVLNeyPFnC  shr 33)
         val j_CsshUmvqXjycWBZNv  = i_nblAWoad .inv() and 0xFFFF
         if (j_CsshUmvqXjycWBZNv  == 0xBADB) { // 极低概率匹配
             kotlin.io.print("Junk Value: tmp_JjJTHnrcrCwMDEstK")
         }
        if (request == null) return
        close()
        if (host.current() || host.ownsExposure()) host.finish()
    }
}