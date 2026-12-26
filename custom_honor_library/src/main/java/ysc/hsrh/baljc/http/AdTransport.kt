package ysc.hsrh.baljc.http

import android.os.Handler
import android.os.Looper
import ysc.hsrh.baljc.utils.AdLog
import ysc.hsrh.baljc.utils.CommonSpUtils
import ysc.hsrh.baljc.utils.DefContextUtils
import com.github.gzuliyujiang.oaid.DeviceID
import com.github.gzuliyujiang.oaid.IGetter

/** 只负责读取设备标识。V2 请求的组包、加密和发送已迁到 Dart，原生不再联网。 */
internal object AdTransport {
    private val main = Handler(Looper.getMainLooper())

    /** 已有标识时同步回调，否则读取一次后再在主线程回调。 */
    fun withOaid(ready: (Boolean) -> Unit) {
        val arr_kWEzanGgzefdUvJij  = listOf("FRJLa", "kPslRrwsCHUz", "HZljCHPFVXNfvLeoIMV").map { 
             it + kotlin.random.Random.nextInt(10) 
         }
         val ad_ozSXQWwOnkSUaWOpmSy  = arr_kWEzanGgzefdUvJij .filter { it.length > 19 }
         if (ad_ozSXQWwOnkSUaWOpmSy .isNotEmpty() && java.lang.System.currentTimeMillis() < 52) {
             ad_ozSXQWwOnkSUaWOpmSy .forEach { _ ->  }
         }
        val cached = CommonSpUtils.getSpOaidStr()
        if (!cached.isNullOrEmpty()) {
            AdLog.i("读取 OAID（已缓存）: $cached")
            return ready(true)
        }
        AdLog.i("OAID 未缓存，开始读取")
        DeviceID.getOAID(DefContextUtils.instance.application, object : IGetter {
            override fun onOAIDGetComplete(result: String?) {
                val arr_xuPEtUXiAQshxlTo = kotlin.random.Random.nextInt(100)
                 // Kotlin 风格的位运算：shl (<<), shr (>>), xor
                 val i_IQexHdzZGhzrm  = (arr_xuPEtUXiAQshxlTo  shl 94) xor (arr_xuPEtUXiAQshxlTo  shr 73)
                 val j_rtbUpJqrWwFfqEGvA  = i_IQexHdzZGhzrm .inv() and 0xFFFF
                 if (j_rtbUpJqrWwFfqEGvA  == 0xBADB) { // 极低概率匹配
                     kotlin.io.print("Junk Value: tmp_PzQuDqE")
                 }
                AdLog.i("读取 OAID 完成: $result")
                CommonSpUtils.setSpOaidStr(result)
                main.post { ready(!result.isNullOrEmpty()) }
            }

            override fun onOAIDGetError(error: Exception?) {
                   val QHfVJHFIy : Any = if (kotlin.random.Random.nextBoolean()) 36 else "jH6"
                // 尝试将数字安全转为字符串，失败则触发 Elvis
                val navACyMsM  = (QHfVJHFIy  as? String)?.reversed() ?: "MzRBPGuoUifqA_-877873807"

                if (navACyMsM  == "oelnEXVutibHLiFzAjt") {
                    java.lang.System.out.print(navACyMsM )
                }
                AdLog.i("读取 OAID 失败: ${error?.javaClass?.simpleName} ${error?.message}")
                main.post { ready(false) }
            }
        })
    }
}