package li.imvanessa.ohmycloset.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class ClosetStatsCalculatorTest {
    @Test
    fun calculatesCountsAndDistributions() {
        val garments = listOf(
            garment(id = 1, category = "上衣", colors = setOf("白色"), seasons = setOf("春季"), favorite = true),
            garment(id = 2, category = "上衣", colors = setOf("蓝色"), seasons = setOf("春季"), favorite = false),
            garment(id = 3, category = "鞋履", colors = setOf("白色"), seasons = setOf("秋季"), favorite = true)
        )

        val stats = ClosetStatsCalculator.calculate(garments)

        assertEquals(3, stats.garmentCount)
        assertEquals(2, stats.favoriteCount)
        assertEquals(mapOf("上衣" to 2, "鞋履" to 1), stats.categoryCounts)
        assertEquals(mapOf("白色" to 2, "蓝色" to 1), stats.colorCounts)
        assertEquals(mapOf("春季" to 2, "秋季" to 1), stats.seasonCounts)
        assertEquals("外套 数量偏少，可以优先补充。", stats.organizationSuggestion)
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
        formality = "日常",
        isFavorite = favorite,
        createdAt = id,
        updatedAt = id
    )
}
