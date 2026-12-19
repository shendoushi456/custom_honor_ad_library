package com.ep.custom_honor_library.adlp

import com.ep.custom_honor_library.CommonAPI
import org.junit.Assert.*
import org.junit.Test

/** 使用真实事件通道、虚拟系统时钟和内存存储。只模拟 Dart 的单次回包、V2 结果及设备操作。 */
class AdEventPortTest {
    private class Device : AdDevice {
        var now = 0L
        val at = mutableListOf<Pair<Long, () -> Unit>>()
        /** 每次到期事件交给原生的窗口指令，不含任何前台信息。 */
        val windows = mutableListOf<Map<*, *>>()
        val store = mutableMapOf<String, Any?>("total" to 0L, "lastReport" to 0L, "sdk" to 33)
        var approved = false
        var attempts = 0
        var idles = 0
        lateinit var idle: () -> Unit
        /** 设备参数查询的 from 参数；标识回调由测试手动触发。 */
        val requested = mutableListOf<String?>()
        lateinit var identified: () -> Unit
        override fun uptime() = now
        override fun wallTime() = now + 1700000000000L
        override fun at(time: Long, action: () -> Unit) {
            at.add(time to action)
        }
        override fun idle(action: () -> Unit) {
            idles++
            idle = action
        }
        override fun window(commands: Map<*, *>) { windows.add(commands) }
        override fun oaid(callback: (Boolean) -> Unit) {
            attempts++
            callback(false)
        }
        override fun configured() { approved = true }
        override fun read() = store.toMap()
        override fun write(fields: Map<*, *>) {
            for ((key, value) in fields) store[key as String] = value
        }
        override fun device(from: String?, reply: (Map<String, Any?>) -> Unit) {
            requested.add(from)
            identified = { reply(mapOf("from" to from, "oaid" to true)) }
        }
        fun until(time: Long) {
            while (true) {
                val next = at.minByOrNull { it.first } ?: break
                if (next.first > time) break
                at.remove(next)
                now = maxOf(now, next.first)
                next.second()
            }
            now = time
        }
    }

    private val device = Device()
    private val port = AdEventPort(device)
    private val session = port.session
    private val messages = mutableListOf<Map<String, Any>>()
    private val replies = mutableListOf<(Map<*, *>?) -> Unit>()
    private val engine = AdPlanner { message, reply -> messages.add(message); replies.add(reply) }
    private val last get() = messages.last()
    private val data get() = last["data"] as Map<*, *>
    private val empty = emptyMap<String, Any>()
    private fun answer(result: Map<*, *> = empty) = replies.last()(result)
    private fun count(operation: String) = messages.count { it["operation"] == operation }
    private fun job(delay: Long, target: String = "schedule", data: Map<*, *> = mapOf("kind" to "interval")) =
        mapOf("delayMs" to delay, "target" to target, "event" to data)

    private fun configure(oaid: Map<*, *> = empty) {
        session.connect(engine)
        port.initialize()
        assertEquals("initialize", last["operation"])
        answer(mapOf("oaid" to true))
        assertEquals(mapOf("first" to true, "hasOaid" to false), data)
        assertTrue(device.requested.isEmpty())
        answer(oaid)
        // Dart 完成 V2 配置请求后送回结果，原生只转成事件。
        assertTrue(device.requested.isEmpty())
        port.received("config", 0, "配置")
        assertEquals("configResponse", last["operation"])
        assertEquals(mapOf("code" to 0, "body" to "配置"), data)
        answer(mapOf("configured" to true, "snapshot" to byteArrayOf(1), "idle" to true))
        assertTrue(device.approved)
        assertFalse(port.windowsEnabled)
    }

    private fun start(vararg jobs: Map<*, *>) {
        configure()
        device.idle()
        assertEquals("idle", last["operation"])
        assertArrayEquals(byteArrayOf(1), last["snapshot"] as ByteArray)
        answer(mapOf("enableWindows" to true, "snapshot" to byteArrayOf(2), "jobs" to jobs.toList()))
        assertTrue(port.windowsEnabled)
    }

    private fun exposure(time: Long, owns: () -> Boolean = { true }) {
        port.callback(mapOf(
            "request" to byteArrayOf(8), "event" to "exposed", "ownsExposure" to true,
            "exposedAt" to time, "time" to device.wallTime()
        ), session.generation, owns) {}
    }
    private val next = mapOf("action" to "expose", "jobs" to listOf(
        job(5000, data = mapOf("kind" to "advance", "scene" to "a", "index" to 2))
    ))

