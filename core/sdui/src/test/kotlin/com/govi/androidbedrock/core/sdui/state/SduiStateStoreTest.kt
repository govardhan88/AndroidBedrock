package com.govi.androidbedrock.core.sdui.state

import com.govi.androidbedrock.core.sdui.model.SduiCondition
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class SduiStateStoreTest {
    private lateinit var store: SduiStateStore

    @Before
    fun setUp() {
        store = SduiStateStore()
    }

    @Test
    fun `reset initializes state map and clears previous entries`() {
        store.update("legacy", "value")
        store.reset(mapOf("tier" to "Gold"))

        assertNull(store.get("legacy"))
        assertEquals("Gold", store.get("tier"))
        assertEquals(mapOf("tier" to "Gold"), store.current)
    }

    @Test
    fun `toggle flips boolean string values cleanly`() {
        store.toggle("accepted_terms")
        assertEquals("true", store.get("accepted_terms"))

        store.toggle("accepted_terms")
        assertEquals("false", store.get("accepted_terms"))
    }

    @Test
    fun `evaluate validates equals, notEquals, and isNotBlank rules`() {
        store.reset(mapOf("status" to "active", "name" to "Govi", "empty" to "   "))

        assertTrue(store.evaluate(null))
        assertTrue(store.evaluate(SduiCondition(stateKey = "status", equals = "active")))
        assertFalse(store.evaluate(SduiCondition(stateKey = "status", equals = "inactive")))
        assertTrue(store.evaluate(SduiCondition(stateKey = "status", notEquals = "inactive")))
        assertFalse(store.evaluate(SduiCondition(stateKey = "status", notEquals = "active")))
        assertTrue(store.evaluate(SduiCondition(stateKey = "name", isNotBlank = true)))
        assertFalse(store.evaluate(SduiCondition(stateKey = "empty", isNotBlank = true)))
        assertTrue(store.evaluate(SduiCondition(stateKey = "empty", isNotBlank = false)))
        assertFalse(store.evaluate(SduiCondition(stateKey = "name", isNotBlank = false)))
    }

    @Test
    fun `resolveTemplate substitutes known keys and preserves missing keys`() {
        store.reset(mapOf("user.name" to "Govi", "tier" to "Pro"))

        assertEquals("Plain text", store.resolveTemplate("Plain text"))
        assertEquals(
            "Hello Govi (Pro) - {missing_key}",
            store.resolveTemplate("Hello {user.name} ({tier}) - {missing_key}"),
        )
    }
}
