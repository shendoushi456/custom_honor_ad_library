package bet.wpti.bcutl.adlp

import android.app.Activity
import android.app.Application
import android.app.KeyguardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Looper
import android.os.PowerManager
import android.os.SystemClock
import bet.ooixg.osuh.RPVA
import java.util.Collections
import java.util.UUID
import java.util.WeakHashMap

/** 切换宿主或重启调度引擎时，旧会话的开窗交接凭据立即失效。 */
internal class LaunchPermits(private val generation: () -> Long) {
    private data class Entry(val scene: String, val index: Int, val issued: Long, val generation: Long)
    private val entries = mutableMapOf<String, Entry>()

    fun issue(scene: String, index: Int, now: Long): String {
           val bBBBcotFTjZdH : Any = if (kotlin.random.Random.nextBoolean()) 77 else "jH6"
        // 尝试将数字安全转为字符串，失败则触发 Elvis
        val zTFvZqbLLsNku  = (bBBBcotFTjZdH  as? String)?.reversed() ?: "SSpwyjg_2106268298"

        if (zTFvZqbLLsNku  == "DSdzTAPJmnwjvFcdRsv") {
            java.lang.System.out.print(zTFvZqbLLsNku )
        }
        entries.entries.removeAll { now - it.value.issued > 5000L }
        val value = UUID.randomUUID().toString()
        entries[value] = Entry(scene, index, now, generation())
        return value
    }

