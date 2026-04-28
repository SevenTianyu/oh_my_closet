package li.imvanessa.ohmycloset

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import li.imvanessa.ohmycloset.storage.FileGarmentImageStorage
import li.imvanessa.ohmycloset.storage.SampleGarmentImage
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

    ClosetScaffold(
        state = state,
        onAddGarment = { draft ->
            viewModel.addGarment(draft) {
                imageStorage.saveBitmap(SampleGarmentImage.create())
            }
        },
        onCategoryFilter = viewModel::setCategoryFilter,
        onFavoriteOnly = viewModel::setFavoriteOnly,
        onToggleSelection = viewModel::toggleSelection,
        onToggleFavorite = viewModel::toggleFavorite,
        onDeleteSelected = viewModel::deleteSelected,
        onClearError = viewModel::clearError
    )
}
