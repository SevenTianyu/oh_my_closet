package li.imvanessa.ohmycloset.domain

object GarmentValidator {
    fun validate(draft: GarmentDraft): List<ValidationError> {
        val errors = mutableListOf<ValidationError>()

        if (draft.imagePath.isBlank()) {
            errors += ValidationError("imagePath", "请先拍照或选择照片")
        }
        if (draft.category.isBlank()) {
            errors += ValidationError("category", "请选择类别")
        }
        if (draft.colors.none { it.isNotBlank() }) {
            errors += ValidationError("colors", "请至少选择一种颜色")
        }
        if (draft.seasons.none { it.isNotBlank() }) {
            errors += ValidationError("seasons", "请至少选择一个季节")
        }
        if (draft.formality.isBlank()) {
            errors += ValidationError("formality", "请选择正式度")
        }

        return errors
    }
}
