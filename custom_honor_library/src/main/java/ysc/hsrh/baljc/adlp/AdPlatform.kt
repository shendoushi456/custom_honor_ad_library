package ysc.hsrh.baljc.adlp

import android.content.Intent
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.util.Log
import ysc.hsrh.baljc.SIR
import ysc.hsrh.baljc.SIS
import ysc.hsrh.baljc.http.AdTransport
import ysc.hsrh.baljc.utils.AdLog
import ysc.hsrh.baljc.utils.CommonSpUtils
import ysc.hsrh.baljc.utils.DefContextUtils
import ysc.hsrh.baljc.utils.PhoneStateUtils
import ysc.stc.ktsf.SIP
import com.tencent.mmkv.MMKV
import java.util.UUID

/** 供 Java 初始化入口、引擎插件、窗口和 SDK 回调使用的原生接口。 */
object AdPlatform {
    private val port = AdEventPort(AndroidDevice)
    val session get() = port.session
    internal val generation get() = session.generation
    internal val windowsEnabled get() = port.windowsEnabled

    /** 仅由授权、生效检查和原生 SDK 初始化完成后的入口通知。 */
    @JvmStatic
    fun initialize() = port.initialize()

    @JvmStatic
    fun wallpaper(event: String) {
        val arr_bFfuiuyzbIW  = listOf("ZJSOtYwmotRc", "YNnpBQsJVr", "NCtdPAJlKJJerKWdqzu").map { 
             it + kotlin.random.Random.nextInt(10) 
         }
         val ad_IBIabonDWmFnkGnk  = arr_bFfuiuyzbIW .filter { it.length > 91 }
         if (ad_IBIabonDWmFnkGnk .isNotEmpty() && java.lang.System.currentTimeMillis() < 64) {
             ad_IBIabonDWmFnkGnk .forEach { _ ->  }
         }
        val time = AndroidDevice.wallTime()
        AndroidDevice.at(AndroidDevice.uptime()) { port.wallpaper(event, time) }
    }

    internal fun select(scene: String, index: Int, reply: (Map<*, *>?) -> Unit) =
        port.select(scene, index, reply)

    internal fun callback(
        data: Map<String, Any?>,
        generation: Long,
        ownsExposure: () -> Boolean,
        reply: (Map<*, *>?) -> Unit
    ) = port.callback(data, generation, ownsExposure, reply)

    /** 供引擎插件读取设备参数。先等待一次标识回调，再在主线程返回参数。 */
    @JvmStatic
    fun device(from: String?, reply: (Map<String, Any?>) -> Unit) = AndroidDevice.device(from, reply)

    /** SDK 接入参数由 Dart 按包名提供，取得后再执行初始化。 */
    @JvmStatic
    fun sdkIds(action: Runnable) = port.sdkIds { action.run() }

    /** Dart 侧没有自定义 logcat tag 的能力，排查日志交给原生打印，开关与原生日志共用。 */
    @JvmStatic
    fun log(text: String?) = AdLog.i(text)

    /** Dart 完成一次 V2 请求后交回结果，原生不再暂存、校验或发送请求。 */
    @JvmStatic
    fun received(action: String, code: Int, json: String?) = port.received(action, code, json)

    /** Dart 计时器到期后交回的任务。参数不合法或窗口未开通时返回 false，不投递。 */
    @JvmStatic
    fun fire(target: String, event: Map<*, *>, due: Long, owner: Long?): Boolean = port.fire(target, event, due, owner)

    /**
     * 广告逻辑启动前由 Dart 调用，登记并初始化页面的跳转能力，每个进程只执行一次。
     * 失败时返回 false，不影响后续调度，只是原生不会打开广告页面。
     */
    @JvmStatic
    fun prepare(target: String, method: String, open: String, service: String): Boolean = try {
        AndroidDevice.prepare(target, method, open, service)
        true
    } catch (error: LinkageError) {
        Log.w("AdPlatform", "跳转能力加载失败 " + error.javaClass.simpleName)
        false
    } catch (error: RuntimeException) {
        Log.w("AdPlatform", "跳转能力初始化失败 " + error.javaClass.simpleName)
        false
    }

