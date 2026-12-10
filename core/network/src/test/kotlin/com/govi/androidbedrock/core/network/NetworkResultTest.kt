package com.govi.androidbedrock.core.network

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NetworkResultTest {
    @Test
    fun `map transforms Success and propagates Error and Exception`() {
        val success: NetworkResult<Int> = NetworkResult.Success(10)
        val mapped = success.map { it * 2 }
        assertEquals(NetworkResult.Success(20), mapped)

        val error: NetworkResult<Int> = NetworkResult.Error(404, "Not found", "{}")
        assertEquals(error, error.map { it * 2 })

        val ex = RuntimeException("boom")
        val exception: NetworkResult<Int> = NetworkResult.Exception(ex)
        assertEquals(exception, exception.map { it * 2 })
    }

    @Test
    fun `onSuccess, onError, onException, and getOrNull behave accurately`() {
        var successValue: String? = null
        var errorPair: Pair<Int, String?>? = null
        var capturedThrowable: Throwable? = null

        val success = NetworkResult.Success("ok")
        success
            .onSuccess { successValue = it }
            .onError { code, msg -> errorPair = code to msg }
            .onException { capturedThrowable = it }

        assertEquals("ok", successValue)
        assertNull(errorPair)
        assertNull(capturedThrowable)
        assertEquals("ok", success.getOrNull())

        val error = NetworkResult.Error(500, "Server error", "raw")
        error.onError { code, msg -> errorPair = code to msg }
        assertEquals(500 to "Server error", errorPair)
        assertEquals("raw", error.errorBody)
        assertNull(error.getOrNull())

        val ex = IllegalStateException("offline")
        val exception = NetworkResult.Exception(ex)
        exception.onException { capturedThrowable = it }
        assertTrue(capturedThrowable === ex)
        assertNull(exception.getOrNull())
    }
}