    @Test fun noAutonomousConfigurationOrScheduleWhenDartDeclines() {
        session.connect(engine)
        port.initialize()
        answer()
        var closed = false
        port.select("test", 0) { closed = it == null }
        device.until(100000L)
        assertTrue(closed)
        assertFalse(port.windowsEnabled)
        assertEquals(0, device.attempts)
        assertEquals(1, messages.size)
        assertTrue(device.requested.isEmpty())
        assertTrue(messages.none { it["operation"] == "configResponse" })
    }

    @Test fun configurationRetryIsOnlyTheOneRequestedByDart() {
        configure(mapOf("jobs" to listOf(job(3749L, "configRetry", empty))))
        device.until(3748L)
        assertEquals(1, device.attempts)
        device.until(3749L)
        assertEquals("configRetry", last["operation"])
        answer(mapOf("oaid" to false))
        assertEquals(mapOf("first" to false, "hasOaid" to false), data)
        answer()
        device.until(38000L)
        assertEquals(2, device.attempts)
        // 未收到 Dart 的新结果时，原生不会自行产生第二次配置结果。
        assertEquals(1, count("configResponse"))
        assertTrue(device.requested.isEmpty())
    }

    @Test fun windowCommandsDoNotDependOnAForegroundWindow() {
        start(job(0))
        // 空闲事件开通后的指令先到达一次。
        assertEquals(1, device.windows.size)
        device.until(0L)
        assertEquals("schedule", last["operation"])
        assertEquals(mapOf("kind" to "interval"), data)
        assertArrayEquals(byteArrayOf(2), last["snapshot"] as ByteArray)
        device.until(120L)
        val reply = replies.last()
        val open = mapOf("scene" to "interval_ad", "index" to 0)
        reply(mapOf("open" to open, "jobs" to listOf(job(1000))))
        // 同一事件只执行第一次回复的指令，晚到的回复不再开窗。
        reply(mapOf("open" to mapOf("scene" to "later" to 0), "jobs" to listOf(job(1500))))
        assertEquals(listOf(null, open), device.windows.map { it["open"] })
        device.until(999L)
        assertEquals(2, device.windows.size)
        device.until(1000L)
        assertFalse(last.containsKey("snapshot"))
        answer()
        assertEquals(3, device.windows.size)
        device.until(1600L)
        assertEquals(2, messages.count { it["operation"] == "schedule" })
    }

    @Test fun detachedEngineOnlyRecomputesFutureAlarms() {
        start(job(1000L))
        session.disconnect(engine)
        device.until(2500L)
        session.connect(engine)
        assertEquals(1500L, last["missedMs"])
        answer(mapOf("clearBefore" to true, "jobs" to listOf(job(58500))))
        // 恢复计算只排定未来时钟，不执行窗口指令。
        assertEquals(1, device.windows.size)
        device.until(60999L)
        assertEquals(1, messages.count { it["operation"] == "schedule" })
        device.until(61000L)
        assertFalse(last.containsKey("missedMs"))
        answer()
        assertEquals(2, device.windows.size)
    }

    @Test fun missedDeadlineInQueueDoesNotRunWindowCommands() {
        start(job(100L))
        port.wallpaper("事件", device.wallTime())
        device.until(10100L)
        assertEquals("wallpaper", last["operation"])
        answer()
        assertEquals("schedule", last["operation"])
        assertEquals(10000L, last["missedMs"])
        answer(mapOf("clearBefore" to true))
        assertEquals(1, device.windows.size)
    }

    @Test fun loadingPrecedesTimerWithoutChangingDueWindowOrDeadline() {
        start(job(5000L))
        device.until(4999L)
        port.callback(mapOf("event" to "loaded"), session.generation, { false }) {}
        device.until(5000L)
        assertEquals("delivery", last["operation"])
        device.until(5050L)
        answer(mapOf("snapshot" to byteArrayOf(3), "action" to "show"))
        assertEquals("schedule", last["operation"])
        assertArrayEquals(byteArrayOf(3), last["snapshot"] as ByteArray)
        answer(mapOf("jobs" to listOf(job(10000))))
        assertEquals(2, device.windows.size)
        device.until(14999L)
        assertEquals(1, messages.count { it["operation"] == "schedule" })
        device.until(15000L)
        assertEquals(2, messages.count { it["operation"] == "schedule" })
    }

