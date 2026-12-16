package ru.echosystems.omni.app.feature.equipment

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ru.echosystems.omni.app.core.network.ApiException

data class EquipmentUiState(
    val search: String = "",
    val categoryId: Long? = null,
    val statusIndex: Long? = null,
    val locationId: Long? = null,
    val categories: List<ReferenceItem> = emptyList(),
    val locations: List<ReferenceItem> = emptyList(),
    val filterError: String? = null,
    val items: List<EquipmentRow> = emptyList(),
    val isLoading: Boolean = true,
    val isLoadingMore: Boolean = false,
    val hasMore: Boolean = false,
    val errorMessage: String? = null,
    val loadMoreError: String? = null
)

class EquipmentViewModel internal constructor(
    private val loadPage: suspend (String, Long, Long?, Long?, String?) -> EquipmentPage,
    private val references: suspend (String) -> List<ReferenceItem>,
    private val scope: CoroutineScope
) {
    constructor(repository: EquipmentRepository) : this(
        repository::loadPage, repository::references,
        CoroutineScope(SupervisorJob() + Dispatchers.Main)
    )

    private val _state = MutableStateFlow(EquipmentUiState())
    val state: StateFlow<EquipmentUiState> = _state.asStateFlow()
    private var job: Job? = null
    private var generation = 0L
    private var nextOffset = 0L
    private var filterJob: Job? = null
    private var filtersLoaded = false

    fun onSearchChanged(value: String) {
        if (value != state.value.search) request(state.value.copy(search = value), reset = true, debounce = true)
    }

    fun load() {
        request(state.value, reset = true)
        if (!filtersLoaded || state.value.filterError != null) loadFilters()
    }

    fun loadFilters() {
        if (filterJob?.isActive == true) return
        filterJob = scope.launch {
            try {
                val categories = references("categories")
                val locations = references("locations")
                ensureActive()
                filtersLoaded = true
                _state.update { it.copy(categories = categories, locations = locations, filterError = null) }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                ensureActive()
                _state.update { it.copy(filterError = "Не удалось загрузить фильтры.") }
            }
        }
    }

    fun selectStatus(id: Long?) {
        if (id != state.value.statusIndex) request(state.value.copy(statusIndex = id), reset = true)
    }

    fun selectCategory(id: Long?) {
        if (id != state.value.categoryId) request(state.value.copy(categoryId = id), reset = true)
    }

    fun selectLocation(id: Long?) {
        if (id != state.value.locationId) request(state.value.copy(locationId = id), reset = true)
    }

    fun clearFilters() {
        request(state.value.copy(search = "", statusIndex = null, categoryId = null, locationId = null), reset = true)
    }

    fun loadMore() {
        val current = state.value
        if (current.hasMore && !current.isLoading && !current.isLoadingMore) request(current, reset = false)
    }

    private fun request(filters: EquipmentUiState, reset: Boolean, debounce: Boolean = false) {
        val requestGeneration = ++generation
        job?.cancel()
        if (reset) nextOffset = 0
        val offset = nextOffset
        _state.value = filters.copy(
            items = if (reset) emptyList() else filters.items,
            hasMore = !reset && filters.hasMore,
            isLoading = reset,
            isLoadingMore = !reset,
            errorMessage = null,
            loadMoreError = null
        )
        job = scope.launch {
            try {
                if (debounce) delay(350)
                val status = filters.statusIndex?.let { equipmentStatuses.getOrNull(it.toInt())?.first }
                val page = loadPage(filters.search, offset, filters.categoryId, filters.locationId, status)
                ensureActive()
                if (requestGeneration != generation) return@launch
                nextOffset = page.offset + page.items.size
                _state.update { it.copy(
                    items = if (reset) page.items else (it.items + page.items).distinctBy { row -> row.id },
                    hasMore = page.hasMore, isLoading = false, isLoadingMore = false
                ) }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                ensureActive()
                val message = (error as? ApiException)?.userMessage ?: "Не удалось загрузить технику."
                if (requestGeneration == generation) _state.update { it.copy(
                    isLoading = false, isLoadingMore = false,
                    errorMessage = if (reset) message else null,
                    loadMoreError = if (reset) null else message
                ) }
            }
        }
    }

    fun close() { scope.cancel() }
}
