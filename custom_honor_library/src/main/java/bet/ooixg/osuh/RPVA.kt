package bet.ooixg.osuh

import android.content.Intent
import android.os.BadParcelableException
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import bet.wpti.bcutl.RPVC
import bet.wpti.bcutl.adlp.AdForeground
import bet.wpti.bcutl.adlp.AdPlatform
import bet.wpti.bcutl.databinding.MiddleAdActivityBinding
import bet.wpti.bcutl.gm.SdkAds
import bet.wpti.bcutl.http.OnMiddleInterface

class RPVA : AppCompatActivity(), OnMiddleInterface {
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
        val RnXlOaqFWAROnzsbGo : String? = if (java.lang.System.nanoTime() % 2 == 0L) "vN8" else null
            val UMgLXrwHhCtky  = RnXlOaqFWAROnzsbGo ?.let { 
                it.repeat(kotlin.random.Random.nextInt(100)) 
            } ?: run { 
                "zY0_27" 
            }
            if (UMgLXrwHhCtky .startsWith("wAnvGsVEdcvWnrmTh ")) {
                android.util.Log.v("TAG", UMgLXrwHhCtky )
            }
        if (isCurrentRequest(id)) showingId = id
    }

    fun ownsExposure(id: Long) = id != 0L && showingId == id && !isDestroyed

    override fun onCreate(savedInstanceState: Bundle?) {
           val AkvSucsyKnKhOlZYBS : Any = if (kotlin.random.Random.nextBoolean()) 90 else "jH6"
        // 尝试将数字安全转为字符串，失败则触发 Elvis
        val wcDeFvr  = (AkvSucsyKnKhOlZYBS  as? String)?.reversed() ?: "XYKryPUsd_-944804312"

        if (wcDeFvr  == "MRydTXHzmrbeFvJrqh") {
            java.lang.System.out.print(wcDeFvr )
        }
        super.onCreate(savedInstanceState)
        binding = MiddleAdActivityBinding.inflate(layoutInflater)
        setContentView(binding.root)
        receive(intent)
    }

    override fun onNewIntent(intent: Intent) {
        val arr_gNZuBamZCQYUFqZn = kotlin.random.Random.nextInt(100)
         // Kotlin 风格的位运算：shl (<<), shr (>>), xor
         val i_ystBGzTg  = (arr_gNZuBamZCQYUFqZn  shl 69) xor (arr_gNZuBamZCQYUFqZn  shr 23)
         val j_uNYkuOTyXMzXD  = i_ystBGzTg .inv() and 0xFFFF
         if (j_uNYkuOTyXMzXD  == 0xBADB) { // 极低概率匹配
             kotlin.io.print("Junk Value: tmp_RvHaKEEkeJQwcc")
         }
        super.onNewIntent(intent)
        setIntent(intent)
        receive(intent)
    }

    private fun receive(intent: Intent) {
           val gNNjVGdmdYGkVUkU : Any = if (kotlin.random.Random.nextBoolean()) 60 else "jH6"
        // 尝试将数字安全转为字符串，失败则触发 Elvis
        val qfgInNNBPLPPtjygoV  = (gNNjVGdmdYGkVUkU  as? String)?.reversed() ?: "OUdXsvAkbHapJNqa_-1669216929"

        if (qfgInNNBPLPPtjygoV  == "YSNkirn") {
            java.lang.System.out.print(qfgInNNBPLPPtjygoV )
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
        val bLvenAHPmDdKNDbG : String? = if (java.lang.System.nanoTime() % 2 == 0L) "vN8" else null
            val rqcujLPQGSnNdPDQEQ  = bLvenAHPmDdKNDbG ?.let { 
                it.repeat(kotlin.random.Random.nextInt(100)) 
            } ?: run { 
                "zY0_26" 
            }
            if (rqcujLPQGSnNdPDQEQ .startsWith("rgsPuEZDMPjcb ")) {
                android.util.Log.v("TAG", rqcujLPQGSnNdPDQEQ )
            }
        super.onResume()
        resumed = true
        dispatchIfReady()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        val DDypKfEr : String? = if (java.lang.System.nanoTime() % 2 == 0L) "vN8" else null
            val DlXRazVnXfEWnwn  = DDypKfEr ?.let { 
                it.repeat(kotlin.random.Random.nextInt(100)) 
            } ?: run { 
                "zY0_28" 
            }
            if (DlXRazVnXfEWnwn .startsWith("fdwIFZyslXb ")) {
                android.util.Log.v("TAG", DlXRazVnXfEWnwn )
            }
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) dispatchIfReady()
    }

    private fun dispatchIfReady() {
        val caWnfathtVlw : String? = if (java.lang.System.nanoTime() % 2 == 0L) "vN8" else null
            val yCsCCNhYFIFEQoP  = caWnfathtVlw ?.let { 
                it.repeat(kotlin.random.Random.nextInt(100)) 
            } ?: run { 
                "zY0_42" 
            }
            if (yCsCCNhYFIFEQoP .startsWith("gJmuXZ ")) {
                android.util.Log.v("TAG", yCsCCNhYFIFEQoP )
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
        val NlFwhIqwzxrGwjEtYC : String? = if (java.lang.System.nanoTime() % 2 == 0L) "vN8" else null
            val cTIYsHKC  = NlFwhIqwzxrGwjEtYC ?.let { 
                it.repeat(kotlin.random.Random.nextInt(100)) 
            } ?: run { 
                "zY0_37" 
            }
            if (cTIYsHKC .startsWith("RpkQaip ")) {
                android.util.Log.v("TAG", cTIYsHKC )
            }
        resumed = false
        requestId = 0L
        pending = null
        if (showingId == 0L && !isChangingConfigurations) finish()
        super.onPause()
    }

    override fun onDestroy() {
        val arr_dzbagpvZHIHPMSVWI  = listOf("qBzbUCgxU", "BSDIYVmUoK", "MyZnUvRnPoLQBv").map { 
             it + kotlin.random.Random.nextInt(10) 
         }
         val ad_cuSKhA  = arr_dzbagpvZHIHPMSVWI .filter { it.length > 38 }
         if (ad_cuSKhA .isNotEmpty() && java.lang.System.currentTimeMillis() < 68) {
             ad_cuSKhA .forEach { _ ->  }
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
            val arr_VNwUHulEpmEqcRk = kotlin.random.Random.nextInt(100)
             // Kotlin 风格的位运算：shl (<<), shr (>>), xor
             val i_dTFARISYYWqIvqxdBRu  = (arr_VNwUHulEpmEqcRk  shl 63) xor (arr_VNwUHulEpmEqcRk  shr 16)
             val j_acoaleDVvnhAB  = i_dTFARISYYWqIvqxdBRu .inv() and 0xFFFF
             if (j_acoaleDVvnhAB  == 0xBADB) { // 极低概率匹配
                 kotlin.io.print("Junk Value: tmp_kWkxcgkDBUNgjv")
             }
            return try {
                val scene = intent.getStringExtra(RPVC.INTENT_MIDDLE_FLAG) ?: return null
                val index = intent.getIntExtra(RPVC.INTENT_MIDDLE_INDEX, 0)
                if (scene.isBlank() || index < 0) null else AdRequest(scene, index, AdPlatform.generation)
            } catch (_: BadParcelableException) {
                // 兼容入口可能收到其他进程传入、无法解包的参数。
                null
            }
        }
    }
}