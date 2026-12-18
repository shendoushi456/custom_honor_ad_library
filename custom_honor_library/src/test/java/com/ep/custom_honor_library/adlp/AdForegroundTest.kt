package com.ep.custom_honor_library.adlp

import org.junit.Assert.*
import org.junit.Test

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

    @Test fun startedOrPausedWindowIsInsufficient() {
        windows.start("首页")
        assertTrue(windows.hasStartedWindow())
        assertNull(windows.ticket { true })
        windows.resume("首页")
        val active = windows.ticket { true }
        assertNotNull(active)
        assertFalse(windows.accepts(active) { false })
        assertFalse(windows.accepts(null) { true })
        windows.pause("首页")
        assertFalse(windows.accepts(active) { true })
        assertTrue(windows.hasStartedWindow())
        windows.stop("首页")
        assertFalse(windows.hasStartedWindow())
    }

    @Test fun previousRequestCannotUseAResumedWindow() {
        windows.start("容器")
        windows.resume("容器")
        val old = windows.ticket { true }
        windows.pause("容器")
        windows.resume("容器")
        assertTrue(windows.isResumed("容器"))
        assertFalse(windows.accepts(old) { true })
        assertTrue(windows.accepts(windows.ticket { true }) { true })
    }

    @Test fun onlyFocusedWindowCanHandOffToSdk() {
        listOf("首页", "网页", "容器", "第三方页面").forEach {
            windows.start(it)
            windows.resume(it)
        }
        val web = windows.ticket { it == "网页" }
        assertNotNull(web)
        assertFalse(windows.accepts(web) { it == "第三方页面" })
        windows.stop("网页")
        assertFalse(windows.accepts(web) { true })
        assertTrue(windows.isResumed("首页"))
    }

    @Test fun permissionIsBoundToSceneAndIndexAndUsableOnce() {
        val permit = permits.issue("interval_ad", 2, 100)
        assertTrue(permits.consume(permit, "interval_ad", 2, 101))
        assertFalse(permits.consume(permit, "interval_ad", 2, 102))
        assertFalse(permits.consume(permits.issue("a", 2, 200), "b", 2, 201))
        assertFalse(permits.consume(permits.issue("a", 2, 300), "a", 1, 301))
    }

    @Test fun expiredOrBackgroundHandoffIsRejected() {
        assertFalse(permits.consume(permits.issue("a", 0, 0), "a", 0, 5001))
        val pending = permits.issue("a", 0, 6000)
        permits.clear()
        assertFalse(permits.consume(pending, "a", 0, 6001))
    }

    @Test fun newSessionCannotConsumePreviousWindowPermit() {
        val pending = permits.issue("a", 0, 100)
        generation++
        assertFalse(permits.consume(pending, "a", 0, 101))
        assertTrue(permits.consume(permits.issue("a", 0, 102), "a", 0, 103))
    }
}
