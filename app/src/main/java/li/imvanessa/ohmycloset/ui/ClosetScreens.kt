package li.imvanessa.ohmycloset.ui

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import li.imvanessa.ohmycloset.domain.Garment
import li.imvanessa.ohmycloset.domain.GarmentDraft
import li.imvanessa.ohmycloset.domain.SystemTags
import li.imvanessa.ohmycloset.segmentation.ManualCropPreset
import li.imvanessa.ohmycloset.storage.CameraImageTarget

private enum class ClosetTab(
    val label: String,
    val iconLabel: String
) {
    Home("首页", "衣"),
    Add("录入", "+"),
    Recommend("推荐", "搭")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClosetScaffold(
    state: ClosetUiState,
    onAddGarment: (GarmentDraft, () -> Unit) -> Unit,
    onCreateCameraImageTarget: () -> CameraImageTarget = {
        error("未配置拍照入口")
    },
    onCopyGalleryImage: suspend (Uri) -> String = {
        error("未配置相册导入入口")
    },
    onDiscardImage: (String) -> Unit = {},
    onAutoWhiteBackground: (String) -> String = {
        error("未配置自动白底处理")
    },
    onManualCrop: (String, ManualCropPreset) -> String = { _, _ ->
        error("未配置手动裁剪")
    },
    onCategoryFilter: (String?) -> Unit,
    onFavoriteOnly: (Boolean) -> Unit,
    onToggleSelection: (Long) -> Unit,
    onToggleFavorite: (Garment) -> Unit,
    onDeleteSelected: () -> Unit,
    onRecommendationWeather: (String, Int) -> Unit = { _, _ -> },
    onRecommendationScene: (String) -> Unit = {},
    onRecommendationStyle: (String) -> Unit = {},
    onRecommendationFormality: (String) -> Unit = {},
    onRecommendationPreferFavorites: (Boolean) -> Unit = {},
    onFetchQWeather: (String, Double, Double) -> Unit = { _, _, _ -> },
    onGenerateRecommendation: () -> Unit = {},
    onSaveRecommendationFavorite: () -> Unit = {},
    onRecordRecommendationWorn: () -> Unit = {},
    onClearError: () -> Unit,
    initialSelectedImagePath: String? = null
) {
    var selectedTab by rememberSaveable { mutableStateOf(ClosetTab.Home) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Oh My Closet")
                        Text(
                            text = if (state.isBusy) "处理中..." else "本地衣橱 M1",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                ClosetTab.entries.forEach { tab ->
                    NavigationBarItem(
                        selected = selectedTab == tab,
                        onClick = { selectedTab = tab },
                        icon = { Text(tab.iconLabel) },
                        label = { Text(tab.label) }
                    )
                }
            }
        }
    ) { contentPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding)
        ) {
            if (state.isBusy) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            state.errorMessage?.let { message ->
                ErrorBanner(
                    message = message,
                    onClearError = onClearError
                )
            }

            when (selectedTab) {
                ClosetTab.Home -> HomeScreen(
                    state = state,
                    onCategoryFilter = onCategoryFilter,
                    onFavoriteOnly = onFavoriteOnly,
                    onToggleSelection = onToggleSelection,
                    onToggleFavorite = onToggleFavorite,
                    onDeleteSelected = onDeleteSelected
                )

                ClosetTab.Add -> AddScreen(
                    isBusy = state.isBusy,
                    onAddGarment = onAddGarment,
                    onCreateCameraImageTarget = onCreateCameraImageTarget,
                    onCopyGalleryImage = onCopyGalleryImage,
                    onDiscardImage = onDiscardImage,
                    onAutoWhiteBackground = onAutoWhiteBackground,
                    onManualCrop = onManualCrop,
                    initialSelectedImagePath = initialSelectedImagePath
                )

                ClosetTab.Recommend -> RecommendScreen(
                    state = state,
                    onWeatherSelected = onRecommendationWeather,
                    onSceneSelected = onRecommendationScene,
                    onStyleSelected = onRecommendationStyle,
                    onFormalitySelected = onRecommendationFormality,
                    onPreferFavoritesChanged = onRecommendationPreferFavorites,
                    onFetchQWeather = onFetchQWeather,
                    onGenerateRecommendation = onGenerateRecommendation,
                    onSaveRecommendationFavorite = onSaveRecommendationFavorite,
                    onRecordRecommendationWorn = onRecordRecommendationWorn
                )
            }
        }
    }
}

