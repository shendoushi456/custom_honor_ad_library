package com.ep.custom_honor_library.adlp

import android.os.Handler
import android.os.Looper
import android.view.ViewGroup
import com.ep.custom_honor_library.ControllerUtils
import com.ep.custom_honor_library.gm.Delivery
import com.ep.custom_honor_library.gm.DeliveryHost
import com.ep.custom_honor_library.gm.SdkAds
import com.qja.mm.AdHostActivity
import java.lang.ref.WeakReference

object AdController {
    private val main = Handler(Looper.getMainLooper())

    internal fun onMain(action: () -> Unit) {
        if (Looper.myLooper() == Looper.getMainLooper()) action() else main.post { action() }
    }

    @JvmStatic
    fun request(activity: AdHostActivity, layout: ViewGroup, scene: String, index: Int) {
        val request = Request(activity, layout, scene, index)
        onMain { request.select() }
    }

    /** 回调只持有本次编号和窗口弱引用，容器复用后不得操作下一次请求。 */
    private class Request(
        activity: AdHostActivity,
        layout: ViewGroup,
        private val scene: String,
        private val index: Int
    ) : DeliveryHost {
        private val owner = WeakReference(activity)
        private val container = WeakReference(layout)
        private val id = activity.requestId
        private var selected = false
        private var generation = 0L

        // 旧引擎只能结束自己的未展示容器，不能展示、全局清理或推进新引擎的广告。
        override val sameEngine get() = generation == AdRuntime.generation
        override fun current() = owner.get()?.isCurrentRequest(id) == true
        override fun foreground() = owner.get()?.let { AdForeground.canShow(it, id) } == true
        override fun ownsExposure() = owner.get()?.ownsExposure(id) == true

        override fun finish() {
            owner.get()?.takeIf { it.isCurrentRequest(id) || it.ownsExposure(id) }?.finish()
        }

        override fun clear() {
            if (eligible()) ControllerUtils.lopClearApp() else finish()
        }

        override fun fullLoaded() = AdRuntime.fullLoaded()
        override fun advance(exposedAt: Long) = AdRuntime.shown(scene, index, exposedAt)

        override fun decide(message: Map<String, Any?>, reply: (Map<*, *>?) -> Unit) {
            AdRuntime.decide(message) { result -> onMain { reply(result) } }
        }

        fun select() {
            generation = AdRuntime.generation
            if (!eligible()) return finish()
            try {
                AdRuntime.select(scene, index) { result -> onMain { start(result) } }
            } catch (_: RuntimeException) {
                if (!selected) finish()
            }
        }

        private fun start(plan: Map<*, *>?) {
            if (selected) return
            selected = true
            val activity = owner.get() ?: return
            if (!eligible()) return finish()
            if (plan == null) return finish()
            when (plan["action"]) {
                "clear" -> clear()
                "load" -> {
                    val format = plan["format"] as? String ?: return finish()
                    val delivery = Delivery(format, this)
                    try {
                        SdkAds(plan, format, delivery, ::display).load(activity)
                    } catch (_: RuntimeException) {
                        delivery.abort()
                    }
                }
                else -> finish()
            }
        }

        /** 最后一道复核紧邻 SDK 展示，不能只依赖通道发出时的判断。 */
        private fun display(show: (AdHostActivity, ViewGroup) -> Unit) {
            val activity = owner.get() ?: return
            val layout = container.get() ?: return finish()
            if (!eligible()) return finish()
            activity.markShowing(id)
            show(activity, layout)
        }
    }
}
