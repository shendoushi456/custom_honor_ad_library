package com.ep.custom_honor_library.adlp

import android.app.Activity
import android.app.Application
import android.app.KeyguardManager
import android.content.Intent
import android.os.Bundle
import android.os.Looper
import android.os.PowerManager
import android.os.SystemClock
import com.qja.mm.AdHostActivity
import java.util.UUID

/** 切换宿主或重启调度引擎时，旧会话的前台交接凭据立即失效。 */
internal class LaunchPermits(private val generation: () -> Long) {
    private data class Entry(val scene: String, val index: Int, val issued: Long, val generation: Long)
    private val entries = mutableMapOf<String, Entry>()

    fun issue(scene: String, index: Int, now: Long): String {
        entries.entries.removeAll { now - it.value.issued > 5000L }
        val value = UUID.randomUUID().toString()
        entries[value] = Entry(scene, index, now, generation())
        return value
    }

    fun consume(value: String, scene: String, index: Int, now: Long): Boolean {
        val expected = entries.remove(value) ?: return false
        return expected.generation == generation() && expected.scene == scene && expected.index == index &&
            now - expected.issued in 0L..5000L
    }

    fun clear() = entries.clear()
}

/** 每次恢复分配新编号。即便同一个 Activity 很快从后台回来也不能消费旧请求。 */
internal class ForegroundWindows<T> {
    private var serial = 0L
    private val started = mutableSetOf<T>()
    private val resumed = linkedMapOf<T, Long>()

    fun start(owner: T) { started += owner }
    fun resume(owner: T) { resumed[owner] = ++serial }
    fun pause(owner: T) { resumed.remove(owner) }
    fun stop(owner: T) {
        pause(owner)
        started.remove(owner)
    }

    fun hasStartedWindow() = started.isNotEmpty()
    fun ticket(eligible: (T) -> Boolean): Long? =
        resumed.entries.lastOrNull { (owner, _) -> eligible(owner) }?.value

    fun accepts(id: Long?, eligible: (T) -> Boolean): Boolean =
        id != null && resumed.any { (owner, token) -> token == id && eligible(owner) }

    fun isResumed(owner: T) = owner in resumed
}

internal fun unlockedScreen(interactive: Boolean, keyguardLocked: Boolean, deviceLocked: Boolean) =
    interactive && !keyguardLocked && !deviceLocked

/** 仅保存在进程内，覆盖 Flutter 宿主、网页、广告容器以及 SDK 的 Activity。 */
object AdForeground : Application.ActivityLifecycleCallbacks {
    private val windows = ForegroundWindows<Activity>()
    private val permits = LaunchPermits { AdPlatform.generation }
    private const val PERMIT = "com.ep.custom_honor_library.launch"

    fun observe(application: Application) {
        application.registerActivityLifecycleCallbacks(this)
    }

    private fun unlocked(owner: Activity): Boolean = runCatching {
        val power = owner.getSystemService(PowerManager::class.java)
        val lock = owner.getSystemService(KeyguardManager::class.java)
        unlockedScreen(power.isInteractive, lock.isKeyguardLocked, lock.isDeviceLocked)
    }.getOrDefault(false)

    private fun focused(owner: Activity): Boolean =
        !owner.isDestroyed && !owner.isFinishing && !owner.isInPictureInPictureMode &&
            owner.hasWindowFocus() && owner.window.decorView.isShown && unlocked(owner)

    /** 到期时、Dart 返回时各检查一次，不能借后来恢复的页面打开旧广告。 */
    internal fun ticket(): Long? = windows.ticket(::focused)
    internal fun accepts(ticket: Long?): Boolean = windows.accepts(ticket, ::focused)

    internal fun authorize(intent: Intent, scene: String, index: Int) {
        intent.putExtra(PERMIT, permits.issue(scene, index, SystemClock.uptimeMillis()))
    }

    fun canEnter(owner: AdHostActivity, intent: Intent, scene: String, index: Int): Boolean {
        if (!AdPlatform.windowsEnabled || !windows.hasStartedWindow() || !unlocked(owner) ||
            owner.isDestroyed || owner.isFinishing) return false
        // 系统创建容器时前一页通常已经暂停。旧显式调用没有内部凭据时必须仍有前台窗口。
        val value = intent.getStringExtra(PERMIT) ?: return ticket() != null
        return permits.consume(value, scene, index, SystemClock.uptimeMillis())
    }

    @JvmStatic
    fun canShow(owner: AdHostActivity, requestId: Long): Boolean =
        Looper.myLooper() == Looper.getMainLooper() && AdPlatform.windowsEnabled &&
            owner.isCurrentRequest(requestId) && windows.isResumed(owner) && focused(owner)

    override fun onActivityStarted(activity: Activity) = windows.start(activity)
    override fun onActivityResumed(activity: Activity) = windows.resume(activity)
    override fun onActivityPaused(activity: Activity) = windows.pause(activity)
    override fun onActivityStopped(activity: Activity) {
        windows.stop(activity)
        if (!windows.hasStartedWindow()) permits.clear()
    }
    override fun onActivityDestroyed(activity: Activity) = onActivityStopped(activity)
    override fun onActivityCreated(activity: Activity, state: Bundle?) = Unit
    override fun onActivitySaveInstanceState(activity: Activity, state: Bundle) = Unit
}
