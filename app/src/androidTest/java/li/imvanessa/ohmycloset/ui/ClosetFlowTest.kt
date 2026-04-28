package li.imvanessa.ohmycloset.ui

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import li.imvanessa.ohmycloset.MainActivity
import org.junit.Rule
import org.junit.Test
import org.junit.runner.Description
import org.junit.runner.RunWith
import org.junit.rules.RuleChain
import org.junit.rules.TestRule
import org.junit.runners.model.Statement

@RunWith(AndroidJUnit4::class)
class ClosetFlowTest {
    private val composeRule = createAndroidComposeRule<MainActivity>()

    @get:Rule
    val rules: RuleChain = RuleChain
        .outerRule(ClearClosetStateRule())
        .around(composeRule)

    @Test
    fun addFavoriteSelectAndDeleteSampleGarment() {
        composeRule.onNodeWithText("录入").performClick()
        composeRule.onNodeWithText("Bottom").performClick()
        composeRule.onNodeWithText("Black").performClick()
        composeRule.onNodeWithText("Winter").performScrollTo().performClick()
        composeRule.onNodeWithText("High").performScrollTo().performClick()
        composeRule.onNodeWithTag("add-sample").performClick()

        composeRule.onNodeWithText("首页").performClick()

        composeRule.waitUntilTextExists("Bottom")
        composeRule.onNodeWithText("衣物").assertIsDisplayed()
        composeRule.onNodeWithText("筛选").assertIsDisplayed()
        composeRule.onNodeWithText("Bottom").assertIsDisplayed()
        composeRule.onNodeWithText("Bottom 1").assertIsDisplayed()
        composeRule.onNodeWithText("颜色 Black").assertIsDisplayed()
        composeRule.onNodeWithText("季节 Winter").assertIsDisplayed()
        composeRule.onNodeWithText("正式度 High").assertIsDisplayed()
        composeRule.onNodeWithText("场合 Commute").assertIsDisplayed()

        composeRule.onAllNodesWithTag("favorite-action")
            .onFirst()
            .assertTextContains("收藏")
            .performClick()

        composeRule.waitUntilTextExists("取消收藏")
        composeRule.onAllNodesWithTag("favorite-action")
            .onFirst()
            .assertTextContains("取消收藏")

        composeRule.onAllNodesWithTag("garment-card").onFirst().performClick()
        composeRule.onNodeWithText("已选").assertIsDisplayed()
        composeRule.onNodeWithTag("delete-selected").performClick()

        composeRule.waitUntilTextExists("还没有符合条件的衣物。去录入页添加一件样衣。")
        composeRule.onNodeWithText("衣物").assertIsDisplayed()
        composeRule.onNodeWithText("筛选").assertIsDisplayed()
        composeRule.onNodeWithText("Bottom 0").assertIsDisplayed()
    }
}

private fun androidx.compose.ui.test.junit4.AndroidComposeTestRule<*, *>.waitUntilTextExists(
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
