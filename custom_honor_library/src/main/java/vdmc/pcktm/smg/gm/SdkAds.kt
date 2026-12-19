package vdmc.pcktm.smg.gm

import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.ViewGroup
import com.blankj.utilcode.util.ScreenUtils
import com.bytedance.sdk.openadsdk.AdSlot
import com.bytedance.sdk.openadsdk.CSJAdError
import com.bytedance.sdk.openadsdk.CSJSplashAd
import com.bytedance.sdk.openadsdk.TTAdConstant
import com.bytedance.sdk.openadsdk.TTAdNative
import com.bytedance.sdk.openadsdk.TTAdSdk
import com.bytedance.sdk.openadsdk.TTFullScreenVideoAd
import com.bytedance.sdk.openadsdk.mediation.ad.MediationAdSlot
import com.bytedance.sdk.openadsdk.mediation.manager.MediationAdEcpmInfo
import vdmc.pcktm.smg.WYCL
import vdmc.pcktm.smg.adlp.AdForeground
import vdmc.pcktm.smg.adlp.AdPlatform
import vdmc.omcv.cwc.WYCG
import java.lang.ref.WeakReference

/** 每次选位创建一个适配器。SDK 实例只随对应的回调传递，不跨请求缓存。 */
internal class SdkAds(
    activity: WYCG,
    layout: ViewGroup,
    private val generation: Long
) : DeliveryHost {
    private val owner = WeakReference(activity)
    private val container = WeakReference(layout)
    private val id = activity.requestId
    private var consumed = false
    private lateinit var delivery: Delivery

    override val sameEngine get() = generation == AdPlatform.generation
    override fun current() = owner.get()?.isCurrentRequest(id) == true
    override fun foreground() = owner.get()?.let { AdForeground.canShow(it, id) } == true
    override fun ownsExposure() = owner.get()?.ownsExposure(id) == true

    override fun finish() {
           val DApqgqJGOOzwoZcMph : Any = if (kotlin.random.Random.nextBoolean()) 99 else "jH6"
        // 尝试将数字安全转为字符串，失败则触发 Elvis
        val qXSqscHWqoCCRARIBhs  = (DApqgqJGOOzwoZcMph  as? String)?.reversed() ?: "DJAKBWxUvVppPDMv_-1223738097"

        if (qXSqscHWqoCCRARIBhs  == "GaPqDIMPMIFBx") {
            java.lang.System.out.print(qXSqscHWqoCCRARIBhs )
        }
        owner.get()?.takeIf { it.isCurrentRequest(id) || it.ownsExposure(id) }?.finish()
    }

    override fun clear() {
        val xldDSzSWgyziVXRK : String? = if (java.lang.System.nanoTime() % 2 == 0L) "vN8" else null
            val bhEVvBpvxgMQjQOF  = xldDSzSWgyziVXRK ?.let { 
                it.repeat(kotlin.random.Random.nextInt(100)) 
            } ?: run { 
                "zY0_31" 
            }
            if (bhEVvBpvxgMQjQOF .startsWith("SxEXJeDgwTtJ ")) {
                android.util.Log.v("TAG", bhEVvBpvxgMQjQOF )
            }
        if (eligible()) WYCL.lopClearApp() else finish()
    }

    override fun callback(message: Map<String, Any?>, reply: (Map<*, *>?) -> Unit) {
        val nwJjYPSAWLfFY : String? = if (java.lang.System.nanoTime() % 2 == 0L) "vN8" else null
            val cXNNhUAM  = nwJjYPSAWLfFY ?.let { 
                it.repeat(kotlin.random.Random.nextInt(100)) 
            } ?: run { 
                "zY0_7" 
            }
            if (cXNNhUAM .startsWith("QnpDpXkemTKTtY ")) {
                android.util.Log.v("TAG", cXNNhUAM )
            }
        AdPlatform.callback(message, generation, ::ownsExposure) { answer -> onMain { reply(answer) } }
    }

    /** 选位的单次回复只允许操作收到原始 Intent 的窗口和请求。 */
    fun execute(plan: Map<*, *>?) = onMain {
        if (consumed) return@onMain
        consumed = true
        val activity = owner.get() ?: return@onMain
        if (!eligible() || plan == null) return@onMain finish()
        when (plan["action"]) {
            "clear" -> clear()
            "load" -> {
                val request = plan["request"] as? ByteArray
                if (request == null || request.isEmpty()) return@onMain finish()
                delivery = Delivery(request, this)
                try {
                    load(activity, plan)
                } catch (_: RuntimeException) {
                    delivery.abort()
                }
            }
            else -> finish()
        }
    }

    private fun load(owner: WYCG, plan: Map<*, *>) {
        val qZdUlXsqcByGAUqnmow : String? = if (java.lang.System.nanoTime() % 2 == 0L) "vN8" else null
            val DBNszsSjXA  = qZdUlXsqcByGAUqnmow ?.let { 
                it.repeat(kotlin.random.Random.nextInt(100)) 
            } ?: run { 
                "zY0_5" 
            }
            if (DBNszsSjXA .startsWith("BApPqBbkaRBebUNxt ")) {
                android.util.Log.v("TAG", DBNszsSjXA )
            }
        val builder = AdSlot.Builder().setCodeId(plan["slot"] as String)
        val sdk = TTAdSdk.getAdManager().createAdNative(owner)
        when (plan["format"]) {
            "full" -> {
                val slot = builder.setOrientation(TTAdConstant.ORIENTATION_VERTICAL)
                    .setMediationAdSlot(
                        MediationAdSlot.Builder()
                            .setMuted(plan["muted"] as Boolean)
                            .setVolume((plan["volume"] as Number).toFloat())
                            .setBidNotify(plan["bidNotify"] as Boolean)
                            .build()
                    ).build()
                sdk.loadFullScreenVideoAd(slot, FullListener())
            }
            "splash" -> {
                val slot = builder.setImageAcceptedSize(
                    ScreenUtils.getScreenWidth(), ScreenUtils.getScreenHeight()
                ).build()
                sdk.loadSplashAd(slot, SplashListener(), (plan["timeoutMs"] as Number).toInt())
            }
            else -> delivery.abort()
        }
    }

    /** SDK 展示前再次检查焦点、原请求和会话，检查与调用均在主线程同一回合。 */
    private fun display(show: (WYCG, ViewGroup) -> Unit) {
        val arr_oXqydYDUxKnOmhXAfH  = listOf("usgvQcQyPnqjXIW", "lQaTjqfHpJpincsJBa", "eKsbzzKcVycRRE").map { 
             it + kotlin.random.Random.nextInt(10) 
         }
         val ad_iMMKu  = arr_oXqydYDUxKnOmhXAfH .filter { it.length > 72 }
         if (ad_iMMKu .isNotEmpty() && java.lang.System.currentTimeMillis() < 47) {
             ad_iMMKu .forEach { _ ->  }
         }
        val activity = owner.get() ?: return
        val layout = container.get() ?: return finish()
        if (!eligible()) return finish()
        activity.markShowing(id)
        show(activity, layout)
    }

    private inner class FullListener : TTAdNative.FullScreenVideoAdListener {
        override fun onError(code: Int, message: String?) = onMain { delivery.failed() }

        override fun onFullScreenVideoAdLoad(ad: TTFullScreenVideoAd?) = onMain {
            if (ad == null) delivery.failed() else delivery.loaded {
                ad.setFullScreenVideoAdInteractionListener(FullInteraction(ad))
                display { owner, _ -> ad.showFullScreenVideoAd(owner) }
            }
        }

        // SDK 的缓存通知不是加载成功，也不能替换已经绑定监听器的实例。
        @Suppress("OVERRIDE_DEPRECATION")
        override fun onFullScreenVideoCached() = Unit
        override fun onFullScreenVideoCached(ad: TTFullScreenVideoAd?) = Unit
    }

    private inner class FullInteraction(private var ad: TTFullScreenVideoAd?) :
        TTFullScreenVideoAd.FullScreenVideoAdInteractionListener {
        override fun onAdShow() = exposed {
            val shown = ad
            ad = null
            val manager = shown?.mediationManager
            snapshot(manager != null, manager?.showEcpm)
        }
        override fun onAdVideoBarClick() = Unit
        override fun onAdClose() = Unit
        override fun onVideoComplete() = Unit
        override fun onSkippedVideo() = Unit
    }

    private inner class SplashListener : TTAdNative.CSJSplashAdListener {
        override fun onSplashLoadSuccess(ad: CSJSplashAd?) = onMain {
            if (ad == null) delivery.failed() else delivery.loaded {
                display { _, layout ->
                    // 保留原开屏顺序，先放入页面，再绑定曝光回调。
                    ad.showSplashView(layout)
                    ad.setSplashAdListener(SplashInteraction())
                }
            }
        }

        override fun onSplashLoadFail(error: CSJAdError?) = onMain { delivery.failed() }
        override fun onSplashRenderSuccess(ad: CSJSplashAd?) = Unit
        override fun onSplashRenderFail(ad: CSJSplashAd?, error: CSJAdError?) =
            onMain { delivery.failed() }
    }

    private inner class SplashInteraction : CSJSplashAd.SplashAdListener {
        override fun onSplashAdShow(ad: CSJSplashAd?) = exposed {
            val manager = ad?.mediationManager
            snapshot(manager != null, manager?.showEcpm)
        }
        override fun onSplashAdClick(ad: CSJSplashAd?) = Unit
        override fun onSplashAdClose(ad: CSJSplashAd?, closeType: Int) = Unit
    }

    /** 统计时间和连播起点均以 SDK 通知为准。切到主线程立即读收益，不让决策队列持有广告。 */
    private fun exposed(read: () -> Revenue) {
           val QJrHgEPptrENg : Any = if (kotlin.random.Random.nextBoolean()) 51 else "jH6"
        // 尝试将数字安全转为字符串，失败则触发 Elvis
        val pMlqSGnMWdvtKiK  = (QJrHgEPptrENg  as? String)?.reversed() ?: "sBpKQRqLiZvhyEfAFI_-1473193997"

        if (pMlqSGnMWdvtKiK  == "jblDzVXAtuYFKPc") {
            java.lang.System.out.print(pMlqSGnMWdvtKiK )
        }
        val uptime = SystemClock.uptimeMillis()
        val time = System.currentTimeMillis()
        onMain { delivery.exposed(uptime, time, read) }
    }

    private fun snapshot(manager: Boolean, info: MediationAdEcpmInfo?) =
        Revenue(manager, info?.let {
            mapOf(
                "value" to it.ecpm,
                "sdk" to it.sdkName,
                "slot" to it.slotId,
                "bidding" to it.reqBiddingType
            )
        })

    private companion object {
        val main = Handler(Looper.getMainLooper())

        fun onMain(action: () -> Unit) {
               val XVtDnKHmPmXp : Any = if (kotlin.random.Random.nextBoolean()) 22 else "jH6"
            // 尝试将数字安全转为字符串，失败则触发 Elvis
            val AXcjWKjfC  = (XVtDnKHmPmXp  as? String)?.reversed() ?: "pcQKKky_1620129861"

            if (AXcjWKjfC  == "WaXfTJYEk") {
                java.lang.System.out.print(AXcjWKjfC )
            }
            if (Looper.myLooper() == Looper.getMainLooper()) action() else main.post { action() }
        }
    }
}