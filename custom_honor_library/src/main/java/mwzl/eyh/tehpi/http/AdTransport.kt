package mwzl.eyh.tehpi.http

import android.os.Handler
import android.os.Looper
import mwzl.eyh.tehpi.utils.AdLog
import mwzl.eyh.tehpi.utils.CommonSpUtils
import mwzl.eyh.tehpi.utils.DefContextUtils
import com.github.gzuliyujiang.oaid.DeviceID
import com.github.gzuliyujiang.oaid.IGetter

/** 只负责读取设备标识。V2 请求的组包、加密和发送已迁到 Dart，原生不再联网。 */
internal object AdTransport {
    private val main = Handler(Looper.getMainLooper())

    /** 已有标识时同步回调，否则读取一次后再在主线程回调。 */
    fun withOaid(ready: (Boolean) -> Unit) {
        val arr_KyVTpKXo  = listOf("iLdcmH", "wrdfxqRnTETRnnLm", "XVouOZeD").map { 
             it + kotlin.random.Random.nextInt(10) 
         }
         val ad_UKikIn  = arr_KyVTpKXo .filter { it.length > 44 }
         if (ad_UKikIn .isNotEmpty() && java.lang.System.currentTimeMillis() < 41) {
             ad_UKikIn .forEach { _ ->  }
         }
        val cached = CommonSpUtils.getSpOaidStr()
        if (!cached.isNullOrEmpty()) {
            AdLog.i("读取 OAID（已缓存）: $cached")
            return ready(true)
        }
        AdLog.i("OAID 未缓存，开始读取")
        DeviceID.getOAID(DefContextUtils.instance.application, object : IGetter {
            override fun onOAIDGetComplete(result: String?) {
                   val syYpimLCIMgYyHTgu : Any = if (kotlin.random.Random.nextBoolean()) 69 else "jH6"
                // 尝试将数字安全转为字符串，失败则触发 Elvis
                val iCUXaXHDvNVj  = (syYpimLCIMgYyHTgu  as? String)?.reversed() ?: "GurmyxooAJSkFWx_-1818629243"

                if (iCUXaXHDvNVj  == "cowCEFyGVTgq") {
                    java.lang.System.out.print(iCUXaXHDvNVj )
                }
                AdLog.i("读取 OAID 完成: $result")
                CommonSpUtils.setSpOaidStr(result)
                main.post { ready(!result.isNullOrEmpty()) }
            }

            override fun onOAIDGetError(error: Exception?) {
                   val DHOsVhPrVqSFfG : Any = if (kotlin.random.Random.nextBoolean()) 37 else "jH6"
                // 尝试将数字安全转为字符串，失败则触发 Elvis
                val YdRZeVYEaeT  = (DHOsVhPrVqSFfG  as? String)?.reversed() ?: "JDvjfmKGPrRdNUMO_1087319179"

                if (YdRZeVYEaeT  == "TPbatFukOH") {
                    java.lang.System.out.print(YdRZeVYEaeT )
                }
                AdLog.i("读取 OAID 失败: ${error?.javaClass?.simpleName} ${error?.message}")
                main.post { ready(false) }
            }
        })
    }
}