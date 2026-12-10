package com.govi.androidbedrock.core.base.result

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AppResultTest {
    @Test
    fun `success result holds data and reports flags correctly`() {
        val result = AppResult.Success("test_data")

        assertTrue(result.isSuccess)
        assertFalse(result.isError)
        assertFalse(result.isLoading)
        assertEquals("test_data", result.data)
        assertEquals("test_data", result.getOrNull())
    }

    @Test
    fun `error result holds app error and reports flags correctly`() {
        val error = AppError.Network("Offline")
        val result = AppResult.Error(error)

        assertFalse(result.isSuccess)
        assertTrue(result.isError)
        assertFalse(result.isLoading)
        assertEquals(error, result.error)
        assertNull(result.getOrNull())
    }

    @Test
    fun `loading result reports flags correctly`() {
        val result = AppResult.Loading

        assertFalse(result.isSuccess)
        assertFalse(result.isError)
        assertTrue(result.isLoading)
        assertNull(result.getOrNull())
    }

    @Test
    fun `map transforms success value`() {
        val result = AppResult.Success(10)
        val mapped = result.map { it * 2 }

        assertTrue(mapped is AppResult.Success)
        assertEquals(20, (mapped as AppResult.Success).data)
    }

    @Test
    fun `map forwards error without transforming`() {
        val error = AppError.NotFound("Not found")
        val result: AppResult<Int> = AppResult.Error(error)
        val mapped = result.map { it * 2 }

        assertTrue(mapped is AppResult.Error)
        assertEquals(error, (mapped as AppResult.Error).error)
    }

    @Test
    fun `onSuccess and onError callbacks execute conditionally`() {
        var successCalled = false
        var errorCalled = false

        AppResult
            .Success("value")
            .onSuccess { successCalled = true }
            .onError { errorCalled = true }

        assertTrue(successCalled)
        assertFalse(errorCalled)

        successCalled = false
        errorCalled = false

        AppResult
            .Error(AppError.Validation(field = "email"))
            .onSuccess { successCalled = true }
            .onError { errorCalled = true }

        assertFalse(successCalled)
        assertTrue(errorCalled)
    }

    @Test
    fun `all app error hierarchy variants instantiate with expected defaults`() {
        val timeout = AppError.Timeout()
        assertEquals("Connection timed out. Please try again.", timeout.message)

        val accessDenied = AppError.AccessDenied()
        assertEquals("You do not have permission to access this resource.", accessDenied.message)

        val conflict = AppError.Conflict()
        assertEquals("A conflict occurred with the current state of the resource.", conflict.message)

        val rateLimit = AppError.RateLimitExceeded()
        assertEquals("Too many requests. Please wait a moment and try again.", rateLimit.message)

        val clientError = AppError.ClientError(code = 400)
        assertEquals("The request could not be processed.", clientError.message)
        assertEquals(400, clientError.code)

        val validation = AppError.Validation(field = "username", errors = mapOf("username" to "Required"))
        assertEquals("Validation failed.", validation.message)
        assertEquals("username", validation.field)
        assertEquals("Required", validation.errors["username"])

        val server = AppError.Server(code = 502)
        assertEquals(502, server.code)
        assertEquals("Server error occurred. Please try again later.", server.message)

        val auth = AppError.Authentication()
        assertEquals("Session expired or authentication failed.", auth.message)

        val network = AppError.Network()
        assertEquals("No internet connection available.", network.message)

        val cause = IllegalArgumentException("bad input")
        val unknown = AppError.Unknown(cause = cause)
        assertEquals("An unexpected error occurred.", unknown.message)
        assertEquals(cause, unknown.cause)
    }

    @Test
    fun `map forwards Loading state unchanged`() {
        val result: AppResult<Int> = AppResult.Loading
        val mapped = result.map { it + 1 }
        assertTrue(mapped is AppResult.Loading)
    }
}
