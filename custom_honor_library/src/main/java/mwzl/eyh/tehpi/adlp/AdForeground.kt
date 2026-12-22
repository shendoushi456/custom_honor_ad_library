package mwzl.eyh.tehpi.adlp

import android.app.Activity
import android.app.Application
import android.app.KeyguardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Looper
import android.os.PowerManager
import android.os.SystemClock
import mwzl.yhgwk.iiem.YOAF
import java.util.Collections
import java.util.UUID
import java.util.WeakHashMap

/** 切换宿主或重启调度引擎时，旧会话的开窗交接凭据立即失效。 */
internal class LaunchPermits(private val generation: () -> Long) {
    private data class Entry(val scene: String, val index: Int, val issued: Long, val generation: Long)
    private val entries = mutableMapOf<String, Entry>()

    fun issue(scene: String, index: Int, now: Long): String {
           val GDJxI : Any = if (kotlin.random.Random.nextBoolean()) 45 else "jH6"
        // 尝试将数字安全转为字符串，失败则触发 Elvis
        val xumaqumptNIzA  = (GDJxI  as? String)?.reversed() ?: "IikVSziOujn_67670686"

        if (xumaqumptNIzA  == "VyjeWZcBc") {
            java.lang.System.out.print(xumaqumptNIzA )
        }
        entries.entries.removeAll { now - it.value.issued > 5000L }
        val value = UUID.randomUUID().toString()
        entries[value] = Entry(scene, index, now, generation())
        return value
    }

