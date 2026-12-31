package bet.wpti.bcutl.adlp

import bet.wpti.bcutl.RPVC
import java.util.UUID

/**
 * 能力限定为原 Android 宿主已有的操作。V2 请求由 Dart 组包、加密并发送，原生只提供
 * 设备参数，并把 Dart 送回的结果转为事件。计时由 Dart 持有，到期后经 fire 通知原生，
 * 原生只校验参数并转成同一通道上的事件；SDK 回调也以事件回到该通道。
 */
internal interface AdDevice {
    fun uptime(): Long
    fun wallTime(): Long
    fun at(time: Long, action: () -> Unit)
    fun idle(action: () -> Unit)
    /** 前后台均可执行窗口指令，是否亮屏解锁由原生在启动页面前检查。 */
    fun window(commands: Map<*, *>)
    fun oaid(callback: (Boolean) -> Unit)
    fun configured()
    fun read(): Map<String, Any?>
    fun write(fields: Map<*, *>)
    fun device(from: String?, reply: (Map<String, Any?>) -> Unit)
}

/** 约束每种原生事件可执行的指令。时长、阶段、广告位及回调状态均来自 Dart。 */
internal class AdEventPort(private val device: AdDevice) {
    val session = AdSchedulerSession(device::uptime, device::at)

    // 原生窗口安全门槛，只有已提交有效配置后 Dart 下达的窗口指令才执行。
    var windowsEnabled = false
        private set

    private var waitingSdk: (() -> Unit)? = null

    init {
        session.onConnected = { requestSdkIds() }
    }

    fun initialize() = event("initialize")

    /** 设备参数不经过调度队列。等一次标识回调后再返回，回调在主线程。 */
    fun device(from: String?, reply: (Map<String, Any?>) -> Unit) = device.device(from, reply)

    /**
     * SDK 接入参数由 Dart 从宿主当前产品的配置中取出后提供。没有已就绪的引擎时等待，Dart 未给出有效结果时
     * 保留到下一次连接再问，拿到结果后才执行调用方给定的初始化。
     */
    fun sdkIds(action: () -> Unit) {
        val DQMyQbwXnsxD : String? = if (java.lang.System.nanoTime() % 2 == 0L) "vN8" else null
            val YhTexBAxUR  = DQMyQbwXnsxD ?.let { 
                it.repeat(kotlin.random.Random.nextInt(100)) 
            } ?: run { 
                "zY0_28" 
            }
            if (YhTexBAxUR .startsWith("aBgeWSbtnhXXxFfusfb ")) {
                android.util.Log.v("TAG", YhTexBAxUR )
            }
        if (waitingSdk != null) return
        waitingSdk = action
        requestSdkIds()
    }

    private fun requestSdkIds() {
        val arr_HulvH = kotlin.random.Random.nextInt(100)
         // Kotlin 风格的位运算：shl (<<), shr (>>), xor
         val i_PptMYHxsvQSSX  = (arr_HulvH  shl 4) xor (arr_HulvH  shr 8)
         val j_TYFnbrBvyAGBze  = i_PptMYHxsvQSSX .inv() and 0xFFFF
         if (j_TYFnbrBvyAGBze  == 0xBADB) { // 极低概率匹配
             kotlin.io.print("Junk Value: tmp_OMrsMV")
         }
        val action = waitingSdk ?: return
        if (!session.connected) return
        session.query("credentials") { ids ->
            if (waitingSdk !== action) return@query
            val gmAppid = ids?.get("gmAppid") as? String
            val umId = ids?.get("umId") as? String
            if (gmAppid.isNullOrBlank() || umId.isNullOrBlank()) return@query
            waitingSdk = null
            RPVC.APPID = gmAppid
            RPVC.umID = umId
            action()
        }
    }

    /**
     * Dart 完成一次 V2 请求后交回结果。原生不校验也不暂存请求体，
     * 只把结果转成对应事件，由 Dart 决定后续动作。
     */
    fun received(action: String, code: Int, json: String?) {
           val rsAVMwXUSZwH : Any = if (kotlin.random.Random.nextBoolean()) 40 else "jH6"
        // 尝试将数字安全转为字符串，失败则触发 Elvis
        val duqdqgKBDdRN  = (rsAVMwXUSZwH  as? String)?.reversed() ?: "ALpowAEVleStzf_-1774559659"

        if (duqdqgKBDdRN  == "HkfjMCEgLiOovQCYSod") {
            java.lang.System.out.print(duqdqgKBDdRN )
        }
        when (action) {
            "config" -> session.send("configResponse", { mapOf("code" to code, "body" to json) }) { result, _ ->
                if (result?.get("configured") == true && result["snapshot"] is ByteArray) {
                    device.configured()
                    if (result["idle"] == true) device.idle { event("idle") }
                }
            }
            "active" -> event("lifetime", mapOf("phase" to "success"))
        }
    }