@Composable
private fun ErrorBanner(
    message: String,
    onClearError: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.errorContainer,
        contentColor = MaterialTheme.colorScheme.onErrorContainer,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = message,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodyMedium
            )
            TextButton(onClick = onClearError) {
                Text("清除")
            }
        }
    }
}

@Composable
private fun HomeScreen(
    state: ClosetUiState,
    onCategoryFilter: (String?) -> Unit,
    onFavoriteOnly: (Boolean) -> Unit,
    onToggleSelection: (Long) -> Unit,
    onToggleFavorite: (Garment) -> Unit,
    onDeleteSelected: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Spacer(modifier = Modifier.height(4.dp))
        StatsOverview(state = state)
        FilterSection(
            state = state,
            onCategoryFilter = onCategoryFilter,
            onFavoriteOnly = onFavoriteOnly
        )
        SelectionActions(
            selectedCount = state.selectedIds.size,
            isBusy = state.isBusy,
            onDeleteSelected = onDeleteSelected
        )
        GarmentGrid(
            state = state,
            onToggleSelection = onToggleSelection,
            onToggleFavorite = onToggleFavorite,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun StatsOverview(state: ClosetUiState) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MetricTile(
                label = "衣物",
                value = state.stats.garmentCount.toString(),
                modifier = Modifier.weight(1f)
            )
            MetricTile(
                label = "收藏",
                value = state.stats.favoriteCount.toString(),
                modifier = Modifier.weight(1f)
            )
            MetricTile(
                label = "已选",
                value = state.selectedIds.size.toString(),
                modifier = Modifier.weight(1f)
            )
        }

        Surface(
            color = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = state.stats.organizationSuggestion,
                modifier = Modifier.padding(12.dp),
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
private fun MetricTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(8.dp),
        tonalElevation = 1.dp,
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.secondary
            )
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FilterSection(
    state: ClosetUiState,
    onCategoryFilter: (String?) -> Unit,
    onFavoriteOnly: (Boolean) -> Unit
) {
    var filtersExpanded by rememberSaveable { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "筛选",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = filterSummary(state),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
            TextButton(onClick = { filtersExpanded = !filtersExpanded }) {
                Text(if (filtersExpanded) "收起筛选" else "展开筛选")
            }
        }

        if (filtersExpanded) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = state.categoryFilter == null,
                    onClick = { onCategoryFilter(null) },
                    label = { Text("全部") }
                )
                SystemTags.categories.forEach { category ->
                    FilterChip(
                        selected = state.categoryFilter == category,
                        onClick = { onCategoryFilter(category) },
                        label = {
                            Text("$category ${state.stats.categoryCounts.getOrDefault(category, 0)}")
                        }
                    )
                }
                FilterChip(
                    selected = state.favoriteOnly,
                    onClick = { onFavoriteOnly(!state.favoriteOnly) },
                    label = { Text("只看收藏") }
                )
            }
        }
    }
}

private fun filterSummary(state: ClosetUiState): String {
    val category = state.categoryFilter ?: "全部分类"
    val favorite = if (state.favoriteOnly) "只看收藏" else "全部衣物"
    return "$category / $favorite"
}

@Composable
private fun SelectionActions(
    selectedCount: Int,
    isBusy: Boolean,
    onDeleteSelected: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "当前可见 ${selectedCount} 件已选",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.secondary
        )
        Button(
            onClick = onDeleteSelected,
            enabled = selectedCount > 0 && !isBusy,
            modifier = Modifier.testTag("delete-selected")
        ) {
            Text("删除已选")
        }
    }
}

