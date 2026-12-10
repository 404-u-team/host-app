package dev.hostapp.mobile.core.auth

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.first

/** Refresh-токен в DataStore, значение зашифровано [SecretCipher] (Keystore). */
class DataStoreTokenStore(
    private val dataStore: DataStore<Preferences>,
    private val cipher: SecretCipher,
) : TokenStore {

    override suspend fun readRefreshToken(): String? {
        val payload = dataStore.data.first()[KEY] ?: return null
        val plain = cipher.decrypt(payload)
        if (plain == null) clear()
        return plain
    }

    override suspend fun saveRefreshToken(token: String) {
        val encrypted = cipher.encrypt(token)
        dataStore.edit { it[KEY] = encrypted }
    }

    override suspend fun clear() {
        dataStore.edit { it.remove(KEY) }
    }

    private companion object {
        val KEY = stringPreferencesKey("refresh_token_enc")
    }
}
