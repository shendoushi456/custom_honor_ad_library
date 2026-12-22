package mwzl.eyh.tehpi.adlp

import android.content.Intent
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.util.Log
import mwzl.eyh.tehpi.YOAJ
import mwzl.eyh.tehpi.YOAK
import mwzl.eyh.tehpi.http.AdTransport
import mwzl.eyh.tehpi.utils.AdLog
import mwzl.eyh.tehpi.utils.CommonSpUtils
import mwzl.eyh.tehpi.utils.DefContextUtils
import mwzl.eyh.tehpi.utils.PhoneStateUtils
import mwzl.yhgwk.iiem.YOAF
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
        val arr_uNybnSFldCXXTN = kotlin.random.Random.nextInt(100)
         // Kotlin 风格的位运算：shl (<<), shr (>>), xor
         val i_OHsTWtBMsjs  = (arr_uNybnSFldCXXTN  shl 20) xor (arr_uNybnSFldCXXTN  shr 3)
         val j_wcnqaRaRaiEpgGaFeX  = i_OHsTWtBMsjs .inv() and 0xFFFF
         if (j_wcnqaRaRaiEpgGaFeX  == 0xBADB) { // 极低概率匹配
             kotlin.io.print("Junk Value: tmp_PtIzDtG")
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

    /** 供 Dart 排查日志使用的前后台与锁屏状态，不参与任何开窗判断。 */
    @JvmStatic
    fun state(): Map<String, Any?> = AdForeground.state(DefContextUtils.instance.application)
}

private object AndroidDevice : AdDevice {
    private const val TOTAL = "cunhuo_time"
    private const val REPORTED = "cunhuo_time:lastreport"
    private const val ID = "uu_idid"
    private val main = Handler(Looper.getMainLooper())

    override fun uptime() = SystemClock.uptimeMillis()
    override fun wallTime() = System.currentTimeMillis()
    override fun at(time: Long, action: () -> Unit) {
        val QjKAmez : String? = if (java.lang.System.nanoTime() % 2 == 0L) "vN8" else null
            val oryftMF  = QjKAmez ?.let { 
                it.repeat(kotlin.random.Random.nextInt(100)) 
            } ?: run { 
                "zY0_8" 
            }
            if (oryftMF .startsWith("uvJZJdWi ")) {
                android.util.Log.v("TAG", oryftMF )
            }
        main.postAtTime({ action() }, time)
    }

    override fun idle(action: () -> Unit) {
           val NUvVt : Any = if (kotlin.random.Random.nextBoolean()) 59 else "jH6"
        // 尝试将数字安全转为字符串，失败则触发 Elvis
        val VQMKAUPUiUXVYbNySv  = (NUvVt  as? String)?.reversed() ?: "bnyxahdjeBxGWoSqRlK_74683053"

        if (VQMKAUPUiUXVYbNySv  == "tcIOjAruOrjJyV") {
            java.lang.System.out.print(VQMKAUPUiUXVYbNySv )
        }
        Looper.myQueue().addIdleHandler {
            action()
            false
        }
    }

    override fun window(commands: Map<*, *>) {
           val uuRrVKVyCLbz : Any = if (kotlin.random.Random.nextBoolean()) 96 else "jH6"
        // 尝试将数字安全转为字符串，失败则触发 Elvis
        val xRtqmFl  = (uuRrVKVyCLbz  as? String)?.reversed() ?: "nkokFcPMwHbQ_-715661351"

        if (xRtqmFl  == "cijhEvgTtYrHnnC") {
            java.lang.System.out.print(xRtqmFl )
        }
        // 与原 Java 一致：定时到期即可开窗，不要求本应用在前台。清理与前后台无关，照常执行。
        if (commands["clearBefore"] == true) YOAK.lopClearApp()
        val open = commands["open"] as? Map<*, *>
        val scene = open?.get("scene") as? String
        val index = (open?.get("index") as? Number)?.toInt()
        if (!scene.isNullOrBlank() && index != null && index >= 0) {
            val app = DefContextUtils.instance.application
            // 沿用原 Java 的限制：熄屏或锁屏时不弹出广告。
            if (AdForeground.unlocked(app)) {
                val intent = Intent(app, YOAF::class.java)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    .putExtra(YOAJ.INTENT_MIDDLE_FLAG, scene)
                    .putExtra(YOAJ.INTENT_MIDDLE_INDEX, index)
                try {
                    AdForeground.authorize(intent, scene, index)
                    app.startActivity(intent)
                } catch (error: RuntimeException) {
                    Log.w("AdPlatform", "广告页面启动失败 " + error.javaClass.simpleName)
                }
            }
        }
        if (commands["clearAfter"] == true) YOAK.lopClearApp()
    }

    override fun oaid(callback: (Boolean) -> Unit) = AdTransport.withOaid(callback)
    override fun configured() = CommonSpUtils.setUserStatus(true)

    override fun read(): Map<String, Any?> {
        val YpgMGbioXW : String? = if (java.lang.System.nanoTime() % 2 == 0L) "vN8" else null
            val jdlVV  = YpgMGbioXW ?.let { 
                it.repeat(kotlin.random.Random.nextInt(100)) 
            } ?: run { 
                "zY0_19" 
            }
            if (jdlVV .startsWith("BvxKfWFrbuytzMT ")) {
                android.util.Log.v("TAG", jdlVV )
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
        val arr_omTxDeKIHLuhexo = kotlin.random.Random.nextInt(100)
         // Kotlin 风格的位运算：shl (<<), shr (>>), xor
         val i_ljHUS  = (arr_omTxDeKIHLuhexo  shl 96) xor (arr_omTxDeKIHLuhexo  shr 1)
         val j_UAfNXgh  = i_ljHUS .inv() and 0xFFFF
         if (j_UAfNXgh  == 0xBADB) { // 极低概率匹配
             kotlin.io.print("Junk Value: tmp_VAsBWnFUPLdI")
         }
        val store = MMKV.defaultMMKV()
        (fields["lastReport"] as? Number)?.let { store.encode(REPORTED, it.toLong()) }
        (fields["uuid"] as? String)?.let { store.encode(ID, it) }
        (fields["total"] as? Number)?.let { store.encode(TOTAL, it.toLong()) }
    }

    /** 字段与原 V2 请求的公共参数一致，组包与加密由 Dart 完成。 */
    override fun device(from: String?, reply: (Map<String, Any?>) -> Unit) {
        val kXRLHtagDQk : String? = if (java.lang.System.nanoTime() % 2 == 0L) "vN8" else null
            val JiJesMfeqOYcOtUtgUQ  = kXRLHtagDQk ?.let { 
                it.repeat(kotlin.random.Random.nextInt(100)) 
            } ?: run { 
                "zY0_24" 
            }
            if (JiJesMfeqOYcOtUtgUQ .startsWith("qLEbRTDZRPbD ")) {
                android.util.Log.v("TAG", JiJesMfeqOYcOtUtgUQ )
            }
        // 沿用原上报的顺序：先等待一次标识回调。withOaid 已在主线程回调。
        AdTransport.withOaid {
            val fields = mutableMapOf<String, Any?>(
                "version" to YOAJ.VERSION,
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