package dev.hostapp.mobile.core.auth

/** Постоянное хранилище refresh-токена. Access в хранилище не попадает. */
interface TokenStore {
    suspend fun readRefreshToken(): String?
    suspend fun saveRefreshToken(token: String)
    suspend fun clear()
}

/** Шифрование значения перед записью на диск. */
interface SecretCipher {
    fun encrypt(plain: String): String

    /** `null`, если данные повреждены или ключ потерян. */
    fun decrypt(payload: String): String?
}
