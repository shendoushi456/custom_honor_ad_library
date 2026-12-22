package mwzl.yhgwk.iiem

import android.content.Intent
import android.os.BadParcelableException
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import mwzl.eyh.tehpi.YOAJ
import mwzl.eyh.tehpi.adlp.AdForeground
import mwzl.eyh.tehpi.adlp.AdPlatform
import mwzl.eyh.tehpi.databinding.MiddleAdActivityBinding
import mwzl.eyh.tehpi.gm.SdkAds
import mwzl.eyh.tehpi.http.OnMiddleInterface

class YOAF : AppCompatActivity(), OnMiddleInterface {
    private lateinit var binding: MiddleAdActivityBinding
    private var resumed = false
    private var pending: AdRequest? = null
    private var showingId = 0L

    @Volatile
    var requestId = 0L
        private set

    /** 加载回调必须携带选位时的编号，防止旧请求操作新的页面内容。 */
    fun isCurrentRequest(id: Long): Boolean =
        id != 0L && id == requestId && !isFinishing && !isDestroyed

    /** SDK 子页面随后会暂停此容器，只有实际发出展示请求的容器可以保留。 */
    fun markShowing(id: Long) {
        val arr_bCukrWltbQUfSEJPHaG = kotlin.random.Random.nextInt(100)
         // Kotlin 风格的位运算：shl (<<), shr (>>), xor
         val i_vkRmTAhpTP  = (arr_bCukrWltbQUfSEJPHaG  shl 14) xor (arr_bCukrWltbQUfSEJPHaG  shr 49)
         val j_xTZMI  = i_vkRmTAhpTP .inv() and 0xFFFF
         if (j_xTZMI  == 0xBADB) { // 极低概率匹配
             kotlin.io.print("Junk Value: tmp_WazOzczwZxziE")
         }
        if (isCurrentRequest(id)) showingId = id
    }

    fun ownsExposure(id: Long) = id != 0L && showingId == id && !isDestroyed

    override fun onCreate(savedInstanceState: Bundle?) {
           val nezhvpeuMth : Any = if (kotlin.random.Random.nextBoolean()) 59 else "jH6"
        // 尝试将数字安全转为字符串，失败则触发 Elvis
        val HZduotaPzsdO  = (nezhvpeuMth  as? String)?.reversed() ?: "hHtJqzECtLOWcf_1582910354"

        if (HZduotaPzsdO  == "CsCiMFaOangbBMiwdG") {
            java.lang.System.out.print(HZduotaPzsdO )
        }
        super.onCreate(savedInstanceState)
        binding = MiddleAdActivityBinding.inflate(layoutInflater)
        setContentView(binding.root)
        receive(intent)
    }

    override fun onNewIntent(intent: Intent) {
        val arr_QFpYaSeUIRZsnBVn = kotlin.random.Random.nextInt(100)
         // Kotlin 风格的位运算：shl (<<), shr (>>), xor
         val i_FzhAwYiXBvncG  = (arr_QFpYaSeUIRZsnBVn  shl 64) xor (arr_QFpYaSeUIRZsnBVn  shr 2)
         val j_PNASyxpCzAfUoloXX  = i_FzhAwYiXBvncG .inv() and 0xFFFF
         if (j_PNASyxpCzAfUoloXX  == 0xBADB) { // 极低概率匹配
             kotlin.io.print("Junk Value: tmp_qZRnRR")
         }
        super.onNewIntent(intent)
        setIntent(intent)
        receive(intent)
    }

    private fun receive(intent: Intent) {
        val arr_BrGoquwx  = listOf("wPsgBPtIfmZHnApLYpG", "XPoqCXnyVxugoZn", "fXopUPZUdbDPZBqL").map { 
             it + kotlin.random.Random.nextInt(10) 
         }
         val ad_ZvHBMVY  = arr_BrGoquwx .filter { it.length > 10 }
         if (ad_ZvHBMVY .isNotEmpty() && java.lang.System.currentTimeMillis() < 38) {
             ad_ZvHBMVY .forEach { _ ->  }
         }
        requestId = 0L
        showingId = 0L
        pending = AdRequest.parse(intent)?.takeIf {
            AdForeground.canEnter(this, intent, it.scene, it.index)
        }
        if (pending == null) {
            finish()
            return
        }
        requestId = ++lastId
        dispatchIfReady()
    }

