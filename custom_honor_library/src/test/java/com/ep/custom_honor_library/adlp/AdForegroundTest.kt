package com.ep.custom_honor_library.adlp

import org.junit.Assert.*
import org.junit.Test

/** 开窗不再依赖前台窗口。这里只覆盖仍保留的亮屏解锁条件、容器恢复状态、一次性交接凭据和状态 Map 的组装。 */
class AdForegroundTest {
    private val windows = ForegroundWindows<String>()
    private var generation = 1L
    private val permits = LaunchPermits { generation }

    @Test fun requireInteractiveAndBothLockChecksToPass() {
        assertTrue(unlockedScreen(true, false, false))
        assertFalse(unlockedScreen(false, false, false))
        assertFalse(unlockedScreen(true, true, false))
        assertFalse(unlockedScreen(true, false, true))
        assertFalse(unlockedScreen(true, true, true))
    }

    @Test fun stateMapUsesFixedKeysAndDerivesUnlockedFromTheThreeFlags() {
        assertEquals(
            mapOf(
                "background" to true, "interactive" to false,
                "keyguardLocked" to true, "deviceLocked" to true, "unlocked" to false
            ),
            foregroundState(true, false, true, true)
        )
        assertEquals(
            mapOf(
                "background" to false, "interactive" to true,
                "keyguardLocked" to false, "deviceLocked" to false, "unlocked" to true
            ),
            foregroundState(false, true, false, false)
        )
        // 读取失败时的默认组合（不可交互、已上锁）与亮屏但任一锁屏标志一样判定为未解锁。
        assertFalse(foregroundState(false, false, true, true)["unlocked"] as Boolean)
        assertFalse(foregroundState(false, true, true, false)["unlocked"] as Boolean)
        assertEquals(
            setOf("background", "deviceLocked", "interactive", "keyguardLocked", "unlocked"),
            foregroundState(true, true, true, true).keys
        )
    }

    @Test fun pausedWindowLosesForegroundUntilItResumesAgain() {
        windows.resume("容器")
        assertTrue(windows.isResumed("容器"))
        assertTrue(windows.hasForeground { true })
        windows.pause("容器")
        assertFalse(windows.isResumed("容器"))
        assertFalse(windows.hasForeground { true })
        windows.resume("容器")
        windows.stop("容器")
        assertFalse(windows.isResumed("容器"))
        windows.stop("未恢复的页面")
        assertFalse(windows.hasForeground { true })
    }

    @Test fun legacyEntryStillNeedsAFocusedForegroundWindow() {
        windows.resume("首页")
        windows.resume("网页")
        assertFalse(windows.hasForeground { it == "容器" })
        assertTrue(windows.hasForeground { it == "网页" })
        windows.pause("网页")
        windows.pause("首页")
        assertFalse(windows.hasForeground { true })
    }

    @Test fun permissionIsBoundToSceneAndIndexAndUsableOnce() {
        val permit = permits.issue("interval_ad", 2, 100)
        assertTrue(permits.consume(permit, "interval_ad", 2, 101))
        assertFalse(permits.consume(permit, "interval_ad", 2, 102))
        assertFalse(permits.consume(permits.issue("a", 2, 200), "b", 2, 201))
        assertFalse(permits.consume(permits.issue("a", 2, 300), "a", 1, 301))
    }

    @Test fun expiredHandoffIsRejected() {
        assertFalse(permits.consume(permits.issue("a", 0, 0), "a", 0, 5001))
        assertTrue(permits.consume(permits.issue("a", 0, 6000), "a", 0, 11000))
    }

    @Test fun newSessionCannotConsumePreviousWindowPermit() {
        val pending = permits.issue("a", 0, 100)
        generation++
        assertFalse(permits.consume(pending, "a", 0, 101))
        assertTrue(permits.consume(permits.issue("a", 0, 102), "a", 0, 103))
    }
}
