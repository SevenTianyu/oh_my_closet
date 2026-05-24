package li.imvanessa.ohmycloset.domain

class OutfitRecommendationEngine {
    fun recommend(
        garments: List<Garment>,
        request: RecommendationRequest
    ): OutfitRecommendation {
        val requiredCategories = listOf("上衣", "下装", "鞋履")
        val missingCategories = requiredCategories.filter { category ->
            garments.none { it.category == category }
        }
        if (missingCategories.isNotEmpty()) {
            return OutfitRecommendation(
                garments = emptyList(),
                request = request,
                score = 0,
                explanation = "缺少${missingCategories.joinToString("、")}，无法生成可靠搭配。",
                missingCategories = missingCategories
            )
        }

        val selected = requiredCategories.mapNotNull { category ->
            garments
                .filter { it.category == category }
                .maxWithOrNull(
                    compareBy<Garment> { it.scoreFor(request) }
                        .thenByDescending { it.updatedAt }
                        .thenByDescending { it.id }
                )
        }
        val score = selected.sumOf { it.scoreFor(request) }
        val explanation = buildString {
            append("根据")
            append(request.weather.text)
            append("、")
            append(request.weather.temperatureCelsius)
            append("℃和")
            append(request.scene)
            append("场景，推荐")
            append(selected.joinToString("、") { it.category })
            append("。")
        }

        return OutfitRecommendation(
            garments = selected,
            request = request,
            score = score,
            explanation = explanation
        )
    }

    private fun Garment.scoreFor(request: RecommendationRequest): Int {
        var score = 0
        if (request.scene in scenes) score += 4
        if (request.style in styles) score += 3
        if (formality == request.formality) score += 3
        if (request.preferFavorites && isFavorite) score += 2
        if (seasonMatches(request.weather.temperatureCelsius)) score += 3
        return score
    }

    private fun Garment.seasonMatches(temperatureCelsius: Int): Boolean {
        val expectedSeason = when {
            temperatureCelsius >= 26 -> "夏季"
            temperatureCelsius >= 18 -> "春季"
            temperatureCelsius >= 10 -> "秋季"
            else -> "冬季"
        }
        return expectedSeason in seasons
    }
}
