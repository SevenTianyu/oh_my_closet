package li.imvanessa.ohmycloset.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GarmentValidatorTest {
    @Test
    fun validDraftHasNoErrors() {
        val draft = GarmentDraft(
            imagePath = "/tmp/photo.png",
            category = "上衣",
            colors = setOf("白色"),
            seasons = setOf("春季"),
            formality = "日常",
            styles = setOf("简洁"),
            scenes = setOf("通勤"),
            material = "棉",
            customTags = setOf("面试"),
            isFavorite = true,
            note = "白衬衫"
        )

        assertTrue(GarmentValidator.validate(draft).isEmpty())
    }

    @Test
    fun missingRequiredFieldsReturnConcreteErrors() {
        val draft = GarmentDraft(
            imagePath = "",
            category = "",
            colors = emptySet(),
            seasons = emptySet(),
            formality = "",
            styles = emptySet(),
            scenes = emptySet(),
            material = null,
            customTags = emptySet(),
            isFavorite = false,
            note = null
        )

        assertEquals(
            listOf(
                ValidationError("imagePath", "请先拍照或选择照片"),
                ValidationError("category", "请选择类别"),
                ValidationError("colors", "请至少选择一种颜色"),
                ValidationError("seasons", "请至少选择一个季节"),
                ValidationError("formality", "请选择正式度")
            ),
            GarmentValidator.validate(draft)
        )
    }

    @Test
    fun blankColorEntriesReturnColorRequiredError() {
        val draft = GarmentDraft(
            imagePath = "/tmp/photo.png",
            category = "上衣",
            colors = setOf("", "   "),
            seasons = setOf("春季"),
            formality = "日常",
            styles = emptySet(),
            scenes = emptySet(),
            material = null,
            customTags = emptySet(),
            isFavorite = false,
            note = null
        )

        assertEquals(
            listOf(ValidationError("colors", "请至少选择一种颜色")),
            GarmentValidator.validate(draft)
        )
    }

    @Test
    fun blankSeasonEntriesReturnSeasonRequiredError() {
        val draft = GarmentDraft(
            imagePath = "/tmp/photo.png",
            category = "上衣",
            colors = setOf("白色"),
            seasons = setOf("", "   "),
            formality = "日常",
            styles = emptySet(),
            scenes = emptySet(),
            material = null,
            customTags = emptySet(),
            isFavorite = false,
            note = null
        )

        assertEquals(
            listOf(ValidationError("seasons", "请至少选择一个季节")),
            GarmentValidator.validate(draft)
        )
    }
}
