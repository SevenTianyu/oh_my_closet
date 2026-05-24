package li.imvanessa.ohmycloset

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import li.imvanessa.ohmycloset.segmentation.GarmentImageProcessor
import li.imvanessa.ohmycloset.storage.FileGarmentImageStorage
import li.imvanessa.ohmycloset.ui.ClosetScaffold
import li.imvanessa.ohmycloset.ui.ClosetViewModel
import li.imvanessa.ohmycloset.ui.ClosetViewModelFactory

@Composable
fun OhMyClosetApp() {
    val context = LocalContext.current
    val repository = AppGraph.closetRepository(context)
    val viewModel: ClosetViewModel = viewModel(factory = ClosetViewModelFactory(repository))
    val state by viewModel.uiState.collectAsState()
    val imageStorage = remember(context) { FileGarmentImageStorage(context) }
    val imageProcessor = remember(context) { GarmentImageProcessor(context) }

    ClosetScaffold(
        state = state,
        onAddGarment = viewModel::addGarment,
        onCreateCameraImageTarget = imageStorage::createCameraImageTarget,
        onCopyGalleryImage = imageStorage::copyFromGallery,
        onDiscardImage = imageStorage::delete,
        onAutoWhiteBackground = imageProcessor::createAutomaticWhiteBackground,
        onManualCrop = imageProcessor::createManualCrop,
        onCategoryFilter = viewModel::setCategoryFilter,
        onFavoriteOnly = viewModel::setFavoriteOnly,
        onToggleSelection = viewModel::toggleSelection,
        onToggleFavorite = viewModel::toggleFavorite,
        onDeleteSelected = viewModel::deleteSelected,
        onRecommendationWeather = viewModel::updateRecommendationWeather,
        onRecommendationScene = viewModel::updateRecommendationScene,
        onRecommendationStyle = viewModel::updateRecommendationStyle,
        onRecommendationFormality = viewModel::updateRecommendationFormality,
        onRecommendationPreferFavorites = viewModel::updateRecommendationPreferFavorites,
        onFetchQWeather = viewModel::fetchQWeather,
        onGenerateRecommendation = viewModel::generateRecommendation,
        onSaveRecommendationFavorite = { viewModel.saveCurrentRecommendation(isFavorite = true) },
        onRecordRecommendationWorn = { viewModel.recordCurrentRecommendationWorn(note = "推荐页记录") },
        onClearError = viewModel::clearError
    )
}
