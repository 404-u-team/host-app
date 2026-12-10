package dev.hostapp.mobile.feature.requests.ui

import dev.hostapp.mobile.core.ui.status.RequestStatusLabels
import dev.hostapp.mobile.feature.references.domain.OsReference
import dev.hostapp.mobile.feature.requests.domain.CpuOp
import dev.hostapp.mobile.feature.requests.domain.Priority
import dev.hostapp.mobile.feature.requests.domain.RequestSort
import dev.hostapp.mobile.feature.requests.domain.RequestStatus
import dev.hostapp.mobile.feature.requests.domain.SortDirection

/**
 * Применённые фильтры списка заявок.
 *
 * Текст поиска и сегмент «Активные | Архив | Все» живут отдельно в
 * [RequestsListUiState.query] и [RequestsListUiState.segment]: сегмент по-прежнему
 * управляет параметром `archive`, а фильтры — остальными полями `RequestsQuery`.
 *
 * [activeCount] считает только условия выборки; сортировка бейдж не увеличивает.
 */
data class RequestsFilters(
    val status: RequestStatus? = null,
    val priority: Priority? = null,
    val referenceId: String? = null,
    val urgentOnly: Boolean = false,
    val tag: String = "",
    val cpu: Int? = null,
    val cpuOp: CpuOp = CpuOp.GTE,
    val sort: RequestSort = RequestSort.CREATED_AT,
    val direction: SortDirection = SortDirection.DESC,
) {
    val activeCount: Int
        get() = listOfNotNull(
            status,
            priority,
            referenceId,
            cpu,
            tag.trim().ifEmpty { null },
        ).size + if (urgentOnly) 1 else 0

    val hasActiveFilters: Boolean get() = activeCount > 0
}

/**
 * Черновик фильтров внутри листа: изменения не влияют на список, пока пользователь
 * не нажмёт «Показать заявки». CPU хранится строкой, чтобы поле могло быть пустым
 * или содержать промежуточный ввод; [cpuError] блокирует применение невалидного числа.
 */
data class RequestsFilterDraft(
    val status: RequestStatus? = null,
    val priority: Priority? = null,
    val referenceId: String? = null,
    val urgentOnly: Boolean = false,
    val tag: String = "",
    val cpuText: String = "",
    val cpuOp: CpuOp = CpuOp.GTE,
    val sort: RequestSort = RequestSort.CREATED_AT,
    val direction: SortDirection = SortDirection.DESC,
) {
    val cpu: Int? get() = cpuText.trim().toIntOrNull()

    val cpuError: String?
        get() = when {
            cpuText.isBlank() -> null
            cpu == null || cpu !in CPU_RANGE -> CPU_ERROR
            else -> null
        }

    val isValid: Boolean get() = cpuError == null

    fun toFilters(): RequestsFilters = RequestsFilters(
        status = status,
        priority = priority,
        referenceId = referenceId,
        urgentOnly = urgentOnly,
        tag = tag.trim(),
        cpu = cpu,
        cpuOp = cpuOp,
        sort = sort,
        direction = direction,
    )

    companion object {
        val CPU_RANGE = 1..128
        const val CPU_ERROR = "Значение CPU: от 1 до 128 ядер"

        fun of(filters: RequestsFilters): RequestsFilterDraft = RequestsFilterDraft(
            status = filters.status,
            priority = filters.priority,
            referenceId = filters.referenceId,
            urgentOnly = filters.urgentOnly,
            tag = filters.tag,
            cpuText = filters.cpu?.toString().orEmpty(),
            cpuOp = filters.cpuOp,
            sort = filters.sort,
            direction = filters.direction,
        )
    }
}

/** Состояние листа фильтров и загруженного справочника ОС. */
data class RequestsFilterSheetState(
    val open: Boolean = false,
    val draft: RequestsFilterDraft = RequestsFilterDraft(),
    val references: List<OsReference> = emptyList(),
    val referencesLoading: Boolean = false,
    val referencesError: String? = null,
)

/** События листа фильтров, которые экран передаёт во ViewModel. */
sealed interface RequestsFilterEvent {
    data object Open : RequestsFilterEvent
    data object Dismiss : RequestsFilterEvent
    data object Apply : RequestsFilterEvent
    data object Reset : RequestsFilterEvent
    data object RetryReferences : RequestsFilterEvent
    data class Update(val draft: RequestsFilterDraft) : RequestsFilterEvent
}

/** Порядок операторов CPU в листе: «≥ > = ≤ <», как в STYLEGUIDE. */
val CpuOpFilterOrder = listOf(CpuOp.GTE, CpuOp.GT, CpuOp.EQ, CpuOp.LTE, CpuOp.LT)

val RequestStatus.filterLabel: String get() = RequestStatusLabels.of(name)

val Priority.filterLabel: String
    get() = when (this) {
        Priority.STANDARD -> "Обычный"
        Priority.HIGH -> "Высокий"
    }

val RequestSort.filterLabel: String
    get() = when (this) {
        RequestSort.CREATED_AT -> "Дата создания"
        RequestSort.UPDATED_AT -> "Дата изменения"
        RequestSort.CPU -> "CPU"
        RequestSort.RAM -> "Память"
        RequestSort.TITLE -> "Название"
        RequestSort.EXTERNAL_ID -> "Код"
        RequestSort.PRIORITY -> "Приоритет"
    }

val SortDirection.filterLabel: String
    get() = when (this) {
        SortDirection.ASC -> "по возрастанию"
        SortDirection.DESC -> "по убыванию"
    }

val CpuOp.filterLabel: String
    get() = when (this) {
        CpuOp.GTE -> "≥"
        CpuOp.GT -> ">"
        CpuOp.EQ -> "="
        CpuOp.LTE -> "≤"
        CpuOp.LT -> "<"
    }
