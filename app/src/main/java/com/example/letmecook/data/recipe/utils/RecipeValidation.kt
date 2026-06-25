package com.example.letmecook.data.recipe.utils

data class RecipeValidation(
    val titleError: String? = null,
    val priceError: String? = null,
    val difficultyLevelError: String? = null,
    val cookingTimeError: String? = null,
    val descriptionError: String? = null,
    val ingredientsError: String? = null,
    val stepsError: String? = null,
    val servingsError: String? = null,
    val typeError: String? = null,
) {
    val isValid: Boolean
        get() = titleError == null &&
                priceError == null &&
                difficultyLevelError == null &&
                cookingTimeError == null &&
                descriptionError == null &&
                ingredientsError == null &&
                stepsError == null &&
                servingsError == null &&
                typeError == null
}