@Composable
private fun GarmentGrid(
    state: ClosetUiState,
    onToggleSelection: (Long) -> Unit,
    onToggleFavorite: (Garment) -> Unit,
    modifier: Modifier = Modifier
) {
    val garments = state.visibleGarments

    if (garments.isEmpty()) {
        EmptyGarmentState(modifier = modifier)
        return
    }

    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 156.dp),
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(bottom = 18.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(
            items = garments,
            key = { it.id }
        ) { garment ->
            GarmentCard(
                garment = garment,
                selected = garment.id in state.selectedIds,
                isBusy = state.isBusy,
                onToggleSelection = onToggleSelection,
                onToggleFavorite = onToggleFavorite
            )
        }
    }
}

@Composable
private fun EmptyGarmentState(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(8.dp)
            )
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "还没有符合条件的衣物。去录入页添加一件衣物。",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.secondary
        )
    }
}

@Composable
private fun GarmentCard(
    garment: Garment,
    selected: Boolean,
    isBusy: Boolean,
    onToggleSelection: (Long) -> Unit,
    onToggleFavorite: (Garment) -> Unit
) {
    val borderColor = if (selected) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.outlineVariant
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
            .testTag("garment-card")
            .border(1.dp, borderColor, RoundedCornerShape(8.dp))
            .clickable { onToggleSelection(garment.id) }
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            GarmentImagePreview(garment = garment)

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = garment.category,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (selected) {
                    Text(
                        text = "已选",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            TagLine("颜色", garment.colors)
            TagLine("季节", garment.seasons)
            Text(
                text = "正式度 ${garment.formality}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.secondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "场合 ${garment.scenes.joinToString().ifBlank { "未标注" }}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.secondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            OutlinedButton(
                onClick = { onToggleFavorite(garment) },
                enabled = !isBusy,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("favorite-action")
            ) {
                Text(if (garment.isFavorite) "取消收藏" else "收藏")
            }
        }
    }
}

@Composable
private fun GarmentImagePreview(garment: Garment) {
    val bitmap by rememberDownsampledImage(garment.imagePath)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center
    ) {
        val previewBitmap = bitmap
        if (previewBitmap != null) {
            Image(
                bitmap = previewBitmap,
                contentDescription = "${garment.category} image",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Text(
                text = garment.category,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.secondary
            )
        }
    }
}

@Composable
private fun TagLine(
    label: String,
    values: Set<String>
) {
    Text(
        text = "$label ${values.joinToString().ifBlank { "未标注" }}",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.secondary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddScreen(
    isBusy: Boolean,
    onAddGarment: (GarmentDraft, () -> Unit) -> Unit,
    onCreateCameraImageTarget: () -> CameraImageTarget,
    onCopyGalleryImage: suspend (Uri) -> String,
    onDiscardImage: (String) -> Unit,
    onAutoWhiteBackground: (String) -> String,
    onManualCrop: (String, ManualCropPreset) -> String,
    initialSelectedImagePath: String? = null
) {
    var selectedCategory by rememberSaveable { mutableStateOf(SystemTags.categories.first()) }
    var selectedColor by rememberSaveable { mutableStateOf(SystemTags.colors.first()) }
    var selectedSeason by rememberSaveable { mutableStateOf(SystemTags.seasons.first()) }
    var selectedFormality by rememberSaveable { mutableStateOf(SystemTags.formalities.first()) }
    var selectedImagePath by rememberSaveable { mutableStateOf(initialSelectedImagePath) }
    var mediaError by rememberSaveable { mutableStateOf<String?>(null) }
    var mediaBusy by rememberSaveable { mutableStateOf(false) }
    var pendingCameraUriString by rememberSaveable { mutableStateOf<String?>(null) }
    var pendingCameraPath by rememberSaveable { mutableStateOf<String?>(null) }
    val mediaScope = rememberCoroutineScope()
    val isMediaBusy = isBusy || mediaBusy

    fun discardImage(path: String?) {
        path?.let { runCatching { onDiscardImage(it) } }
    }

    fun clearPendingCameraTarget() {
        pendingCameraUriString = null
        pendingCameraPath = null
    }

    fun replaceSelectedImage(path: String) {
        val previousPath = selectedImagePath
        selectedImagePath = path
        mediaError = null
        if (previousPath != null && previousPath != path) {
            discardImage(previousPath)
        }
    }

    fun processSelectedImage(
        failureMessage: String,
        processor: (String) -> String
    ) {
        val sourcePath = selectedImagePath ?: return
        mediaScope.launch {
            mediaBusy = true
            mediaError = null
            try {
                val processedPath = withContext(Dispatchers.IO) { processor(sourcePath) }
                replaceSelectedImage(processedPath)
            } catch (error: CancellationException) {
                throw error
            } catch (error: Throwable) {
                mediaError = error.message?.takeIf { it.isNotBlank() } ?: failureMessage
            } finally {
                mediaBusy = false
            }
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { captured ->
        val targetUriString = pendingCameraUriString
        val targetPath = pendingCameraPath
        if (captured && targetUriString != null && targetPath != null) {
            replaceSelectedImage(targetPath)
            mediaError = null
        } else {
            discardImage(targetPath)
        }
        clearPendingCameraTarget()
    }
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            mediaScope.launch {
                mediaBusy = true
                mediaError = null
                try {
                    replaceSelectedImage(onCopyGalleryImage(uri))
                } catch (error: CancellationException) {
                    throw error
                } catch (error: Throwable) {
                    mediaError = error.message?.takeIf { it.isNotBlank() }
                        ?: "无法读取选择的照片"
                } finally {
                    mediaBusy = false
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "录入衣物",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "先拍照或从相册选择照片，再记录基础标签。",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.secondary
        )
        ImageSourceSection(
            selectedImagePath = selectedImagePath,
            isBusy = isMediaBusy,
            mediaError = mediaError,
            onTakePhoto = takePhoto@{
                val target = runCatching { onCreateCameraImageTarget() }
                    .getOrElse { error ->
                        mediaError = error.message?.takeIf { it.isNotBlank() }
                            ?: "无法创建拍照文件"
                        return@takePhoto
                    }
                pendingCameraUriString = target.uri.toString()
                pendingCameraPath = target.path
                runCatching { cameraLauncher.launch(target.uri) }
                    .onFailure { error ->
                        clearPendingCameraTarget()
                        discardImage(target.path)
                        mediaError = error.message?.takeIf { it.isNotBlank() }
                            ?: "无法打开相机"
                    }
            },
            onPickPhoto = {
                runCatching {
                    galleryLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                }.onFailure { error ->
                    mediaError = error.message?.takeIf { it.isNotBlank() }
                        ?: "无法打开相册"
                }
            },
            onAutoWhiteBackground = {
                processSelectedImage("自动白底处理失败") { path -> onAutoWhiteBackground(path) }
            },
            onManualCrop = { preset ->
                processSelectedImage("手动裁剪失败") { path -> onManualCrop(path, preset) }
            }
        )
        MetadataChoiceSection(
            title = "类别",
            options = SystemTags.categories,
            selectedOption = selectedCategory,
            enabled = !isMediaBusy,
            onOptionSelected = { selectedCategory = it }
        )
        MetadataChoiceSection(
            title = "颜色",
            options = SystemTags.colors,
            selectedOption = selectedColor,
            enabled = !isMediaBusy,
            onOptionSelected = { selectedColor = it }
        )
        MetadataChoiceSection(
            title = "季节",
            options = SystemTags.seasons,
            selectedOption = selectedSeason,
            enabled = !isMediaBusy,
            onOptionSelected = { selectedSeason = it }
        )
        MetadataChoiceSection(
            title = "正式度",
            options = SystemTags.formalities,
            selectedOption = selectedFormality,
            enabled = !isMediaBusy,
            onOptionSelected = { selectedFormality = it }
        )
        Button(
            onClick = {
                val imagePath = selectedImagePath ?: return@Button
                onAddGarment(
                    GarmentDraft(
                        imagePath = imagePath,
                        category = selectedCategory,
                        colors = setOf(selectedColor),
                        seasons = setOf(selectedSeason),
                        formality = selectedFormality,
                        styles = setOf("简洁"),
                        scenes = setOf("通勤"),
                        material = "棉",
                        customTags = emptySet(),
                        isFavorite = false,
                        note = "手动录入"
                    )
                ) {
                    selectedImagePath = null
                    mediaError = null
                }
            },
            enabled = !isMediaBusy && selectedImagePath != null,
            modifier = Modifier.testTag("save-garment")
        ) {
            Text(if (isBusy) "保存中..." else "保存衣物")
        }
    }
}

@Composable
private fun ImageSourceSection(
    selectedImagePath: String?,
    isBusy: Boolean,
    mediaError: String?,
    onTakePhoto: () -> Unit,
    onPickPhoto: () -> Unit,
    onAutoWhiteBackground: () -> Unit,
    onManualCrop: (ManualCropPreset) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(
                onClick = onTakePhoto,
                enabled = !isBusy,
                modifier = Modifier.weight(1f)
            ) {
                Text("拍照")
            }
            OutlinedButton(
                onClick = onPickPhoto,
                enabled = !isBusy,
                modifier = Modifier.weight(1f)
            ) {
                Text("从相册选择")
            }
        }

        SelectedImageStatus(selectedImagePath = selectedImagePath)

        if (selectedImagePath != null) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onAutoWhiteBackground,
                    enabled = !isBusy
                ) {
                    Text("自动白底")
                }
                OutlinedButton(
                    onClick = { onManualCrop(ManualCropPreset.CenterSquare) },
                    enabled = !isBusy
                ) {
                    Text("中心裁剪")
                }
                OutlinedButton(
                    onClick = { onManualCrop(ManualCropPreset.TopHalf) },
                    enabled = !isBusy
                ) {
                    Text("上半裁剪")
                }
                OutlinedButton(
                    onClick = { onManualCrop(ManualCropPreset.BottomHalf) },
                    enabled = !isBusy
                ) {
                    Text("下半裁剪")
                }
            }
        }

        if (isBusy) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        }

        mediaError?.let { message ->
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}

@Composable
private fun SelectedImageStatus(selectedImagePath: String?) {
    val bitmap by rememberDownsampledImage(selectedImagePath)

    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(120.dp)
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            val previewBitmap = bitmap
            when {
                previewBitmap != null -> Image(
                    bitmap = previewBitmap,
                    contentDescription = "已选择照片",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                selectedImagePath != null -> Text(
                    text = "已选择照片",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.secondary
                )

                else -> Text(
                    text = "请先拍照或选择照片",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        }
    }
}

@Composable
private fun rememberDownsampledImage(
    imagePath: String?,
    maxDimension: Int = 720
): State<ImageBitmap?> =
    produceState<ImageBitmap?>(initialValue = null, imagePath, maxDimension) {
        value = null
        if (imagePath != null) {
            value = withContext(Dispatchers.IO) {
                decodeDownsampledImage(imagePath, maxDimension)
            }
        }
    }

private fun decodeDownsampledImage(
    imagePath: String,
    maxDimension: Int
): ImageBitmap? {
    val bounds = BitmapFactory.Options().apply {
        inJustDecodeBounds = true
    }
    BitmapFactory.decodeFile(imagePath, bounds)
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
        return null
    }

    return BitmapFactory.decodeFile(
        imagePath,
        BitmapFactory.Options().apply {
            inSampleSize = imageSampleSize(bounds.outWidth, bounds.outHeight, maxDimension)
        }
    )?.asImageBitmap()
}

private fun imageSampleSize(
    width: Int,
    height: Int,
    maxDimension: Int
): Int {
    var sampleSize = 1
    while (width / sampleSize > maxDimension || height / sampleSize > maxDimension) {
        sampleSize *= 2
    }
    return sampleSize
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MetadataChoiceSection(
    title: String,
    options: List<String>,
    selectedOption: String,
    enabled: Boolean,
    onOptionSelected: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            options.forEach { option ->
                FilterChip(
                    selected = selectedOption == option,
                    onClick = { onOptionSelected(option) },
                    enabled = enabled,
                    label = { Text(option) }
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RecommendScreen(
    state: ClosetUiState,
    onWeatherSelected: (String, Int) -> Unit,
    onSceneSelected: (String) -> Unit,
    onStyleSelected: (String) -> Unit,
    onFormalitySelected: (String) -> Unit,
    onPreferFavoritesChanged: (Boolean) -> Unit,
    onFetchQWeather: (String, Double, Double) -> Unit,
    onGenerateRecommendation: () -> Unit,
    onSaveRecommendationFavorite: () -> Unit,
    onRecordRecommendationWorn: () -> Unit
) {
    var qWeatherKey by rememberSaveable { mutableStateOf("") }
    var longitudeText by rememberSaveable { mutableStateOf("116.41") }
    var latitudeText by rememberSaveable { mutableStateOf("39.90") }
    var weatherInputError by rememberSaveable { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "推荐",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )

        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("QWeather 实时天气", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                OutlinedTextField(
                    value = qWeatherKey,
                    onValueChange = { qWeatherKey = it },
                    label = { Text("API key") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = longitudeText,
                        onValueChange = { longitudeText = it },
                        label = { Text("经度") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = latitudeText,
                        onValueChange = { latitudeText = it },
                        label = { Text("纬度") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedButton(
                    onClick = {
                        val longitude = longitudeText.toDoubleOrNull()
                        val latitude = latitudeText.toDoubleOrNull()
                        if (qWeatherKey.isBlank() || longitude == null || latitude == null) {
                            weatherInputError = "请填写 QWeather key 和有效经纬度"
                        } else {
                            weatherInputError = null
                            onFetchQWeather(qWeatherKey, longitude, latitude)
                        }
                    },
                    enabled = !state.isBusy,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("获取实时天气")
                }
                weatherInputError?.let { message ->
                    Text(message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                }
            }
        }

        RecommendationChoiceSection(
            title = "天气",
            options = listOf("晴" to 23, "多云" to 20, "小雨" to 17, "寒冷" to 5),
            selectedLabel = state.recommendationWeather.text,
            onSelected = onWeatherSelected
        )
        RecommendationChipSection(
            title = "场景",
            options = SystemTags.scenes,
            selectedOption = state.recommendationScene,
            onOptionSelected = onSceneSelected
        )
        RecommendationChipSection(
            title = "风格",
            options = SystemTags.styles,
            selectedOption = state.recommendationStyle,
            onOptionSelected = onStyleSelected
        )
        RecommendationChipSection(
            title = "正式度",
            options = SystemTags.formalities,
            selectedOption = state.recommendationFormality,
            onOptionSelected = onFormalitySelected
        )

        FilterChip(
            selected = state.recommendationPreferFavorites,
            onClick = { onPreferFavoritesChanged(!state.recommendationPreferFavorites) },
            label = { Text("优先收藏衣物") }
        )

        Button(
            onClick = onGenerateRecommendation,
            enabled = !state.isBusy,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("generate-recommendation")
        ) {
            Text("生成搭配")
        }

        val recommendation = state.currentRecommendation
        if (recommendation != null) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = recommendation.explanation,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    if (recommendation.garments.isNotEmpty()) {
                        recommendation.garments.forEach { garment ->
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(modifier = Modifier.weight(0.4f)) {
                                    GarmentImagePreview(garment = garment)
                                }
                                Column(modifier = Modifier.weight(0.6f)) {
                                    Text(garment.category, fontWeight = FontWeight.SemiBold)
                                    Text(
                                        text = "${garment.colors.joinToString()} / ${garment.formality}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedButton(
                                onClick = onSaveRecommendationFavorite,
                                enabled = !state.isBusy,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(if (state.savedRecommendationOutfitId == null) "收藏这套" else "已保存")
                            }
                            Button(
                                onClick = onRecordRecommendationWorn,
                                enabled = !state.isBusy && state.savedRecommendationOutfitId != null,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("记录穿过")
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RecommendationChoiceSection(
    title: String,
    options: List<Pair<String, Int>>,
    selectedLabel: String,
    onSelected: (String, Int) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            options.forEach { (label, temperature) ->
                FilterChip(
                    selected = selectedLabel == label,
                    onClick = { onSelected(label, temperature) },
                    label = { Text("$label $temperature℃") }
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RecommendationChipSection(
    title: String,
    options: List<String>,
    selectedOption: String,
    onOptionSelected: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            options.forEach { option ->
                FilterChip(
                    selected = selectedOption == option,
                    onClick = { onOptionSelected(option) },
                    label = { Text(option) }
                )
            }
        }
    }
}