    @Test fun sessionChangeInvalidatesLoadingAndQueuedWindow() {
        start(job(50L))
        val generation = session.generation
        val actions = mutableListOf<Map<*, *>?>()
        port.callback(mapOf("event" to "loaded"), generation, { false }) { actions.add(it) }
        val old = replies.last()
        device.until(100L)
        session.disconnect(engine)
        session.connect(engine)
        port.callback(mapOf("event" to "failed"), generation, { false }) { actions.add(it) }
        assertEquals(listOf(null, null), actions)
        old(mapOf("snapshot" to byteArrayOf(8)))
        assertEquals(50L, last["missedMs"])
        assertArrayEquals(byteArrayOf(2), last["snapshot"] as ByteArray)
        answer(mapOf("open" to empty))
        assertEquals(1, device.windows.size)
    }

    @Test fun exposureUsesSdkTimeAndOnlyItsOwnSessionCanAdvance() {
        start()
        device.until(190L)
        exposure(100L)
        device.until(320L)
        answer(next)
        device.until(5099L)
        assertEquals("delivery", last["operation"])
        device.until(5100L)
        assertEquals("schedule", last["operation"])
        assertEquals("advance", data["kind"])
        session.disconnect(engine)
        session.connect(engine)
        answer(mapOf("clearBefore" to true))
        assertEquals(1, device.windows.size)
    }

    @Test fun disconnectAfterExposureDoesNotReplayScheduledAdvance() {
        start()
        exposure(0L)
        answer(next)
        session.disconnect(engine)
        session.connect(engine)
        device.until(6000L)
        assertEquals("delivery", last["operation"])
    }

    @Test fun realExposureSurvivesReconnectButCannotOpenAnotherWindow() {
        start()
        exposure(0L)
        val old = replies.last()
        val uuid = data["uuid"]
        session.disconnect(engine)
        session.connect(engine)
        assertEquals(false, data["ownsExposure"])
        assertEquals(uuid, data["uuid"])
        old(next)
        answer(next)
        device.until(6000L)
        // 曝光在重连后重新交给 Dart，原生不再附带统计请求。
        assertEquals(2, count("delivery"))
        assertEquals("delivery", last["operation"])
    }

    @Test fun timeoutDuringExposureReportsOnlyOnceAndSuppressesLateAdvance() {
        start()
        exposure(0L)
        device.until(10000L)
        assertEquals(10000L, last["missedMs"])
        answer(next)
        device.until(16000L)
        assertEquals("delivery", last["operation"])
        assertEquals(2, count("delivery"))
    }

    @Test fun losingOwnershipWhileAwaitingReplyKeepsOnlyRevenue() {
        start()
        var owns = true
        exposure(0L) { owns }
        owns = false
        answer(next)
        device.until(6000L)
        assertEquals("delivery", last["operation"])
        assertEquals(1, count("delivery"))
        assertEquals(0, count("schedule"))
    }

    @Test fun storageWritesAndActiveConfirmationOnlyComeFromDart() {
        start(job(5000L, "lifetime", mapOf("phase" to "first")))
        device.until(5000L)
        assertEquals("first", data["phase"])
        assertEquals(device.wallTime(), data["now"])
        assertTrue(device.requested.isEmpty())
        answer(mapOf("write" to mapOf("total" to 19L)))
        assertEquals(19L, device.store["total"])
        port.received("active", 0, null)
        assertEquals("success", data["phase"])
        assertEquals(19L, data["total"])
        answer(mapOf("write" to mapOf("total" to 0L)))
        assertEquals(0L, device.store["total"])
        assertEquals(1, count("configResponse"))
        assertEquals(listOf("first", "success"), messages.filter { it["operation"] == "lifetime" }
            .map { (it["data"] as Map<*, *>)["phase"] })
        assertTrue(device.requested.isEmpty())
    }

    @Test fun disallowedCommandsCannotOpenAWindowOrTriggerAnotherService() {
        start(job(1L, "configRetry"), job(-1), job(2L, "unknown"))
        port.wallpaper("事件", device.wallTime())
        answer(mapOf("clearBefore" to true, "jobs" to listOf(job(1L))))
        device.until(11000L)
        assertEquals(1, device.windows.size)
        assertEquals(1, device.attempts)
        assertEquals("wallpaper", last["operation"])
    }

