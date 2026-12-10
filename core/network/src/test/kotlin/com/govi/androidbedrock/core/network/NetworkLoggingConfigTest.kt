package com.govi.androidbedrock.core.network

import okhttp3.logging.HttpLoggingInterceptor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NetworkLoggingConfigTest {
    @Test
    fun `default config disables logging and redacts sensitive headers`() {
        val config = NetworkLoggingConfig.Default

        assertFalse(config.isDebug)
        assertEquals(HttpLoggingInterceptor.Level.NONE, config.level)
        assertTrue(config.redactedHeaders.contains("Authorization"))
        assertTrue(config.redactedHeaders.contains("Cookie"))
        assertTrue(config.redactedHeaders.contains("X-Api-Key"))
    }

    @Test
    fun `debug config enables BODY logging level`() {
        val debugConfig =
            object : NetworkLoggingConfig {
                override val isDebug: Boolean = true
            }

        assertTrue(debugConfig.isDebug)
        assertEquals(HttpLoggingInterceptor.Level.BODY, debugConfig.level)
    }
}
