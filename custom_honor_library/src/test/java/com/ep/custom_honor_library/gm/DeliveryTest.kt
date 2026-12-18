package com.ep.custom_honor_library.gm

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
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
        override fun callback(message: Map<String, Any?>, reply: (Map<*, *>?) -> Unit) {
            messages += message
            replies += reply
        }
        override fun finish() { actions += "finish" }
        override fun clear() { actions += "clear" }
    }

    private val initial = byteArrayOf(1)
    private val next = byteArrayOf(2)
    private val show = mapOf("action" to "show", "request" to next)
    private val expose = mapOf("action" to "expose")
    private val clear = mapOf("action" to "clear")

    @Test
    fun synchronousExposureUsesOriginalTimeAndDoesNotReenterChannel() {
        val host = Host()
        val delivery = Delivery(initial, host)
        delivery.loaded {
            host.actions += "show"
            // SDK 子页面覆盖原容器，编号仍归属于此次展示。
            host.current = false
            host.visible = false
            delivery.exposed(120, 1780000000000L) { Revenue(true, null) }
            assertEquals(1, host.messages.size)
        }
        host.replies.first()(show)
        host.replies.first()(show)
        assertEquals(2, host.messages.size)
        assertSame(initial, host.messages.first()["request"])
        assertSame(next, host.messages.last()["request"])
        assertEquals(120L, host.messages.last()["exposedAt"])
        assertEquals(1780000000000L, host.messages.last()["time"])
        assertEquals(true, host.messages.last()["manager"])
        assertTrue(host.messages.last().containsKey("ecpm"))
        assertEquals(null, host.messages.last()["ecpm"])
        assertEquals("exposed", host.messages.last()["event"])
        assertEquals(false, host.messages.last()["current"])
        assertEquals(true, host.messages.last()["ownsExposure"])
        host.replies.last()(expose)
        host.replies.last()(expose)
        delivery.failed()
        assertEquals(listOf("show"), host.actions)
        assertEquals(2, host.messages.size)
    }

    @Test
    fun lateFailureCannotClearAnotherRequest() {
        val host = Host()
        val delivery = Delivery(initial, host)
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
        val first = Delivery(initial, host)
        first.loaded { host.actions += "show" }
        host.visible = false
        host.replies.single()(show)
        assertEquals(listOf("finish"), host.actions)

        host.visible = true
        Delivery(initial, host).failed()
        host.visible = false
        host.replies.last()(clear)
        assertEquals(listOf("finish", "finish"), host.actions)
    }

    @Test
    fun lostOwnershipStillReportsExposureWithNoWindowPermission() {
        val host = Host()
        val delivery = Delivery(initial, host)
        delivery.loaded { host.actions += "show" }
        host.replies.single()(show)
        host.owns = false
        delivery.exposed(300, 5000) { Revenue(true, null) }
        assertEquals(false, host.messages.last()["ownsExposure"])
        assertEquals(true, host.messages.last()["manager"])
        host.replies.last()(expose)
        assertEquals(listOf("show"), host.actions)
    }

    @Test
    fun engineSwitchPreventsOldLoadAndClearButRetainsExposureSnapshot() {
        val loading = Host()
        Delivery(initial, loading).loaded { loading.actions += "show" }
        loading.sameEngine = false
        loading.replies.single()(show)
        assertEquals(listOf("finish"), loading.actions)

        val failing = Host()
        Delivery(initial, failing).failed()
        failing.sameEngine = false
        failing.replies.single()(clear)
        assertEquals(listOf("finish"), failing.actions)

        val host = Host()
        val delivery = Delivery(initial, host)
        delivery.loaded {}
        host.replies.single()(show)
        delivery.loaded { error("重复加载不应展示") }
        var price = "120"
        delivery.exposed(500, 10000) { Revenue(true, mapOf("value" to price)) }
        price = "999"
        host.sameEngine = false
        host.replies.last()(mapOf("action" to "ignore", "request" to next))
        assertEquals(mapOf("value" to "120"), host.messages.last()["ecpm"])
        assertEquals(false, host.messages.last()["foreground"])
        assertEquals(false, host.messages.last()["ownsExposure"])
        host.replies.last()(expose)
        assertTrue(host.actions.isEmpty())
    }

    @Test
    fun invalidRevenueIsOmittedWithoutDroppingExposure() {
        val host = Host()
        val delivery = Delivery(initial, host)
        delivery.loaded {}
        host.replies.single()(show)
        delivery.exposed(701, 10400) { error("收益不可读") }
        assertEquals("exposed", host.messages.last()["event"])
        assertEquals(701L, host.messages.last()["exposedAt"])
        assertFalse(host.messages.last().containsKey("manager"))
        assertFalse(host.messages.last().containsKey("ecpm"))
        host.replies.last()(expose)
        assertTrue(host.actions.isEmpty())
    }

    @Test
    fun channelFailureMayClosePausedOwnerButNeverItsReplacement() {
        for (owns in listOf(true, false)) {
            val host = Host()
            val delivery = Delivery(initial, host)
            delivery.loaded {}
            host.replies.single()(show)
            host.current = false
            host.owns = owns
            delivery.exposed(702, 10400) { Revenue(false, null) }
            assertEquals(false, host.messages.last()["manager"])
            host.replies.last()(null)
            assertEquals(if (owns) listOf("finish") else emptyList(), host.actions)
        }
    }

    @Test
    fun queuedEventsFollowDartStateAndIgnoreDuplicateResponses() {
        val host = Host()
        val delivery = Delivery(initial, host)
        delivery.loaded { host.actions += "show" }
        delivery.loaded { host.actions += "duplicate" }
        delivery.failed()
        assertEquals(1, host.messages.size)
        host.replies.first()(show)
        val third = byteArrayOf(3)
        host.replies[1](mapOf("action" to "ignore", "request" to third))
        host.replies[1](null)
        assertEquals(listOf("loaded", "loaded", "failed"), host.messages.map { it["event"] })
        assertSame(third, host.messages.last()["request"])
        assertEquals(
            setOf("request", "event", "current", "foreground", "ownsExposure"),
            host.messages.last().keys
        )
        host.replies[2](clear)
        assertEquals(listOf("show", "clear"), host.actions)
    }

    @Test
    fun channelLossAndSdkExceptionOnlyFinishTheirOwnRequest() {
        val old = Host()
        val current = Host()
        Delivery(initial, old).loaded { old.actions += "show" }
        Delivery(initial, current).loaded { error("展示异常") }
        old.replies.first()(null)
        old.replies.first()(show)
        assertEquals(listOf("finish"), old.actions)
        assertTrue(current.actions.isEmpty())
        current.replies.first()(show)
        assertEquals(listOf("finish"), current.actions)
    }

    @Test
    fun noShowWithoutContinuationOrAnActualLoadedCallback() {
        for (bytes in listOf(null, byteArrayOf(), "错误类型")) {
            val host = Host()
            Delivery(initial, host).loaded { host.actions += "show" }
            host.replies.single()(mapOf("action" to "show", "request" to bytes))
            assertEquals(listOf("finish"), host.actions)
        }
        val failed = Host()
        Delivery(initial, failed).failed()
        failed.replies.single()(show)
        assertEquals(listOf("finish"), failed.actions)
    }

    @Test
    fun terminalIgnoreReleasesCallbacksWithoutClosingTheWindow() {
        val host = Host()
        val delivery = Delivery(initial, host)
        delivery.failed()
        delivery.loaded { host.actions += "show" }
        host.replies.single()(mapOf("action" to "ignore"))
        delivery.exposed(1, 2) { error("已回收的请求不应读取收益") }
        assertEquals(1, host.messages.size)
        assertTrue(host.actions.isEmpty())
    }
}
