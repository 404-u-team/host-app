package dev.hostapp.mobile.testutil

import dev.hostapp.mobile.core.auth.SecretCipher
import dev.hostapp.mobile.core.auth.TokenStore

/** In-memory [TokenStore] с журналом записей. */
class FakeTokenStore(initial: String? = null) : TokenStore {
    @Volatile var token: String? = initial
    val events = java.util.Collections.synchronizedList(mutableListOf<String>())

    override suspend fun readRefreshToken(): String? = token
    override suspend fun saveRefreshToken(token: String) {
        events += "save:$token"
        this.token = token
    }
    override suspend fun clear() {
        events += "clear"
        token = null
    }
}

/** Обратимое «шифрование» без Keystore (Robolectric его не поддерживает). */
class FakeSecretCipher : SecretCipher {
    override fun encrypt(plain: String): String = "enc:" + plain.reversed()
    override fun decrypt(payload: String): String? =
        if (payload.startsWith("enc:")) payload.removePrefix("enc:").reversed() else null
}
