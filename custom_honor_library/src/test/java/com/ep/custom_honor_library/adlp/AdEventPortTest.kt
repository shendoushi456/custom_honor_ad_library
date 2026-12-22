package com.ep.custom_honor_library.adlp

import com.ep.custom_honor_library.CommonAPI
import org.junit.Assert.*
import org.junit.Test

/** 使用真实事件通道、虚拟系统时钟和内存存储。只模拟 Dart 的单次回包、V2 结果及设备操作；计时由 Dart 持有，到期后经 fire 送回。 */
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
    /** Dart 回包里的 jobs，原生不再读取，这里只用来证明它不会触发任何事件。 */
    private fun job(delay: Long, target: String = "schedule", data: Map<*, *> = mapOf("kind" to "interval")) =
        mapOf("delayMs" to delay, "target" to target, "event" to data)
    private val interval = mapOf("kind" to "interval")
    private val advance = mapOf("kind" to "advance", "scene" to "a", "index" to 2)

    private fun configure() {
        session.connect(engine)
        port.initialize()
        assertEquals("initialize", last["operation"])
        answer(mapOf("oaid" to true))
        assertEquals(mapOf("first" to true, "hasOaid" to false), data)
        assertTrue(device.requested.isEmpty())
        answer()
        // Dart 完成 V2 配置请求后送回结果，原生只转成事件。
        assertTrue(device.requested.isEmpty())
        port.received("config", 0, "配置")
        assertEquals("configResponse", last["operation"])
        assertEquals(mapOf("code" to 0, "body" to "配置"), data)
        answer(mapOf("configured" to true, "snapshot" to byteArrayOf(1), "idle" to true))
        assertTrue(device.approved)
        assertFalse(port.windowsEnabled)
    }

    private fun start() {
        configure()
        device.idle()
        assertEquals("idle", last["operation"])
        assertArrayEquals(byteArrayOf(1), last["snapshot"] as ByteArray)
        answer(mapOf("enableWindows" to true, "snapshot" to byteArrayOf(2), "jobs" to listOf(job(1))))
        assertTrue(port.windowsEnabled)
    }

    private fun exposure(time: Long, owns: () -> Boolean = { true }) {
        port.callback(mapOf(
            "request" to byteArrayOf(8), "event" to "exposed", "ownsExposure" to true,
            "exposedAt" to time, "time" to device.wallTime()
        ), session.generation, owns) {}
    }
    private val next = mapOf("action" to "expose", "jobs" to listOf(job(5000, data = advance)))

    @Test fun fireRejectsInvalidArgumentsWithoutTouchingTheChannel() {
        configure()
        val before = messages.size
        // 窗口尚未开通时调度目标不合法，其余目标不受此限制。
        assertFalse(port.fire("schedule", interval, 1L, null))
        assertFalse(port.fire("unknown", interval, 1L, null))
        assertFalse(port.fire("", interval, 1L, null))
        assertFalse(port.fire("schedule", mapOf(1 to "x"), 1L, null))
        assertFalse(port.fire("schedule", interval, -1L, null))
        assertEquals(before, messages.size)
        assertTrue(port.fire("configRetry", empty, 1L, null))
        assertEquals(before + 1, messages.size)
        // uptime 是事件到达原生的时刻，与 due 无关。
        assertEquals(0L, last["uptime"])
        assertEquals(session.generation, last["generation"])
        answer(mapOf("oaid" to false))
        answer()
    }

    @Test fun fireDeliversScheduleOnceWindowsAreEnabled() {
        start()
        // 回包里的 jobs 不由原生计时，到期后由 Dart 经 fire 送回。
        device.until(6000L)
        val before = messages.size
        assertEquals(before, messages.size)
        assertTrue(port.fire("schedule", interval, 6000L, null))
        assertEquals(before + 1, messages.size)
        assertEquals("schedule", last["operation"])
        assertEquals(interval, data)
        assertEquals(6000L, last["uptime"])
        assertEquals(1L, last["generation"])
        assertArrayEquals(byteArrayOf(2), last["snapshot"] as ByteArray)
        assertFalse(last.containsKey("missedMs"))
        answer(mapOf("open" to empty))
        assertEquals(2, device.windows.size)
    }

    @Test fun fireWithStaleOwnerIsDropped() {
        start()
        val generation = session.generation
        session.disconnect(engine)
        session.connect(engine)
        assertTrue(port.fire("schedule", advance, 6000L, generation))
        assertTrue(port.fire("lifetime", mapOf("phase" to "success"), 6000L, generation))
        // 重连后只有末尾的恢复事件，旧代次的任务没有投递。
        assertEquals("schedule", last["operation"])
        assertEquals(empty, data)
        assertEquals(1, count("schedule"))
        assertEquals(0, count("lifetime"))
        answer()
        assertTrue(port.fire("schedule", advance, 6000L, session.generation))
        assertEquals(advance, data)
    }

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
        configure()
        // 配置重试由 Dart 计时到期后经 fire 送回，原生不自行计时。
        device.until(3748L)
        assertEquals(1, device.attempts)
        assertTrue(port.fire("configRetry", empty, 3749L, null))
        assertEquals("configRetry", last["operation"])
        assertEquals(3748L, last["uptime"])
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
        start()
        // 空闲事件开通后的指令先到达一次。
        assertEquals(1, device.windows.size)
        assertTrue(port.fire("schedule", interval, 0L, null))
        assertEquals("schedule", last["operation"])
        assertEquals(interval, data)
        assertEquals(0L, last["uptime"])
        assertArrayEquals(byteArrayOf(2), last["snapshot"] as ByteArray)
        device.until(120L)
        val reply = replies.last()
        val open = mapOf("scene" to "interval_ad", "index" to 0)
        reply(mapOf("open" to open))
        // 同一事件只执行第一次回复的指令，晚到的回复不再开窗。
        reply(mapOf("open" to mapOf("scene" to "later", "index" to 0)))
        assertEquals(listOf(null, open), device.windows.map { it["open"] })
        assertEquals(2, device.windows.size)
        device.until(1000L)
        assertTrue(port.fire("schedule", interval, 1000L, null))
        assertEquals(1000L, last["uptime"])
        assertFalse(last.containsKey("missedMs"))
        assertArrayEquals(byteArrayOf(2), last["snapshot"] as ByteArray)
        answer()
        assertEquals(3, device.windows.size)
        assertEquals(2, count("schedule"))
    }

    @Test fun detachedEngineOnlyRecomputesFutureAlarms() {
        start()
        // 排在未回复事件后面的到期任务在断连期间积压，重连后按原到期时刻计算延迟。
        port.wallpaper("事件", device.wallTime())
        assertTrue(port.fire("schedule", interval, 1000L, null))
        session.disconnect(engine)
        device.until(2500L)
        session.connect(engine)
        assertEquals("wallpaper", last["operation"])
        answer()
        assertEquals("schedule", last["operation"])
        assertEquals(1500L, last["missedMs"])
        assertEquals(0L, last["uptime"])
        assertEquals(3L, last["generation"])
        answer(mapOf("clearBefore" to true))
        // 恢复计算只排定未来时钟，不执行窗口指令。
        assertEquals(1, device.windows.size)
        // 队列末尾的恢复事件只携带快照，回复也不执行窗口指令。
        assertEquals("schedule", last["operation"])
        assertEquals(empty, data)
        assertFalse(last.containsKey("missedMs"))
        assertEquals(2500L, last["uptime"])
        assertArrayEquals(byteArrayOf(2), last["snapshot"] as ByteArray)
        answer(mapOf("open" to empty))
        assertEquals(1, device.windows.size)
    }

    @Test fun missedDeadlineInQueueDoesNotRunWindowCommands() {
        start()
        port.wallpaper("事件", device.wallTime())
        assertTrue(port.fire("schedule", interval, 100L, null))
        device.until(10100L)
        assertEquals("wallpaper", last["operation"])
        answer()
        assertEquals("schedule", last["operation"])
        assertEquals(10000L, last["missedMs"])
        answer(mapOf("clearBefore" to true))
        assertEquals(1, device.windows.size)
    }

    @Test fun loadingPrecedesTimerWithoutChangingDueWindowOrDeadline() {
        start()
        device.until(4999L)
        port.callback(mapOf("event" to "loaded"), session.generation, { false }) {}
        device.until(5000L)
        assertEquals("delivery", last["operation"])
        // 排在加载事件后面的到期任务沿用 Dart 给定的到期时刻，不因排队而延后。
        assertTrue(port.fire("schedule", interval, 5000L, null))
        device.until(5050L)
        answer(mapOf("snapshot" to byteArrayOf(3), "action" to "show"))
        assertEquals("schedule", last["operation"])
        assertFalse(last.containsKey("missedMs"))
        assertEquals(5000L, last["uptime"])
        assertArrayEquals(byteArrayOf(3), last["snapshot"] as ByteArray)
        answer(mapOf("jobs" to listOf(job(10000))))
        assertEquals(2, device.windows.size)
        device.until(15000L)
        assertEquals(1, count("schedule"))
        assertTrue(port.fire("schedule", interval, 15000L, null))
        answer()
        assertEquals(2, count("schedule"))
    }

    @Test fun sessionChangeInvalidatesLoadingAndQueuedWindow() {
        start()
        val generation = session.generation
        val actions = mutableListOf<Map<*, *>?>()
        port.callback(mapOf("event" to "loaded"), generation, { false }) { actions.add(it) }
        val old = replies.last()
        assertTrue(port.fire("schedule", interval, 50L, null))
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
        // 连播任务由曝光时刻起算，到期后由 Dart 经 fire 送回并绑定本次代次。
        device.until(5100L)
        assertTrue(port.fire("schedule", advance, 5100L, session.generation))
        assertEquals("schedule", last["operation"])
        assertEquals("advance", data["kind"])
        assertFalse(last.containsKey("missedMs"))
        session.disconnect(engine)
        session.connect(engine)
        answer(mapOf("clearBefore" to true))
        assertEquals(1, device.windows.size)
        answer(mapOf("open" to empty))
        assertEquals(1, device.windows.size)
    }

    @Test fun disconnectAfterExposureDoesNotReplayScheduledAdvance() {
        start()
        val generation = session.generation
        exposure(0L)
        session.disconnect(engine)
        session.connect(engine)
        assertEquals("delivery", last["operation"])
        answer(next)
        // 旧代次登记的连播任务在重连后到达，不投递给 Dart。曝光本身在重连后重新交给 Dart 一次。
        assertTrue(port.fire("schedule", advance, 5000L, generation))
        assertEquals(2, count("delivery"))
        assertTrue(messages.filter { it["operation"] == "schedule" }.all { (it["data"] as Map<*, *>).isEmpty() })
    }

    @Test fun realExposureSurvivesReconnectButCannotOpenAnotherWindow() {
        start()
        val generation = session.generation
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
        // 曝光在重连后重新交给 Dart，原生不再附带统计请求，也不重放旧代次的连播。
        assertEquals(2, count("delivery"))
        assertTrue(port.fire("schedule", advance, 5000L, generation))
        assertEquals(0, messages.count { it["operation"] == "schedule" && !(it["data"] as Map<*, *>).isEmpty() })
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
        start()
        device.until(5000L)
        assertTrue(port.fire("lifetime", mapOf("phase" to "first"), 5000L, null))
        assertEquals("lifetime", last["operation"])
        assertEquals("first", data["phase"])
        assertEquals(device.wallTime(), data["now"])
        assertEquals(5000L, last["uptime"])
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
        start()
        // 回包里的 jobs 由 Dart 自行计时，原生不读取。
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
