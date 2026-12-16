package com.ep.custom_honor_library.gm

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** 模拟通道异步回包和 SDK 同步重入，不加载 Android 或广告 SDK。 */
class DeliveryTest {
    private class Host : DeliveryHost {
        override var sameEngine = true
        var current = true
        var visible = true
        var owns = true
        val actions = mutableListOf<String>()
        val messages = mutableListOf<Map<String, Any?>>()
        val replies = mutableListOf<(Map<*, *>?) -> Unit>()

        override fun current() = current
        override fun foreground() = visible
        override fun ownsExposure() = owns
        override fun decide(message: Map<String, Any?>, reply: (Map<*, *>?) -> Unit) {
            messages += message
            replies += reply
        }
        override fun fullLoaded() { actions += "loaded" }
        override fun finish() { actions += "finish" }
        override fun clear() { actions += "clear" }
        override fun advance(exposedAt: Long) { actions += "advance:$exposedAt" }
    }

    private val show = mapOf("state" to "showing", "action" to "show", "fullLoaded" to true)
    private val expose = mapOf("state" to "shown", "action" to "expose", "advance" to true)
    private val clear = mapOf("state" to "failed", "action" to "clear")

    @Test
    fun synchronousExposureUsesOriginalTimeAndDoesNotReenterChannel() {
        val host = Host()
        val delivery = Delivery("full", host)
        delivery.loaded {
            host.actions += "show"
            // SDK 子页面覆盖原容器，编号仍归属于此次展示。
            host.current = false
            host.visible = false
            delivery.exposed(120, { Revenue(true, null) }) {
                host.actions += "report"
                error("收益缺失")
            }
            assertEquals(1, host.messages.size)
        }
        host.replies.first()(show)
        host.replies.first()(show)
        assertEquals(2, host.messages.size)
        assertEquals("loading", host.messages.first()["state"])
        assertEquals("showing", host.messages.last()["state"])
        assertEquals("exposed", host.messages.last()["event"])
        assertEquals(false, host.messages.last()["current"])
        assertEquals(true, host.messages.last()["ownsExposure"])
        host.replies.last()(expose)
        host.replies.last()(expose)
        delivery.failed()
        assertEquals(listOf("loaded", "show", "report", "advance:120"), host.actions)
        assertEquals(2, host.messages.size)
    }

    @Test
    fun lateFailureCannotClearAnotherRequest() {
        val host = Host()
        val delivery = Delivery("splash", host)
        delivery.failed()
        delivery.loaded { error("过期加载不应展示") }
        assertEquals(1, host.messages.size)
        host.current = false
        host.owns = false
        host.replies.single()(clear)
        assertTrue(host.actions.isEmpty())
        assertEquals(1, host.messages.size)
    }

    @Test
    fun lostFocusPreventsShowAndGlobalClear() {
        val host = Host()
        val first = Delivery("full", host)
        first.loaded { host.actions += "show" }
        host.visible = false
        host.replies.single()(show)
        assertEquals(listOf("loaded", "finish"), host.actions)

        host.visible = true
        Delivery("splash", host).failed()
        host.visible = false
        host.replies.last()(clear)
        assertEquals(listOf("loaded", "finish", "finish"), host.actions)
    }

    @Test
    fun lostOwnershipSuppressesAdvanceButNotActualRevenue() {
        val host = Host()
        val delivery = Delivery("splash", host)
        delivery.loaded { host.actions += "show" }
        host.replies.single()(mapOf("state" to "showing", "action" to "show"))
        delivery.exposed(300, { Revenue(true, null) }) { host.actions += "report" }
        host.owns = false
        host.replies.last()(expose)
        assertEquals(listOf("show", "report"), host.actions)
    }

    @Test
    fun engineSwitchPreventsOldLoadAndClearButRetainsExposureSnapshot() {
        val loading = Host()
        Delivery("full", loading).loaded { loading.actions += "show" }
        loading.sameEngine = false
        loading.replies.single()(show)
        assertEquals(listOf("finish"), loading.actions)

        val failing = Host()
        Delivery("splash", failing).failed()
        failing.sameEngine = false
        failing.replies.single()(clear)
        assertEquals(listOf("finish"), failing.actions)

        val host = Host()
        val delivery = Delivery("full", host)
        delivery.loaded {}
        host.replies.single()(show)
        var price = "120"
        delivery.exposed(500, { Revenue(true, mapOf("value" to price)) }) {
            host.actions += it.ecpm?.get("value").toString()
        }
        price = "999"
        host.sameEngine = false
        host.replies.last()(expose)
        assertEquals(listOf("loaded", "120"), host.actions)
    }

    @Test
    fun invalidRevenueIsNotReportedButStillAdvances() {
        val host = Host()
        val delivery = Delivery("full", host)
        delivery.loaded {}
        host.replies.single()(show)
        delivery.exposed(701, { error("收益不可读") }) { host.actions += "report" }
        host.replies.last()(expose)
        assertEquals(listOf("loaded", "advance:701"), host.actions)
    }

    @Test
    fun channelFailureMayClosePausedOwnerButNeverItsReplacement() {
        for (owns in listOf(true, false)) {
            val host = Host()
            val delivery = Delivery("splash", host)
            delivery.loaded {}
            host.replies.single()(mapOf("state" to "showing", "action" to "show"))
            host.current = false
            host.owns = owns
            delivery.exposed(702, { Revenue(false, null) }) { host.actions += "report" }
            host.replies.last()(null)
            assertEquals(if (owns) listOf("finish") else emptyList(), host.actions)
        }
    }

    @Test
    fun queuedEventsFollowDartStateAndIgnoreDuplicateResponses() {
        val host = Host()
        val delivery = Delivery("splash", host)
        delivery.loaded { host.actions += "show" }
        delivery.loaded { host.actions += "duplicate" }
        delivery.failed()
        assertEquals(1, host.messages.size)
        host.replies.first()(mapOf("state" to "showing", "action" to "show"))
        host.replies[1](mapOf("state" to "showing", "action" to "ignore"))
        host.replies[1](null)
        assertEquals(listOf("loaded", "loaded", "failed"), host.messages.map { it["event"] })
        host.replies[2](clear)
        assertEquals(listOf("show", "clear"), host.actions)
    }

    @Test
    fun channelLossAndSdkExceptionOnlyFinishTheirOwnRequest() {
        val old = Host()
        val current = Host()
        Delivery("full", old).loaded { old.actions += "show" }
        Delivery("full", current).loaded { error("展示异常") }
        old.replies.first()(null)
        old.replies.first()(show)
        assertEquals(listOf("finish"), old.actions)
        assertTrue(current.actions.isEmpty())
        current.replies.first()(show)
        assertEquals(listOf("loaded", "finish"), current.actions)
    }
}