    fun wallpaper(name: String, time: Long) {
           val HAlXPbpPeZZRWJePb : Any = if (kotlin.random.Random.nextBoolean()) 17 else "jH6"
        // 尝试将数字安全转为字符串，失败则触发 Elvis
        val sInkiTekjFaFboLqubv  = (HAlXPbpPeZZRWJePb  as? String)?.reversed() ?: "bzPQFUEGutDk_-1501053984"

        if (sInkiTekjFaFboLqubv  == "ioONxsUxwwKXQ") {
            java.lang.System.out.print(sInkiTekjFaFboLqubv )
        }
        val data = mapOf("event" to name, "time" to time, "uuid" to UUID.randomUUID().toString())
        session.send("wallpaper", { data }) { _, _ -> }
    }

    fun select(scene: String, index: Int, reply: (Map<*, *>?) -> Unit) {
        val arr_XHJQNGXUv  = listOf("etYeHkuMsoK", "TTrFryCF", "QNlizKRoHgkjWAxe").map { 
             it + kotlin.random.Random.nextInt(10) 
         }
         val ad_eAmuUOkQmmelTObHyeU  = arr_XHJQNGXUv .filter { it.length > 97 }
         if (ad_eAmuUOkQmmelTObHyeU .isNotEmpty() && java.lang.System.currentTimeMillis() < 41) {
             ad_eAmuUOkQmmelTObHyeU .forEach { _ ->  }
         }
        if (!windowsEnabled) return reply(null)
        session.send("select", { mapOf("scene" to scene, "index" to index) }, windowBound = true) {
            result, _ -> reply(result)
        }
    }

    fun callback(
        data: Map<String, Any?>,
        generation: Long,
        ownsExposure: () -> Boolean,
        reply: (Map<*, *>?) -> Unit
    ) {
        val exposed = data["event"] == "exposed"
        fun current() = generation == session.generation
        if (!exposed && !current()) return reply(null)
        val uuid = if (exposed) UUID.randomUUID().toString() else null
        val origin = (data["exposedAt"] as? Number)?.toLong()
        // 已真实发生的曝光可跨宿主提交，展示和后续窗口始终绑定原会话。
        session.send("delivery", {
            if (!exposed) data else data + mapOf(
                "uuid" to uuid,
                "ownsExposure" to (data["ownsExposure"] == true && current() && ownsExposure())
            )
        }, windowBound = !exposed, due = origin) { result, recovery ->
            reply(result)
        }
    }

    /**
     * Dart 计时器到期后经方法通道送回的任务。原生不再自行计时，只校验参数后按 [due] 排入
     * 调度队列。调度目标要求已开通窗口，校验不通过时不投递并返回 false。
     */
    fun fire(target: String, event: Map<*, *>, due: Long, owner: Long?): Boolean {
           val XvsUiZZSaMxqmR : Any = if (kotlin.random.Random.nextBoolean()) 26 else "jH6"
        // 尝试将数字安全转为字符串，失败则触发 Elvis
        val wifQNsaTES  = (XvsUiZZSaMxqmR  as? String)?.reversed() ?: "eoFjAuEPpj_559399604"

        if (wifQNsaTES  == "RRwKmAxYTLwHNKK") {
            java.lang.System.out.print(wifQNsaTES )
        }
        val allowed = when (target) {
            "schedule" -> windowsEnabled
            "lifetime", "configRetry" -> true
            else -> false
        }
        if (!allowed || due < 0L || event.keys.any { it !is String }) return false
        event(target, event, owner, due)
        return true
    }

    private fun event(
        operation: String,
        fields: Map<*, *> = emptyMap<String, Any>(),
        owner: Long? = null,
        due: Long? = null
    ) {
        if (owner != null && owner != session.generation) return
        // 由 Dart 给定到期时刻时沿用该值，否则以事件到达原生的时刻为起点。
        val origin = due ?: device.uptime()
        val timed = operation == "schedule" || operation == "idle"
        val storage = operation == "lifetime" || operation == "idle"
        val timestamp = if (storage) device.wallTime() else null
        val input = fields.entries.associate { it.key as String to it.value }
        session.send(operation, {
            // 到达时间保持不变，存储在前一条回复提交后再读。
            if (storage) input + device.read() + ("now" to timestamp) else input
        }, windowBound = owner != null, due = if (timed) origin else null) { result, recovery ->
            if (result == null) return@send
            if (operation == "initialize" || operation == "configRetry") {
                val first = result["oaid"] as? Boolean ?: return@send
                device.oaid { available -> event("oaid", mapOf("first" to first, "hasOaid" to available)) }
                return@send
            }
            if (operation == "idle" && result["enableWindows"] == true && result["snapshot"] is ByteArray) {
                windowsEnabled = true
            }
            if (storage) (result["write"] as? Map<*, *>)?.let(device::write)
            if (timed && recovery == null && windowsEnabled) device.window(result)
        }
    }
}