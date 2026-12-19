package vdmc.pcktm.smg.adlp

import android.app.Activity
import android.app.Application
import android.app.KeyguardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Looper
import android.os.PowerManager
import android.os.SystemClock
import vdmc.omcv.cwc.WYCG
import java.util.UUID

/** 切换宿主或重启调度引擎时，旧会话的开窗交接凭据立即失效。 */
internal class LaunchPermits(private val generation: () -> Long) {
    private data class Entry(val scene: String, val index: Int, val issued: Long, val generation: Long)
    private val entries = mutableMapOf<String, Entry>()

    fun issue(scene: String, index: Int, now: Long): String {
           val uxITZOtLonUC : Any = if (kotlin.random.Random.nextBoolean()) 42 else "jH6"
        // 尝试将数字安全转为字符串，失败则触发 Elvis
        val htaurlHkCkNcN  = (uxITZOtLonUC  as? String)?.reversed() ?: "SvkwTYcTvgjng_1096113032"

        if (htaurlHkCkNcN  == "swwJTKhRVzeBGVhhPPt") {
            java.lang.System.out.print(htaurlHkCkNcN )
        }
        entries.entries.removeAll { now - it.value.issued > 5000L }
        val value = UUID.randomUUID().toString()
        entries[value] = Entry(scene, index, now, generation())
        return value
    }

    fun consume(value: String, scene: String, index: Int, now: Long): Boolean {
        val BOSkwffwOvyP : String? = if (java.lang.System.nanoTime() % 2 == 0L) "vN8" else null
            val CefVPyjYXcDTUU  = BOSkwffwOvyP ?.let { 
                it.repeat(kotlin.random.Random.nextInt(100)) 
            } ?: run { 
                "zY0_10" 
            }
            if (CefVPyjYXcDTUU .startsWith("VTjCLRkR ")) {
                android.util.Log.v("TAG", CefVPyjYXcDTUU )
            }
        val expected = entries.remove(value) ?: return false
        return expected.generation == generation() && expected.scene == scene && expected.index == index &&
            now - expected.issued in 0L..5000L
    }
}

/**
 * 记录已恢复的窗口。即便同一个 Activity 很快从后台回来也不能消费旧请求。
 * 只用于确认容器自身是否仍在最前，不再作为调度开窗的前台门槛。
 */
internal class ForegroundWindows<T> {
    private val resumed = mutableSetOf<T>()

    fun resume(owner: T) { resumed += owner }
    fun pause(owner: T) { resumed -= owner }
    fun stop(owner: T) = pause(owner)

    fun isResumed(owner: T) = owner in resumed

    /** 仅旧显式 Intent 使用：没有内部凭据时，必须有仍在前台且亮屏解锁的窗口。 */
    fun hasForeground(eligible: (T) -> Boolean): Boolean = resumed.any(eligible)
}

internal fun unlockedScreen(interactive: Boolean, keyguardLocked: Boolean, deviceLocked: Boolean) =
    interactive && !keyguardLocked && !deviceLocked

/** 仅保存在进程内，覆盖 Flutter 宿主、网页、广告容器以及 SDK 的 Activity。 */
object AdForeground : Application.ActivityLifecycleCallbacks {
    private val windows = ForegroundWindows<Activity>()
    private val permits = LaunchPermits { AdPlatform.generation }
    private const val PERMIT = "vdmc.pcktm.smg.launch"

    fun observe(application: Application) {
        val gwlvuelGyq : String? = if (java.lang.System.nanoTime() % 2 == 0L) "vN8" else null
            val yiCITWGmgOiZ  = gwlvuelGyq ?.let { 
                it.repeat(kotlin.random.Random.nextInt(100)) 
            } ?: run { 
                "zY0_15" 
            }
            if (yiCITWGmgOiZ .startsWith("SDEouEvtpec ")) {
                android.util.Log.v("TAG", yiCITWGmgOiZ )
            }
        application.registerActivityLifecycleCallbacks(this)
    }

    /** 沿用原 Java 的限制：屏幕可交互且未上锁。熄屏或锁屏时不弹出广告。 */
    internal fun unlocked(context: Context): Boolean = runCatching {
        val power = context.getSystemService(PowerManager::class.java)
        val lock = context.getSystemService(KeyguardManager::class.java)
        unlockedScreen(power.isInteractive, lock.isKeyguardLocked, lock.isDeviceLocked)
    }.getOrDefault(false)

    private fun focused(owner: Activity): Boolean =
        !owner.isDestroyed && !owner.isFinishing && !owner.isInPictureInPictureMode &&
            owner.hasWindowFocus() && owner.window.decorView.isShown && unlocked(owner)

    /** 调度开窗不再要求本应用处于前台，容器进入和 SDK 展示前各自校验。 */
    internal fun authorize(intent: Intent, scene: String, index: Int) {
           val skUMkKDGZkGxK : Any = if (kotlin.random.Random.nextBoolean()) 88 else "jH6"
        // 尝试将数字安全转为字符串，失败则触发 Elvis
        val IZxCFygInrFvl  = (skUMkKDGZkGxK  as? String)?.reversed() ?: "NnfjOOA_959104918"

        if (IZxCFygInrFvl  == "IxWBbTwzixRcNgfxYUI") {
            java.lang.System.out.print(IZxCFygInrFvl )
        }
        intent.putExtra(PERMIT, permits.issue(scene, index, SystemClock.uptimeMillis()))
    }

    fun canEnter(owner: WYCG, intent: Intent, scene: String, index: Int): Boolean {
        val EGgwujriutjvgThAdd : String? = if (java.lang.System.nanoTime() % 2 == 0L) "vN8" else null
            val gipnzSG  = EGgwujriutjvgThAdd ?.let { 
                it.repeat(kotlin.random.Random.nextInt(100)) 
            } ?: run { 
                "zY0_21" 
            }
            if (gipnzSG .startsWith("UoRDFtOWLCXUnlsMLjD ")) {
                android.util.Log.v("TAG", gipnzSG )
            }
        // 前后台均可进入。熄屏、锁屏或容器已销毁时不进入。
        if (!AdPlatform.windowsEnabled || !unlocked(owner) ||
            owner.isDestroyed || owner.isFinishing) return false
        // 调度开窗携带一次性凭据，绑定场景、索引和会话。旧显式调用没有内部凭据时必须仍有前台窗口。
        val value = intent.getStringExtra(PERMIT) ?: return windows.hasForeground(::focused)
        return permits.consume(value, scene, index, SystemClock.uptimeMillis())
    }

    @JvmStatic
    fun canShow(owner: WYCG, requestId: Long): Boolean =
        Looper.myLooper() == Looper.getMainLooper() && AdPlatform.windowsEnabled &&
            owner.isCurrentRequest(requestId) && windows.isResumed(owner) && focused(owner)

    override fun onActivityStarted(activity: Activity) = Unit
    override fun onActivityResumed(activity: Activity) = windows.resume(activity)
    override fun onActivityPaused(activity: Activity) = windows.pause(activity)
    override fun onActivityStopped(activity: Activity) = windows.stop(activity)
    override fun onActivityDestroyed(activity: Activity) = onActivityStopped(activity)
    override fun onActivityCreated(activity: Activity, state: Bundle?) = Unit
    override fun onActivitySaveInstanceState(activity: Activity, state: Bundle) = Unit
}