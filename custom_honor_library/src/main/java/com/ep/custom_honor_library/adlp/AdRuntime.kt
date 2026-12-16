package com.ep.custom_honor_library.adlp

import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.util.Log
import com.ep.custom_honor_library.CommonAPI
import com.ep.custom_honor_library.ControllerUtils
import com.ep.custom_honor_library.utils.DefContextUtils
import com.qja.mm.AdHostActivity

/** 进程级接入点。所有决策使用当前就绪的 Flutter 引擎，主线程只执行有效回复。 */
object AdRuntime {
    private val main = Handler(Looper.getMainLooper())
    private val decisions = AdDecisions { action -> main.postDelayed({ action() }, 10000L) }
    private val services = AdServices(main, decisions, ::start)
    private var loaded = false
    private val clock = AdClock(
        SystemClock::uptimeMillis,
        { whenMs, action -> main.postAtTime({ action() }, whenMs) },
        { services.schedule + ("fullLoaded" to loaded) },
        AdForeground::ticket, ::applyPlan, decisions::attach, decisions::afterLoads
    )

    internal val generation: Long get() = decisions.generation

    var started = false
        private set

    fun connect(port: AdPlanner) = clock.connect(port)
    fun disconnect(port: AdPlanner) = clock.disconnect(port)
    fun submit(port: AdPlanner, id: Long, body: Map<*, *>) = decisions.submit(port, id, body)

    /** 仅在协议同意、宿主检查和 SDK 初始化之后调用。 */
    @JvmStatic
    fun initialize() = services.configure()

    private fun start() {
        if (started) return
        started = true
        clock.submit(mapOf("kind" to "start"))
        services.startLifetime()
    }

    internal fun select(scene: String, index: Int, reply: (Map<*, *>?) -> Unit) {
        decisions.ask("select", mapOf("config" to services.policy, "scene" to scene, "index" to index),
            windowBound = true, reply = reply)
    }

    internal fun decide(data: Map<String, Any?>, reply: (Map<*, *>?) -> Unit) {
        // 已发生的曝光可以重算收益。原请求在执行连播前还会复核引擎与窗口归属。
        decisions.ask("delivery", data, windowBound = data["event"] != "exposed", reply = reply)
    }

    internal fun fullLoaded() {
        loaded = true
    }

    internal fun reportExposure(
        format: String, page: String, manager: Boolean, ecpm: Map<String, Any?>?, time: Long
    ) {
        services.report(mapOf("format" to format, "page" to page, "manager" to manager,
            "ecpm" to ecpm, "time" to time))
    }

    @JvmStatic
    fun wallpaper(event: String) {
        val time = System.currentTimeMillis()
        main.post { services.report(mapOf("format" to "wallpaper", "event" to event, "time" to time)) }
    }

    internal fun shown(scene: String, index: Int, exposedAt: Long) {
        if (started) {
            clock.submit(
                mapOf("kind" to "shown", "scene" to scene, "index" to index),
                sessionOnly = true, origin = exposedAt
            )
        }
    }

    private fun applyPlan(ticket: Long?, plan: Map<*, *>) {
        val open = plan["open"] as? Map<*, *>
        val scene = open?.get("scene") as? String
        val index = (open?.get("index") as? Number)?.toInt()
        // 同一主线程回合内先验前台再关闭上一个 SDK 窗口，防止主动 finish 阻断连播。
        if (ticket != null && !AdForeground.accepts(ticket)) return
        if (ticket == null && AdForeground.ticket() != null) return
        if (plan["clearBefore"] == true) ControllerUtils.lopClearApp()
        if (ticket != null && scene != null && index != null && index >= 0) {
            val app = DefContextUtils.instance.application
            val intent = Intent(app, AdHostActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                .putExtra(CommonAPI.INTENT_MIDDLE_FLAG, scene)
                .putExtra(CommonAPI.INTENT_MIDDLE_INDEX, index)
            try {
                AdForeground.authorize(intent, scene, index)
                app.startActivity(intent)
            } catch (error: RuntimeException) {
                Log.w("AdRuntime", "广告页面启动失败 " + error.javaClass.simpleName)
            }
        }
        if (plan["clearAfter"] == true) ControllerUtils.lopClearApp()
    }
}
