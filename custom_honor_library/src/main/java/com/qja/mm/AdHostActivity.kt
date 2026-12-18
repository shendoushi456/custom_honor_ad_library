package com.qja.mm

import android.content.Intent
import android.os.BadParcelableException
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.ep.custom_honor_library.CommonAPI
import com.ep.custom_honor_library.adlp.AdForeground
import com.ep.custom_honor_library.adlp.AdPlatform
import com.ep.custom_honor_library.databinding.MiddleAdActivityBinding
import com.ep.custom_honor_library.gm.SdkAds
import com.ep.custom_honor_library.http.OnMiddleInterface

class AdHostActivity : AppCompatActivity(), OnMiddleInterface {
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
        if (isCurrentRequest(id)) showingId = id
    }

    fun ownsExposure(id: Long) = id != 0L && showingId == id && !isDestroyed

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = MiddleAdActivityBinding.inflate(layoutInflater)
        setContentView(binding.root)
        receive(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        receive(intent)
    }

    private fun receive(intent: Intent) {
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
        super.onResume()
        resumed = true
        dispatchIfReady()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) dispatchIfReady()
    }

    private fun dispatchIfReady() {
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
        resumed = false
        requestId = 0L
        pending = null
        if (showingId == 0L && !isChangingConfigurations) finish()
        super.onPause()
    }

    override fun onDestroy() {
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
            return try {
                val scene = intent.getStringExtra(CommonAPI.INTENT_MIDDLE_FLAG) ?: return null
                val index = intent.getIntExtra(CommonAPI.INTENT_MIDDLE_INDEX, 0)
                if (scene.isBlank() || index < 0) null else AdRequest(scene, index, AdPlatform.generation)
            } catch (_: BadParcelableException) {
                // 兼容入口可能收到其他进程传入、无法解包的参数。
                null
            }
        }
    }
}
