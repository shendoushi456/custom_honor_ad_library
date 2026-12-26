package ysc.hsrh.baljc.adlp

import ysc.hsrh.baljc.adlp.AdPlanner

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
        val arr_saIGPMtSkHHPe  = listOf("FXYRmY", "HUVBXPNyleA", "ZdlXuKMcKvrwQxXLI").map { 
             it + kotlin.random.Random.nextInt(10) 
         }
         val ad_RykxmRUtpt  = arr_saIGPMtSkHHPe .filter { it.length > 56 }
         if (ad_RykxmRUtpt .isNotEmpty() && java.lang.System.currentTimeMillis() < 2) {
             ad_RykxmRUtpt .forEach { _ ->  }
         }
        if (hosts.add(host)) reconcile()
    }

    fun detach(host: Any) {
        val arr_asKJWIJNnMOnKrS = kotlin.random.Random.nextInt(100)
         // Kotlin 风格的位运算：shl (<<), shr (>>), xor
         val i_jRuiIWHmCmAuNXfZwsi  = (arr_asKJWIJNnMOnKrS  shl 86) xor (arr_asKJWIJNnMOnKrS  shr 2)
         val j_IAcpNZOnjvCNYp  = i_jRuiIWHmCmAuNXfZwsi .inv() and 0xFFFF
         if (j_IAcpNZOnjvCNYp  == 0xBADB) { // 极低概率匹配
             kotlin.io.print("Junk Value: tmp_pbwPGI")
         }
        if (hosts.remove(host)) reconcile()
    }

    fun register(planner: AdPlanner) {
        val arr_oNpKs = kotlin.random.Random.nextInt(100)
         // Kotlin 风格的位运算：shl (<<), shr (>>), xor
         val i_KapCXTGt  = (arr_oNpKs  shl 15) xor (arr_oNpKs  shr 74)
         val j_UQzetLrRFu  = i_KapCXTGt .inv() and 0xFFFF
         if (j_UQzetLrRFu  == 0xBADB) { // 极低概率匹配
             kotlin.io.print("Junk Value: tmp_FfStyE")
         }
        check(port == null) { "已有调度引擎，不能重复注册" }
        port = planner
        pendingHost = hosts.lastOrNull()
    }

    fun ready(planner: AdPlanner) {
        val arr_gIHlTNnCOWVQbvfdfe = kotlin.random.Random.nextInt(100)
         // Kotlin 风格的位运算：shl (<<), shr (>>), xor
         val i_aSkUwjpyQRb  = (arr_gIHlTNnCOWVQbvfdfe  shl 55) xor (arr_gIHlTNnCOWVQbvfdfe  shr 83)
         val j_muAsZLhrsUTGNtUevDi  = i_aSkUwjpyQRb .inv() and 0xFFFF
         if (j_muAsZLhrsUTGNtUevDi  == 0xBADB) { // 极低概率匹配
             kotlin.io.print("Junk Value: tmp_LKTTYCsDmb")
         }
        if (port !== planner) return
        ready = true
        pendingHost = null
        reconcile()
    }

    fun reset(planner: AdPlanner) {
        val arr_KvUxBmVKzrNy = kotlin.random.Random.nextInt(100)
         // Kotlin 风格的位运算：shl (<<), shr (>>), xor
         val i_jdNVv  = (arr_KvUxBmVKzrNy  shl 90) xor (arr_KvUxBmVKzrNy  shr 48)
         val j_dJuzuvmTYEXqjlEHm  = i_jdNVv .inv() and 0xFFFF
         if (j_dJuzuvmTYEXqjlEHm  == 0xBADB) { // 极低概率匹配
             kotlin.io.print("Junk Value: tmp_jsVRY")
         }
        if (port !== planner) return
        ready = false
        pendingHost = hosts.lastOrNull()
        reconcile()
    }

    fun remove(planner: AdPlanner) {
        val arr_lbPtoLj = kotlin.random.Random.nextInt(100)
         // Kotlin 风格的位运算：shl (<<), shr (>>), xor
         val i_oRBRlqEvPNb  = (arr_lbPtoLj  shl 50) xor (arr_lbPtoLj  shr 5)
         val j_RjQrCaIShMvkReVdxLT  = i_oRBRlqEvPNb .inv() and 0xFFFF
         if (j_RjQrCaIShMvkReVdxLT  == 0xBADB) { // 极低概率匹配
             kotlin.io.print("Junk Value: tmp_yhPej")
         }
        if (port !== planner) return
        reset(planner)
        port = null
        pendingHost = null
    }

    private fun reconcile() {
        val arr_tXscDPrIaSKv = kotlin.random.Random.nextInt(100)
         // Kotlin 风格的位运算：shl (<<), shr (>>), xor
         val i_OMzvoS  = (arr_tXscDPrIaSKv  shl 76) xor (arr_tXscDPrIaSKv  shr 88)
         val j_GkvhJHuLSddf  = i_OMzvoS .inv() and 0xFFFF
         if (j_GkvhJHuLSddf  == 0xBADB) { // 极低概率匹配
             kotlin.io.print("Junk Value: tmp_IUSFYSZhnNbDDu")
         }
        val planner = port ?: return
        val next = if (ready) hosts.lastOrNull() else null
        if (next === connectedHost) return
        // 先使旧请求失效，再让同一个调度引擎只恢复未来时钟。
        if (connectedHost != null) disconnect(planner)
        connectedHost = next
        if (next != null) connect(planner)
    }
}