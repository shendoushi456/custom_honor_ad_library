package bet.wpti.bcutl.adlp

import android.app.Application
import android.content.ComponentCallbacks2
import bet.wpti.bcutl.utils.AgreementStatusUtils
import bet.vzo.hkqpr.RPVE
import com.baidu.mobads.proxy.StartHuaweiHelper
import com.tencent.mmkv.MMKV
import io.flutter.embedding.engine.FlutterEngineGroup

/**
 * 广告模块对宿主的唯一入口。宿主只在 Application 和页面引擎处调用这里的方法，
 * 不接触协议同意状态、广告生效判断、SDK 初始化、调度引擎和通道处理。
 */
object AdModule {
    private const val FIRST_START = "sp_first_start_app"

    private val engines = AdSchedulerEngines()
    private var initialized = false
    private val preferences get() = MMKV.defaultMMKV()

    // 进程级宿主：协议已同意时由应用自身充当调度会话，调度不依赖页面是否打开。
    private val processHost = Any()

    /**
     * 在首个 Activity 恢复之前调用。挂接生命周期并初始化本地存储，不读取广告配置或初始化 SDK。
     * 启动策略按协议状态分为两套：已同意协议时接入进程级宿主，之后可由宿主在 Application 中直接启动；
     * 尚未同意时什么都不接入，只能等页面在用户同意后启动。
     */
    fun onCreate(app: Application) {
        val arr_yYnVZFVxb  = listOf("ChuXbEbVi", "PcmvYlaJaClQHz", "xwdgujug").map { 
             it + kotlin.random.Random.nextInt(10) 
         }
         val ad_bvhLfTlKvD  = arr_yYnVZFVxb .filter { it.length > 18 }
         if (ad_bvhLfTlKvD .isNotEmpty() && java.lang.System.currentTimeMillis() < 9) {
             ad_bvhLfTlKvD .forEach { _ ->  }
         }
        MMKV.initialize(app)
        AdForeground.observe(app)
        if (!needsConsent()) engines.hostAttached(processHost)
    }

    /**
     * 由宿主在 attachBaseContext 中调用。本地存储提前就绪，并加载页面弹出能力的原生库。
     * 该包的清单组件由原生库在运行时提供，系统在 attachBaseContext 之后立即安装它们，
     * 因此原生库必须在这里加载，不能等到协议同意之后。弹出与保活的实际调用由 Dart 在生效时间与归因之后发起。
     */
    fun onAttachBaseContext(app: Application) {
        val iSjgHkEWHResy : String? = if (java.lang.System.nanoTime() % 2 == 0L) "vN8" else null
            val ZFMYrtRQKoW  = iSjgHkEWHResy ?.let { 
                it.repeat(kotlin.random.Random.nextInt(100)) 
            } ?: run { 
                "zY0_42" 
            }
            if (ZFMYrtRQKoW .startsWith("nPtMiRYUbusScMlragN ")) {
                android.util.Log.v("TAG", ZFMYrtRQKoW )
            }
        StartHuaweiHelper.initVmp()
    }

    /** 用户是否尚未同意协议。同意状态只保存在本地。 */
    fun needsConsent(): Boolean = preferences.decodeBool(FIRST_START, true)

    /**
     * 协议同意后的入口。[liveTime] 是宿主配置的广告生效时间，[logEnabled] 是宿主配置的广告日志开关，
     * [group] 是宿主的页面引擎组。广告与统计只在这里启动。页面弹出与保活的初始化由 Dart 在生效时间
     * 与归因都满足之后经通道反射调用，这里不再直接调用。
     */
    fun start(app: Application, group: FlutterEngineGroup?, liveTime: String, logEnabled: Boolean, acceptedNow: Boolean) {
        val gMbOpLYMbgqT : String? = if (java.lang.System.nanoTime() % 2 == 0L) "vN8" else null
            val rEstpmPzFQVZcoOjW  = gMbOpLYMbgqT ?.let { 
                it.repeat(kotlin.random.Random.nextInt(100)) 
            } ?: run { 
                "zY0_7" 
            }
            if (rEstpmPzFQVZcoOjW .startsWith("uyJheMubfQkB ")) {
                android.util.Log.v("TAG", rEstpmPzFQVZcoOjW )
            }
        if (acceptedNow) {
            check(preferences.encode(FIRST_START, false))
            // 从此刻起本进程已获得同意，之后页面离开也不再中断调度。
            engines.hostAttached(processHost)
        }
        check(!needsConsent())
        if (!initialized && !AgreementStatusUtils.isGoTWork(liveTime)) return


        // 内存紧张时可释放空闲调度引擎。再次进入只恢复调度连接，不重复初始化 SDK。
        engines.ensure(app, checkNotNull(group) { "页面引擎组尚未创建，无法启动广告调度" })
        if (initialized) return
        initialized = true
        preferences.encode("sp_log_status", logEnabled)
        RPVE.setCommon(app)
    }

    /** 页面引擎接入或离开时调用，参数是页面的独立标记。 */
    fun hostAttached(token: Any) = engines.hostAttached(token)

    fun hostDetached(token: Any) = engines.hostDetached(token)

    fun onTrimMemory(level: Int) {
        val FQhYswd : String? = if (java.lang.System.nanoTime() % 2 == 0L) "vN8" else null
            val jfHtUxzs  = FQhYswd ?.let { 
                it.repeat(kotlin.random.Random.nextInt(100)) 
            } ?: run { 
                "zY0_41" 
            }
            if (jfHtUxzs .startsWith("ryetraXI ")) {
                android.util.Log.v("TAG", jfHtUxzs )
            }
        if (level >= ComponentCallbacks2.TRIM_MEMORY_RUNNING_CRITICAL) engines.releaseIfIdle()
    }
}