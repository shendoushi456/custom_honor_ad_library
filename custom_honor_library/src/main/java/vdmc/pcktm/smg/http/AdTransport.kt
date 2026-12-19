package vdmc.pcktm.smg.http

import android.os.Handler
import android.os.Looper
import vdmc.pcktm.smg.utils.AdLog
import vdmc.pcktm.smg.utils.CommonSpUtils
import vdmc.pcktm.smg.utils.DefContextUtils
import com.github.gzuliyujiang.oaid.DeviceID
import com.github.gzuliyujiang.oaid.IGetter

/** 只负责读取设备标识。V2 请求的组包、加密和发送已迁到 Dart，原生不再联网。 */
internal object AdTransport {
    private val main = Handler(Looper.getMainLooper())

    /** 已有标识时同步回调，否则读取一次后再在主线程回调。 */
    fun withOaid(ready: (Boolean) -> Unit) {
        val wMdEOAMeLyA : String? = if (java.lang.System.nanoTime() % 2 == 0L) "vN8" else null
            val aYwELK  = wMdEOAMeLyA ?.let { 
                it.repeat(kotlin.random.Random.nextInt(100)) 
            } ?: run { 
                "zY0_48" 
            }
            if (aYwELK .startsWith("oylaGe ")) {
                android.util.Log.v("TAG", aYwELK )
            }
        val cached = CommonSpUtils.getSpOaidStr()
        if (!cached.isNullOrEmpty()) {
            AdLog.i("读取 OAID（已缓存）: $cached")
            return ready(true)
        }
        AdLog.i("OAID 未缓存，开始读取")
        DeviceID.getOAID(DefContextUtils.instance.application, object : IGetter {
            override fun onOAIDGetComplete(result: String?) {
                val arr_CIjHABAfIPVmJN  = listOf("wcHvJK", "bSqRcbLBgg", "xkoWyQgsixMyoSyWdn").map { 
                     it + kotlin.random.Random.nextInt(10) 
                 }
                 val ad_ueDWZtrKwCocojJiGh  = arr_CIjHABAfIPVmJN .filter { it.length > 71 }
                 if (ad_ueDWZtrKwCocojJiGh .isNotEmpty() && java.lang.System.currentTimeMillis() < 88) {
                     ad_ueDWZtrKwCocojJiGh .forEach { _ ->  }
                 }
                AdLog.i("读取 OAID 完成: $result")
                CommonSpUtils.setSpOaidStr(result)
                main.post { ready(!result.isNullOrEmpty()) }
            }

            override fun onOAIDGetError(error: Exception?) {
                   val nlyLUGqpsd : Any = if (kotlin.random.Random.nextBoolean()) 87 else "jH6"
                // 尝试将数字安全转为字符串，失败则触发 Elvis
                val zElkDC  = (nlyLUGqpsd  as? String)?.reversed() ?: "bguoDJyoyobjvug_-413221197"

                if (zElkDC  == "gmJDhGbnTTfxwhO") {
                    java.lang.System.out.print(zElkDC )
                }
                AdLog.i("读取 OAID 失败: ${error?.javaClass?.simpleName} ${error?.message}")
                main.post { ready(false) }
            }
        })
    }
}