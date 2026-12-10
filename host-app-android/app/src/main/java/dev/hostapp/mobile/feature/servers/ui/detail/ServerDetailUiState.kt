package dev.hostapp.mobile.feature.servers.ui.detail

import dev.hostapp.mobile.core.ui.error.ErrorBanner
import dev.hostapp.mobile.feature.servers.domain.Server
import dev.hostapp.mobile.feature.servers.domain.ServerDraft

/** Режим экрана сервера: загрузка, просмотр, редактирование или фатальная ошибка. */
enum class ServerDetailMode { LOADING, READ, EDIT, ERROR }

/**
 * Поля формы редактирования. IP-адреса вводятся текстом, по одному в строке:
 * это проще списка отдельных полей и не требует иконок «добавить/удалить».
 */
data class ServerFormState(
    val hostname: String = "",
    val ipv4Text: String = "",
    val ipv6Text: String = "",
    val cpuCores: Int = 1,
    val ramGb: Int = 1,
    val diskGb: Int = 1,
    val hostnameError: String? = null,
    val cpuCoresError: String? = null,
    val ramGbError: String? = null,
    val diskGbError: String? = null,
) {
    val hasErrors: Boolean
        get() = hostnameError != null || cpuCoresError != null || ramGbError != null || diskGbError != null

    /** Отправляемая полезная нагрузка: hostname без крайних пробелов, адреса — по одному в строке. */
    fun toDraft(): ServerDraft = ServerDraft(
        hostname = hostname.trim(),
        ipv4Addresses = parseAddresses(ipv4Text),
        ipv6Addresses = parseAddresses(ipv6Text),
        cpuCores = cpuCores,
        ramGb = ramGb,
        diskGb = diskGb,
    )

    companion object {
        /** Черновик из сервера; используется при входе в редактирование и при обновлении данных. */
        fun from(server: Server): ServerFormState = ServerFormState(
            hostname = server.hostname,
            ipv4Text = server.ipv4Addresses.joinToString("\n"),
            ipv6Text = server.ipv6Addresses.joinToString("\n"),
            cpuCores = server.cpuCores,
            ramGb = server.ramGb,
            diskGb = server.diskGb,
        )
    }
}

/** Строки адресов из многострочного поля: пустые и дубли отбрасываются, порядок сохраняется. */
fun parseAddresses(raw: String): List<String> = raw
    .split(ADDRESS_SEPARATORS)
    .map { it.trim() }
    .filter { it.isNotEmpty() }
    .distinct()

private val ADDRESS_SEPARATORS = Regex("[\\s,;]+")

data class ServerDetailUiState(
    val mode: ServerDetailMode = ServerDetailMode.LOADING,
    val server: Server? = null,
    val form: ServerFormState = ServerFormState(),
    val banner: ErrorBanner? = null,
    /** Подпись действия у плашки, например «Обновить» после конфликта версий. */
    val bannerActionLabel: String? = null,
    /** 404: вместо «Повторить» показываем «К списку». */
    val notFound: Boolean = false,
    /** Правка и удаление доступны только ADMIN; бэкенд всё равно проверяет роль. */
    val canManage: Boolean = false,
    val saving: Boolean = false,
    val deleting: Boolean = false,
    val deleteDialogVisible: Boolean = false,
    /** Одноразовое сообщение для Snackbar («Изменения сохранены»). */
    val message: String? = null,
)
