package li.imvanessa.ohmycloset.ui

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import li.imvanessa.ohmycloset.domain.ClosetStatsCalculator
import li.imvanessa.ohmycloset.domain.Garment
import li.imvanessa.ohmycloset.domain.GarmentDraft
import li.imvanessa.ohmycloset.ui.theme.OhMyClosetTheme
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.Assert.assertTrue
import org.junit.runner.Description
import org.junit.runner.RunWith
import org.junit.rules.RuleChain
import org.junit.rules.TestRule
import org.junit.runners.model.Statement

@RunWith(AndroidJUnit4::class)
class ClosetFlowTest {
    private val composeRule = createComposeRule()
    private var nextId = 1L
    private var state by mutableStateOf(closetState())

    @get:Rule
    val rules: RuleChain = RuleChain
        .outerRule(ClearClosetStateRule())
        .around(composeRule)

    @Before
    fun resetFakeClosetState() {
        nextId = 1L
        state = closetState()
    }

    @Test
    fun saveRequiresSelectedPhotoAndShowsChineseMetadata() {
        setClosetContent(initialSelectedImagePath = null)
        composeRule.onNodeWithText("展开筛选").assertIsDisplayed()
        composeRule.assertTextDoesNotExist("下装 0")

        composeRule.onNodeWithText("录入").performClick()
        composeRule.onNodeWithText("拍照").assertIsDisplayed()
        composeRule.onNodeWithText("从相册选择").assertIsDisplayed()
        composeRule.onNodeWithText("请先拍照或选择照片").assertIsDisplayed()
        composeRule.onNodeWithText("保存衣物").assertIsNotEnabled()
        composeRule.onNodeWithText("下装").assertIsDisplayed()
        composeRule.onNodeWithText("黑色").assertIsDisplayed()
        composeRule.onNodeWithText("冬季").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("正式").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun addFavoriteSelectAndDeleteGarmentWithChineseLabelsAndCollapsedFilters() {
        setClosetContent(initialSelectedImagePath = "/local/test-garment.png")
        composeRule.onNodeWithText("展开筛选").assertIsDisplayed()
        composeRule.assertTextDoesNotExist("下装 0")

        composeRule.onNodeWithText("录入").performClick()
        composeRule.onNodeWithText("下装").performClick()
        composeRule.onNodeWithText("黑色").performClick()
        composeRule.onNodeWithText("冬季").performScrollTo().performClick()
        composeRule.onNodeWithText("正式").performScrollTo().performClick()
        composeRule.onNodeWithTag("save-garment")
            .performScrollTo()
            .assertIsEnabled()
            .performClick()

        composeRule.onNodeWithText("首页").performClick()

        composeRule.waitUntilTextExists("下装")
        composeRule.onNodeWithText("衣物").assertIsDisplayed()
        composeRule.onNodeWithText("筛选").assertIsDisplayed()
        composeRule.onNodeWithText("展开筛选").assertIsDisplayed()
        composeRule.assertTextDoesNotExist("下装 1")
        composeRule.onNodeWithText("下装").assertIsDisplayed()
        composeRule.onNodeWithText("颜色 黑色").assertIsDisplayed()
        composeRule.onNodeWithText("季节 冬季").assertIsDisplayed()
        composeRule.onNodeWithText("正式度 正式").assertIsDisplayed()
        composeRule.onNodeWithText("场合 通勤").assertIsDisplayed()

        composeRule.onNodeWithText("展开筛选").performClick()
        composeRule.onNodeWithText("收起筛选").assertIsDisplayed()
        composeRule.onNodeWithText("下装 1").assertIsDisplayed()
        composeRule.onNodeWithText("收起筛选").performClick()
        composeRule.onNodeWithText("展开筛选").assertIsDisplayed()
        composeRule.assertTextDoesNotExist("下装 1")

        composeRule.onAllNodesWithTag("favorite-action")
            .onFirst()
            .assertTextContains("收藏")
            .performClick()

        composeRule.waitUntilTextExists("取消收藏")
        composeRule.onAllNodesWithTag("favorite-action")
            .onFirst()
            .assertTextContains("取消收藏")

        composeRule.onAllNodesWithTag("garment-card").onFirst().performClick()
        composeRule.onAllNodesWithText("已选").onFirst().assertIsDisplayed()
        composeRule.onNodeWithTag("delete-selected").performClick()

        composeRule.waitUntilTextExists("还没有符合条件的衣物。去录入页添加一件衣物。")
        composeRule.onNodeWithText("衣物").assertIsDisplayed()
        composeRule.onNodeWithText("筛选").assertIsDisplayed()
        composeRule.onNodeWithText("展开筛选").assertIsDisplayed()
        composeRule.assertTextDoesNotExist("下装 0")
    }

    private fun updateState(
        garments: List<Garment> = state.garments,
        selectedIds: Set<Long> = state.selectedIds,
        categoryFilter: String? = state.categoryFilter,
        favoriteOnly: Boolean = state.favoriteOnly
    ) {
        state = closetState(
            garments = garments,
            selectedIds = selectedIds,
            categoryFilter = categoryFilter,
            favoriteOnly = favoriteOnly
        )
    }

    private fun setClosetContent(initialSelectedImagePath: String?) {
        composeRule.setContent {
            OhMyClosetTheme {
                key(initialSelectedImagePath) {
                    ClosetScaffold(
                        state = state,
                        onAddGarment = { draft, onSaved ->
                            updateState(
                                garments = state.garments + draft.toGarment(nextId++)
                            )
                            onSaved()
                        },
                        onCategoryFilter = { category -> updateState(categoryFilter = category) },
                        onFavoriteOnly = { favoriteOnly -> updateState(favoriteOnly = favoriteOnly) },
                        onToggleSelection = { id ->
                            val selectedIds = if (id in state.selectedIds) {
                                state.selectedIds - id
                            } else {
                                state.selectedIds + id
                            }
                            updateState(selectedIds = selectedIds)
                        },
                        onToggleFavorite = { garment ->
                            updateState(
                                garments = state.garments.map { current ->
                                    if (current.id == garment.id) {
                                        current.copy(isFavorite = !current.isFavorite)
                                    } else {
                                        current
                                    }
                                }
                            )
                        },
                        onDeleteSelected = {
                            updateState(
                                garments = state.garments.filterNot { it.id in state.selectedIds },
                                selectedIds = emptySet()
                            )
                        },
                        onClearError = {},
                        initialSelectedImagePath = initialSelectedImagePath
                    )
                }
            }
        }
    }

    private fun closetState(
        garments: List<Garment> = emptyList(),
        selectedIds: Set<Long> = emptySet(),
        categoryFilter: String? = null,
        favoriteOnly: Boolean = false
    ): ClosetUiState =
        ClosetUiState(
            garments = garments,
            selectedIds = selectedIds,
            categoryFilter = categoryFilter,
            favoriteOnly = favoriteOnly,
            stats = ClosetStatsCalculator.calculate(garments)
        )

    private fun GarmentDraft.toGarment(id: Long): Garment =
        Garment(
            id = id,
            imagePath = imagePath,
            category = category,
            colors = colors,
            seasons = seasons,
            formality = formality,
            styles = styles,
            scenes = scenes,
            material = material,
            customTags = customTags,
            isFavorite = isFavorite,
            note = note,
            createdAt = id,
            updatedAt = id
        )
}

private fun ComposeContentTestRule.assertTextDoesNotExist(
    text: String
) {
    assertTrue(onAllNodesWithText(text).fetchSemanticsNodes().isEmpty())
}

private fun ComposeContentTestRule.waitUntilTextExists(
    text: String
) {
    waitUntil(timeoutMillis = 5_000) {
        onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()
    }
}

private class ClearClosetStateRule : TestRule {
    override fun apply(
        base: Statement,
        description: Description
    ): Statement =
        object : Statement() {
            override fun evaluate() {
                val context = ApplicationProvider.getApplicationContext<Context>()
                context.deleteDatabase("oh_my_closet.db")
                base.evaluate()
            }
        }
}
