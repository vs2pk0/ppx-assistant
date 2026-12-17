package com.akari.ppx.ui

import com.akari.ppx.utils.AssistantRelease
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class AssistantUpdateStateTest {
    @Test fun newerReleasePromptsAndLinksRemainAvailableAfterDismissal() = runBlocking {
        val next = AssistantRelease("0.0.23", "小窗模式")
        val state = AssistantUpdateState("0.0.22") { next }
        state.check(manual = false)
        assertTrue(state.prompt)
        state.dismiss()
        assertFalse(state.prompt)
        assertEquals(next, state.release)
        state.check(manual = true)
        assertTrue(state.prompt)
    }

    @Test fun upToDateAndOfflineMessagesOnlyAppearForManualChecks() = runBlocking {
        val state = AssistantUpdateState("0.0.23") { AssistantRelease("0.0.22", "") }
        state.check(manual = false)
        assertFalse(state.prompt)
        assertNull(state.message)
        state.check(manual = true)
        assertEquals("当前已是最新版本", state.message)
        val offline = AssistantUpdateState("0.0.23") { error("offline") }
        offline.check(manual = false)
        assertNull(offline.message)
        offline.check(manual = true)
        assertEquals("检查失败，请稍后重试", offline.message)
        assertFalse(offline.checking)
    }

    @Test fun manualTapDoesNotDuplicateAnAutomaticRequest() = runBlocking {
        val started = CompletableDeferred<Unit>()
        val response = CompletableDeferred<AssistantRelease?>()
        var calls = 0
        val state = AssistantUpdateState("0.0.23") {
            calls++
            started.complete(Unit)
            response.await()
        }
        val first = launch { state.check(manual = false) }
        started.await()
        assertTrue(state.checking)
        response.complete(null)
        state.check(manual = true)
        first.join()
        assertEquals(1, calls)
        assertFalse(state.checking)
    }
}
