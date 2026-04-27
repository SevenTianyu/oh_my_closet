package li.imvanessa.ohmycloset.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.concurrent.CancellationException
import li.imvanessa.ohmycloset.data.ClosetRepository
import li.imvanessa.ohmycloset.domain.ClosetStats
import li.imvanessa.ohmycloset.domain.ClosetStatsCalculator
import li.imvanessa.ohmycloset.domain.Garment
import li.imvanessa.ohmycloset.domain.GarmentDraft

data class ClosetUiState(
    val garments: List<Garment> = emptyList(),
    val selectedIds: Set<Long> = emptySet(),
    val categoryFilter: String? = null,
    val favoriteOnly: Boolean = false,
    val stats: ClosetStats = ClosetStatsCalculator.calculate(emptyList()),
    val isBusy: Boolean = false,
    val errorMessage: String? = null
) {
    val visibleGarments: List<Garment> =
        garments.filter { garment ->
            (categoryFilter == null || garment.category == categoryFilter) &&
                (!favoriteOnly || garment.isFavorite)
        }
}

class ClosetViewModel(
    private val repository: ClosetRepository
) : ViewModel() {
    private val selectedIds = MutableStateFlow(emptySet<Long>())
    private val categoryFilter = MutableStateFlow<String?>(null)
    private val favoriteOnly = MutableStateFlow(false)
    private val isBusy = MutableStateFlow(false)
    private val errorMessage = MutableStateFlow<String?>(null)
    private val latestGarments = MutableStateFlow(emptyList<Garment>())
    private val garments =
        repository.observeGarments().onEach { garments ->
            latestGarments.value = garments
            constrainSelectionToCurrentVisibility()
        }

    val uiState: StateFlow<ClosetUiState> =
        combine(
            combine(garments, selectedIds, categoryFilter, favoriteOnly) { garments, selected, category, favorites ->
                val visibleIds = visibleIds(garments, category, favorites)

                ClosetUiState(
                    garments = garments,
                    selectedIds = selected.intersect(visibleIds),
                    categoryFilter = category,
                    favoriteOnly = favorites,
                    stats = ClosetStatsCalculator.calculate(garments)
                )
            },
            isBusy,
            errorMessage
        ) { state, busy, error ->
            state.copy(isBusy = busy, errorMessage = error)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ClosetUiState())

    fun addSampleGarment(createImagePath: () -> String) {
        runRepositoryAction("Could not add sample garment") {
            val imagePath = createImagePath()
            repository.addGarment(
                GarmentDraft(
                    imagePath = imagePath,
                    category = "Top",
                    colors = setOf("White"),
                    seasons = setOf("Spring"),
                    formality = "Medium",
                    styles = setOf("Clean"),
                    scenes = setOf("Commute"),
                    material = "Cotton",
                    customTags = emptySet(),
                    isFavorite = false,
                    note = "Sample garment"
                )
            )
        }
    }

    fun setCategoryFilter(category: String?) {
        categoryFilter.value = category
        constrainSelectionToCurrentVisibility()
    }

    fun setFavoriteOnly(value: Boolean) {
        favoriteOnly.value = value
        constrainSelectionToCurrentVisibility()
    }

    fun toggleSelection(id: Long) {
        val nextSelectedIds = if (id in selectedIds.value) {
            selectedIds.value - id
        } else {
            selectedIds.value + id
        }
        selectedIds.value = nextSelectedIds.intersect(currentVisibleIds())
    }

    fun toggleFavorite(garment: Garment) {
        runRepositoryAction("Could not update favorite") {
            repository.setFavorite(garment.id, !garment.isFavorite)
        }
    }

    fun deleteSelected() {
        val idsToDelete = selectedIds.value.intersect(currentVisibleIds())
        if (idsToDelete.isEmpty()) return

        runRepositoryAction("Could not delete selected garments") {
            repository.deleteGarments(idsToDelete)
            selectedIds.value = selectedIds.value - idsToDelete
        }
    }

    fun clearError() {
        errorMessage.value = null
    }

    private fun constrainSelectionToCurrentVisibility() {
        selectedIds.value = selectedIds.value.intersect(currentVisibleIds())
    }

    private fun currentVisibleIds(): Set<Long> =
        visibleIds(latestGarments.value, categoryFilter.value, favoriteOnly.value)

    private fun visibleIds(
        garments: List<Garment>,
        category: String?,
        favoritesOnly: Boolean
    ): Set<Long> =
        garments
            .filter { garment ->
                (category == null || garment.category == category) &&
                    (!favoritesOnly || garment.isFavorite)
            }
            .mapTo(mutableSetOf()) { it.id }

    private fun runRepositoryAction(
        failureMessage: String,
        action: suspend () -> Unit
    ) {
        viewModelScope.launch {
            isBusy.value = true
            errorMessage.value = null

            try {
                action()
            } catch (error: CancellationException) {
                throw error
            } catch (error: Throwable) {
                errorMessage.value = error.message
                    ?.takeIf { it.isNotBlank() }
                    ?.let { "$failureMessage: $it" }
                    ?: failureMessage
            } finally {
                isBusy.value = false
            }
        }
    }
}

class ClosetViewModelFactory(
    private val repository: ClosetRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass.isAssignableFrom(ClosetViewModel::class.java)) {
            "Unknown ViewModel class: ${modelClass.name}"
        }
        return ClosetViewModel(repository) as T
    }
}
