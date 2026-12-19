package com.ep.custom_honor_library.adlp

import org.junit.Assert.*
import org.junit.Test

/** 真实事件队列，替换时钟、传输与引擎，验证一次提交及会话隔离。 */
class AdSchedulerSessionTest {
    private var now = 0L
    private val timeouts = mutableListOf<() -> Unit>()
    private val session = AdSchedulerSession({ now }) { _, task -> timeouts.add(task) }
    private val messages = mutableListOf<Map<String, Any>>()
    private val replies = mutableListOf<(Map<*, *>?) -> Unit>()
    private val results = mutableListOf<Map<*, *>?>()
    private val empty = emptyMap<String, Any>()
    private fun engine() = AdPlanner { data, callback ->
        messages += data
        replies += callback
    }
    private val port = engine()
    private fun oaid() = session.send("oaid", { empty }) { result, _ -> results.add(result) }
    private fun select() = session.send("select", { empty }, windowBound = true) { result, _ -> results.add(result) }

    @Test fun noWindowRequestsBeforeReadyAndNoTransferAcrossConnections() {
        select()
        session.connect(port)
        select()
        select()
        assertEquals(1, messages.size)
        session.connect(engine())
        replies.first()(mapOf("action" to "load"))
        assertEquals(listOf(null, null, null), results)
        assertEquals(1, messages.size)
    }

    @Test fun windowTimeoutDoesNotBlockNextEventOrResumeOldRequest() {
        session.connect(port)
        select()
        oaid()
        timeouts.first()()
        assertNull(results.single())
        assertEquals("oaid", messages.last()["operation"])
        replies.first()(empty)
        replies.last()(empty)
        assertEquals(listOf(null, empty), results)
    }

    @Test fun transientTransportFailureAndEmptyBusinessResultAreDifferent() {
        oaid()
        assertTrue(messages.isEmpty())
        session.connect(port)
        replies.first()(null)
        assertTrue(results.isEmpty())
        timeouts.first()()
        assertEquals(2, messages.size)
        replies.first()(mapOf("snapshot" to byteArrayOf(1)))
        replies.last()(empty)
        timeouts.last()()
        select()
        assertEquals(listOf(empty), results)
        assertFalse(messages.last().containsKey("snapshot"))
    }

    @Test fun queuedWindowExpiresEvenWhenHeadOfQueueKeepsRetrying() {
        session.connect(port)
        oaid()
        select()
        val windowTimeout = timeouts.last()
        now = 10000L
        timeouts.first()()
        windowTimeout()
        assertEquals(listOf(null), results)
        replies.last()(empty)
        assertEquals(listOf("oaid", "oaid"), messages.map { it["operation"] })
    }

    @Test fun lateWindowReplyCannotWinARaceWithDelayedTimeout() {
        session.connect(port)
        select()
        now = 10001L
        replies.single()(mapOf("action" to "load"))
        timeouts.single()()
        assertEquals(listOf(null), results)
    }

    @Test fun businessMessagesCarryOnlyOperationAndData() {
        session.connect(port)
        oaid()
        assertEquals(setOf("operation", "data"), messages.single().keys)
        replies.single()(empty)
        select()
        assertEquals(setOf("operation", "data"), messages.last().keys)
    }

    @Test fun sendsOnlyChangedSnapshotsAndCopiesInBothDirections() {
        session.connect(port)
        oaid()
        select()
        assertEquals(1, messages.size)
        val original = byteArrayOf(7)
        replies.first()(mapOf("snapshot" to original))
        original[0] = 0
        val copy = messages.last()["snapshot"] as ByteArray
        assertArrayEquals(byteArrayOf(7), copy)
        copy[0] = 1
        replies.last()(mapOf("snapshot" to byteArrayOf(7)))
        select()
        assertFalse(messages.last().containsKey("snapshot"))
        replies.last()(empty)
        session.disconnect(port)
        session.connect(port)
        select()
        assertArrayEquals(byteArrayOf(7), messages.last()["snapshot"] as ByteArray)
    }

    @Test fun failedAndLateRepliesCannotConfirmOrReplaceSnapshot() {
        session.connect(port)
        oaid()
        replies.last()(mapOf("snapshot" to byteArrayOf(1)))
        select()
        val expired = replies.last()
        expired(null)
        select()
        assertArrayEquals(byteArrayOf(1), messages.last()["snapshot"] as ByteArray)
        replies.last()(mapOf("snapshot" to byteArrayOf(2)))
        expired(mapOf("snapshot" to byteArrayOf(3)))
        select()
        assertArrayEquals(byteArrayOf(2), messages.last()["snapshot"] as ByteArray)
    }

    @Test fun malformedSnapshotIsNotPublishedAndEventKeepsWaiting() {
        session.connect(port)
        oaid()
        replies.last()(mapOf("snapshot" to byteArrayOf()))
        assertTrue(results.isEmpty())
        assertEquals(1, messages.size)
        timeouts.last()()
        assertEquals(2, messages.size)
        replies.last()(empty)
        assertEquals(listOf(empty), results)
    }

    @Test fun olderEngineCannotTakeBackOrDisconnectTheNewOne() {
        session.connect(port)
        oaid()
        session.connect(port)
        assertEquals(1, messages.size)
        val next = engine()
        session.connect(next)
        session.disconnect(port)
        assertEquals(2, messages.size)
        replies.last()(empty)
        session.disconnect(next)
        select()
        assertEquals(listOf(empty, null), results)
    }

    @Test fun queuedEventsReadStorageAfterThePreviousWriteAndHandleSynchronousReentry() {
        val steps = mutableListOf<Int>()
        var value = 2
        session.connect(port)
        session.send("first", { empty }) { _, _ ->
            value = 7
            session.send("last", { mapOf("value" to value) }) { _, _ -> steps.add(value) }
            assertEquals(1, messages.size)
        }
        session.send("second", { mapOf("value" to value) }) { _, _ -> value *= 3 }
        replies.first()(empty)
        assertEquals(mapOf("value" to 7), messages.last()["data"])
        replies.last()(empty)
        assertEquals(mapOf("value" to 21), messages.last()["data"])
        replies.last()(empty)
        assertEquals(listOf(21), steps)
    }

    @Test fun repeatedRecoveryUsesOriginalDeadlineAndIgnoresLateResults() {
        session.connect(port)
        val recoveries = mutableListOf<Long?>()
        session.send("schedule", { empty }, due = 300L) { _, time -> recoveries.add(time) }
        now = 10300L
        timeouts.single()()
        assertEquals(10000L, messages.last()["missedMs"])
        now = 20300L
        timeouts.last()()
        assertEquals(20000L, messages.last()["missedMs"])
        replies[1](empty)
        replies.last()(empty)
        assertEquals(listOf(20300L), recoveries)
    }

    @Test fun waitForPriorReplyDoesNotExtendAnExposureDeadline() {
        session.connect(port)
        oaid()
        val committed = mutableListOf<Long?>()
        session.send("delivery", { empty }, due = 0L) { _, time -> committed.add(time) }
        now = 9000L
        replies.first()(empty)
        assertFalse(messages.last().containsKey("missedMs"))
        now = 10001L
        replies.last()(mapOf("action" to "expose"))
        assertTrue(committed.isEmpty())
        assertEquals(10001L, messages.last()["missedMs"])
        replies.last()(empty)
        assertEquals(listOf(10001L), committed)
    }
}
