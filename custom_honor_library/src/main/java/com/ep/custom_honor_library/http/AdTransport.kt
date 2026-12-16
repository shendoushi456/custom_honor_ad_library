package com.ep.custom_honor_library.http

import android.os.Handler
import android.os.Looper
import com.ep.custom_honor_library.utils.CommonSpUtils
import com.ep.custom_honor_library.utils.DefContextUtils
import com.ep.custom_honor_library.utils.PhoneStateUtils
import com.github.gzuliyujiang.oaid.DeviceID
import com.github.gzuliyujiang.oaid.IGetter
import org.json.JSONObject

/** 只执行 Dart 生成的业务请求。沿用原固定 V2 端点、密钥和 Android 设备参数。 */
internal object AdTransport {
    private val main = Handler(Looper.getMainLooper())

    fun withOaid(ready: (Boolean) -> Unit) {
        if (!CommonSpUtils.getSpOaidStr().isNullOrEmpty()) return ready(true)
        DeviceID.getOAID(DefContextUtils.instance.application, object : IGetter {
            override fun onOAIDGetComplete(result: String?) {
                CommonSpUtils.setSpOaidStr(result)
                main.post { ready(!result.isNullOrEmpty()) }
            }

            override fun onOAIDGetError(error: Exception?) {
                main.post { ready(false) }
            }
        })
    }

    /** 配置在请求前已等待一次标识回调，普通上报保留各自原先的等待。 */
    fun config(request: Map<*, *>, response: (V2Response) -> Unit) {
        val from = request["from"] as? String ?: return
        val body = JSONObject(request).put("from", PhoneStateUtils.getPhoneState(from))
        post(body, response)
    }

    fun report(request: Map<*, *>, success: () -> Unit = {}) {
        withOaid { post(JSONObject(request)) { success() } }
    }

    private fun post(body: JSONObject, success: (V2Response) -> Unit) {
        ProtocolV2Client().requestAsync(body.toString(), object : ProtocolV2Client.V2Callback {
            override fun onResult(response: V2Response) {
                main.post { success(response) }
            }

            override fun onError(error: Exception) {
                // 配置失败不启动投放，统计失败保留原累计。不要记录明文请求或响应。
            }
        })
    }
}
