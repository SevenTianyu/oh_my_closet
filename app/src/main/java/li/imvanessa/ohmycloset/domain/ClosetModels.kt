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

object SystemTags {
    val categories = listOf("Top", "Bottom", "Outerwear", "Dress", "Shoes", "Bag", "Accessory")
    val colors = listOf("Black", "White", "Gray", "Blue", "Navy", "Brown", "Beige", "Green", "Red")
    val seasons = listOf("Spring", "Summer", "Autumn", "Winter")
    val formalities = listOf("Low", "Medium", "High")
    val styles = listOf("Clean", "Casual", "Business", "Sport", "Minimal", "Bright")
    val scenes = listOf("Commute", "Date", "Sport", "Travel", "Interview", "Formal", "Daily")
}
