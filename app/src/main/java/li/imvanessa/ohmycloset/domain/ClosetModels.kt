package li.imvanessa.ohmycloset.domain

data class Garment(
    val id: Long,
    val imagePath: String,
    val category: String,
    val colors: Set<String>,
    val seasons: Set<String>,
    val formality: String,
    val styles: Set<String> = emptySet(),
    val scenes: Set<String> = emptySet(),
    val material: String? = null,
    val customTags: Set<String> = emptySet(),
    val isFavorite: Boolean = false,
    val note: String? = null,
    val createdAt: Long,
    val updatedAt: Long
)

data class GarmentDraft(
    val imagePath: String,
    val category: String,
    val colors: Set<String>,
    val seasons: Set<String>,
    val formality: String,
    val styles: Set<String>,
    val scenes: Set<String>,
    val material: String?,
    val customTags: Set<String>,
    val isFavorite: Boolean,
    val note: String?
)

data class ValidationError(
    val field: String,
    val message: String
)

enum class WeatherSource {
    QWeather,
    Manual
}

data class WeatherSnapshot(
    val text: String,
    val temperatureCelsius: Int,
    val feelsLikeCelsius: Int? = null,
    val humidity: Int? = null,
    val windScale: String? = null,
    val source: WeatherSource
) {
    companion object {
        fun manual(text: String, temperatureCelsius: Int): WeatherSnapshot =
            WeatherSnapshot(
                text = text,
                temperatureCelsius = temperatureCelsius,
                source = WeatherSource.Manual
            )
    }
}

data class RecommendationRequest(
    val weather: WeatherSnapshot,
    val scene: String,
    val style: String,
    val formality: String,
    val preferFavorites: Boolean,
    val note: String?
)

data class OutfitRecommendation(
    val garments: List<Garment>,
    val request: RecommendationRequest,
    val score: Int,
    val explanation: String,
    val missingCategories: List<String> = emptyList()
)

object SystemTags {
    val categories = listOf("上衣", "下装", "外套", "连衣裙", "鞋履", "包袋", "配饰")
    val colors = listOf("黑色", "白色", "灰色", "蓝色", "藏蓝", "棕色", "米色", "绿色", "红色")
    val seasons = listOf("春季", "夏季", "秋季", "冬季")
    val formalities = listOf("休闲", "日常", "正式")
    val styles = listOf("简洁", "休闲", "通勤", "运动", "极简", "明亮")
    val scenes = listOf("通勤", "约会", "运动", "旅行", "面试", "正式", "日常")
}
