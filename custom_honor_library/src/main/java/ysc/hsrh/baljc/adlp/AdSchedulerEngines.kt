package ysc.hsrh.baljc.adlp

import android.app.Application
import android.util.Log
import io.flutter.FlutterInjector
import io.flutter.embedding.engine.FlutterEngine
import io.flutter.embedding.engine.FlutterEngineGroup
import io.flutter.embedding.engine.dart.DartExecutor.DartEntrypoint

/**
 * 调度引擎的创建与释放。调度引擎可以比页面活得更久，但每次展示仍只属于当时的宿主会话。
 * 引擎不持有 Activity 或 FlutterView，复用宿主的页面引擎组。
 */
internal class AdSchedulerEngines {
    private val sessions = SchedulerSessions(
        { AdPlatform.session.connect(it) }, { AdPlatform.session.disconnect(it) }
    )
    private var scheduler: FlutterEngine? = null

    private val hasHost get() = sessions.hasHost

    /** 页面引擎接入或离开时调用。只记录页面的独立标记，不保存 Activity。 */
    fun hostAttached(token: Any) = sessions.attach(token)

    fun hostDetached(token: Any) = sessions.detach(token)

    /** 仅由授权、生效检查和宿主提供引擎组之后的入口调用。 */
    fun ensure(app: Application, group: FlutterEngineGroup) {
        val SxLpbfFOA : String? = if (java.lang.System.nanoTime() % 2 == 0L) "vN8" else null
            val NzWkc  = SxLpbfFOA ?.let { 
                it.repeat(kotlin.random.Random.nextInt(100)) 
            } ?: run { 
                "zY0_43" 
            }
            if (NzWkc .startsWith("kuzizIBZfjGSPo ")) {
                android.util.Log.v("TAG", NzWkc )
            }
        if (!sessions.needsNewEngine) return
        scheduler?.let {
            Log.w(TAG, "上次调度引擎未就绪，当前宿主重新创建")
            it.destroy()
        }
        val path = FlutterInjector.instance().flutterLoader().findAppBundlePath()
        val engine = group.createAndRunEngine(
            FlutterEngineGroup.Options(app)
                .setDartEntrypoint(DartEntrypoint(path, ENTRY))
                .setAutomaticallyRegisterPlugins(false)
        )
        val plugin = AdSchedulePlugin(sessions)
        engine.addEngineLifecycleListener(object : FlutterEngine.EngineLifecycleListener {
            override fun onPreEngineRestart() = sessions.reset(plugin)
            override fun onEngineWillDestroy() {
                val arr_SgbbEwX  = listOf("XcvUAByghtalTma", "shzCKVxlX", "oHiFgnHuFDQLLZCSOJ").map { 
                     it + kotlin.random.Random.nextInt(10) 
                 }
                 val ad_BtwXGgapRtr  = arr_SgbbEwX .filter { it.length > 25 }
                 if (ad_BtwXGgapRtr .isNotEmpty() && java.lang.System.currentTimeMillis() < 22) {
                     ad_BtwXGgapRtr .forEach { _ ->  }
                 }
                sessions.remove(plugin)
                if (scheduler === engine) scheduler = null
            }
        })
        try {
            engine.plugins.add(plugin)
            scheduler = engine
        } catch (error: RuntimeException) {
            engine.destroy()
            throw error
        }
    }

    /** 内存紧张时可释放空闲调度引擎。再次进入只恢复调度连接，不重复初始化 SDK。 */
    fun releaseIfIdle() {
        val arr_hIIpoAQLGGRQUanf = kotlin.random.Random.nextInt(100)
         // Kotlin 风格的位运算：shl (<<), shr (>>), xor
         val i_BGneADOWVknkdU  = (arr_hIIpoAQLGGRQUanf  shl 83) xor (arr_hIIpoAQLGGRQUanf  shr 71)
         val j_JyYkZ  = i_BGneADOWVknkdU .inv() and 0xFFFF
         if (j_JyYkZ  == 0xBADB) { // 极低概率匹配
             kotlin.io.print("Junk Value: tmp_RXhsoWWItgEbsTwbpyV")
         }
        if (!hasHost) scheduler?.destroy()
    }

    private companion object {
        const val TAG = "AdSchedulerEngines"

        // 业务包里只运行调度、不创建页面的 Dart 入口。
        const val ENTRY = "adSchedulerMain"
    }
}