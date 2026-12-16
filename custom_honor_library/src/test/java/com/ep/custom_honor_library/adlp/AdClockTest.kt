package com.ep.custom_honor_library.adlp

import org.junit.Assert.*
import org.junit.Test

class AdClockTest {
    private var now = 0L
    private var ticket: Long? = 9L
    private val scheduled = mutableListOf<Pair<Long, () -> Unit>>()
    private val commands = mutableListOf<Long?>()
    private val messages = mutableListOf<Map<String, Any>>()
    private val replies = mutableListOf<(Map<*, *>?) -> Unit>()
    private val port = AdPlanner { message, reply ->
        messages.add(message)
        replies.add(reply)
    }
    private val clock = AdClock(
        { now },
        { time, task -> scheduled.add(time to task) },
        { mapOf("fullLoaded" to false) },
        { ticket },
        { stamp, _ -> commands.add(stamp) }
    )

    private fun until(time: Long) {
        while (true) {
            val next = scheduled.minByOrNull { it.first } ?: break
            if (next.first > time) break
            scheduled.remove(next)
            now = next.first
            next.second()
        }
        now = time
    }

    private val tick = mapOf("kind" to "interval")
    private fun job(delay: Long) = mapOf("jobs" to listOf(mapOf("delayMs" to delay, "event" to tick)))

    @Test fun oncePerResponseAndTimingUsesOriginalClock() {
        clock.connect(port)
        clock.submit(tick)
        until(120)
        replies.single()(job(1000))
        replies.single()(job(1000))
        assertEquals(listOf(9L), commands)
        until(999)
        assertEquals(1, messages.size)
        ticket = null
        until(1000)
        assertEquals(2, messages.size)
        ticket = 10L
        replies.last()(mapOf("open" to tick))
        // 回复时前台已恢复，仍必须使用到期时的空凭据。
        assertNull(commands.last())
    }

    @Test fun detachedEngineCanOnlyResumeFutureTimers() {
        clock.connect(port)
        clock.submit(tick)
        clock.disconnect(port)
        until(2000)
        val other = AdPlanner { data, callback ->
            assertEquals(2000L, data["missedMs"])
            callback(job(58000))
        }
        clock.connect(other)
        replies.first()(job(300))
        assertTrue(commands.isEmpty())
        clock.disconnect(other)
        until(60500)
        clock.connect(port)
        assertEquals(500L, messages.last()["missedMs"])
        assertEquals(2, messages.size)
    }

    @Test fun lostResponseIsRecoveredWithoutLatePresentation() {
        clock.connect(port)
        clock.submit(tick)
        val old = replies.single()
        old(null)
        until(10000)
        assertEquals(10000L, messages.last()["missedMs"])
        old(job(200))
        replies.last()(job(50000))
        assertTrue(commands.isEmpty())
        until(60000)
        assertEquals(3, messages.size)
        assertFalse(messages.last().containsKey("missedMs"))
    }

    @Test fun immediateJobMayNotBorrowTheWindowThatJustResumed() {
        clock.connect(port)
        ticket = null
        clock.submit(mapOf("kind" to "start"))
        ticket = 10L
        replies.single()(job(0))
        until(0)
        replies.last()(job(60000))
        assertEquals(listOf(null, null), commands)
        until(60000)
        replies.last()(job(60000))
        assertEquals(10L, commands.last())
    }

    @Test fun exposureFromPreviousEngineCannotAdvance() {
        clock.connect(port)
        clock.submit(mapOf("kind" to "shown"), sessionOnly = true)
        replies.single()(job(5000))
        clock.disconnect(port)
        clock.connect(port)
        until(10000)
        assertEquals(1, messages.size)
    }

    @Test fun disconnectBeforeReplyDropsTheShowingChain() {
        clock.connect(port)
        clock.submit(mapOf("kind" to "shown"), sessionOnly = true)
        clock.disconnect(port)
        clock.connect(port)
        replies.single()(job(5000))
        until(5100)
        assertEquals(1, messages.size)
        assertTrue(commands.isEmpty())
    }

    @Test fun duplicateReadyNeverStartsASecondScheduleAndPreviousHostCanResume() {
        clock.connect(port)
        clock.submit(tick)
        clock.connect(port)
        replies.single()(job(1000))
        val second = AdPlanner { _, _ -> }
        clock.connect(second)
        until(1500)
        clock.disconnect(second)
        assertEquals(2, messages.size)
        assertEquals(500L, messages.last()["missedMs"])
        replies.last()(job(500))
        assertEquals(1, commands.size)
        until(2000)
        assertEquals(3, messages.size)
    }

    @Test fun exposureClockStartsBeforeDartMakesTheDeliveryDecision() {
        clock.connect(port)
        until(190)
        clock.submit(mapOf("kind" to "shown"), sessionOnly = true, origin = 100L)
        until(320)
        replies.single()(job(5000L))
        until(5099)
        assertEquals(1, messages.size)
        until(5100)
        assertEquals(2, messages.size)
    }

    @Test fun lostRecoveryCanRecomputeFutureClockWithoutReplayingPresentation() {
        clock.connect(port)
        clock.submit(tick)
        replies.first()(null)
        until(10000)
        replies.last()(null)
        until(20000)
        assertEquals(20000L, messages.last()["missedMs"])
        replies[1](job(1000))
        replies.last()(job(40000))
        until(59999)
        assertEquals(3, messages.size)
        assertTrue(commands.isEmpty())
        until(60000)
        assertEquals(4, messages.size)
    }

    @Test fun loadingBeforeRetryCommitsFirstWithoutChangingItsDueWindowOrDeadline() {
        val decisions = AdDecisions { action -> scheduled.add((now + 10000) to action) }
        var loaded = false
        val ordered = AdClock(
            { now }, { time, task -> scheduled.add(time to task) },
            { mapOf("fullLoaded" to loaded) }, { ticket },
            { stamp, _ -> commands.add(stamp) }, decisions::attach, decisions::afterLoads
        )
        ordered.connect(port)
        until(4999L)
        decisions.ask("delivery", mapOf("event" to "loaded", "format" to "full"),
            windowBound = true) { result -> loaded = result?.get("fullLoaded") == true }
        until(5000L)
        ordered.submit(mapOf("kind" to "retry"))
        assertEquals(1, messages.size)
        ticket = 10L
        until(5050L)
        replies.first()(mapOf("fullLoaded" to true))
        assertEquals(true, (messages.last()["config"] as Map<*, *>)["fullLoaded"])
        replies.last()(job(10000L))
        assertEquals(listOf(9L), commands)
        until(14999L)
        assertEquals(2, messages.size)
        until(15000L)
        assertEquals(3, messages.size)
    }

    @Test fun replacingEngineDuringLoadingCannotOpenTheWaitingWindow() {
        val decisions = AdDecisions { action -> scheduled.add((now + 10000) to action) }
        val ordered = AdClock(
            { now }, { time, task -> scheduled.add(time to task) },
            { emptyMap() }, { ticket }, { stamp, _ -> commands.add(stamp) },
            decisions::attach, decisions::afterLoads
        )
        ordered.connect(port)
        decisions.ask("delivery", mapOf("event" to "loaded", "format" to "full"),
            windowBound = true) { result -> assertNull(result) }
        ordered.submit(tick)
        until(150L)
        ordered.connect(AdPlanner { message, reply ->
            assertEquals(150L, message["missedMs"])
            reply(mapOf("open" to tick))
        })
        replies.single()(mapOf("fullLoaded" to true))
        assertTrue(commands.isEmpty())
    }
}
