package li.imvanessa.ohmycloset.domain

data class ClosetStats(
    val garmentCount: Int,
    val favoriteCount: Int,
    val categoryCounts: Map<String, Int>,
    val colorCounts: Map<String, Int>,
    val seasonCounts: Map<String, Int>,
    val organizationSuggestion: String
)

object ClosetStatsCalculator {
    fun calculate(garments: List<Garment>): ClosetStats {
        val categoryCounts = garments.groupingBy { it.category }.eachCount()
        val colorCounts = garments.flatMap { it.colors }.groupingBy { it }.eachCount()
        val seasonCounts = garments.flatMap { it.seasons }.groupingBy { it }.eachCount()

        return ClosetStats(
            garmentCount = garments.size,
            favoriteCount = garments.count { it.isFavorite },
            categoryCounts = categoryCounts,
            colorCounts = colorCounts,
            seasonCounts = seasonCounts,
            organizationSuggestion = suggestion(categoryCounts)
        )
    }

    private fun suggestion(categoryCounts: Map<String, Int>): String {
        val importantCategories = listOf("上衣", "外套", "下装", "鞋履")
        val missing = importantCategories.firstOrNull { categoryCounts.getOrDefault(it, 0) == 0 }
        return if (missing != null) {
            "$missing 数量偏少，可以优先补充。"
        } else {
            "核心品类已经比较均衡，可以开始做基础搭配。"
        }
    }
}
