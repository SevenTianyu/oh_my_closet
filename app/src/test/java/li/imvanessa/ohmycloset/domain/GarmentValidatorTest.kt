package li.imvanessa.ohmycloset.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GarmentValidatorTest {
    @Test
    fun validDraftHasNoErrors() {
        val draft = GarmentDraft(
            imagePath = "/tmp/sample.png",
            category = "Top",
            colors = setOf("White"),
            seasons = setOf("Spring"),
            formality = "Medium",
            styles = setOf("Clean"),
            scenes = setOf("Commute"),
            material = "Cotton",
            customTags = setOf("Interview"),
            isFavorite = true,
            note = "Crisp shirt"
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
                ValidationError("imagePath", "Image is required"),
                ValidationError("category", "Category is required"),
                ValidationError("colors", "At least one color is required"),
                ValidationError("seasons", "At least one season is required"),
                ValidationError("formality", "Formality is required")
            ),
            GarmentValidator.validate(draft)
        )
    }

    @Test
    fun blankColorEntriesReturnColorRequiredError() {
        val draft = GarmentDraft(
            imagePath = "/tmp/sample.png",
            category = "Top",
            colors = setOf("", "   "),
            seasons = setOf("Spring"),
            formality = "Medium",
            styles = emptySet(),
            scenes = emptySet(),
            material = null,
            customTags = emptySet(),
            isFavorite = false,
            note = null
        )

        assertEquals(
            listOf(ValidationError("colors", "At least one color is required")),
            GarmentValidator.validate(draft)
        )
    }

    @Test
    fun blankSeasonEntriesReturnSeasonRequiredError() {
        val draft = GarmentDraft(
            imagePath = "/tmp/sample.png",
            category = "Top",
            colors = setOf("White"),
            seasons = setOf("", "   "),
            formality = "Medium",
            styles = emptySet(),
            scenes = emptySet(),
            material = null,
            customTags = emptySet(),
            isFavorite = false,
            note = null
        )

        assertEquals(
            listOf(ValidationError("seasons", "At least one season is required")),
            GarmentValidator.validate(draft)
        )
    }
}
