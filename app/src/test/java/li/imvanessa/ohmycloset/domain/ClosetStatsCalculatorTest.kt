package li.imvanessa.ohmycloset.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class ClosetStatsCalculatorTest {
    @Test
    fun calculatesCountsAndDistributions() {
        val garments = listOf(
            garment(id = 1, category = "Top", colors = setOf("White"), seasons = setOf("Spring"), favorite = true),
            garment(id = 2, category = "Top", colors = setOf("Blue"), seasons = setOf("Spring"), favorite = false),
            garment(id = 3, category = "Shoes", colors = setOf("White"), seasons = setOf("Autumn"), favorite = true)
        )

        val stats = ClosetStatsCalculator.calculate(garments)

        assertEquals(3, stats.garmentCount)
        assertEquals(2, stats.favoriteCount)
        assertEquals(mapOf("Top" to 2, "Shoes" to 1), stats.categoryCounts)
        assertEquals(mapOf("White" to 2, "Blue" to 1), stats.colorCounts)
        assertEquals(mapOf("Spring" to 2, "Autumn" to 1), stats.seasonCounts)
        assertEquals("Outerwear is underrepresented in this closet.", stats.organizationSuggestion)
    }

    private fun garment(
        id: Long,
        category: String,
        colors: Set<String>,
        seasons: Set<String>,
        favorite: Boolean
    ) = Garment(
        id = id,
        imagePath = "/tmp/$id.png",
        category = category,
        colors = colors,
        seasons = seasons,
        formality = "Medium",
        isFavorite = favorite,
        createdAt = id,
        updatedAt = id
    )
}
