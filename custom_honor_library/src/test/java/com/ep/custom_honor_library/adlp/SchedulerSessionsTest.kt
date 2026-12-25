package com.ep.custom_honor_library.adlp

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class SchedulerSessionsTest {
    private val first = Any()
    private val second = Any()
    private val planner = AdPlanner { _, _ -> }
    private val events = mutableListOf<Pair<String, AdPlanner>>()
    private val sessions = SchedulerSessions(
        { events.add("连接" to it) }, { events.add("断开" to it) }
    )

    @Test fun pageCannotStartPlanningWithoutSchedulerReady() {
        sessions.attach(first)
        sessions.register(planner)
        assertTrue(events.isEmpty())
        sessions.ready(planner)
        sessions.ready(planner)
        sessions.attach(first)
        assertEquals(listOf("连接" to planner), events)
    }

    @Test fun delayedReadyAfterPageDestructionWaitsForAnotherHost() {
        sessions.attach(first)
        sessions.register(planner)
        sessions.detach(first)
        sessions.ready(planner)
        assertFalse(sessions.hasHost)
        assertTrue(events.isEmpty())
        sessions.attach(second)
        assertEquals(listOf("连接" to planner), events)
        assertFalse(sessions.needsNewEngine)
    }

    @Test fun missingReadyAllowsOneNewAttemptOnTheNextHost() {
        assertFalse(sessions.needsNewEngine)
        sessions.attach(first)
        assertTrue(sessions.needsNewEngine)
        sessions.register(planner)
        assertFalse(sessions.needsNewEngine)
        sessions.detach(first)
        assertFalse(sessions.needsNewEngine)
        sessions.attach(second)
        assertTrue(sessions.needsNewEngine)
        sessions.remove(planner)
        val replacement = AdPlanner { _, _ -> }
        sessions.register(replacement)
        assertFalse(sessions.needsNewEngine)
        sessions.ready(planner)
        assertTrue(events.isEmpty())
        sessions.ready(replacement)
        assertEquals(listOf("连接" to replacement), events)
    }

    @Test fun trimmedSchedulerCanOnlyBeRecreatedWithAHost() {
        sessions.attach(first)
        sessions.register(planner)
        sessions.ready(planner)
        sessions.detach(first)
        sessions.remove(planner)
        assertFalse(sessions.needsNewEngine)
        sessions.attach(second)
        assertTrue(sessions.needsNewEngine)
        assertEquals(listOf("连接", "断开"), events.map { it.first })
    }

    @Test fun replacingHostInvalidatesOnlyItsOwnRequests() {
        sessions.register(planner)
        sessions.ready(planner)
        sessions.attach(first)
        sessions.attach(second)
        sessions.detach(first)
        assertTrue(sessions.hasHost)
        assertEquals(listOf("连接", "断开", "连接"), events.map { it.first })
        sessions.detach(second)
        sessions.detach(second)
        assertFalse(sessions.hasHost)
        assertEquals(listOf("连接", "断开", "连接", "断开"), events.map { it.first })
    }

    @Test fun processHostKeepsSchedulingAfterPageLeaves() {
        val process = Any()
        sessions.attach(process)
        assertTrue(sessions.needsNewEngine)
        sessions.register(planner)
        assertFalse(sessions.needsNewEngine)
        sessions.ready(planner)
        sessions.attach(first)
        sessions.detach(first)
        assertTrue(sessions.hasHost)
        assertFalse(sessions.needsNewEngine)
        // 进程宿主 → 页面 → 页面离开后回到进程宿主，调度不中断。
        assertEquals(listOf("连接", "断开", "连接", "断开", "连接"), events.map { it.first })
    }

    @Test fun returningToExistingHostStartsANewSession() {
        sessions.register(planner)
        sessions.ready(planner)
        sessions.attach(first)
        sessions.attach(second)
        sessions.detach(second)
        assertTrue(sessions.hasHost)
        assertEquals(listOf("连接", "断开", "连接", "断开", "连接"), events.map { it.first })
    }

    @Test fun restartingIsolateMustWaitForNewReady() {
        sessions.register(planner)
        sessions.attach(first)
        sessions.ready(planner)
        sessions.reset(planner)
        sessions.attach(second)
        assertEquals(listOf("连接", "断开"), events.map { it.first })
        sessions.ready(planner)
        assertEquals("连接" to planner, events.last())
    }

    @Test fun staleEngineCannotReclaimNewConnection() {
        val replacement = AdPlanner { _, _ -> }
        sessions.attach(first)
        sessions.register(planner)
        sessions.ready(planner)
        assertThrows(IllegalStateException::class.java) { sessions.register(replacement) }
        sessions.remove(planner)
        sessions.register(replacement)
        sessions.ready(replacement)
        sessions.ready(planner)
        sessions.reset(planner)
        sessions.remove(planner)
        assertEquals(listOf("连接" to planner, "断开" to planner, "连接" to replacement), events)
    }
}