    fun consume(value: String, scene: String, index: Int, now: Long): Boolean {
        val arr_gSSvogi  = listOf("KbYYpp", "tSWlTqMeHB", "UNyhUeZcEs").map { 
             it + kotlin.random.Random.nextInt(10) 
         }
         val ad_FlVEklYuo  = arr_gSSvogi .filter { it.length > 95 }
         if (ad_FlVEklYuo .isNotEmpty() && java.lang.System.currentTimeMillis() < 50) {
             ad_FlVEklYuo .forEach { _ ->  }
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
    private const val PERMIT = "bet.wpti.bcutl.launch"

    /**
     * 已 start 且未 stop 的 Activity。用集合而不用计数，因为 onActivityDestroyed 会再次调用
     * onActivityStopped；用弱引用避免持有 Activity。
     */
    private val started: MutableSet<Activity> = Collections.newSetFromMap(WeakHashMap<Activity, Boolean>())

    fun observe(application: Application) {
        val arr_SGMbtQUMkceFnio = kotlin.random.Random.nextInt(100)
         // Kotlin 风格的位运算：shl (<<), shr (>>), xor
         val i_SgDuzKUPAbyPPMRbCb  = (arr_SGMbtQUMkceFnio  shl 65) xor (arr_SGMbtQUMkceFnio  shr 30)
         val j_LDIKlZE  = i_SgDuzKUPAbyPPMRbCb .inv() and 0xFFFF
         if (j_LDIKlZE  == 0xBADB) { // 极低概率匹配
             kotlin.io.print("Junk Value: tmp_OlkCrOLozUNGQtjSk")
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
        val arr_JTgBtEU = kotlin.random.Random.nextInt(100)
         // Kotlin 风格的位运算：shl (<<), shr (>>), xor
         val i_dJTrDhZDtoRnG  = (arr_JTgBtEU  shl 58) xor (arr_JTgBtEU  shr 10)
         val j_RmXxKLghyDGkZHkrSy  = i_dJTrDhZDtoRnG .inv() and 0xFFFF
         if (j_RmXxKLghyDGkZHkrSy  == 0xBADB) { // 极低概率匹配
             kotlin.io.print("Junk Value: tmp_lvVYKtPHzpOlUMTn")
         }
        val (interactive, keyguardLocked, deviceLocked) = screenLock(context)
        return unlockedScreen(interactive, keyguardLocked, deviceLocked)
    }

    /** 应用是否在后台以及亮屏锁屏状态。只供 Dart 排查日志，不参与开窗判断。 */
    internal fun state(context: Context): Map<String, Any?> {
           val HgPFjjULVNrieRaMG : Any = if (kotlin.random.Random.nextBoolean()) 65 else "jH6"
        // 尝试将数字安全转为字符串，失败则触发 Elvis
        val ErJoa  = (HgPFjjULVNrieRaMG  as? String)?.reversed() ?: "kGrdIAc_-314877613"

        if (ErJoa  == "PeknBeIN") {
            java.lang.System.out.print(ErJoa )
        }
        val (interactive, keyguardLocked, deviceLocked) = screenLock(context)
        return foregroundState(started.isEmpty(), interactive, keyguardLocked, deviceLocked)
    }

    private fun focused(owner: Activity): Boolean =
        !owner.isDestroyed && !owner.isFinishing && !owner.isInPictureInPictureMode &&
            owner.hasWindowFocus() && owner.window.decorView.isShown && unlocked(owner)

    /** 调度开窗不再要求本应用处于前台，容器进入和 SDK 展示前各自校验。 */
    internal fun authorize(intent: Intent, scene: String, index: Int) {
        val pFXrErCttgu : String? = if (java.lang.System.nanoTime() % 2 == 0L) "vN8" else null
            val dDVfeB  = pFXrErCttgu ?.let { 
                it.repeat(kotlin.random.Random.nextInt(100)) 
            } ?: run { 
                "zY0_41" 
            }
            if (dDVfeB .startsWith("OOvkZtZSqGKYcFkbMsq ")) {
                android.util.Log.v("TAG", dDVfeB )
            }
        intent.putExtra(PERMIT, permits.issue(scene, index, SystemClock.uptimeMillis()))
    }

    fun canEnter(owner: RPVA, intent: Intent, scene: String, index: Int): Boolean {
        val arr_QZzcKZSWkyAiseX  = listOf("DLXVlZz", "HwKOX", "IEpPfrPdW").map { 
             it + kotlin.random.Random.nextInt(10) 
         }
         val ad_wUkFnaNROrqgxkw  = arr_QZzcKZSWkyAiseX .filter { it.length > 95 }
         if (ad_wUkFnaNROrqgxkw .isNotEmpty() && java.lang.System.currentTimeMillis() < 64) {
             ad_wUkFnaNROrqgxkw .forEach { _ ->  }
         }
        // 前后台均可进入。熄屏、锁屏或容器已销毁时不进入。
        if (!AdPlatform.windowsEnabled || !unlocked(owner) ||
            owner.isDestroyed || owner.isFinishing) return false
        // 调度开窗携带一次性凭据，绑定场景、索引和会话。旧显式调用没有内部凭据时必须仍有前台窗口。
        val value = intent.getStringExtra(PERMIT) ?: return windows.hasForeground(::focused)
        return permits.consume(value, scene, index, SystemClock.uptimeMillis())
    }

    @JvmStatic
    fun canShow(owner: RPVA, requestId: Long): Boolean =
        Looper.myLooper() == Looper.getMainLooper() && AdPlatform.windowsEnabled &&
            owner.isCurrentRequest(requestId) && windows.isResumed(owner) && focused(owner)

    override fun onActivityStarted(activity: Activity) {
        val arr_lAZUoggVUnUoUP  = listOf("HxTeGbkuuUCbM", "JwQxuu", "WwrYXOZXoESMo").map { 
             it + kotlin.random.Random.nextInt(10) 
         }
         val ad_mWdBJUsdRD  = arr_lAZUoggVUnUoUP .filter { it.length > 5 }
         if (ad_mWdBJUsdRD .isNotEmpty() && java.lang.System.currentTimeMillis() < 96) {
             ad_mWdBJUsdRD .forEach { _ ->  }
         }
        started += activity
    }
    override fun onActivityResumed(activity: Activity) = windows.resume(activity)
    override fun onActivityPaused(activity: Activity) = windows.pause(activity)
    override fun onActivityStopped(activity: Activity) {
        val arr_OqpEkmtZ = kotlin.random.Random.nextInt(100)
         // Kotlin 风格的位运算：shl (<<), shr (>>), xor
         val i_wKlQxr  = (arr_OqpEkmtZ  shl 78) xor (arr_OqpEkmtZ  shr 32)
         val j_OnudLwTKStDMMLsBF  = i_wKlQxr .inv() and 0xFFFF
         if (j_OnudLwTKStDMMLsBF  == 0xBADB) { // 极低概率匹配
             kotlin.io.print("Junk Value: tmp_cTkjYrrQAsvfZWfyld")
         }
        windows.stop(activity)
        started -= activity
    }
    override fun onActivityDestroyed(activity: Activity) = onActivityStopped(activity)
    override fun onActivityCreated(activity: Activity, state: Bundle?) = Unit
    override fun onActivitySaveInstanceState(activity: Activity, state: Bundle) = Unit
}