package dev.hostapp.mobile.testutil

/** JSON-ответы бэкенда в форме реальных DTO (TokenPair, UserView, ApiError, RegisterResponse). */
object Fixtures {
    const val USER_ID = "2f0c3c3e-6f0b-4c1c-9d0e-0a8f4f6d9a11"

    fun tokenPair(access: String, refresh: String, mustChange: Boolean = false, expiresIn: Long = 900) =
        """{"accessToken":"$access","refreshToken":"$refresh","expiresIn":$expiresIn,"mustChangePassword":$mustChange}"""

    fun userView(mustChange: Boolean = false, roles: String = """["VIEWER"]""") =
        """{"id":"$USER_ID","name":"Иван","surname":"Петров","login":"ivan","roles":$roles,""" +
            """"active":true,"mustChangePassword":$mustChange,""" +
            """"createdAt":"2026-12-01T10:00:00Z","updatedAt":"2026-12-02T11:30:00Z"}"""

    fun apiError(status: Int, code: String, message: String, fields: String = "{}", correlation: String = "corr-1") =
        """{"status":$status,"code":"$code","message":"$message","fields":$fields,"correlationId":"$correlation"}"""

    fun registerResponse(email: String = "ivan@example.com", verificationRequired: Boolean = true) =
        """{"id":"$USER_ID","name":"Иван","surname":"Петров","email":"$email","verificationRequired":$verificationRequired}"""
}
