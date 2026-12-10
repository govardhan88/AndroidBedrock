package com.govi.androidbedrock.core.datastore

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

class DefaultAuthTokenProviderTest {
    private lateinit var fakeStore: FakeTokenDataStore
    private lateinit var provider: DefaultAuthTokenProvider

    private class FakeTokenDataStore : TokenDataStore {
        private val access = MutableStateFlow<String?>(null)
        private val refresh = MutableStateFlow<String?>(null)

        override val accessTokenFlow: Flow<String?> = access
        override val refreshTokenFlow: Flow<String?> = refresh

        override suspend fun getAccessToken(): String? = access.value

        override suspend fun getRefreshToken(): String? = refresh.value

        override suspend fun saveTokens(
            accessToken: String,
            refreshToken: String,
        ) {
            access.value = accessToken
            refresh.value = refreshToken
        }

        override suspend fun clearTokens() {
            access.value = null
            refresh.value = null
        }
    }

    @Before
    fun setUp() {
        fakeStore = FakeTokenDataStore()
        provider =
            object : DefaultAuthTokenProvider(fakeStore) {
                override suspend fun refreshToken(): Result<String> = Result.success("refreshed_token")
            }
    }

    @Test
    fun `getAccessToken delegates to TokenDataStore`() =
        runTest {
            assertNull(provider.getAccessToken())

            fakeStore.saveTokens("access_xyz", "refresh_xyz")
            assertEquals("access_xyz", provider.getAccessToken())
        }

    @Test
    fun `onAuthFailed clears persisted tokens`() =
        runTest {
            fakeStore.saveTokens("access_xyz", "refresh_xyz")
            provider.onAuthFailed()

            assertNull(fakeStore.getAccessToken())
            assertNull(fakeStore.getRefreshToken())
        }
}
