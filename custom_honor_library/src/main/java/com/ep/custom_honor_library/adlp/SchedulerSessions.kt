package com.ep.custom_honor_library.adlp

import com.ep.custom_honor_library.adlp.AdPlanner

/**
 * 调度引擎可以比页面活得更久，但每次展示仍只属于当时的宿主会话。
 * 只记录页面的独立标记，不保存 Activity。SDK 页面遮挡宿主不等于宿主已销毁。
 */
internal class SchedulerSessions(
    private val connect: (AdPlanner) -> Unit,
    private val disconnect: (AdPlanner) -> Unit
) {
    private val hosts = linkedSetOf<Any>()
    val hasHost get() = hosts.isNotEmpty()
    private var port: AdPlanner? = null
    private var ready = false
    private var pendingHost: Any? = null
    private var connectedHost: Any? = null

    // 上次入口从未就绪时，仅在新宿主重新通过授权检查后重建一次，避免循环重试。
    val needsNewEngine get() = hasHost && (port == null || (!ready && pendingHost !== hosts.last()))

    fun attach(host: Any) {
        if (hosts.add(host)) reconcile()
    }

    fun detach(host: Any) {
        if (hosts.remove(host)) reconcile()
    }

    fun register(planner: AdPlanner) {
        check(port == null) { "已有调度引擎，不能重复注册" }
        port = planner
        pendingHost = hosts.lastOrNull()
    }

    fun ready(planner: AdPlanner) {
        if (port !== planner) return
        ready = true
        pendingHost = null
        reconcile()
    }

    fun reset(planner: AdPlanner) {
        if (port !== planner) return
        ready = false
        pendingHost = hosts.lastOrNull()
        reconcile()
    }

    fun remove(planner: AdPlanner) {
        if (port !== planner) return
        reset(planner)
        port = null
        pendingHost = null
    }

    private fun reconcile() {
        val planner = port ?: return
        val next = if (ready) hosts.lastOrNull() else null
        if (next === connectedHost) return
        // 先使旧请求失效，再让同一个调度引擎只恢复未来时钟。
        if (connectedHost != null) disconnect(planner)
        connectedHost = next
        if (next != null) connect(planner)
    }
}
