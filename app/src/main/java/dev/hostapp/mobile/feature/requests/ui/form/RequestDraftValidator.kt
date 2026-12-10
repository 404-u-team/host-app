package dev.hostapp.mobile.feature.requests.ui.form

import dev.hostapp.mobile.feature.requests.domain.RequestDraft

/** Стартовые значения степперов для новой заявки. */
object RequestDraftDefaults {
    const val CPU_CORES = 2
    const val RAM_GB = 4
    const val DISK_GB = 40
}

/**
 * Чистая валидация формы заявки по ограничениям OpenAPI (`RequestData`).
 *
 * Здесь нет Android и Compose: те же правила использует ViewModel перед отправкой
 * и тесты. Нормализация тегов и внешнего ID тоже живёт здесь, чтобы UI и запрос
 * работали с одинаковыми значениями.
 */
object RequestDraftValidator {
    const val EXTERNAL_ID_MAX = 80
    const val TITLE_MAX = 160
    const val DESCRIPTION_MAX = 2000
    const val TAG_MAX = 48
    const val TAGS_MAX = 20

    const val CPU_MIN = 1
    const val CPU_MAX = 10_000
    const val RAM_MIN = 1
    const val RAM_MAX = 1_000_000
    const val DISK_MIN = 1
    const val DISK_MAX = 10_000_000

    private val externalIdPattern = Regex("[A-Za-z0-9_-]+")
    private val tagPattern = Regex("[\\p{L}\\p{N}_-]+")

    /** Пустая строка означает «сервер сгенерирует ID сам», поэтому возвращаем `null`. */
    fun normalizeExternalId(raw: String): String? = raw.trim().ifEmpty { null }

    /** Убирает пробелы по краям и ведущий «#»: « #CRM » -> «CRM». */
    fun normalizeTag(raw: String): String? = raw.trim().trimStart('#').trim().ifEmpty { null }

    /** Нормализует и убирает дубликаты без учёта регистра, сохраняя первое написание. */
    fun normalizeTags(values: List<String>): List<String> =
        values.mapNotNull(::normalizeTag).distinctBy { it.lowercase() }

    /** Ошибка добавления одного тега; `null` — тег можно добавлять. */
    fun tagError(raw: String, currentTags: List<String>): String? {
        val tag = normalizeTag(raw) ?: return null
        return when {
            tag.length > TAG_MAX -> "Тег до $TAG_MAX символов"
            !tagPattern.matches(tag) -> "Только буквы, цифры, «-» и «_»"
            currentTags.size >= TAGS_MAX -> "Не больше $TAGS_MAX тегов"
            currentTags.any { it.equals(tag, ignoreCase = true) } -> "Такой тег уже есть"
            else -> null
        }
    }

    /** Проверяет черновик целиком; пустой [RequestFormFieldErrors] означает, что можно отправлять. */
    fun validate(draft: RequestDraft): RequestFormFieldErrors {
        val externalId = draft.externalId?.trim()?.ifEmpty { null }
        val title = draft.title.trim()
        val description = draft.description.trim()
        val tags = normalizeTags(draft.tags)
        return RequestFormFieldErrors(
            externalId = when {
                externalId == null -> null
                externalId.length > EXTERNAL_ID_MAX -> "Не больше $EXTERNAL_ID_MAX символов"
                !externalIdPattern.matches(externalId) -> "Только латиница, цифры, «-» и «_»"
                else -> null
            },
            title = when {
                title.isEmpty() -> "Введите название"
                title.length > TITLE_MAX -> "Не больше $TITLE_MAX символов"
                else -> null
            },
            description = if (description.length > DESCRIPTION_MAX) {
                "Не больше 2 000 символов"
            } else {
                null
            },
            referenceId = if (draft.referenceId.isBlank()) "Выберите ОС" else null,
            cpuCores = intError(draft.cpuCores, CPU_MIN, CPU_MAX),
            ramGb = intError(draft.ramGb, RAM_MIN, RAM_MAX),
            diskGb = intError(draft.diskGb, DISK_MIN, DISK_MAX),
            tags = when {
                tags.size > TAGS_MAX -> "Не больше $TAGS_MAX тегов"
                tags.any { it.length > TAG_MAX || !tagPattern.matches(it) } ->
                    "Проверьте теги: буквы, цифры, «-» и «_», до $TAG_MAX символов"
                else -> null
            },
        )
    }

    private fun intError(value: Int, min: Int, max: Int): String? = when {
        value < min -> "Значение должно быть больше 0"
        value > max -> "Слишком большое значение"
        else -> null
    }
}
