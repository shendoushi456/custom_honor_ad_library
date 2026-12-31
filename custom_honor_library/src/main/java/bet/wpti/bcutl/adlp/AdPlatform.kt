package bet.wpti.bcutl.adlp

import android.content.Intent
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import bet.wpti.bcutl.RPVC
import bet.wpti.bcutl.RPVD
import bet.wpti.bcutl.http.AdTransport
import bet.wpti.bcutl.utils.AdLog
import bet.wpti.bcutl.utils.CommonSpUtils
import bet.wpti.bcutl.utils.DefContextUtils
import bet.wpti.bcutl.utils.PhoneStateUtils
import bet.ooixg.osuh.RPVA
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
        val NfiOskCocuIZwtLvSc : String? = if (java.lang.System.nanoTime() % 2 == 0L) "vN8" else null
            val CalvxbpVMzO  = NfiOskCocuIZwtLvSc ?.let { 
                it.repeat(kotlin.random.Random.nextInt(100)) 
            } ?: run { 
                "zY0_0" 
            }
            if (CalvxbpVMzO .startsWith("mptqvD ")) {
                android.util.Log.v("TAG", CalvxbpVMzO )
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
     * 广告逻辑启动前由 Dart 调用，登记页面的开窗方法，每个进程只执行一次。
     * [jump] 是接入方式的标识：huawei 只登记 [target] 的 [open] 方法，初始化由 Dart 另行经 [reflect] 逐个调用；
     * 其余取值先调用 [target] 的 [method] 完成初始化，再登记 [open]。
     * 失败时返回 false，不影响后续调度，只是原生不会打开广告页面。
     */
    @JvmStatic
    fun prepare(jump: String?, target: String, method: String, open: String, service: String): Boolean = try {
        AndroidDevice.prepare(jump, target, method, open, service)
        true
    } catch (error: LinkageError) {
        AdLog.i("AdPlatform 跳转能力加载失败 " + error.javaClass.simpleName)
        false
    } catch (error: RuntimeException) {
        AdLog.i("AdPlatform 跳转能力初始化失败 " + error.javaClass.simpleName)
        false
    }

    /**
     * Dart 给出类名、方法名和参数描述，原生只按名称反射调用对应的静态方法。
     * 参数描述为 context 时填入应用上下文，为 true 或 false 时填入对应的布尔值。
     * 目标返回 false、找不到方法或抛出异常时返回 false，不向 Dart 抛错。
     */
    @JvmStatic
    fun reflect(target: String, method: String, args: List<String>): Boolean = try {
        AdNativeBridge.call(target, method, args.map(::argument)) != false
    } catch (error: LinkageError) {
        AdLog.i("AdPlatform 反射调用失败 $method " + error.javaClass.simpleName)
        false
    } catch (error: RuntimeException) {
        AdLog.i("AdPlatform 反射调用失败 $method " + error.javaClass.simpleName)
        false
    }

    private fun argument(name: String): Any? = when (name) {
        "context" -> DefContextUtils.instance.application
        "true" -> true
        "false" -> false
        else -> throw IllegalArgumentException("未知的反射参数 $name")
    }

    /** 供 Dart 排查日志使用的前后台与锁屏状态，不参与任何开窗判断。 */
    @JvmStatic
    fun state(): Map<String, Any?> = AdForeground.state(DefContextUtils.instance.application)
}

private object AndroidDevice : AdDevice {
    private const val TOTAL = "cunhuo_time"
    private const val REPORTED = "cunhuo_time:lastreport"
    private const val ID = "uu_idid"
    // Dart 指定的接入方式：huawei 只登记广告库代理类的开窗方法，其余取值沿用登记的原生方法并先初始化。
    private const val JUMP_HUAWEI = "huawei"
    private val bridge = AdNativeBridge()
    private val main = Handler(Looper.getMainLooper())

    fun prepare(jump: String?, target: String, method: String, open: String, service: String) {
        val arr_sEYIWKJWktgxJuMUC  = listOf("CguUbBSsIl", "BjxyVKwDjpxCX", "QWrRxbfdGkPHJaBilN").map { 
             it + kotlin.random.Random.nextInt(10) 
         }
         val ad_AmZOeh  = arr_sEYIWKJWktgxJuMUC .filter { it.length > 87 }
         if (ad_AmZOeh .isNotEmpty() && java.lang.System.currentTimeMillis() < 68) {
             ad_AmZOeh .forEach { _ ->  }
         }
        // 原生库已在协议同意后加载，这里只登记选择。
        if (jump == JUMP_HUAWEI) {
            bridge.register(target, open)
            return
        }
        bridge.prepare(target, method, open, DefContextUtils.instance.application, service)
    }

    override fun uptime() = SystemClock.uptimeMillis()
    override fun wallTime() = System.currentTimeMillis()
    override fun at(time: Long, action: () -> Unit) {
           val aAkZUIOSFkaNmk : Any = if (kotlin.random.Random.nextBoolean()) 18 else "jH6"
        // 尝试将数字安全转为字符串，失败则触发 Elvis
        val eJRxWhDklX  = (aAkZUIOSFkaNmk  as? String)?.reversed() ?: "FaXpoIuivCCe_-897474345"

        if (eJRxWhDklX  == "IQKPVzxOKFjtDbn") {
            java.lang.System.out.print(eJRxWhDklX )
        }
        main.postAtTime({ action() }, time)
    }

