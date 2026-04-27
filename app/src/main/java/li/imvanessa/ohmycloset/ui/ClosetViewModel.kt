package li.imvanessa.ohmycloset.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import li.imvanessa.ohmycloset.data.ClosetRepository
import li.imvanessa.ohmycloset.domain.ClosetStats
import li.imvanessa.ohmycloset.domain.ClosetStatsCalculator
import li.imvanessa.ohmycloset.domain.Garment
import li.imvanessa.ohmycloset.domain.GarmentDraft
import li.imvanessa.ohmycloset.domain.SystemTags

data class ClosetUiState(
    val garments: List<Garment> = emptyList(),
    val selectedIds: Set<Long> = emptySet(),
    val categoryFilter: String? = null,
    val favoriteOnly: Boolean = false,
    val stats: ClosetStats = ClosetStatsCalculator.calculate(emptyList())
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

    val uiState: StateFlow<ClosetUiState> =
        combine(repository.observeGarments(), selectedIds, categoryFilter, favoriteOnly) { garments, selected, category, favorites ->
            ClosetUiState(
                garments = garments,
                selectedIds = selected,
                categoryFilter = category,
                favoriteOnly = favorites,
                stats = ClosetStatsCalculator.calculate(garments)
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ClosetUiState())

    fun addSampleGarment(imagePath: String) {
        viewModelScope.launch {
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
    }

    fun setFavoriteOnly(value: Boolean) {
        favoriteOnly.value = value
    }

    fun toggleSelection(id: Long) {
        selectedIds.value = if (id in selectedIds.value) {
            selectedIds.value - id
        } else {
            selectedIds.value + id
        }
    }

    fun toggleFavorite(garment: Garment) {
        viewModelScope.launch {
            repository.setFavorite(garment.id, !garment.isFavorite)
        }
    }

    fun deleteSelected() {
        viewModelScope.launch {
            repository.deleteGarments(selectedIds.value)
            selectedIds.value = emptySet()
        }
    }
}

class ClosetViewModelFactory(
    private val repository: ClosetRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return ClosetViewModel(repository) as T
    }
}
