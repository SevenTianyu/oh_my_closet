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
import li.imvanessa.ohmycloset.domain.OutfitRecommendation
import li.imvanessa.ohmycloset.domain.OutfitRecommendationEngine
import li.imvanessa.ohmycloset.domain.RecommendationRequest
import li.imvanessa.ohmycloset.domain.WeatherSnapshot
import li.imvanessa.ohmycloset.weather.QWeatherClient
import li.imvanessa.ohmycloset.weather.WeatherClient

data class ClosetUiState(
    val garments: List<Garment> = emptyList(),
    val selectedIds: Set<Long> = emptySet(),
    val categoryFilter: String? = null,
    val favoriteOnly: Boolean = false,
    val stats: ClosetStats = ClosetStatsCalculator.calculate(emptyList()),
    val recommendationWeather: WeatherSnapshot = WeatherSnapshot.manual(text = "晴", temperatureCelsius = 22),
    val recommendationScene: String = "通勤",
    val recommendationStyle: String = "简洁",
    val recommendationFormality: String = "日常",
    val recommendationPreferFavorites: Boolean = false,
    val recommendationNote: String? = null,
    val currentRecommendation: OutfitRecommendation? = null,
    val savedRecommendationOutfitId: Long? = null,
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
    private val repository: ClosetRepository,
    private val recommendationEngine: OutfitRecommendationEngine = OutfitRecommendationEngine(),
    private val weatherClient: WeatherClient = QWeatherClient()
) : ViewModel() {
    private val selectedIds = MutableStateFlow(emptySet<Long>())
    private val categoryFilter = MutableStateFlow<String?>(null)
    private val favoriteOnly = MutableStateFlow(false)
    private val isBusy = MutableStateFlow(false)
    private val errorMessage = MutableStateFlow<String?>(null)
    private val latestGarments = MutableStateFlow(emptyList<Garment>())
    private val recommendationWeather = MutableStateFlow(WeatherSnapshot.manual(text = "晴", temperatureCelsius = 22))
    private val recommendationScene = MutableStateFlow("通勤")
    private val recommendationStyle = MutableStateFlow("简洁")
    private val recommendationFormality = MutableStateFlow("日常")
    private val recommendationPreferFavorites = MutableStateFlow(false)
    private val recommendationNote = MutableStateFlow<String?>(null)
    private val currentRecommendation = MutableStateFlow<OutfitRecommendation?>(null)
    private val savedRecommendationOutfitId = MutableStateFlow<Long?>(null)
    private val garments =
        repository.observeGarments().onEach { garments ->
            latestGarments.value = garments
            constrainSelectionToCurrentVisibility()
        }

    val uiState: StateFlow<ClosetUiState> =
        combine(
            combine(
                garments,
                selectedIds,
                categoryFilter,
                favoriteOnly,
                recommendationWeather,
                recommendationScene,
                recommendationStyle,
                recommendationFormality,
                recommendationPreferFavorites,
                recommendationNote,
                currentRecommendation,
                savedRecommendationOutfitId
            ) { values ->
                @Suppress("UNCHECKED_CAST")
                val currentGarments = values[0] as List<Garment>
                val selected = values[1] as Set<Long>
                val category = values[2] as String?
                val favorites = values[3] as Boolean
                val weather = values[4] as WeatherSnapshot
                val scene = values[5] as String
                val style = values[6] as String
                val formality = values[7] as String
                val preferFavorites = values[8] as Boolean
                val note = values[9] as String?
                val recommendation = values[10] as OutfitRecommendation?
                val outfitId = values[11] as Long?
                val visibleIds = visibleIds(currentGarments, category, favorites)

                ClosetUiState(
                    garments = currentGarments,
                    selectedIds = selected.intersect(visibleIds),
                    categoryFilter = category,
                    favoriteOnly = favorites,
                    stats = ClosetStatsCalculator.calculate(currentGarments),
                    recommendationWeather = weather,
                    recommendationScene = scene,
                    recommendationStyle = style,
                    recommendationFormality = formality,
                    recommendationPreferFavorites = preferFavorites,
                    recommendationNote = note,
                    currentRecommendation = recommendation,
                    savedRecommendationOutfitId = outfitId
                )
            },
            isBusy,
            errorMessage
        ) { state, busy, error ->
            state.copy(isBusy = busy, errorMessage = error)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ClosetUiState())

    fun addGarment(
        draft: GarmentDraft,
        onSaved: () -> Unit = {}
    ) {
        runRepositoryAction("保存衣物失败") {
            repository.addGarment(draft)
            onSaved()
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
        runRepositoryAction("更新收藏失败") {
            repository.setFavorite(garment.id, !garment.isFavorite)
        }
    }

    fun deleteSelected() {
        val idsToDelete = selectedIds.value.intersect(currentVisibleIds())
        if (idsToDelete.isEmpty()) return

        runRepositoryAction("删除衣物失败") {
            repository.deleteGarments(idsToDelete)
            selectedIds.value = selectedIds.value - idsToDelete
        }
    }

    fun updateRecommendationWeather(text: String, temperatureCelsius: Int) {
        recommendationWeather.value = WeatherSnapshot.manual(text = text, temperatureCelsius = temperatureCelsius)
        savedRecommendationOutfitId.value = null
    }

    fun fetchQWeather(apiKey: String, longitude: Double, latitude: Double) {
        runRepositoryAction("获取天气失败") {
            recommendationWeather.value = weatherClient.fetchNow(
                longitude = longitude,
                latitude = latitude,
                apiKey = apiKey
            )
            savedRecommendationOutfitId.value = null
        }
    }

    fun updateRecommendationScene(scene: String) {
        recommendationScene.value = scene
        savedRecommendationOutfitId.value = null
    }

    fun updateRecommendationStyle(style: String) {
        recommendationStyle.value = style
        savedRecommendationOutfitId.value = null
    }

    fun updateRecommendationFormality(formality: String) {
        recommendationFormality.value = formality
        savedRecommendationOutfitId.value = null
    }

    fun updateRecommendationPreferFavorites(value: Boolean) {
        recommendationPreferFavorites.value = value
        savedRecommendationOutfitId.value = null
    }

    fun updateRecommendationNote(note: String?) {
        recommendationNote.value = note?.takeIf { it.isNotBlank() }
        savedRecommendationOutfitId.value = null
    }

    fun generateRecommendation() {
        currentRecommendation.value = recommendationEngine.recommend(
            garments = latestGarments.value,
            request = currentRecommendationRequest()
        )
        savedRecommendationOutfitId.value = null
    }

    fun saveCurrentRecommendation(isFavorite: Boolean) {
        val recommendation = currentRecommendation.value ?: return
        val garmentIds = recommendation.garments.map { it.id }
        if (garmentIds.isEmpty()) return

        runRepositoryAction("保存推荐失败") {
            val outfitId = repository.saveOutfit(
                garmentIds = garmentIds,
                request = recommendation.request,
                isFavorite = isFavorite
            )
            savedRecommendationOutfitId.value = outfitId
        }
    }

    fun recordCurrentRecommendationWorn(note: String?) {
        val recommendation = currentRecommendation.value ?: return
        val outfitId = savedRecommendationOutfitId.value ?: return
        val garmentIds = recommendation.garments.map { it.id }
        if (garmentIds.isEmpty()) return

        runRepositoryAction("记录穿搭失败") {
            repository.recordWorn(
                outfitId = outfitId,
                garmentIds = garmentIds,
                weather = recommendation.request.weather,
                scene = recommendation.request.scene,
                note = note
            )
        }
    }

    fun clearError() {
        errorMessage.value = null
    }

    private fun currentRecommendationRequest(): RecommendationRequest =
        RecommendationRequest(
            weather = recommendationWeather.value,
            scene = recommendationScene.value,
            style = recommendationStyle.value,
            formality = recommendationFormality.value,
            preferFavorites = recommendationPreferFavorites.value,
            note = recommendationNote.value
        )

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
