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
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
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
                garment(id = 1L, category = "Top"),
                garment(id = 2L, category = "Shoes")
            )
        )
        val viewModel = ClosetViewModel(repository)
        collectUiState(viewModel)
        advanceUntilIdle()

        viewModel.toggleSelection(1L)
        viewModel.toggleSelection(2L)
        viewModel.setCategoryFilter("Top")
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
                garment(id = 1L, category = "Top"),
                garment(id = 2L, category = "Shoes")
            )
        )
        val viewModel = ClosetViewModel(repository)
        collectUiState(viewModel)
        advanceUntilIdle()

        viewModel.toggleSelection(1L)
        viewModel.toggleSelection(2L)
        advanceUntilIdle()
        assertEquals(setOf(1L, 2L), viewModel.uiState.value.selectedIds)

        viewModel.setCategoryFilter("Top")
        viewModel.deleteSelected()
        advanceUntilIdle()

        assertEquals(listOf(setOf(1L)), repository.deletedIds)
    }

    @Test
    fun repositoryFailurePopulatesErrorMessageAndClearsBusyState() = runTest(dispatcher) {
        val repository = FakeClosetRepository(
            garments = listOf(garment(id = 1L, category = "Top")),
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
    fun addGarmentImagePathFailurePopulatesErrorMessageAndClearsBusyState() = runTest(dispatcher) {
        val repository = FakeClosetRepository(garments = emptyList())
        val viewModel = ClosetViewModel(repository)
        collectUiState(viewModel)
        advanceUntilIdle()

        viewModel.addGarment(
            draft = GarmentDraft(
                imagePath = "",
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
        ) {
            throw IllegalStateException("disk full")
        }
        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.isBusy)
        assertEquals("Could not add garment: disk full", viewModel.uiState.value.errorMessage)
        assertEquals(emptyList<GarmentDraft>(), repository.addedDrafts)
    }

    @Test
    fun addGarmentUsesProvidedMetadataInRepositoryDraft() = runTest(dispatcher) {
        val repository = FakeClosetRepository(garments = emptyList())
        val viewModel = ClosetViewModel(repository)
        collectUiState(viewModel)
        advanceUntilIdle()

        viewModel.addGarment(
            draft = GarmentDraft(
                imagePath = "",
                category = "Bottom",
                colors = setOf("Black"),
                seasons = setOf("Winter"),
                formality = "Formal",
                styles = setOf("Clean"),
                scenes = setOf("Commute"),
                material = "Cotton",
                customTags = emptySet(),
                isFavorite = false,
                note = "Sample garment"
            )
        ) {
            "/local/generated-bottom.png"
        }
        advanceUntilIdle()

        assertEquals(1, repository.addedDrafts.size)
        val addedDraft = repository.addedDrafts.single()
        assertEquals("/local/generated-bottom.png", addedDraft.imagePath)
        assertEquals("Bottom", addedDraft.category)
        assertEquals(setOf("Black"), addedDraft.colors)
        assertEquals(setOf("Winter"), addedDraft.seasons)
        assertEquals("Formal", addedDraft.formality)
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
    }

    private fun garment(id: Long, category: String): Garment =
        Garment(
            id = id,
            imagePath = "/garments/$id.png",
            category = category,
            colors = setOf("White"),
            seasons = setOf("Spring"),
            formality = "Medium",
            styles = setOf("Clean"),
            scenes = setOf("Commute"),
            material = "Cotton",
            customTags = emptySet(),
            isFavorite = false,
            note = null,
            createdAt = id,
            updatedAt = id
        )
}
