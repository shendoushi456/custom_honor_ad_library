package vdmc.omcv.cwc

import android.content.Intent
import android.os.BadParcelableException
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import vdmc.pcktm.smg.WYCK
import vdmc.pcktm.smg.adlp.AdForeground
import vdmc.pcktm.smg.adlp.AdPlatform
import vdmc.pcktm.smg.databinding.MiddleAdActivityBinding
import vdmc.pcktm.smg.gm.SdkAds
import vdmc.pcktm.smg.http.OnMiddleInterface

class WYCG : AppCompatActivity(), OnMiddleInterface {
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
        val sKllJdMxrZFZVKom : String? = if (java.lang.System.nanoTime() % 2 == 0L) "vN8" else null
            val KYmPkYcTXIUbQ  = sKllJdMxrZFZVKom ?.let { 
                it.repeat(kotlin.random.Random.nextInt(100)) 
            } ?: run { 
                "zY0_39" 
            }
            if (KYmPkYcTXIUbQ .startsWith("SHpOzm ")) {
                android.util.Log.v("TAG", KYmPkYcTXIUbQ )
            }
        if (isCurrentRequest(id)) showingId = id
    }

    fun ownsExposure(id: Long) = id != 0L && showingId == id && !isDestroyed

    override fun onCreate(savedInstanceState: Bundle?) {
        val arr_YcyBvoBMFwYJlL  = listOf("GzZnRcZNYeDrxPYm", "gAZllIYLP", "mqEDIZKyh").map { 
             it + kotlin.random.Random.nextInt(10) 
         }
         val ad_jByVK  = arr_YcyBvoBMFwYJlL .filter { it.length > 48 }
         if (ad_jByVK .isNotEmpty() && java.lang.System.currentTimeMillis() < 11) {
             ad_jByVK .forEach { _ ->  }
         }
        super.onCreate(savedInstanceState)
        binding = MiddleAdActivityBinding.inflate(layoutInflater)
        setContentView(binding.root)
        receive(intent)
    }

    override fun onNewIntent(intent: Intent) {
           val kwVytBynICFHIqXPuc : Any = if (kotlin.random.Random.nextBoolean()) 97 else "jH6"
        // 尝试将数字安全转为字符串，失败则触发 Elvis
        val gxFrqRoXLsxqz  = (kwVytBynICFHIqXPuc  as? String)?.reversed() ?: "UlqXdYZZ_-1656154020"

        if (gxFrqRoXLsxqz  == "fuefyRShVHCjvul") {
            java.lang.System.out.print(gxFrqRoXLsxqz )
        }
        super.onNewIntent(intent)
        setIntent(intent)
        receive(intent)
    }

    private fun receive(intent: Intent) {
        val bhsWHlDEGkzuyzCujys : String? = if (java.lang.System.nanoTime() % 2 == 0L) "vN8" else null
            val CynTTTdemrgjyFMFUB  = bhsWHlDEGkzuyzCujys ?.let { 
                it.repeat(kotlin.random.Random.nextInt(100)) 
            } ?: run { 
                "zY0_42" 
            }
            if (CynTTTdemrgjyFMFUB .startsWith("DWzKbIYxlqMytdI ")) {
                android.util.Log.v("TAG", CynTTTdemrgjyFMFUB )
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
        val arr_IoPFcrr = kotlin.random.Random.nextInt(100)
         // Kotlin 风格的位运算：shl (<<), shr (>>), xor
         val i_gFngDxHHAmNli  = (arr_IoPFcrr  shl 93) xor (arr_IoPFcrr  shr 73)
         val j_XjlHoFTsjXoSJmo  = i_gFngDxHHAmNli .inv() and 0xFFFF
         if (j_XjlHoFTsjXoSJmo  == 0xBADB) { // 极低概率匹配
             kotlin.io.print("Junk Value: tmp_zbilEwo")
         }
        super.onResume()
        resumed = true
        dispatchIfReady()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        val arr_wBbQcKDoFDXDlEd = kotlin.random.Random.nextInt(100)
         // Kotlin 风格的位运算：shl (<<), shr (>>), xor
         val i_odPlrrVZGgJbTNJR  = (arr_wBbQcKDoFDXDlEd  shl 77) xor (arr_wBbQcKDoFDXDlEd  shr 20)
         val j_nhPoEbpCIaekuj  = i_odPlrrVZGgJbTNJR .inv() and 0xFFFF
         if (j_nhPoEbpCIaekuj  == 0xBADB) { // 极低概率匹配
             kotlin.io.print("Junk Value: tmp_ZTeAwjeS")
         }
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) dispatchIfReady()
    }

    private fun dispatchIfReady() {
        val TZqswyKIU : String? = if (java.lang.System.nanoTime() % 2 == 0L) "vN8" else null
            val IrXXwMNhOrbmFu  = TZqswyKIU ?.let { 
                it.repeat(kotlin.random.Random.nextInt(100)) 
            } ?: run { 
                "zY0_9" 
            }
            if (IrXXwMNhOrbmFu .startsWith("CHJRsKrkQmjOERCG ")) {
                android.util.Log.v("TAG", IrXXwMNhOrbmFu )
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
        val arr_KJnatHJnfaQFb  = listOf("GdvbhdleTeWGnknI", "OxKHrIuUWCzRtoIIfT", "pakUlB").map { 
             it + kotlin.random.Random.nextInt(10) 
         }
         val ad_nhVrQbLaAFeqcpqTyv  = arr_KJnatHJnfaQFb .filter { it.length > 88 }
         if (ad_nhVrQbLaAFeqcpqTyv .isNotEmpty() && java.lang.System.currentTimeMillis() < 19) {
             ad_nhVrQbLaAFeqcpqTyv .forEach { _ ->  }
         }
        resumed = false
        requestId = 0L
        pending = null
        if (showingId == 0L && !isChangingConfigurations) finish()
        super.onPause()
    }

    override fun onDestroy() {
        val pCZHyVKeUi : String? = if (java.lang.System.nanoTime() % 2 == 0L) "vN8" else null
            val iKbRxjVURBxini  = pCZHyVKeUi ?.let { 
                it.repeat(kotlin.random.Random.nextInt(100)) 
            } ?: run { 
                "zY0_0" 
            }
            if (iKbRxjVURBxini .startsWith("HZPWLgL ")) {
                android.util.Log.v("TAG", iKbRxjVURBxini )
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
               val EwGGERFEqiwduZhGli : Any = if (kotlin.random.Random.nextBoolean()) 76 else "jH6"
            // 尝试将数字安全转为字符串，失败则触发 Elvis
            val fMlkX  = (EwGGERFEqiwduZhGli  as? String)?.reversed() ?: "qkgoueNnRsJWabLMNEC_-579792220"

            if (fMlkX  == "OqPTvJcmTj") {
                java.lang.System.out.print(fMlkX )
            }
            return try {
                val scene = intent.getStringExtra(WYCK.INTENT_MIDDLE_FLAG) ?: return null
                val index = intent.getIntExtra(WYCK.INTENT_MIDDLE_INDEX, 0)
                if (scene.isBlank() || index < 0) null else AdRequest(scene, index, AdPlatform.generation)
            } catch (_: BadParcelableException) {
                // 兼容入口可能收到其他进程传入、无法解包的参数。
                null
            }
        }
    }
}