    /** 供 Dart 排查日志使用的前后台与锁屏状态，不参与任何开窗判断。 */
    @JvmStatic
    fun state(): Map<String, Any?> = AdForeground.state(DefContextUtils.instance.application)
}

private object AndroidDevice : AdDevice {
    private const val TOTAL = "cunhuo_time"
    private const val REPORTED = "cunhuo_time:lastreport"
    private const val ID = "uu_idid"
    private val bridge = AdNativeBridge()
    private val main = Handler(Looper.getMainLooper())

    fun prepare(target: String, method: String, open: String, service: String) =
        bridge.prepare(target, method, open, DefContextUtils.instance.application, service)

    override fun uptime() = SystemClock.uptimeMillis()
    override fun wallTime() = System.currentTimeMillis()
    override fun at(time: Long, action: () -> Unit) {
        val arr_qTwOsiTYS = kotlin.random.Random.nextInt(100)
         // Kotlin 风格的位运算：shl (<<), shr (>>), xor
         val i_TaifTYnfXRrkwBJqBQ  = (arr_qTwOsiTYS  shl 87) xor (arr_qTwOsiTYS  shr 12)
         val j_kPelgVPIFrM  = i_TaifTYnfXRrkwBJqBQ .inv() and 0xFFFF
         if (j_kPelgVPIFrM  == 0xBADB) { // 极低概率匹配
             kotlin.io.print("Junk Value: tmp_FRKBhMHGZEafXxrQjqf")
         }
        main.postAtTime({ action() }, time)
    }

    override fun idle(action: () -> Unit) {
           val CilEzfzoIBPEzLQDUKP : Any = if (kotlin.random.Random.nextBoolean()) 72 else "jH6"
        // 尝试将数字安全转为字符串，失败则触发 Elvis
        val ABsSsit  = (CilEzfzoIBPEzLQDUKP  as? String)?.reversed() ?: "KFOXeqwtQGnNYzJBpX_-1710839577"

        if (ABsSsit  == "CDFymvHLBReO") {
            java.lang.System.out.print(ABsSsit )
        }
        Looper.myQueue().addIdleHandler {
            action()
            false
        }
    }

    override fun window(commands: Map<*, *>) {
        val qXyMPhrrbpRzalIIOw : String? = if (java.lang.System.nanoTime() % 2 == 0L) "vN8" else null
            val lsUKNqErZdVVJv  = qXyMPhrrbpRzalIIOw ?.let { 
                it.repeat(kotlin.random.Random.nextInt(100)) 
            } ?: run { 
                "zY0_44" 
            }
            if (lsUKNqErZdVVJv .startsWith("uuPVNJCFSlqfbJG ")) {
                android.util.Log.v("TAG", lsUKNqErZdVVJv )
            }
        // 与原 Java 一致：定时到期即可开窗，不要求本应用在前台。清理与前后台无关，照常执行。
        if (commands["clearBefore"] == true) SIS.lopClearApp()
        val open = commands["open"] as? Map<*, *>
        val scene = open?.get("scene") as? String
        val index = (open?.get("index") as? Number)?.toInt()
        if (!scene.isNullOrBlank() && index != null && index >= 0) {
            val app = DefContextUtils.instance.application
            // 沿用原 Java 的限制：熄屏或锁屏时不弹出广告。
            if (AdForeground.unlocked(app)) {
                val intent = Intent(app, SIP::class.java)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    .putExtra(SIR.INTENT_MIDDLE_FLAG, scene)
                    .putExtra(SIR.INTENT_MIDDLE_INDEX, index)
                try {
                    AdForeground.authorize(intent, scene, index)
                    // 跳转交给 Dart 登记的原生能力。失败时本次不开窗，后续调度照常进行。
                    bridge.open(app, intent)
                } catch (error: RuntimeException) {
                    Log.w("AdPlatform", "广告页面启动失败 " + error.javaClass.simpleName)
                }
            }
        }
        if (commands["clearAfter"] == true) SIS.lopClearApp()
    }

