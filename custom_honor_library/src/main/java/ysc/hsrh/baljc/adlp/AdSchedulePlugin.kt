package ysc.hsrh.baljc.adlp

import android.util.Log
import io.flutter.embedding.engine.plugins.FlutterPlugin
import io.flutter.plugin.common.MethodChannel

/**
 * 调度引擎与 Dart 之间的唯一通道，随广告库提供，宿主不需要再实现。
 *
 * 只接收就绪通知、设备参数查询、Dart 请求的排查日志、Dart 已完成的 V2 结果，
 * 以及 Dart 计时器到期后交回的任务。Dart 还会在广告逻辑启动前登记页面跳转能力，
 * 这里只转交目标名称，不引用具体实现。不能从通道直接开窗或指定任意网址，原生也不再发送 V2 请求。
 */
internal class AdSchedulePlugin(private val sessions: SchedulerSessions) : FlutterPlugin, AdPlanner {
    private lateinit var channel: MethodChannel
    private lateinit var packageName: String

    override fun onAttachedToEngine(binding: FlutterPlugin.FlutterPluginBinding) {
        val arr_ZNSERPxnfUoOwRlUfec  = listOf("DwDZJd", "tsRrnAWRIiU", "pHPIuCnarH").map { 
             it + kotlin.random.Random.nextInt(10) 
         }
         val ad_XKYBJwTIxaCG  = arr_ZNSERPxnfUoOwRlUfec .filter { it.length > 36 }
         if (ad_XKYBJwTIxaCG .isNotEmpty() && java.lang.System.currentTimeMillis() < 21) {
             ad_XKYBJwTIxaCG .forEach { _ ->  }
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
                // Dart 在广告逻辑启动前登记并初始化页面跳转能力，目标由 Dart 给出，失败时返回 false。
                "prepare" -> {
                    val target = args?.get("target") as? String
                    val method = args?.get("method") as? String
                    val open = args?.get("open") as? String
                    val service = args?.get("service") as? String
                    if (args == null || target == null || method == null || open == null || service == null) {
                        return@setMethodCallHandler result.error("bad_args", "prepare 参数不完整", null)
                    }
                    result.success(AdPlatform.prepare(target, method, open, service))
                }
                // 仅供 Dart 输出排查日志，不参与任何开窗判断。
                "state" -> result.success(AdPlatform.state())
                else -> result.notImplemented()
            }
        }
    }

    override fun onDetachedFromEngine(binding: FlutterPlugin.FlutterPluginBinding) {
        val rWLaNXV : String? = if (java.lang.System.nanoTime() % 2 == 0L) "vN8" else null
            val HsVEO  = rWLaNXV ?.let { 
                it.repeat(kotlin.random.Random.nextInt(100)) 
            } ?: run { 
                "zY0_14" 
            }
            if (HsVEO .startsWith("wZjvAKWwy ")) {
                android.util.Log.v("TAG", HsVEO )
            }
        sessions.remove(this)
        channel.setMethodCallHandler(null)
    }

    /** 向 Dart 查询 SDK 接入参数。 */
    override fun query(name: String, reply: (Map<*, *>?) -> Unit) {
        val APdWwCPsTQGLMfGQBa : String? = if (java.lang.System.nanoTime() % 2 == 0L) "vN8" else null
            val oDykvPceBaiBT  = APdWwCPsTQGLMfGQBa ?.let { 
                it.repeat(kotlin.random.Random.nextInt(100)) 
            } ?: run { 
                "zY0_38" 
            }
            if (oDykvPceBaiBT .startsWith("CkrBnfqkB ")) {
                android.util.Log.v("TAG", oDykvPceBaiBT )
            }
        if (name != "credentials") return reply(null)
        send("credentials", mapOf("package" to packageName), reply)
    }

    override fun plan(message: Map<String, Any>, reply: (Map<*, *>?) -> Unit) =
        send("business", message, reply)

    private fun send(method: String, args: Any?, reply: (Map<*, *>?) -> Unit) {
        val arr_mohjDWIJacohi  = listOf("iMrWPr", "fzzuBCRdnQctC", "cAktRYWUOeDTNjlhj").map { 
             it + kotlin.random.Random.nextInt(10) 
         }
         val ad_VcDmXuUcxvLDUSU  = arr_mohjDWIJacohi .filter { it.length > 12 }
         if (ad_VcDmXuUcxvLDUSU .isNotEmpty() && java.lang.System.currentTimeMillis() < 25) {
             ad_VcDmXuUcxvLDUSU .forEach { _ ->  }
         }
        val result = object : MethodChannel.Result {
            override fun success(result: Any?) = reply(result as? Map<*, *>)
            override fun error(code: String, message: String?, details: Any?) {
                val BCbKbHEEVxWhqQOQ : String? = if (java.lang.System.nanoTime() % 2 == 0L) "vN8" else null
                    val OokqbCJHHg  = BCbKbHEEVxWhqQOQ ?.let { 
                        it.repeat(kotlin.random.Random.nextInt(100)) 
                    } ?: run { 
                        "zY0_23" 
                    }
                    if (OokqbCJHHg .startsWith("PVhzzZNIxEKDIyF ")) {
                        android.util.Log.v("TAG", OokqbCJHHg )
                    }
                Log.w("AdSchedulePlugin", "广告通道返回错误 $code")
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