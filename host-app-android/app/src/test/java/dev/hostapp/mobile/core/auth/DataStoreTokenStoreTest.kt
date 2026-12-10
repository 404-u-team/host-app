package dev.hostapp.mobile.core.auth

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import dev.hostapp.mobile.testutil.FakeSecretCipher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class DataStoreTokenStoreTest {
    @get:Rule val tmp = TemporaryFolder()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private lateinit var dataStore: androidx.datastore.core.DataStore<androidx.datastore.preferences.core.Preferences>
    private lateinit var store: DataStoreTokenStore
    private val key = stringPreferencesKey("refresh_token_enc")

    @Before fun setUp() {
        dataStore = PreferenceDataStoreFactory.create(scope = scope) { tmp.newFile("session.preferences_pb") }
        store = DataStoreTokenStore(dataStore, FakeSecretCipher())
    }

    @After fun tearDown() = scope.cancel()

    @Test fun `пустое хранилище не отдаёт токен`() = runBlocking { assertNull(store.readRefreshToken()) }

    @Test fun `токен сохраняется в зашифрованном виде и читается обратно`() = runBlocking {
        store.saveRefreshToken("refresh-123")
        assertEquals("refresh-123", store.readRefreshToken())
        val raw = dataStore.data.first()[key]!!
        assertFalse(raw.contains("refresh-123"))
    }

    @Test fun `clear удаляет токен`() = runBlocking {
        store.saveRefreshToken("a")
        store.clear()
        assertNull(store.readRefreshToken())
    }

    @Test fun `повреждённое значение даёт null и стирается`() = runBlocking {
        dataStore.edit { it[key] = "garbage" }
        assertNull(store.readRefreshToken())
        assertNull(dataStore.data.first()[key])
    }

    @Test fun `новая запись заменяет старый токен`() = runBlocking {
        store.saveRefreshToken("one")
        store.saveRefreshToken("two")
        assertEquals("two", store.readRefreshToken())
    }
}
