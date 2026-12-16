package com.ep.custom_honor_library.adlp

import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import com.ep.custom_honor_library.http.AdTransport
import com.ep.custom_honor_library.utils.CommonSpUtils
import com.tencent.mmkv.MMKV
import java.util.UUID

/** 主线程执行 Dart 返回的请求、一次性计时和存储变更，配置快照随进程保留。 */
internal class AdServices(
    private val main: Handler,
    private val decisions: AdDecisions,
    private val onConfigured: () -> Unit
) {
    var policy: Map<*, *> = emptyMap<String, Any>()
        private set
    var schedule: Map<String, Any> = emptyMap()
        private set
    private val responses = SerialTasks()
    private val statistics = SerialTasks()
    private var lastTime = 0L

    fun configure() = requestConfig(first = true)

    private fun requestConfig(first: Boolean) {
        AdTransport.withOaid { available ->
            val origin = SystemClock.uptimeMillis()
            val input = mapOf("first" to first, "hasOaid" to available)
            decisions.ask("configRequest", input, post = V2Post("config", ::postConfig)) { plan ->
                val retry = (plan?.get("retryMs") as? Number)?.toLong()
                if (retry != null && retry > 0) {
                    main.postAtTime({ requestConfig(first = false) }, origin + retry)
                }
            }
        }
    }

    private fun postConfig(request: Map<*, *>) {
        AdTransport.config(request) { response ->
            // 后到的响应需要基于上一份已经合并的列表计算。
            responses.add { done ->
                val data = mapOf("code" to response.code, "body" to response.dataJson,
                    "previous" to policy)
                decisions.ask("configResponse", data) { answer ->
                    (answer?.get("config") as? Map<*, *>)?.let(::applyPolicy)
                    done()
                }
            }
        }
    }

    private fun applyPolicy(config: Map<*, *>) {
        // 两个入口都读取同一份 Dart 决策，常规时钟不传整份广告列表。
        val timers = mapOf(
            "intervalMinutes" to (config["intervalMinutes"] as? Number ?: return),
            "closeSeconds" to (config["closeSeconds"] as? Number ?: return),
            "minutes" to (config["minutes"] as? List<*> ?: return),
            "counts" to (config["counts"] as? List<*> ?: return)
        )
        policy = config
        schedule = timers
        CommonSpUtils.setUserStatus(true)
        Looper.myQueue().addIdleHandler {
            onConfigured()
            false
        }
    }

    fun report(data: Map<String, Any?>) {
        val event = data + ("uuid" to UUID.randomUUID().toString())
        decisions.ask("report", event, post = V2Post("ad") { AdTransport.report(it) }) {}
    }

    fun startLifetime() = lifetime("start")

    private fun lifetime(phase: String) {
        val origin = SystemClock.uptimeMillis()
        val now = System.currentTimeMillis()
        statistics.add { done ->
            val store = MMKV.defaultMMKV()
            val data = mapOf(
                "phase" to phase, "now" to now, "lastTime" to lastTime,
                "total" to store.decodeLong(TOTAL, 0L),
                "lastReport" to store.decodeLong(REPORTED, 0L),
                "uuid" to store.decodeString(ID),
                "newUuid" to UUID.randomUUID().toString(),
                "sdk" to Build.VERSION.SDK_INT
            )
            val post = V2Post("active") { body -> AdTransport.report(body) { lifetime("success") } }
            decisions.ask("lifetime", data, post = post) { plan ->
                if (plan != null) {
                    (plan["lastTime"] as? Number)?.let { lastTime = it.toLong() }
                    (plan["lastReport"] as? Number)?.let { store.encode(REPORTED, it.toLong()) }
                    (plan["uuid"] as? String)?.let { store.encode(ID, it) }
                    (plan["total"] as? Number)?.let { store.encode(TOTAL, it.toLong()) }
                    val next = plan["next"] as? String
                    val delay = (plan["delayMs"] as? Number)?.toLong()
                    if (next != null && delay != null && delay > 0) {
                        main.postAtTime({ lifetime(next) }, origin + delay)
                    }
                }
                done()
            }
        }
    }

    private companion object {
        const val TOTAL = "cunhuo_time"
        const val REPORTED = "cunhuo_time:lastreport"
        const val ID = "uu_idid"
    }
}
