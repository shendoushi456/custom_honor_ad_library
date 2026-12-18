package com.ep.custom_honor_library.adlp

import org.junit.Assert.*
import org.junit.Test

/** 使用真实事件通道、虚拟系统时钟和内存存储。只模拟 Dart 的单次回包及设备操作。 */
class AdEventPortTest {
    private class Device : AdDevice {
        var now = 0L
        var window: Long? = 9L
        val at = mutableListOf<Pair<Long, () -> Unit>>()
        val tickets = mutableListOf<Long?>()
        val sent = mutableListOf<Map<*, *>>()
        val store = mutableMapOf<String, Any?>("total" to 0L, "lastReport" to 0L, "sdk" to 33)
        var approved = false
        var attempts = 0
        lateinit var idle: () -> Unit
        lateinit var response: (Int, String?) -> Unit
        lateinit var success: () -> Unit
        override fun uptime() = now
        override fun wallTime() = now + 1700000000000L
        override fun at(time: Long, action: () -> Unit) {
            at.add(time to action)
        }
        override fun idle(action: () -> Unit) { idle = action }
        override fun ticket() = window
        override fun window(ticket: Long?, commands: Map<*, *>) { tickets.add(ticket) }
        override fun oaid(callback: (Boolean) -> Unit) {
            attempts++
            callback(false)
        }
        override fun configured() { approved = true }
        override fun read() = store.toMap()
        override fun write(fields: Map<*, *>) {
            for ((key, value) in fields) store[key as String] = value
        }
        override fun config(body: Map<*, *>, reply: (Int, String?) -> Unit) {
            sent.add(body)
            response = reply
        }
        override fun report(body: Map<*, *>, success: () -> Unit) {
            sent.add(body)
            this.success = success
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
    private fun post(action: String) = session.submit(engine, last["postId"] as Long, mapOf("action" to action))
    private fun job(delay: Long, target: String = "schedule", data: Map<*, *> = mapOf("kind" to "interval")) =
        mapOf("delayMs" to delay, "target" to target, "event" to data)

    private fun configure(oaid: Map<*, *> = empty) {
        session.connect(engine)
        port.initialize()
        assertEquals("initialize", last["operation"])
        answer(mapOf("oaid" to true))
        assertEquals(mapOf("first" to true, "hasOaid" to false), data)
        assertTrue(post("config"))
        assertTrue(device.sent.isEmpty())
        answer(oaid)
        assertEquals(1, device.sent.size)
        device.response(0, "配置")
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
        assertTrue(device.sent.isEmpty())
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
        assertEquals(1, device.sent.size)
    }

    @Test fun zeroDelayInheritsTheOriginalWindowAndPositiveDelayCapturesAtDeadline() {
        device.window = null
        start(job(0))
        device.window = 10L
        device.until(0L)
        assertEquals("schedule", last["operation"])
        assertEquals(mapOf("kind" to "interval"), data)
        assertArrayEquals(byteArrayOf(2), last["snapshot"] as ByteArray)
        device.until(120L)
        val reply = replies.last()
        reply(mapOf("jobs" to listOf(job(1000))))
        reply(mapOf("jobs" to listOf(job(1500))))
        assertEquals(listOf(null, null), device.tickets)
        device.until(999L)
        device.window = 11L
        device.until(1000L)
        device.window = 12L
        assertFalse(last.containsKey("snapshot"))
        answer()
        device.until(1600L)
        assertEquals(listOf(null, null, 11L), device.tickets)
        assertEquals(2, messages.count { it["operation"] == "schedule" })
    }

    @Test fun detachedEngineOnlyRecomputesFutureAlarms() {
        start(job(1000L))
        session.disconnect(engine)
        device.until(2500L)
        session.connect(engine)
        assertEquals(1500L, last["missedMs"])
        answer(mapOf("clearBefore" to true, "jobs" to listOf(job(58500))))
        assertEquals(1, device.tickets.size)
        device.until(60999L)
        assertEquals(1, messages.count { it["operation"] == "schedule" })
        device.until(61000L)
        assertFalse(last.containsKey("missedMs"))
        answer()
        assertEquals(2, device.tickets.size)
    }

    @Test fun missedDeadlineInQueueCannotBorrowANewerWindow() {
        start(job(100L))
        port.wallpaper("事件", device.wallTime())
        device.until(10100L)
        assertEquals("wallpaper", last["operation"])
        answer()
        assertEquals("schedule", last["operation"])
        assertEquals(10000L, last["missedMs"])
        answer(mapOf("clearBefore" to true))
        assertEquals(1, device.tickets.size)
    }

    @Test fun loadingPrecedesTimerWithoutChangingDueWindowOrDeadline() {
        start(job(5000L))
        device.until(4999L)
        port.callback(mapOf("event" to "loaded"), session.generation, { false }) {}
        device.until(5000L)
        assertEquals("delivery", last["operation"])
        device.window = 10L
        device.until(5050L)
        answer(mapOf("snapshot" to byteArrayOf(3), "action" to "show"))
        assertEquals("schedule", last["operation"])
        assertArrayEquals(byteArrayOf(3), last["snapshot"] as ByteArray)
        answer(mapOf("jobs" to listOf(job(10000))))
        assertEquals(listOf(9L, 9L), device.tickets)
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
        assertEquals(1, device.tickets.size)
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
        assertEquals(1, device.tickets.size)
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
        assertTrue(post("ad"))
        session.disconnect(engine)
        session.connect(engine)
        assertEquals(false, data["ownsExposure"])
        assertEquals(uuid, data["uuid"])
        old(next)
        assertTrue(post("ad"))
        answer(next)
        device.until(6000L)
        assertEquals(listOf("config", "ad"), device.sent.map { it["action"] })
        assertEquals("delivery", last["operation"])
    }

    @Test fun timeoutDuringExposureReportsOnlyOnceAndSuppressesLateAdvance() {
        start()
        exposure(0L)
        assertTrue(post("ad"))
        device.until(10000L)
        assertEquals(10000L, last["missedMs"])
        assertTrue(post("ad"))
        answer(next)
        device.until(16000L)
        assertEquals("delivery", last["operation"])
        assertEquals(listOf("config", "ad"), device.sent.map { it["action"] })
    }

    @Test fun losingOwnershipWhileAwaitingReplyKeepsOnlyRevenue() {
        start()
        var owns = true
        exposure(0L) { owns }
        assertTrue(post("ad"))
        owns = false
        answer(next)
        device.until(6000L)
        assertEquals("delivery", last["operation"])
        assertEquals(2, device.sent.size)
    }

    @Test fun storageWritesAndTransportConfirmationOnlyComeFromDart() {
        start(job(5000L, "lifetime", mapOf("phase" to "first")))
        device.until(5000L)
        assertEquals("first", data["phase"])
        assertEquals(device.wallTime(), data["now"])
        assertFalse(post("config"))
        assertTrue(post("active"))
        answer(mapOf("write" to mapOf("total" to 19L)))
        assertEquals(19L, device.store["total"])
        device.success()
        assertEquals("success", data["phase"])
        assertEquals(19L, data["total"])
        assertFalse(last.containsKey("postId"))
        answer(mapOf("write" to mapOf("total" to 0L)))
        assertEquals(0L, device.store["total"])
        assertEquals(listOf("config", "active"), device.sent.map { it["action"] })
    }

    @Test fun disallowedCommandsCannotOpenAWindowOrTriggerAnotherService() {
        start(job(1L, "configRetry"), job(-1), job(2L, "unknown"))
        port.wallpaper("事件", device.wallTime())
        assertFalse(post("active"))
        answer(mapOf("clearBefore" to true, "jobs" to listOf(job(1L))))
        device.until(11000L)
        assertEquals(1, device.tickets.size)
        assertEquals(1, device.attempts)
        assertEquals("wallpaper", last["operation"])
    }
}
