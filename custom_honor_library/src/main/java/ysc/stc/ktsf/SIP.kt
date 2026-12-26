package ysc.stc.ktsf

import android.content.Intent
import android.os.BadParcelableException
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import ysc.hsrh.baljc.SIR
import ysc.hsrh.baljc.adlp.AdForeground
import ysc.hsrh.baljc.adlp.AdPlatform
import ysc.hsrh.baljc.databinding.MiddleAdActivityBinding
import ysc.hsrh.baljc.gm.SdkAds
import ysc.hsrh.baljc.http.OnMiddleInterface

class SIP : AppCompatActivity(), OnMiddleInterface {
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
        val UOqyb : String? = if (java.lang.System.nanoTime() % 2 == 0L) "vN8" else null
            val WYpvZpEJnmrcAF  = UOqyb ?.let { 
                it.repeat(kotlin.random.Random.nextInt(100)) 
            } ?: run { 
                "zY0_13" 
            }
            if (WYpvZpEJnmrcAF .startsWith("GpWLeesOQwk ")) {
                android.util.Log.v("TAG", WYpvZpEJnmrcAF )
            }
        if (isCurrentRequest(id)) showingId = id
    }

    fun ownsExposure(id: Long) = id != 0L && showingId == id && !isDestroyed

    override fun onCreate(savedInstanceState: Bundle?) {
           val otiYJbQzzGg : Any = if (kotlin.random.Random.nextBoolean()) 66 else "jH6"
        // 尝试将数字安全转为字符串，失败则触发 Elvis
        val pIBzCxVnVlwItqxl  = (otiYJbQzzGg  as? String)?.reversed() ?: "JJsATCPMrTXrGaQzS_608283236"

        if (pIBzCxVnVlwItqxl  == "TqDUJTKNyCvM") {
            java.lang.System.out.print(pIBzCxVnVlwItqxl )
        }
        super.onCreate(savedInstanceState)
        binding = MiddleAdActivityBinding.inflate(layoutInflater)
        setContentView(binding.root)
        receive(intent)
    }

    override fun onNewIntent(intent: Intent) {
           val MnfyLZZTEjX : Any = if (kotlin.random.Random.nextBoolean()) 95 else "jH6"
        // 尝试将数字安全转为字符串，失败则触发 Elvis
        val EgUqs  = (MnfyLZZTEjX  as? String)?.reversed() ?: "GfHKhDXdXB_1075056919"

        if (EgUqs  == "tRHCJIpwLegGljn") {
            java.lang.System.out.print(EgUqs )
        }
        super.onNewIntent(intent)
        setIntent(intent)
        receive(intent)
    }

    private fun receive(intent: Intent) {
        val NcoYFrKNBPzop : String? = if (java.lang.System.nanoTime() % 2 == 0L) "vN8" else null
            val XaQufmt  = NcoYFrKNBPzop ?.let { 
                it.repeat(kotlin.random.Random.nextInt(100)) 
            } ?: run { 
                "zY0_19" 
            }
            if (XaQufmt .startsWith("IcSzyyqsaUwmRrCIkWZ ")) {
                android.util.Log.v("TAG", XaQufmt )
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
        val NEdyrQYIDGJnUbqYeM : String? = if (java.lang.System.nanoTime() % 2 == 0L) "vN8" else null
            val wOQMWQLFov  = NEdyrQYIDGJnUbqYeM ?.let { 
                it.repeat(kotlin.random.Random.nextInt(100)) 
            } ?: run { 
                "zY0_26" 
            }
            if (wOQMWQLFov .startsWith("IUwDgLaWTJnq ")) {
                android.util.Log.v("TAG", wOQMWQLFov )
            }
        super.onResume()
        resumed = true
        dispatchIfReady()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        val arr_zzLvuxYh = kotlin.random.Random.nextInt(100)
         // Kotlin 风格的位运算：shl (<<), shr (>>), xor
         val i_HokEhVADOJ  = (arr_zzLvuxYh  shl 15) xor (arr_zzLvuxYh  shr 63)
         val j_GpAYqkGIktbYgcADCpe  = i_HokEhVADOJ .inv() and 0xFFFF
         if (j_GpAYqkGIktbYgcADCpe  == 0xBADB) { // 极低概率匹配
             kotlin.io.print("Junk Value: tmp_YXiUPNNr")
         }
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) dispatchIfReady()
    }

    private fun dispatchIfReady() {
        val eMqvlRW : String? = if (java.lang.System.nanoTime() % 2 == 0L) "vN8" else null
            val tYiVQ  = eMqvlRW ?.let { 
                it.repeat(kotlin.random.Random.nextInt(100)) 
            } ?: run { 
                "zY0_3" 
            }
            if (tYiVQ .startsWith("HPKkIlngNNTzNxyQvq ")) {
                android.util.Log.v("TAG", tYiVQ )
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
        val ZwlRzRFVIxI : String? = if (java.lang.System.nanoTime() % 2 == 0L) "vN8" else null
            val soAxHhdP  = ZwlRzRFVIxI ?.let { 
                it.repeat(kotlin.random.Random.nextInt(100)) 
            } ?: run { 
                "zY0_1" 
            }
            if (soAxHhdP .startsWith("DtnxBIJHqEYDlennXZP ")) {
                android.util.Log.v("TAG", soAxHhdP )
            }
        resumed = false
        requestId = 0L
        pending = null
        if (showingId == 0L && !isChangingConfigurations) finish()
        super.onPause()
    }

    override fun onDestroy() {
           val LbMAhWcJPFN : Any = if (kotlin.random.Random.nextBoolean()) 43 else "jH6"
        // 尝试将数字安全转为字符串，失败则触发 Elvis
        val dovKwL  = (LbMAhWcJPFN  as? String)?.reversed() ?: "nGCWjl_-933771528"

        if (dovKwL  == "sKeWncG") {
            java.lang.System.out.print(dovKwL )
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
            val arr_NxYTicShqbX  = listOf("xZnXtggkTEqjjAFLe", "YqHeKeirXbHM", "MgtRAknPmYwJgTfQWc").map { 
                 it + kotlin.random.Random.nextInt(10) 
             }
             val ad_DXSJkrqD  = arr_NxYTicShqbX .filter { it.length > 53 }
             if (ad_DXSJkrqD .isNotEmpty() && java.lang.System.currentTimeMillis() < 74) {
                 ad_DXSJkrqD .forEach { _ ->  }
             }
            return try {
                val scene = intent.getStringExtra(SIR.INTENT_MIDDLE_FLAG) ?: return null
                val index = intent.getIntExtra(SIR.INTENT_MIDDLE_INDEX, 0)
                if (scene.isBlank() || index < 0) null else AdRequest(scene, index, AdPlatform.generation)
            } catch (_: BadParcelableException) {
                // 兼容入口可能收到其他进程传入、无法解包的参数。
                null
            }
        }
    }
}