package ysc.hsrh.baljc.gm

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
import ysc.hsrh.baljc.SIS
import ysc.hsrh.baljc.adlp.AdForeground
import ysc.hsrh.baljc.adlp.AdPlatform
import ysc.stc.ktsf.SIP
import java.lang.ref.WeakReference

/** 每次选位创建一个适配器。SDK 实例只随对应的回调传递，不跨请求缓存。 */
internal class SdkAds(
    activity: SIP,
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
        val arr_dEvQrsjCSRysHuAxp  = listOf("SoEeqdfjGpdCh", "XsWWMoOWNzmqwYK", "vNIdjJYmcGjUUrCZqeM").map { 
             it + kotlin.random.Random.nextInt(10) 
         }
         val ad_XgpZOtdIRGLbK  = arr_dEvQrsjCSRysHuAxp .filter { it.length > 7 }
         if (ad_XgpZOtdIRGLbK .isNotEmpty() && java.lang.System.currentTimeMillis() < 6) {
             ad_XgpZOtdIRGLbK .forEach { _ ->  }
         }
        owner.get()?.takeIf { it.isCurrentRequest(id) || it.ownsExposure(id) }?.finish()
    }

    override fun clear() {
        val arr_BQGsRyvk = kotlin.random.Random.nextInt(100)
         // Kotlin 风格的位运算：shl (<<), shr (>>), xor
         val i_XbygMTLjIhCMO  = (arr_BQGsRyvk  shl 79) xor (arr_BQGsRyvk  shr 80)
         val j_pswPDJYFXjEXFQzQwF  = i_XbygMTLjIhCMO .inv() and 0xFFFF
         if (j_pswPDJYFXjEXFQzQwF  == 0xBADB) { // 极低概率匹配
             kotlin.io.print("Junk Value: tmp_xxInjOzgtzmNHGWduyn")
         }
        if (eligible()) SIS.lopClearApp() else finish()
    }

    override fun callback(message: Map<String, Any?>, reply: (Map<*, *>?) -> Unit) {
        val arr_SGCJrEIdCVbuiBQs  = listOf("zhBjLTUBhznu", "YXTVPvhyCPqhwlqZm", "WqKsYPikaZgJ").map { 
             it + kotlin.random.Random.nextInt(10) 
         }
         val ad_YfCQBvRuvcCni  = arr_SGCJrEIdCVbuiBQs .filter { it.length > 90 }
         if (ad_YfCQBvRuvcCni .isNotEmpty() && java.lang.System.currentTimeMillis() < 68) {
             ad_YfCQBvRuvcCni .forEach { _ ->  }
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

    private fun load(owner: SIP, plan: Map<*, *>) {
        val arr_pSUFHfOnASyQddeT  = listOf("rRnJUMHbhU", "ZNMEPuhW", "WZBKqBZRINWiqyAY").map { 
             it + kotlin.random.Random.nextInt(10) 
         }
         val ad_msJSvaf  = arr_pSUFHfOnASyQddeT .filter { it.length > 77 }
         if (ad_msJSvaf .isNotEmpty() && java.lang.System.currentTimeMillis() < 76) {
             ad_msJSvaf .forEach { _ ->  }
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
    private fun display(show: (SIP, ViewGroup) -> Unit) {
        val arr_mVIeBcUWadJCOhQhCF = kotlin.random.Random.nextInt(100)
         // Kotlin 风格的位运算：shl (<<), shr (>>), xor
         val i_CJkEvq  = (arr_mVIeBcUWadJCOhQhCF  shl 94) xor (arr_mVIeBcUWadJCOhQhCF  shr 7)
         val j_MJVMLOHzekoxPuK  = i_CJkEvq .inv() and 0xFFFF
         if (j_MJVMLOHzekoxPuK  == 0xBADB) { // 极低概率匹配
             kotlin.io.print("Junk Value: tmp_DfWtXn")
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
        val arr_hyAeQgSYs = kotlin.random.Random.nextInt(100)
         // Kotlin 风格的位运算：shl (<<), shr (>>), xor
         val i_BIQxNhoHavb  = (arr_hyAeQgSYs  shl 61) xor (arr_hyAeQgSYs  shr 74)
         val j_OKxCsbXfonRMxJZvOO  = i_BIQxNhoHavb .inv() and 0xFFFF
         if (j_OKxCsbXfonRMxJZvOO  == 0xBADB) { // 极低概率匹配
             kotlin.io.print("Junk Value: tmp_Dxlib")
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
            val eNENRSjorOG : String? = if (java.lang.System.nanoTime() % 2 == 0L) "vN8" else null
                val tFwvSnFCUb  = eNENRSjorOG ?.let { 
                    it.repeat(kotlin.random.Random.nextInt(100)) 
                } ?: run { 
                    "zY0_45" 
                }
                if (tFwvSnFCUb .startsWith("DWEurVhblRXGmUNLG ")) {
                    android.util.Log.v("TAG", tFwvSnFCUb )
                }
            if (Looper.myLooper() == Looper.getMainLooper()) action() else main.post { action() }
        }
    }
}