    @Test fun configResultFromDartBecomesOneConfigResponseAndOnlyDartDecidesWhatFollows() {
        session.connect(engine)
        port.received("config", 7, "{\"a\":1}")
        assertEquals("configResponse", last["operation"])
        assertEquals(mapOf("code" to 7, "body" to "{\"a\":1}"), data)
        assertFalse(device.approved)
        answer(mapOf("configured" to false, "idle" to true, "snapshot" to byteArrayOf(1)))
        assertFalse(device.approved)
        assertEquals(0, device.idles)
        port.received("config", 0, null)
        assertEquals(mapOf("code" to 0, "body" to null), data)
        answer(mapOf("configured" to true, "idle" to true))
        // 没有快照时同样不生效。
        assertFalse(device.approved)
        assertEquals(0, device.idles)
        port.received("config", 0, "")
        answer(mapOf("configured" to true, "snapshot" to byteArrayOf(1), "idle" to true))
        assertTrue(device.approved)
        assertEquals(1, device.idles)
        device.idle()
        assertEquals("idle", last["operation"])
        assertTrue(device.requested.isEmpty())
    }

    @Test fun activeResultFromDartOnlyRaisesTheLifetimeSuccessPhase() {
        session.connect(engine)
        port.received("active", 0, null)
        assertEquals("lifetime", last["operation"])
        assertEquals("success", data["phase"])
        assertEquals(device.wallTime(), data["now"])
        assertTrue(device.requested.isEmpty())
        answer()
        // 请求体内容不再回传，原生只识别 action。
        port.received("active", 0, "忽略")
        assertEquals("lifetime", last["operation"])
        assertEquals(2, count("lifetime"))
        assertEquals("success", data["phase"])
        assertFalse(data.containsKey("body"))
    }

    @Test fun unknownResultActionsAreIgnored() {
        session.connect(engine)
        port.received("unknown", 0, "{}")
        port.received("", 0, "{}")
        port.received("ad", 0, "{}")
        assertTrue(messages.isEmpty())
        assertTrue(device.requested.isEmpty())
        assertFalse(device.approved)
        assertEquals(0, device.idles)
    }

    @Test fun deviceParametersAreOnlyReturnedAfterTheIdentifierCallbackWithoutUsingTheChannel() {
        var reply: Map<String, Any?>? = null
        port.device("from_delay") { reply = it }
        assertNull(reply)
        assertEquals(listOf("from_delay"), device.requested)
        device.identified()
        assertEquals(mapOf("from" to "from_delay", "oaid" to true), reply)
        port.device(null) { reply = it }
        assertEquals(listOf("from_delay", null), device.requested)
        device.identified()
        assertEquals(mapOf("from" to null, "oaid" to true), reply)
        assertTrue(messages.isEmpty())
    }

    @Test fun sdkIdsWaitForTheEngineAndOnlyValidDartAnswersStartInitialization() {
        val gm = CommonAPI.APPID
        val um = CommonAPI.umID
        var started = 0
        try {
            // 没有已就绪的引擎时不向 Dart 发消息，也不初始化。
            port.sdkIds { started++ }
            assertTrue(messages.isEmpty())
            assertEquals(0, started)
            // 引擎接入后立即询问，重复调用只保留一次。
            port.sdkIds { started++ }
            session.connect(engine)
            assertEquals(mapOf("query" to "credentials"), last)
            assertEquals(1, messages.size)
            // 缺少字段的回复不生效，断开再连接后会重新询问。
            answersLast(mapOf("gmAppid" to "1"))
            assertEquals(0, started)
            session.disconnect(engine)
            session.connect(engine)
            assertEquals(2, messages.size)
            assertEquals(mapOf("query" to "credentials"), last)
            answersLast(mapOf("gmAppid" to "5944601", "umId" to "um-test"))
            assertEquals(1, started)
            assertEquals("5944601", CommonAPI.APPID)
            assertEquals("um-test", CommonAPI.umID)
            // 已经取得后不再询问。
            session.disconnect(engine)
            session.connect(engine)
            assertEquals(2, messages.size)
        } finally {
            CommonAPI.APPID = gm
            CommonAPI.umID = um
        }
    }

    private fun answersLast(result: Map<*, *>) = replies.last()(result)
}
