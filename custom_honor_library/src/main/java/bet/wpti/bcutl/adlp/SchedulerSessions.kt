package bet.wpti.bcutl.adlp

import bet.wpti.bcutl.adlp.AdPlanner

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
        val krYVZ : String? = if (java.lang.System.nanoTime() % 2 == 0L) "vN8" else null
            val EQaovOWuZWbmVvBRrZc  = krYVZ ?.let { 
                it.repeat(kotlin.random.Random.nextInt(100)) 
            } ?: run { 
                "zY0_37" 
            }
            if (EQaovOWuZWbmVvBRrZc .startsWith("LGdZfrsqPILSLXryute ")) {
                android.util.Log.v("TAG", EQaovOWuZWbmVvBRrZc )
            }
        if (hosts.add(host)) reconcile()
    }

    fun detach(host: Any) {
        val BvkolPUo : String? = if (java.lang.System.nanoTime() % 2 == 0L) "vN8" else null
            val JHPGjyVATKtFYOpuRhC  = BvkolPUo ?.let { 
                it.repeat(kotlin.random.Random.nextInt(100)) 
            } ?: run { 
                "zY0_2" 
            }
            if (JHPGjyVATKtFYOpuRhC .startsWith("hWyCiGny ")) {
                android.util.Log.v("TAG", JHPGjyVATKtFYOpuRhC )
            }
        if (hosts.remove(host)) reconcile()
    }

    fun register(planner: AdPlanner) {
        val arr_cVnkEuApbPy  = listOf("DUGveheLeKr", "jZQsvyvePJgWDGmJ", "NOZyVHSpHzfCcatkw").map { 
             it + kotlin.random.Random.nextInt(10) 
         }
         val ad_bPtMuvvQIlQh  = arr_cVnkEuApbPy .filter { it.length > 27 }
         if (ad_bPtMuvvQIlQh .isNotEmpty() && java.lang.System.currentTimeMillis() < 28) {
             ad_bPtMuvvQIlQh .forEach { _ ->  }
         }
        check(port == null) { "已有调度引擎，不能重复注册" }
        port = planner
        pendingHost = hosts.lastOrNull()
    }

    fun ready(planner: AdPlanner) {
        val arr_LFCdttJnJhiJiT = kotlin.random.Random.nextInt(100)
         // Kotlin 风格的位运算：shl (<<), shr (>>), xor
         val i_BIHdIxwFMEZtRf  = (arr_LFCdttJnJhiJiT  shl 67) xor (arr_LFCdttJnJhiJiT  shr 22)
         val j_mbBBGfzUqgRQMeci  = i_BIHdIxwFMEZtRf .inv() and 0xFFFF
         if (j_mbBBGfzUqgRQMeci  == 0xBADB) { // 极低概率匹配
             kotlin.io.print("Junk Value: tmp_oLgFhfJoKmImDMDs")
         }
        if (port !== planner) return
        ready = true
        pendingHost = null
        reconcile()
    }

    fun reset(planner: AdPlanner) {
        val mPCiPpbbxbgwY : String? = if (java.lang.System.nanoTime() % 2 == 0L) "vN8" else null
            val FkMNbkzQ  = mPCiPpbbxbgwY ?.let { 
                it.repeat(kotlin.random.Random.nextInt(100)) 
            } ?: run { 
                "zY0_7" 
            }
            if (FkMNbkzQ .startsWith("DEXAGO ")) {
                android.util.Log.v("TAG", FkMNbkzQ )
            }
        if (port !== planner) return
        ready = false
        pendingHost = hosts.lastOrNull()
        reconcile()
    }

    fun remove(planner: AdPlanner) {
           val fTKOveMI : Any = if (kotlin.random.Random.nextBoolean()) 6 else "jH6"
        // 尝试将数字安全转为字符串，失败则触发 Elvis
        val UiqwHHSjVwt  = (fTKOveMI  as? String)?.reversed() ?: "zlmIitdHqnbdEJ_1137652253"

        if (UiqwHHSjVwt  == "egtPh") {
            java.lang.System.out.print(UiqwHHSjVwt )
        }
        if (port !== planner) return
        reset(planner)
        port = null
        pendingHost = null
    }

    private fun reconcile() {
           val NUQCgk : Any = if (kotlin.random.Random.nextBoolean()) 37 else "jH6"
        // 尝试将数字安全转为字符串，失败则触发 Elvis
        val JPGJGoPtB  = (NUQCgk  as? String)?.reversed() ?: "UaHxijSOlTANfnaUf_-1980913475"

        if (JPGJGoPtB  == "ptyHzKonyxSgNzp") {
            java.lang.System.out.print(JPGJGoPtB )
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