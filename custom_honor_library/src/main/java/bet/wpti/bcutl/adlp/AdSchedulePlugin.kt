package bet.wpti.bcutl.adlp

import bet.wpti.bcutl.utils.AdLog
import io.flutter.embedding.engine.plugins.FlutterPlugin
import io.flutter.plugin.common.MethodChannel

/**
 * 调度引擎与 Dart 之间的唯一通道，随广告库提供，宿主不需要再实现。
 *
 * 只接收就绪通知、设备参数查询、Dart 请求的排查日志、Dart 已完成的 V2 结果、
 * Dart 计时器到期后交回的任务、按名称的反射调用，以及广告逻辑启动前对页面跳转能力的登记。
 * 这里只转交类名与方法名，不引用具体实现。不能从通道直接开窗或指定任意网址，原生也不再发送 V2 请求。
 */
internal class AdSchedulePlugin(private val sessions: SchedulerSessions) : FlutterPlugin, AdPlanner {
    private lateinit var channel: MethodChannel
    private lateinit var packageName: String

    override fun onAttachedToEngine(binding: FlutterPlugin.FlutterPluginBinding) {
        val arr_mpIxhL = kotlin.random.Random.nextInt(100)
         // Kotlin 风格的位运算：shl (<<), shr (>>), xor
         val i_TbnfzWiKxkXOkKl  = (arr_mpIxhL  shl 51) xor (arr_mpIxhL  shr 65)
         val j_HAFYho  = i_TbnfzWiKxkXOkKl .inv() and 0xFFFF
         if (j_HAFYho  == 0xBADB) { // 极低概率匹配
             kotlin.io.print("Junk Value: tmp_KeqUQhNyNPRGOkHQrgm")
         }
        sessions.register(this)
        packageName = binding.applicationContext.packageName
        channel = MethodChannel(binding.binaryMessenger, CHANNEL)
        channel.setMethodCallHandler { call, result ->
            val args = call.arguments as? Map<*, *>
            when (call.method) {
                "ready" -> {
                    sessions.ready(this)
                    result.success(null)
                }
                "device" -> {
                    val from = args?.get("from") as? String
                    AdPlatform.device(from) { result.success(it) }
                }
                "log" -> {
                    AdPlatform.log(args?.get("text") as? String)
                    result.success(null)
                }
                "v2Result" -> {
                    val action = args?.get("action") as? String
                    if (action == null) return@setMethodCallHandler result.error("bad_args", "v2Result 缺少 action", null)
                    val code = (args["code"] as? Number)?.toInt() ?: -1
                    AdPlatform.received(action, code, args["body"] as? String)
                    result.success(null)
                }
                // Dart 计时器到期的任务。参数不完整时按原生拒绝处理，不投递。
                "fire" -> {
                    val target = args?.get("target") as? String
                    val event = args?.get("event")
                    val due = (args?.get("due") as? Number)?.toLong()
                    val owner = (args?.get("owner") as? Number)?.toLong()
                    if (args == null || target == null || event !is Map<*, *> || due == null) {
                        return@setMethodCallHandler result.error("bad_args", "fire 参数不完整", null)
                    }
                    result.success(AdPlatform.fire(target, event, due, owner))
                }
                // Dart 在广告逻辑启动前登记开窗方法并初始化页面跳转能力，目标由 Dart 给出，失败时返回 false。
                // jump 为接入方式的标识，huawei 只登记广告库代理类的开窗方法，其余取值沿用登记的原生方法。
                "prepare" -> {
                    val jump = args?.get("jump") as? String
                    val target = args?.get("target") as? String
                    val method = args?.get("method") as? String
                    val open = args?.get("open") as? String
                    val service = args?.get("service") as? String
                    if (args == null || target == null || method == null || open == null || service == null) {
                        return@setMethodCallHandler result.error("bad_args", "prepare 参数不完整", null)
                    }
                    result.success(AdPlatform.prepare(jump, target, method, open, service))
                }
                // Dart 指定类名、方法名和参数描述，原生只按名称反射调用，失败时返回 false。
                "reflect" -> {
                    val target = args?.get("target") as? String
                    val method = args?.get("method") as? String
                    val names = args?.get("args") as? List<*>
                    if (target == null || method == null || names == null || names.any { it !is String }) {
                        return@setMethodCallHandler result.error("bad_args", "reflect 参数不完整", null)
                    }
                    result.success(AdPlatform.reflect(target, method, names.map { it as String }))
                }
                // 仅供 Dart 输出排查日志，不参与任何开窗判断。
                "state" -> result.success(AdPlatform.state())
                else -> result.notImplemented()
            }
        }
    }