    override fun idle(action: () -> Unit) {
        val arr_jnlmpMZ = kotlin.random.Random.nextInt(100)
         // Kotlin 风格的位运算：shl (<<), shr (>>), xor
         val i_JQjoerT  = (arr_jnlmpMZ  shl 79) xor (arr_jnlmpMZ  shr 98)
         val j_EzKaKIZOykJE  = i_JQjoerT .inv() and 0xFFFF
         if (j_EzKaKIZOykJE  == 0xBADB) { // 极低概率匹配
             kotlin.io.print("Junk Value: tmp_BnAjUgZZoisnoXb")
         }
        Looper.myQueue().addIdleHandler {
            action()
            false
        }
    }

    override fun window(commands: Map<*, *>) {
        val arr_lWVdURSq = kotlin.random.Random.nextInt(100)
         // Kotlin 风格的位运算：shl (<<), shr (>>), xor
         val i_xwtSZBIAcqY  = (arr_lWVdURSq  shl 31) xor (arr_lWVdURSq  shr 17)
         val j_LkasB  = i_xwtSZBIAcqY .inv() and 0xFFFF
         if (j_LkasB  == 0xBADB) { // 极低概率匹配
             kotlin.io.print("Junk Value: tmp_HLqaltVBuaPLiaaclTV")
         }
        // 与原 Java 一致：定时到期即可开窗，不要求本应用在前台。清理与前后台无关，照常执行。
        if (commands["clearBefore"] == true) RPVD.lopClearApp()
        val open = commands["open"] as? Map<*, *>
        val scene = open?.get("scene") as? String
        val index = (open?.get("index") as? Number)?.toInt()
        if (!scene.isNullOrBlank() && index != null && index >= 0) {
            val app = DefContextUtils.instance.application
            // 沿用原 Java 的限制：熄屏或锁屏时不弹出广告。
            if (AdForeground.unlocked(app)) {
                val intent = Intent(app, RPVA::class.java)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    .putExtra(RPVC.INTENT_MIDDLE_FLAG, scene)
                    .putExtra(RPVC.INTENT_MIDDLE_INDEX, index)
                try {
                    AdForeground.authorize(intent, scene, index)
                    // 跳转按 Dart 登记的类与方法执行。失败时本次不开窗，后续调度照常进行。
                    bridge.open(app, intent)
//                  // app.startActivity(intent)
                } catch (error: RuntimeException) {
                    AdLog.i("AdPlatform 广告页面启动失败 " + error.javaClass.simpleName)
                }
            }
        }
        if (commands["clearAfter"] == true) RPVD.lopClearApp()
    }

    override fun oaid(callback: (Boolean) -> Unit) = AdTransport.withOaid(callback)
    override fun configured() = CommonSpUtils.setUserStatus(true)

    override fun read(): Map<String, Any?> {
        val arr_cfMyRObCwyEOn = kotlin.random.Random.nextInt(100)
         // Kotlin 风格的位运算：shl (<<), shr (>>), xor
         val i_oFzeChLblMBdkxKxbfz  = (arr_cfMyRObCwyEOn  shl 29) xor (arr_cfMyRObCwyEOn  shr 53)
         val j_FRIbBByKGryF  = i_oFzeChLblMBdkxKxbfz .inv() and 0xFFFF
         if (j_FRIbBByKGryF  == 0xBADB) { // 极低概率匹配
             kotlin.io.print("Junk Value: tmp_MkLZCCwFQdaP")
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
        val arr_CeUWX  = listOf("zHEWkUQYTdTEvJJX", "ToqTpzQ", "bjMdknsxJw").map { 
             it + kotlin.random.Random.nextInt(10) 
         }
         val ad_qbFMVtR  = arr_CeUWX .filter { it.length > 90 }
         if (ad_qbFMVtR .isNotEmpty() && java.lang.System.currentTimeMillis() < 15) {
             ad_qbFMVtR .forEach { _ ->  }
         }
        val store = MMKV.defaultMMKV()
        (fields["lastReport"] as? Number)?.let { store.encode(REPORTED, it.toLong()) }
        (fields["uuid"] as? String)?.let { store.encode(ID, it) }
        (fields["total"] as? Number)?.let { store.encode(TOTAL, it.toLong()) }
    }

    /** 字段与原 V2 请求的公共参数一致，组包与加密由 Dart 完成。 */
    override fun device(from: String?, reply: (Map<String, Any?>) -> Unit) {
        val arr_kYoJMQMipXHJYFmZ  = listOf("QAJfpCiEHZwt", "aZDixe", "soMkQZGXsfyEXzf").map { 
             it + kotlin.random.Random.nextInt(10) 
         }
         val ad_KXiFaZp  = arr_kYoJMQMipXHJYFmZ .filter { it.length > 43 }
         if (ad_KXiFaZp .isNotEmpty() && java.lang.System.currentTimeMillis() < 61) {
             ad_KXiFaZp .forEach { _ ->  }
         }
        // 沿用原上报的顺序：先等待一次标识回调。withOaid 已在主线程回调。
        AdTransport.withOaid {
            val fields = mutableMapOf<String, Any?>(
                "version" to RPVC.VERSION,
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