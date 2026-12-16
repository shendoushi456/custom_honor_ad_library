package com.ep.custom_honor_library.adlp

import org.junit.Assert.*
import org.junit.Test

/** 不创建引擎，模拟切换宿主、回复丢失及相同请求的多次回包。 */
class AdDecisionsTest {
    private val timers = mutableListOf<() -> Unit>()
    private val decisions = AdDecisions { timers.add(it) }
    private val messages = mutableListOf<Map<String, Any>>()
    private val callbacks = mutableListOf<(Map<*, *>?) -> Unit>()
    private val results = mutableListOf<Map<*, *>?>()
    private fun engine() = AdPlanner { data, reply ->
        messages += data
        callbacks += reply
    }
    private val data = mapOf("scene" to "interval_ad", "index" to 1)
    private val load = mapOf("action" to "load")

    @Test fun windowCannotMoveToAnotherEngineOrRecoverAfterTimeout() {
        decisions.ask("select", data, windowBound = true) { results.add(it) }
        assertNull(results.single())
        val first = engine()
        decisions.attach(first)
        decisions.ask("select", data, windowBound = true) { results.add(it) }
        decisions.attach(first)
        assertTrue(callbacks.size == 1)
        assertEquals(mapOf("operation" to "select", "data" to data), messages.single())
        decisions.attach(engine())
        callbacks.first()(load)
        decisions.ask("select", data, windowBound = true) { results.add(it) }
        timers.last()()
        callbacks.last()(load)
        assertEquals(listOf(null, null, null), results)
    }

    @Test fun calculationSurvivesDisconnectButOnlyOneResultCanBeCommitted() {
        decisions.ask("configResponse", data) { results.add(it) }
        assertTrue(messages.isEmpty())
        decisions.attach(engine())
        decisions.attach(null)
        timers.single()()
        assertEquals(1, messages.size)
        decisions.attach(engine())
        assertEquals(2, messages.size)
        callbacks.first()(mapOf("config" to "过期"))
        val config = mapOf("config" to "新的")
        callbacks.last()(config)
        callbacks.last()(config)
        timers.last()()
        assertEquals(listOf(config), results)
        assertEquals(2, messages.size)
    }

    @Test fun transportFailureRetriesOnlyPureCalculationAndEmptyResponseIsFinal() {
        decisions.attach(engine())
        decisions.ask("lifetime", data) { results.add(it) }
        callbacks.first()(null)
        assertTrue(results.isEmpty())
        timers.first()()
        assertEquals(2, messages.size)
        callbacks.first()(load)
        callbacks.last()(emptyMap<String, Any>())
        timers.last()()
        assertTrue(results.single()!!.isEmpty())
        assertEquals(2, messages.size)
    }

    @Test fun overlappingWritesReadTheLastCommittedSnapshot() {
        val queue = SerialTasks()
        var value = 2
        lateinit var finish: () -> Unit
        queue.add { done -> finish = { value = 7; done() } }
        queue.add { done -> value *= 3; done() }
        queue.add { done -> value++; done() }
        assertEquals(2, value)
        finish()
        assertEquals(22, value)
    }

    @Test fun postOnlyCommitsOnceForTheRightEngineActionAndReply() {
        val port = engine()
        val sent = mutableListOf<Map<*, *>>()
        val config = mapOf("action" to "config", "from" to "from_delay")
        decisions.attach(port)
        decisions.ask("configRequest", data, post = V2Post("config") { sent += it }) {}
        val id = messages.single()["postId"] as Long
        assertFalse(decisions.submit(engine(), id, config))
        assertFalse(decisions.submit(port, id, mapOf("action" to "active")))
        assertTrue(decisions.submit(port, id, config))
        assertFalse(decisions.submit(port, id, config))
        assertTrue(sent.isEmpty())
        callbacks.single()(emptyMap<String, Any>())
        callbacks.single()(emptyMap<String, Any>())
        assertEquals(listOf(config), sent)
        assertFalse(decisions.submit(port, id, config))
        decisions.ask("select", data, windowBound = true) {}
        assertFalse(messages.last().containsKey("postId"))
        assertFalse(decisions.submit(port, id + 1, config))
    }

    @Test fun interruptedPostCanBeRecomputedButCannotBeSentTwice() {
        val port = engine()
        val sent = mutableListOf<Map<*, *>>()
        val body = mapOf("action" to "ad")
        decisions.attach(port)
        decisions.ask("report", data, post = V2Post("ad") { sent += it }) {}
        val first = messages.single()["postId"] as Long
        assertTrue(decisions.submit(port, first, body))
        timers.single()()
        callbacks.first()(emptyMap<String, Any>())
        assertTrue(sent.isEmpty())
        assertFalse(decisions.submit(port, first, body))
        val second = messages.last()["postId"] as Long
        assertTrue(decisions.submit(port, second, body))
        val replacement = engine()
        decisions.attach(replacement)
        callbacks[1](emptyMap<String, Any>())
        assertTrue(sent.isEmpty())
        val last = messages.last()["postId"] as Long
        assertTrue(decisions.submit(replacement, last, body))
        callbacks.last()(emptyMap<String, Any>())
        assertEquals(listOf(body), sent)
    }
}
