package li.imvanessa.ohmycloset.domain

object GarmentValidator {
    fun validate(draft: GarmentDraft): List<ValidationError> {
        val errors = mutableListOf<ValidationError>()

        if (draft.imagePath.isBlank()) {
            errors += ValidationError("imagePath", "Image is required")
        }
        if (draft.category.isBlank()) {
            errors += ValidationError("category", "Category is required")
        }
        if (draft.colors.none { it.isNotBlank() }) {
            errors += ValidationError("colors", "At least one color is required")
        }
        if (draft.seasons.none { it.isNotBlank() }) {
            errors += ValidationError("seasons", "At least one season is required")
        }
        if (draft.formality.isBlank()) {
            errors += ValidationError("formality", "Formality is required")
        }

        return errors
    }
}