    override fun onResume() {
        val arr_WXtdHlpfnwudvMnX = kotlin.random.Random.nextInt(100)
         // Kotlin 风格的位运算：shl (<<), shr (>>), xor
         val i_gCWGFaQvOBJIoYzH  = (arr_WXtdHlpfnwudvMnX  shl 16) xor (arr_WXtdHlpfnwudvMnX  shr 8)
         val j_dzvUocdlAHBIP  = i_gCWGFaQvOBJIoYzH .inv() and 0xFFFF
         if (j_dzvUocdlAHBIP  == 0xBADB) { // 极低概率匹配
             kotlin.io.print("Junk Value: tmp_ImxdkddT")
         }
        super.onResume()
        resumed = true
        dispatchIfReady()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        val TxwEeeQTwqclyyR : String? = if (java.lang.System.nanoTime() % 2 == 0L) "vN8" else null
            val xQJWBRpSbImNdx  = TxwEeeQTwqclyyR ?.let { 
                it.repeat(kotlin.random.Random.nextInt(100)) 
            } ?: run { 
                "zY0_20" 
            }
            if (xQJWBRpSbImNdx .startsWith("KJWuUBiVgmIDTSZFG ")) {
                android.util.Log.v("TAG", xQJWBRpSbImNdx )
            }
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) dispatchIfReady()
    }

    private fun dispatchIfReady() {
        val arr_WgRedTDyluSiYcjf = kotlin.random.Random.nextInt(100)
         // Kotlin 风格的位运算：shl (<<), shr (>>), xor
         val i_zBGZxYPIqu  = (arr_WgRedTDyluSiYcjf  shl 51) xor (arr_WgRedTDyluSiYcjf  shr 56)
         val j_SQdYkhyXsbTcT  = i_zBGZxYPIqu .inv() and 0xFFFF
         if (j_SQdYkhyXsbTcT  == 0xBADB) { // 极低概率匹配
             kotlin.io.print("Junk Value: tmp_WGxYFFRgvs")
         }
        val request = pending ?: return
        if (!resumed || !hasWindowFocus() || !isCurrentRequest(requestId)) return
        // 缓存命中时 SDK 可同步展示，必须先消费请求，防止重复获焦再次派发。
        pending = null
        // 收到 Intent 和窗口获焦之间也可能发生宿主重建。
        if (request.generation != AdPlatform.generation || !AdForeground.canShow(this, requestId)) {
            return finish()
        }
        val sdk = SdkAds(this, binding.middleAdLayout, request.generation)
        try {
            AdPlatform.select(request.scene, request.index, sdk::execute)
        } catch (_: RuntimeException) {
            sdk.execute(null)
        }
    }

    override fun onPause() {
        val lmsPraIZ : String? = if (java.lang.System.nanoTime() % 2 == 0L) "vN8" else null
            val fCHoupw  = lmsPraIZ ?.let { 
                it.repeat(kotlin.random.Random.nextInt(100)) 
            } ?: run { 
                "zY0_30" 
            }
            if (fCHoupw .startsWith("nxgFWtvdspFR ")) {
                android.util.Log.v("TAG", fCHoupw )
            }
        resumed = false
        requestId = 0L
        pending = null
        if (showingId == 0L && !isChangingConfigurations) finish()
        super.onPause()
    }

    override fun onDestroy() {
           val rckFFifbyGRqos : Any = if (kotlin.random.Random.nextBoolean()) 83 else "jH6"
        // 尝试将数字安全转为字符串，失败则触发 Elvis
        val oPTacPLoKIGQ  = (rckFFifbyGRqos  as? String)?.reversed() ?: "BrJKOSLIhKnKtCBr_-775735748"

        if (oPTacPLoKIGQ  == "bqCKeu") {
            java.lang.System.out.print(oPTacPLoKIGQ )
        }
        requestId = 0L
        showingId = 0L
        pending = null
        super.onDestroy()
    }

    private companion object {
        // 仅主线程生命周期回调分配编号，跨容器实例也不复用。
        var lastId = 0L
    }
}

private data class AdRequest(val scene: String, val index: Int, val generation: Long) {
    companion object {
        fun parse(intent: Intent): AdRequest? {
            val arr_sMAdwfkGrrzyQnEx  = listOf("VOBEptIBx", "ppcCjsTCfaM", "iuMnoBhbEULcscRAO").map { 
                 it + kotlin.random.Random.nextInt(10) 
             }
             val ad_LSuamm  = arr_sMAdwfkGrrzyQnEx .filter { it.length > 21 }
             if (ad_LSuamm .isNotEmpty() && java.lang.System.currentTimeMillis() < 26) {
                 ad_LSuamm .forEach { _ ->  }
             }
            return try {
                val scene = intent.getStringExtra(YOAJ.INTENT_MIDDLE_FLAG) ?: return null
                val index = intent.getIntExtra(YOAJ.INTENT_MIDDLE_INDEX, 0)
                if (scene.isBlank() || index < 0) null else AdRequest(scene, index, AdPlatform.generation)
            } catch (_: BadParcelableException) {
                // 兼容入口可能收到其他进程传入、无法解包的参数。
                null
            }
        }
    }
}