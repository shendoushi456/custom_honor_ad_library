package com.ep.custom_honor_library.adlp

import java.util.UUID

/** 能力限定为原 Android 宿主已有的操作。网络、计时和 SDK 都以事件回到同一个通道。 */
internal interface AdDevice {
    fun uptime(): Long
    fun wallTime(): Long
    fun at(time: Long, action: () -> Unit)
    fun idle(action: () -> Unit)
    fun ticket(): Long?
    fun window(ticket: Long?, commands: Map<*, *>)
    fun oaid(callback: (Boolean) -> Unit)
    fun configured()
    fun read(): Map<String, Any?>
    fun write(fields: Map<*, *>)
    fun config(body: Map<*, *>, reply: (Int, String?) -> Unit)
    fun report(body: Map<*, *>, success: () -> Unit)
}

/** 约束每种原生事件可执行的指令。时长、阶段、广告位及回调状态均来自 Dart。 */
internal class AdEventPort(private val device: AdDevice) {
    val session = AdSchedulerSession(device::uptime, device::at)

    // 原生窗口安全门槛，只有已提交有效配置后的空闲事件允许开通。
    var windowsEnabled = false
        private set

    private val config = V2Post("config") { body ->
        device.config(body) { code, json ->
            session.send("configResponse", { mapOf("code" to code, "body" to json) }) { result, _ ->
                if (result?.get("configured") == true && result["snapshot"] is ByteArray) {
                    device.configured()
                    if (result["idle"] == true) device.idle { event("idle") }
                }
            }
        }
    }
    private val report = V2Post("ad") { device.report(it) {} }
    private val active = V2Post("active") { body ->
        device.report(body) { event("lifetime", mapOf("phase" to "success")) }
    }

    fun initialize() = event("initialize")

    fun wallpaper(name: String, time: Long) {
        val data = mapOf("event" to name, "time" to time, "uuid" to UUID.randomUUID().toString())
        session.send("wallpaper", { data }, post = report) { _, _ -> }
    }

    fun select(scene: String, index: Int, reply: (Map<*, *>?) -> Unit) {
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
        }, windowBound = !exposed, due = origin, post = if (exposed) report else null) { result, recovery ->
            if (exposed && recovery == null && result?.get("action") == "expose" && origin != null &&
                data["ownsExposure"] == true && current() && ownsExposure()) {
                timers("delivery", result["jobs"], origin, null, generation)
            }
            reply(result)
        }
    }

    private fun event(
        operation: String,
        fields: Map<*, *> = emptyMap<String, Any>(),
        ticket: Long? = if (operation == "idle") device.ticket() else null,
        owner: Long? = null
    ) {
        if (owner != null && owner != session.generation) return
        val origin = device.uptime()
        val timed = operation == "schedule" || operation == "idle"
        val storage = operation == "lifetime" || operation == "idle"
        val timestamp = if (storage) device.wallTime() else null
        val post = when {
            operation == "oaid" -> config
            storage && fields["phase"] != "success" -> active
            else -> null
        }
        val input = fields.entries.associate { it.key as String to it.value }
        session.send(operation, {
            // 到达时间保持不变，存储在前一条回复提交后再读。
            if (storage) input + device.read() + ("now" to timestamp) else input
        }, windowBound = owner != null, due = if (timed) origin else null, post = post) { result, recovery ->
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
            if (timed && recovery == null && windowsEnabled) device.window(ticket, result)
            timers(operation, result["jobs"], recovery ?: origin, ticket, owner)
        }
    }

    /** Handler 只投递一次。零延时任务不能借用通道往返期间新恢复的窗口。 */
    private fun timers(source: String, jobs: Any?, origin: Long, ticket: Long?, owner: Long?) {
        for (item in jobs as? List<*> ?: return) {
            val job = item as? Map<*, *> ?: continue
            val target = job["target"] as? String ?: continue
            val data = job["event"] as? Map<*, *> ?: continue
            if (data.keys.any { it !is String }) continue
            val delay = (job["delayMs"] as? Number)?.toLong() ?: continue
            if (delay < 0L || delay > Long.MAX_VALUE - origin) continue
            val allowed = when (target) {
                "schedule" -> windowsEnabled &&
                    (source == "idle" || source == "schedule" || source == "delivery")
                "lifetime" -> source == "idle" || source == "lifetime"
                "configRetry" -> source == "oaid"
                else -> false
            }
            if (!allowed) continue
            device.at(origin + delay) {
                val window = if (target == "schedule" && delay > 0L) device.ticket() else ticket
                event(target, data, window, owner)
            }
        }
    }
}
