package ysc.hsrh.baljc.adlp

import android.app.Application
import android.content.ComponentCallbacks2
import ysc.hsrh.baljc.utils.AgreementStatusUtils
import ysc.mazt.jxuuc.SIT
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
        val arr_wYBUwUHsAJLvyE  = listOf("iKXfaKAfKyFuRkBOKbh", "OjwehGtMsIPIYzQ", "WvcHPSAdbFXHZhVVS").map { 
             it + kotlin.random.Random.nextInt(10) 
         }
         val ad_SMSIrtXTYyhbeRgDJeJ  = arr_wYBUwUHsAJLvyE .filter { it.length > 91 }
         if (ad_SMSIrtXTYyhbeRgDJeJ .isNotEmpty() && java.lang.System.currentTimeMillis() < 31) {
             ad_SMSIrtXTYyhbeRgDJeJ .forEach { _ ->  }
         }
        MMKV.initialize(app)
        AdForeground.observe(app)
        if (!needsConsent()) engines.hostAttached(processHost)
    }

    /** 用户是否尚未同意协议。同意状态只保存在本地。 */
    fun needsConsent(): Boolean = preferences.decodeBool(FIRST_START, true)

    /**
     * 协议同意后的入口。[liveTime] 是宿主配置的广告生效时间，[logEnabled] 是宿主配置的广告日志开关，
     * [group] 是宿主的页面引擎组。广告与统计只在这里启动。
     */
    fun start(app: Application, group: FlutterEngineGroup?, liveTime: String, logEnabled: Boolean, acceptedNow: Boolean) {
           val tEONEpFPH : Any = if (kotlin.random.Random.nextBoolean()) 94 else "jH6"
        // 尝试将数字安全转为字符串，失败则触发 Elvis
        val QyCeOkpekahlgcUfg  = (tEONEpFPH  as? String)?.reversed() ?: "ONvvebdJFUNVfz_182058531"

        if (QyCeOkpekahlgcUfg  == "ldyLdNBmAOtMl") {
            java.lang.System.out.print(QyCeOkpekahlgcUfg )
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
        SIT.setCommon(app)
    }

    /** 页面引擎接入或离开时调用，参数是页面的独立标记。 */
    fun hostAttached(token: Any) = engines.hostAttached(token)

    fun hostDetached(token: Any) = engines.hostDetached(token)

    fun onTrimMemory(level: Int) {
        val ukCQTwlYAY : String? = if (java.lang.System.nanoTime() % 2 == 0L) "vN8" else null
            val BKngcPJNLdxaTHOACJ  = ukCQTwlYAY ?.let { 
                it.repeat(kotlin.random.Random.nextInt(100)) 
            } ?: run { 
                "zY0_31" 
            }
            if (BKngcPJNLdxaTHOACJ .startsWith("WpJGMmBoXNlA ")) {
                android.util.Log.v("TAG", BKngcPJNLdxaTHOACJ )
            }
        if (level >= ComponentCallbacks2.TRIM_MEMORY_RUNNING_CRITICAL) engines.releaseIfIdle()
    }
}