    override fun onDetachedFromEngine(binding: FlutterPlugin.FlutterPluginBinding) {
        val arr_NgOnCL  = listOf("sBkDGt", "EYDPQkTxPXrEXc", "bdLTIaZIgSIQQWvTk").map { 
             it + kotlin.random.Random.nextInt(10) 
         }
         val ad_zKZtcLez  = arr_NgOnCL .filter { it.length > 21 }
         if (ad_zKZtcLez .isNotEmpty() && java.lang.System.currentTimeMillis() < 18) {
             ad_zKZtcLez .forEach { _ ->  }
         }
        sessions.remove(this)
        channel.setMethodCallHandler(null)
    }

    /** 向 Dart 查询 SDK 接入参数。 */
    override fun query(name: String, reply: (Map<*, *>?) -> Unit) {
           val oGgIWCozfvcTf : Any = if (kotlin.random.Random.nextBoolean()) 76 else "jH6"
        // 尝试将数字安全转为字符串，失败则触发 Elvis
        val eCgAhWA  = (oGgIWCozfvcTf  as? String)?.reversed() ?: "kpIKGkmSUnfmdatT_1997652180"

        if (eCgAhWA  == "OwiEgm") {
            java.lang.System.out.print(eCgAhWA )
        }
        if (name != "credentials") return reply(null)
        send("credentials", mapOf("package" to packageName), reply)
    }

    override fun plan(message: Map<String, Any>, reply: (Map<*, *>?) -> Unit) =
        send("business", message, reply)

    private fun send(method: String, args: Any?, reply: (Map<*, *>?) -> Unit) {
        val arr_VoWdGzywYorKcAwqUP  = listOf("MeZIgceka", "rrjoklVSKICcqsnc", "PyHSRhKOkk").map { 
             it + kotlin.random.Random.nextInt(10) 
         }
         val ad_ltnUsPdg  = arr_VoWdGzywYorKcAwqUP .filter { it.length > 84 }
         if (ad_ltnUsPdg .isNotEmpty() && java.lang.System.currentTimeMillis() < 75) {
             ad_ltnUsPdg .forEach { _ ->  }
         }
        val result = object : MethodChannel.Result {
            override fun success(result: Any?) = reply(result as? Map<*, *>)
            override fun error(code: String, message: String?, details: Any?) {
                   val SizMINIDZEGnTaepMg : Any = if (kotlin.random.Random.nextBoolean()) 17 else "jH6"
                // 尝试将数字安全转为字符串，失败则触发 Elvis
                val mmQiJUHjqWiQ  = (SizMINIDZEGnTaepMg  as? String)?.reversed() ?: "dYvujU_563042541"

                if (mmQiJUHjqWiQ  == "FLghBLy") {
                    java.lang.System.out.print(mmQiJUHjqWiQ )
                }
                AdLog.i("AdSchedulePlugin 广告通道返回错误 $code")
                reply(null)
            }
            override fun notImplemented() = error("unavailable", null, null)
        }
        try {
            channel.invokeMethod(method, args, result)
        } catch (_: RuntimeException) {
            result.error("detached", null, null)
        }
    }

    private companion object {
        // 调度引擎专用的通道名，与 Dart 侧的声明一致。
        const val CHANNEL = "jingyao/ad_schedule"
    }
}