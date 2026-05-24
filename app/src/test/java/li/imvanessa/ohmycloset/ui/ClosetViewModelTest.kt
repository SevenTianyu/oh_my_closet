package li.imvanessa.ohmycloset.ui

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import li.imvanessa.ohmycloset.data.ClosetRepository
import li.imvanessa.ohmycloset.domain.Garment
import li.imvanessa.ohmycloset.domain.GarmentDraft
import li.imvanessa.ohmycloset.domain.RecommendationRequest
import li.imvanessa.ohmycloset.domain.WeatherSnapshot
import li.imvanessa.ohmycloset.domain.WeatherSource
import li.imvanessa.ohmycloset.weather.WeatherClient
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ClosetViewModelTest {
    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun deleteSelectedDoesNotDeleteSelectionHiddenByCategoryFilter() = runTest(dispatcher) {
        val repository = FakeClosetRepository(
            garments = listOf(
                garment(id = 1L, category = "上衣"),
                garment(id = 2L, category = "鞋履")
            )
        )
        val viewModel = ClosetViewModel(repository)
        collectUiState(viewModel)
        advanceUntilIdle()

        viewModel.toggleSelection(1L)
        viewModel.toggleSelection(2L)
        viewModel.setCategoryFilter("上衣")
        advanceUntilIdle()

        assertEquals(setOf(1L), viewModel.uiState.value.selectedIds)

        viewModel.deleteSelected()
        advanceUntilIdle()

        assertEquals(listOf(setOf(1L)), repository.deletedIds)
    }

    @Test
    fun deleteSelectedUsesSynchronousFilterStateWhenUiStateHasNotAdvanced() = runTest(dispatcher) {
        val repository = FakeClosetRepository(
            garments = listOf(
                garment(id = 1L, category = "上衣"),
                garment(id = 2L, category = "鞋履")
            )
        )
        val viewModel = ClosetViewModel(repository)
        collectUiState(viewModel)
        advanceUntilIdle()

        viewModel.toggleSelection(1L)
        viewModel.toggleSelection(2L)
        advanceUntilIdle()
        assertEquals(setOf(1L, 2L), viewModel.uiState.value.selectedIds)

        viewModel.setCategoryFilter("上衣")
        viewModel.deleteSelected()
        advanceUntilIdle()

        assertEquals(listOf(setOf(1L)), repository.deletedIds)
    }

    @Test
    fun repositoryFailurePopulatesErrorMessageAndClearsBusyState() = runTest(dispatcher) {
        val repository = FakeClosetRepository(
            garments = listOf(garment(id = 1L, category = "上衣")),
            favoriteFailure = IllegalStateException("database unavailable")
        )
        val viewModel = ClosetViewModel(repository)
        collectUiState(viewModel)
        advanceUntilIdle()

        viewModel.toggleFavorite(viewModel.uiState.value.garments.first())
        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.isBusy)
        assertNotNull(viewModel.uiState.value.errorMessage)
    }

    @Test
    fun addGarmentRepositoryFailurePopulatesErrorMessageAndClearsBusyState() = runTest(dispatcher) {
        val repository = FakeClosetRepository(
            garments = emptyList(),
            addFailure = IllegalStateException("database unavailable")
        )
        val viewModel = ClosetViewModel(repository)
        collectUiState(viewModel)
        advanceUntilIdle()

        viewModel.addGarment(
            draft = GarmentDraft(
                imagePath = "",
                category = "上衣",
                colors = setOf("白色"),
                seasons = setOf("春季"),
                formality = "日常",
                styles = setOf("简洁"),
                scenes = setOf("通勤"),
                material = "棉",
                customTags = emptySet(),
                isFavorite = false,
                note = "手动录入"
            )
        )
        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.isBusy)
        assertEquals("保存衣物失败: database unavailable", viewModel.uiState.value.errorMessage)
        assertEquals(emptyList<GarmentDraft>(), repository.addedDrafts)
    }

    @Test
    fun addGarmentCallsOnSavedAfterRepositorySuccess() = runTest(dispatcher) {
        val repository = FakeClosetRepository(garments = emptyList())
        val viewModel = ClosetViewModel(repository)
        var saved = false
        collectUiState(viewModel)
        advanceUntilIdle()

        viewModel.addGarment(
            draft = garmentDraft(imagePath = "/local/camera.png"),
            onSaved = { saved = true }
        )
        advanceUntilIdle()

        assertEquals("/local/camera.png", repository.addedDrafts.single().imagePath)
        assertTrue(saved)
    }

    @Test
    fun addGarmentDoesNotCallOnSavedWhenRepositoryFails() = runTest(dispatcher) {
        val repository = FakeClosetRepository(
            garments = emptyList(),
            addFailure = IllegalStateException("database unavailable")
        )
        val viewModel = ClosetViewModel(repository)
        var saved = false
        collectUiState(viewModel)
        advanceUntilIdle()

        viewModel.addGarment(
            draft = garmentDraft(imagePath = "/local/camera.png"),
            onSaved = { saved = true }
        )
        advanceUntilIdle()

        assertEquals(emptyList<GarmentDraft>(), repository.addedDrafts)
        assertFalse(saved)
    }

    @Test
    fun addGarmentStoresProvidedLocalImagePath() = runTest(dispatcher) {
        val repository = FakeClosetRepository(garments = emptyList())
        val viewModel = ClosetViewModel(repository)
        collectUiState(viewModel)
        advanceUntilIdle()

        viewModel.addGarment(
            draft = GarmentDraft(
                imagePath = "/local/camera.png",
                category = "下装",
                colors = setOf("黑色"),
                seasons = setOf("冬季"),
                formality = "正式",
                styles = setOf("简洁"),
                scenes = setOf("通勤"),
                material = "棉",
                customTags = emptySet(),
                isFavorite = false,
                note = "手动录入"
            )
        )
        advanceUntilIdle()

        assertEquals("/local/camera.png", repository.addedDrafts.single().imagePath)
    }

    @Test
    fun addGarmentUsesProvidedMetadataInRepositoryDraft() = runTest(dispatcher) {
        val repository = FakeClosetRepository(garments = emptyList())
        val viewModel = ClosetViewModel(repository)
        collectUiState(viewModel)
        advanceUntilIdle()

        viewModel.addGarment(
            GarmentDraft(
                imagePath = "/local/bottom.png",
                category = "下装",
                colors = setOf("黑色"),
                seasons = setOf("冬季"),
                formality = "正式",
                styles = setOf("简洁"),
                scenes = setOf("通勤"),
                material = "棉",
                customTags = emptySet(),
                isFavorite = false,
                note = "手动录入"
            )
        )
        advanceUntilIdle()

        assertEquals(1, repository.addedDrafts.size)
        val addedDraft = repository.addedDrafts.single()
        assertEquals("/local/bottom.png", addedDraft.imagePath)
        assertEquals("下装", addedDraft.category)
        assertEquals(setOf("黑色"), addedDraft.colors)
        assertEquals(setOf("冬季"), addedDraft.seasons)
        assertEquals("正式", addedDraft.formality)
    }

    @Test
    fun generateRecommendationChoosesMatchingGarmentsAndSavesFavoriteOutfit() = runTest(dispatcher) {
        val repository = FakeClosetRepository(
            garments = listOf(
                garment(id = 1L, category = "上衣"),
                garment(id = 2L, category = "下装"),
                garment(id = 3L, category = "鞋履")
            )
        )
        val viewModel = ClosetViewModel(repository)
        collectUiState(viewModel)
        advanceUntilIdle()

        viewModel.updateRecommendationWeather(text = "晴", temperatureCelsius = 23)
        viewModel.updateRecommendationScene("通勤")
        viewModel.generateRecommendation()
        advanceUntilIdle()

        assertEquals(listOf(1L, 2L, 3L), viewModel.uiState.value.currentRecommendation!!.garments.map { it.id })

        viewModel.saveCurrentRecommendation(isFavorite = true)
        advanceUntilIdle()

        assertEquals(listOf(listOf(1L, 2L, 3L)), repository.savedOutfitIds)
        assertEquals(listOf(true), repository.savedOutfitFavoriteFlags)
    }

    @Test
    fun recordCurrentRecommendationWornUsesSavedOutfitIdAndCurrentWeather() = runTest(dispatcher) {
        val repository = FakeClosetRepository(
            garments = listOf(
                garment(id = 1L, category = "上衣"),
                garment(id = 2L, category = "下装"),
                garment(id = 3L, category = "鞋履")
            )
        )
        val viewModel = ClosetViewModel(repository)
        collectUiState(viewModel)
        advanceUntilIdle()

        viewModel.updateRecommendationWeather(text = "小雨", temperatureCelsius = 17)
        viewModel.generateRecommendation()
        viewModel.saveCurrentRecommendation(isFavorite = false)
        advanceUntilIdle()

        viewModel.recordCurrentRecommendationWorn(note = "今天穿过")
        advanceUntilIdle()

        assertEquals(listOf(100L), repository.wornOutfitIds)
        assertEquals(listOf(listOf(1L, 2L, 3L)), repository.wornGarmentIds)
        assertEquals("小雨", repository.wornWeather.single().text)
    }

    @Test
    fun fetchQWeatherUpdatesRecommendationWeather() = runTest(dispatcher) {
        val repository = FakeClosetRepository(garments = emptyList())
        val weatherClient = FakeWeatherClient(
            WeatherSnapshot(
                text = "多云",
                temperatureCelsius = 19,
                source = WeatherSource.QWeather
            )
        )
        val viewModel = ClosetViewModel(repository, weatherClient = weatherClient)
        collectUiState(viewModel)
        advanceUntilIdle()

        viewModel.fetchQWeather(apiKey = "test-key", longitude = 116.41, latitude = 39.90)
        advanceUntilIdle()

        assertEquals("多云", viewModel.uiState.value.recommendationWeather.text)
        assertEquals(116.41, weatherClient.requestedLongitude!!, 0.001)
        assertEquals(39.90, weatherClient.requestedLatitude!!, 0.001)
    }

    private fun TestScope.collectUiState(viewModel: ClosetViewModel) {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }
    }

    private class FakeClosetRepository(
        garments: List<Garment>,
        private val addFailure: Throwable? = null,
        private val favoriteFailure: Throwable? = null,
        private val deleteFailure: Throwable? = null
    ) : ClosetRepository {
        private val garmentFlow = MutableStateFlow(garments)
        val addedDrafts = mutableListOf<GarmentDraft>()
        val deletedIds = mutableListOf<Set<Long>>()
        val savedOutfitIds = mutableListOf<List<Long>>()
        val savedOutfitFavoriteFlags = mutableListOf<Boolean>()
        val wornOutfitIds = mutableListOf<Long>()
        val wornGarmentIds = mutableListOf<List<Long>>()
        val wornWeather = mutableListOf<WeatherSnapshot>()

        override fun observeGarments(): Flow<List<Garment>> = garmentFlow

        override suspend fun addGarment(draft: GarmentDraft): Long {
            addFailure?.let { throw it }
            addedDrafts += draft
            return 99L
        }

        override suspend fun setFavorite(id: Long, isFavorite: Boolean) {
            favoriteFailure?.let { throw it }
            garmentFlow.value = garmentFlow.value.map { garment ->
                if (garment.id == id) garment.copy(isFavorite = isFavorite) else garment
            }
        }

        override suspend fun deleteGarments(ids: Set<Long>) {
            deleteFailure?.let { throw it }
            deletedIds += ids
            garmentFlow.value = garmentFlow.value.filterNot { it.id in ids }
        }

        override suspend fun saveOutfit(
            garmentIds: List<Long>,
            request: RecommendationRequest,
            isFavorite: Boolean
        ): Long {
            savedOutfitIds += garmentIds
            savedOutfitFavoriteFlags += isFavorite
            return 100L
        }

        override suspend fun setOutfitFavorite(id: Long, isFavorite: Boolean) = Unit

        override suspend fun recordWorn(
            outfitId: Long,
            garmentIds: List<Long>,
            weather: WeatherSnapshot,
            scene: String?,
            note: String?
        ) {
            wornOutfitIds += outfitId
            wornGarmentIds += garmentIds
            wornWeather += weather
        }
    }

    private class FakeWeatherClient(
        private val snapshot: WeatherSnapshot
    ) : WeatherClient {
        var requestedLongitude: Double? = null
        var requestedLatitude: Double? = null

        override suspend fun fetchNow(
            longitude: Double,
            latitude: Double,
            apiKey: String
        ): WeatherSnapshot {
            requestedLongitude = longitude
            requestedLatitude = latitude
            return snapshot
        }
    }

    private fun garment(id: Long, category: String): Garment =
        Garment(
            id = id,
            imagePath = "/garments/$id.png",
            category = category,
            colors = setOf("白色"),
            seasons = setOf("春季"),
            formality = "日常",
            styles = setOf("简洁"),
            scenes = setOf("通勤"),
            material = "棉",
            customTags = emptySet(),
            isFavorite = false,
            note = null,
            createdAt = id,
            updatedAt = id
        )

    private fun garmentDraft(imagePath: String): GarmentDraft =
        GarmentDraft(
            imagePath = imagePath,
            category = "上衣",
            colors = setOf("白色"),
            seasons = setOf("春季"),
            formality = "日常",
            styles = setOf("简洁"),
            scenes = setOf("通勤"),
            material = "棉",
            customTags = emptySet(),
            isFavorite = false,
            note = "手动录入"
        )
}
