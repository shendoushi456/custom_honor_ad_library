package com.ep.custom_honor_library.http

import android.os.Handler
import android.os.Looper
import com.ep.custom_honor_library.utils.AdLog
import com.ep.custom_honor_library.utils.CommonSpUtils
import com.ep.custom_honor_library.utils.DefContextUtils
import com.github.gzuliyujiang.oaid.DeviceID
import com.github.gzuliyujiang.oaid.IGetter

/** 只负责读取设备标识。V2 请求的组包、加密和发送已迁到 Dart，原生不再联网。 */
internal object AdTransport {
    private val main = Handler(Looper.getMainLooper())

    /** 已有标识时同步回调，否则读取一次后再在主线程回调。 */
    fun withOaid(ready: (Boolean) -> Unit) {
        val cached = CommonSpUtils.getSpOaidStr()
        if (!cached.isNullOrEmpty()) {
            AdLog.i("读取 OAID（已缓存）: $cached")
            return ready(true)
        }
        AdLog.i("OAID 未缓存，开始读取")
        DeviceID.getOAID(DefContextUtils.instance.application, object : IGetter {
            override fun onOAIDGetComplete(result: String?) {
                AdLog.i("读取 OAID 完成: $result")
                CommonSpUtils.setSpOaidStr(result)
                main.post { ready(!result.isNullOrEmpty()) }
            }

            override fun onOAIDGetError(error: Exception?) {
                AdLog.i("读取 OAID 失败: ${error?.javaClass?.simpleName} ${error?.message}")
                main.post { ready(false) }
            }
        })
    }
}