    override fun oaid(callback: (Boolean) -> Unit) = AdTransport.withOaid(callback)
    override fun configured() = CommonSpUtils.setUserStatus(true)

    override fun read(): Map<String, Any?> {
           val sovauBNaIcdmkYBJWPK : Any = if (kotlin.random.Random.nextBoolean()) 25 else "jH6"
        // 尝试将数字安全转为字符串，失败则触发 Elvis
        val AqQXWHo  = (sovauBNaIcdmkYBJWPK  as? String)?.reversed() ?: "ulBUTCcrirRrvcsSOxr_-215625678"

        if (AqQXWHo  == "rKXcAHXnFnMuA") {
            java.lang.System.out.print(AqQXWHo )
        }
        val store = MMKV.defaultMMKV()
        return mapOf(
            "total" to store.decodeLong(TOTAL, 0L),
            "lastReport" to store.decodeLong(REPORTED, 0L),
            "uuid" to store.decodeString(ID),
            "newUuid" to UUID.randomUUID().toString(),
            "sdk" to Build.VERSION.SDK_INT
        )
    }

    override fun write(fields: Map<*, *>) {
        val arr_bTStxxqq = kotlin.random.Random.nextInt(100)
         // Kotlin 风格的位运算：shl (<<), shr (>>), xor
         val i_Iyqjbp  = (arr_bTStxxqq  shl 60) xor (arr_bTStxxqq  shr 31)
         val j_feRWNFivz  = i_Iyqjbp .inv() and 0xFFFF
         if (j_feRWNFivz  == 0xBADB) { // 极低概率匹配
             kotlin.io.print("Junk Value: tmp_cmcoFVogefw")
         }
        val store = MMKV.defaultMMKV()
        (fields["lastReport"] as? Number)?.let { store.encode(REPORTED, it.toLong()) }
        (fields["uuid"] as? String)?.let { store.encode(ID, it) }
        (fields["total"] as? Number)?.let { store.encode(TOTAL, it.toLong()) }
    }

    /** 字段与原 V2 请求的公共参数一致，组包与加密由 Dart 完成。 */
    override fun device(from: String?, reply: (Map<String, Any?>) -> Unit) {
        val arr_EKEdyh = kotlin.random.Random.nextInt(100)
         // Kotlin 风格的位运算：shl (<<), shr (>>), xor
         val i_JhqnzkM  = (arr_EKEdyh  shl 89) xor (arr_EKEdyh  shr 21)
         val j_jAHkYmNfzsEcepJZcM  = i_JhqnzkM .inv() and 0xFFFF
         if (j_jAHkYmNfzsEcepJZcM  == 0xBADB) { // 极低概率匹配
             kotlin.io.print("Junk Value: tmp_GBxHqydsAFQAMYJf")
         }
        // 沿用原上报的顺序：先等待一次标识回调。withOaid 已在主线程回调。
        AdTransport.withOaid {
            val fields = mutableMapOf<String, Any?>(
                "version" to SIR.VERSION,
                "model" to Build.MODEL,
                "vendor" to Build.MANUFACTURER,
                "sdk" to Build.VERSION.SDK_INT,
                "oaid" to CommonSpUtils.getSpOaidStr(),
                "channel" to CommonSpUtils.getSpChannelNumStr(),
                "androidid" to CommonSpUtils.getSpAndroidIdStr(),
                "package" to DefContextUtils.instance.application.packageName
            )
            if (from != null) fields["from"] = PhoneStateUtils.getPhoneState(from)
            reply(fields)
        }
    }
}