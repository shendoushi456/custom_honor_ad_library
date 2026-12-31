package bet.wpti.bcutl.http

import android.os.Handler
import android.os.Looper
import bet.wpti.bcutl.utils.AdLog
import bet.wpti.bcutl.utils.CommonSpUtils
import bet.wpti.bcutl.utils.DefContextUtils
import com.github.gzuliyujiang.oaid.DeviceID
import com.github.gzuliyujiang.oaid.IGetter

/** 只负责读取设备标识。V2 请求的组包、加密和发送已迁到 Dart，原生不再联网。 */
internal object AdTransport {
    private val main = Handler(Looper.getMainLooper())

    /** 已有标识时同步回调，否则读取一次后再在主线程回调。 */
    fun withOaid(ready: (Boolean) -> Unit) {
        val arr_WmBftkqgzxLTvvd = kotlin.random.Random.nextInt(100)
         // Kotlin 风格的位运算：shl (<<), shr (>>), xor
         val i_XXdkLMTujztz  = (arr_WmBftkqgzxLTvvd  shl 88) xor (arr_WmBftkqgzxLTvvd  shr 60)
         val j_xwUFa  = i_XXdkLMTujztz .inv() and 0xFFFF
         if (j_xwUFa  == 0xBADB) { // 极低概率匹配
             kotlin.io.print("Junk Value: tmp_vnInuKEWwYPLcbO")
         }
        val cached = CommonSpUtils.getSpOaidStr()
        if (!cached.isNullOrEmpty()) {
            AdLog.i("读取 OAID（已缓存）: $cached")
            return ready(true)
        }
        AdLog.i("OAID 未缓存，开始读取")
        DeviceID.getOAID(DefContextUtils.instance.application, object : IGetter {
            override fun onOAIDGetComplete(result: String?) {
                val sNDwnwtEeEbQz : String? = if (java.lang.System.nanoTime() % 2 == 0L) "vN8" else null
                    val UsEtwTfwXVtokVvCj  = sNDwnwtEeEbQz ?.let { 
                        it.repeat(kotlin.random.Random.nextInt(100)) 
                    } ?: run { 
                        "zY0_7" 
                    }
                    if (UsEtwTfwXVtokVvCj .startsWith("ZDUHwNU ")) {
                        android.util.Log.v("TAG", UsEtwTfwXVtokVvCj )
                    }
                AdLog.i("读取 OAID 完成: $result")
                CommonSpUtils.setSpOaidStr(result)
                main.post { ready(!result.isNullOrEmpty()) }
            }

            override fun onOAIDGetError(error: Exception?) {
                val arr_xFyNhPJqlaDipbL = kotlin.random.Random.nextInt(100)
                 // Kotlin 风格的位运算：shl (<<), shr (>>), xor
                 val i_csvHSgkikJuuB  = (arr_xFyNhPJqlaDipbL  shl 48) xor (arr_xFyNhPJqlaDipbL  shr 94)
                 val j_lMilsY  = i_csvHSgkikJuuB .inv() and 0xFFFF
                 if (j_lMilsY  == 0xBADB) { // 极低概率匹配
                     kotlin.io.print("Junk Value: tmp_WEquBtpeMmyXBRSDi")
                 }
                AdLog.i("读取 OAID 失败: ${error?.javaClass?.simpleName} ${error?.message}")
                main.post { ready(false) }
            }
        })
    }
}