package li.imvanessa.ohmycloset.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class OutfitRecommendationEngineTest {
    @Test
    fun recommendsTopBottomAndShoesMatchingSceneWeatherAndFavoritePreference() {
        val engine = OutfitRecommendationEngine()
        val request = RecommendationRequest(
            weather = WeatherSnapshot(
                text = "晴",
                temperatureCelsius = 23,
                feelsLikeCelsius = 24,
                humidity = 48,
                windScale = "2",
                source = WeatherSource.Manual
            ),
            scene = "通勤",
            style = "简洁",
            formality = "日常",
            preferFavorites = true,
            note = "今天想清爽一点"
        )

        val recommendation = engine.recommend(
            garments = listOf(
                garment(id = 1L, category = "上衣", scenes = setOf("通勤"), isFavorite = true),
                garment(id = 2L, category = "下装", scenes = setOf("通勤"), isFavorite = true),
                garment(id = 3L, category = "鞋履", scenes = setOf("通勤"), isFavorite = false),
                garment(id = 4L, category = "外套", seasons = setOf("冬季"), scenes = setOf("通勤"), isFavorite = true),
                garment(id = 5L, category = "上衣", seasons = setOf("冬季"), scenes = setOf("运动"), isFavorite = true)
            ),
            request = request
        )

        assertEquals(listOf(1L, 2L, 3L), recommendation.garments.map { it.id })
        assertTrue(recommendation.explanation.contains("通勤"))
        assertTrue(recommendation.explanation.contains("晴"))
    }

    @Test
    fun reportsMissingRequiredCategoriesInsteadOfForcingWeakRecommendation() {
        val engine = OutfitRecommendationEngine()

        val recommendation = engine.recommend(
            garments = listOf(
                garment(id = 1L, category = "上衣"),
                garment(id = 2L, category = "鞋履")
            ),
            request = RecommendationRequest(
                weather = WeatherSnapshot.manual(text = "阴", temperatureCelsius = 12),
                scene = "通勤",
                style = "简洁",
                formality = "日常",
                preferFavorites = false,
                note = null
            )
        )

        assertEquals(emptyList<Garment>(), recommendation.garments)
        assertEquals(listOf("下装"), recommendation.missingCategories)
        assertTrue(recommendation.explanation.contains("缺少下装"))
    }

    private fun garment(
        id: Long,
        category: String,
        seasons: Set<String> = setOf("春季", "夏季", "秋季"),
        scenes: Set<String> = setOf("日常"),
        isFavorite: Boolean = false
    ): Garment =
        Garment(
            id = id,
            imagePath = "/garments/$id.png",
            category = category,
            colors = setOf("白色"),
            seasons = seasons,
            formality = "日常",
            styles = setOf("简洁"),
            scenes = scenes,
            material = "棉",
            customTags = emptySet(),
            isFavorite = isFavorite,
            note = null,
            createdAt = id,
            updatedAt = id
        )
}
