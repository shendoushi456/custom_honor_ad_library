package com.ep.custom_honor_library.adlp

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

/** 供反射调用的样例，参数声明为父类以核对按实际参数类型匹配。 */
class BridgeFixture {
    companion object {
        var initialized = 0

        @JvmStatic
        fun init(context: Any, service: String) {
            initialized++
        }

        @JvmStatic
        fun launch(context: Any, intent: String): Boolean = intent != "拒绝"

        @JvmStatic
        fun broken(context: Any, service: String) {
            throw IllegalStateException("原生失败")
        }
    }
}

class AdNativeBridgeTest {
    private val context = Any()
    private val target = BridgeFixture::class.java.name

    @Test fun preparesOnlyOncePerProcess() {
        val bridge = AdNativeBridge()
        BridgeFixture.initialized = 0
        bridge.prepare(target, "init", "launch", context, "服务一")
        bridge.prepare(target, "init", "launch", context, "服务二")
        assertEquals(1, BridgeFixture.initialized)
    }

    @Test fun opensOnlyAfterPreparationAndReportsTargetResult() {
        val bridge = AdNativeBridge()
        assertFalse(bridge.open(context, "页面"))
        bridge.prepare(target, "init", "launch", context, "服务")
        assertTrue(bridge.open(context, "页面"))
        assertFalse(bridge.open(context, "拒绝"))
    }

    @Test fun failedPreparationLeavesTheBridgeUnreadyAndCanBeRetried() {
        val bridge = AdNativeBridge()
        assertThrows(NoSuchMethodException::class.java) {
            bridge.prepare(target, "missing", "launch", context, "服务")
        }
        assertFalse(bridge.open(context, "页面"))
        bridge.prepare(target, "init", "launch", context, "服务")
        assertTrue(bridge.open(context, "页面"))
    }

    @Test fun targetFailureIsReportedWithoutTheReflectionWrapper() {
        val bridge = AdNativeBridge()
        val error = assertThrows(IllegalStateException::class.java) {
            bridge.prepare(target, "broken", "launch", context, "服务")
        }
        assertEquals("原生失败", error.message)
    }

    @Test fun registeredTargetOpensWithoutInitialization() {
        val bridge = AdNativeBridge()
        BridgeFixture.initialized = 0
        bridge.register(target, "launch")
        assertEquals(0, BridgeFixture.initialized)
        assertTrue(bridge.open(context, "页面"))
    }

    @Test fun registerRejectsUnknownTarget() {
        val bridge = AdNativeBridge()
        assertThrows(ClassNotFoundException::class.java) {
            bridge.register("missing.Proxy", "launch")
        }
        assertFalse(bridge.open(context, "页面"))
    }

    @Test fun callFindsStaticMethodByNameAndReturnsItsResult() {
        BridgeFixture.initialized = 0
        assertEquals(true, AdNativeBridge.call(target, "launch", listOf(context, "页面")))
        AdNativeBridge.call(target, "init", listOf(context, "服务"))
        assertEquals(1, BridgeFixture.initialized)
        assertThrows(NoSuchMethodException::class.java) {
            AdNativeBridge.call(target, "launch", listOf(context, "页面", "多余"))
        }
    }
}