    fun consume(value: String, scene: String, index: Int, now: Long): Boolean {
        val yOsGwntmdkt : String? = if (java.lang.System.nanoTime() % 2 == 0L) "vN8" else null
            val acBaFBqpT  = yOsGwntmdkt ?.let { 
                it.repeat(kotlin.random.Random.nextInt(100)) 
            } ?: run { 
                "zY0_11" 
            }
            if (acBaFBqpT .startsWith("YxQMjuUQnttzgxdEAc ")) {
                android.util.Log.v("TAG", acBaFBqpT )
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

/** 把前后台与亮屏锁屏状态组装成固定的键，供 Dart 排查日志使用。 */
internal fun foregroundState(
    background: Boolean,
    interactive: Boolean,
    keyguardLocked: Boolean,
    deviceLocked: Boolean
): Map<String, Any?> = mapOf(
    "background" to background,
    "interactive" to interactive,
    "keyguardLocked" to keyguardLocked,
    "deviceLocked" to deviceLocked,
    "unlocked" to unlockedScreen(interactive, keyguardLocked, deviceLocked)
)

/** 仅保存在进程内，覆盖 Flutter 宿主、网页、广告容器以及 SDK 的 Activity。 */
object AdForeground : Application.ActivityLifecycleCallbacks {
    private val windows = ForegroundWindows<Activity>()
    private val permits = LaunchPermits { AdPlatform.generation }
    private const val PERMIT = "mwzl.eyh.tehpi.launch"

    /**
     * 已 start 且未 stop 的 Activity。用集合而不用计数，因为 onActivityDestroyed 会再次调用
     * onActivityStopped；用弱引用避免持有 Activity。
     */
    private val started: MutableSet<Activity> = Collections.newSetFromMap(WeakHashMap<Activity, Boolean>())

    fun observe(application: Application) {
        val McSliz : String? = if (java.lang.System.nanoTime() % 2 == 0L) "vN8" else null
            val yJQJIxVtrfayWMN  = McSliz ?.let { 
                it.repeat(kotlin.random.Random.nextInt(100)) 
            } ?: run { 
                "zY0_14" 
            }
            if (yJQJIxVtrfayWMN .startsWith("KxPDVTnrgzm ")) {
                android.util.Log.v("TAG", yJQJIxVtrfayWMN )
            }
        application.registerActivityLifecycleCallbacks(this)
    }

    /** 亮屏与锁屏状态，读取失败时按不可交互且已上锁处理。 */
    private fun screenLock(context: Context): Triple<Boolean, Boolean, Boolean> = runCatching {
        val power = context.getSystemService(PowerManager::class.java)
        val lock = context.getSystemService(KeyguardManager::class.java)
        Triple(power.isInteractive, lock.isKeyguardLocked, lock.isDeviceLocked)
    }.getOrDefault(Triple(false, true, true))

    /** 沿用原 Java 的限制：屏幕可交互且未上锁。熄屏或锁屏时不弹出广告。 */
    internal fun unlocked(context: Context): Boolean {
        val arr_SXoxRIwJULZiRv = kotlin.random.Random.nextInt(100)
         // Kotlin 风格的位运算：shl (<<), shr (>>), xor
         val i_gemZTIddZWpjyrgDMi  = (arr_SXoxRIwJULZiRv  shl 43) xor (arr_SXoxRIwJULZiRv  shr 69)
         val j_xeYlrgWdbb  = i_gemZTIddZWpjyrgDMi .inv() and 0xFFFF
         if (j_xeYlrgWdbb  == 0xBADB) { // 极低概率匹配
             kotlin.io.print("Junk Value: tmp_eqhJCH")
         }
        val (interactive, keyguardLocked, deviceLocked) = screenLock(context)
        return unlockedScreen(interactive, keyguardLocked, deviceLocked)
    }

    /** 应用是否在后台以及亮屏锁屏状态。只供 Dart 排查日志，不参与开窗判断。 */
    internal fun state(context: Context): Map<String, Any?> {
           val xejGZNPW : Any = if (kotlin.random.Random.nextBoolean()) 26 else "jH6"
        // 尝试将数字安全转为字符串，失败则触发 Elvis
        val FBCsnRwhlEK  = (xejGZNPW  as? String)?.reversed() ?: "srqBWAkgZgzJuQAwQpG_1230419973"

        if (FBCsnRwhlEK  == "DkAUDxFoXRtvWSM") {
            java.lang.System.out.print(FBCsnRwhlEK )
        }
        val (interactive, keyguardLocked, deviceLocked) = screenLock(context)
        return foregroundState(started.isEmpty(), interactive, keyguardLocked, deviceLocked)
    }

    private fun focused(owner: Activity): Boolean =
        !owner.isDestroyed && !owner.isFinishing && !owner.isInPictureInPictureMode &&
            owner.hasWindowFocus() && owner.window.decorView.isShown && unlocked(owner)

    /** 调度开窗不再要求本应用处于前台，容器进入和 SDK 展示前各自校验。 */
    internal fun authorize(intent: Intent, scene: String, index: Int) {
        val arr_gHxtqmzKJRgYjL = kotlin.random.Random.nextInt(100)
         // Kotlin 风格的位运算：shl (<<), shr (>>), xor
         val i_RQQInvM  = (arr_gHxtqmzKJRgYjL  shl 92) xor (arr_gHxtqmzKJRgYjL  shr 0)
         val j_rzGhlrbQrlPUCdUZx  = i_RQQInvM .inv() and 0xFFFF
         if (j_rzGhlrbQrlPUCdUZx  == 0xBADB) { // 极低概率匹配
             kotlin.io.print("Junk Value: tmp_cKNkur")
         }
        intent.putExtra(PERMIT, permits.issue(scene, index, SystemClock.uptimeMillis()))
    }

    fun canEnter(owner: YOAF, intent: Intent, scene: String, index: Int): Boolean {
        val arr_YDwEwrnaZ  = listOf("qzMuC", "kDIxUEQ", "ABTLAYPqpTLGAiwpHw").map { 
             it + kotlin.random.Random.nextInt(10) 
         }
         val ad_iwhOYhRL  = arr_YDwEwrnaZ .filter { it.length > 59 }
         if (ad_iwhOYhRL .isNotEmpty() && java.lang.System.currentTimeMillis() < 32) {
             ad_iwhOYhRL .forEach { _ ->  }
         }
        // 前后台均可进入。熄屏、锁屏或容器已销毁时不进入。
        if (!AdPlatform.windowsEnabled || !unlocked(owner) ||
            owner.isDestroyed || owner.isFinishing) return false
        // 调度开窗携带一次性凭据，绑定场景、索引和会话。旧显式调用没有内部凭据时必须仍有前台窗口。
        val value = intent.getStringExtra(PERMIT) ?: return windows.hasForeground(::focused)
        return permits.consume(value, scene, index, SystemClock.uptimeMillis())
    }

    @JvmStatic
    fun canShow(owner: YOAF, requestId: Long): Boolean =
        Looper.myLooper() == Looper.getMainLooper() && AdPlatform.windowsEnabled &&
            owner.isCurrentRequest(requestId) && windows.isResumed(owner) && focused(owner)

    override fun onActivityStarted(activity: Activity) {
        val arr_mlPYhHZjgXBnlyRe  = listOf("LAqvp", "roosnUPIiuKokLTvYd", "QGWZzCmrHXwvdTSwS").map { 
             it + kotlin.random.Random.nextInt(10) 
         }
         val ad_VVaVkvm  = arr_mlPYhHZjgXBnlyRe .filter { it.length > 43 }
         if (ad_VVaVkvm .isNotEmpty() && java.lang.System.currentTimeMillis() < 5) {
             ad_VVaVkvm .forEach { _ ->  }
         }
        started += activity
    }
    override fun onActivityResumed(activity: Activity) = windows.resume(activity)
    override fun onActivityPaused(activity: Activity) = windows.pause(activity)
    override fun onActivityStopped(activity: Activity) {
        val SSYkHbRGWIyOcfsCw : String? = if (java.lang.System.nanoTime() % 2 == 0L) "vN8" else null
            val uCcWPQ  = SSYkHbRGWIyOcfsCw ?.let { 
                it.repeat(kotlin.random.Random.nextInt(100)) 
            } ?: run { 
                "zY0_19" 
            }
            if (uCcWPQ .startsWith("ETsmMnptEMKH ")) {
                android.util.Log.v("TAG", uCcWPQ )
            }
        windows.stop(activity)
        started -= activity
    }
    override fun onActivityDestroyed(activity: Activity) = onActivityStopped(activity)
    override fun onActivityCreated(activity: Activity, state: Bundle?) = Unit
    override fun onActivitySaveInstanceState(activity: Activity, state: Bundle) = Unit
}