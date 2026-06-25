package com.example.letmecook.viewmodel

data class RecipeErrors(
    val titleError: String? = null,
    val descriptionError: String? = null,
    val ingredientsError: String? = null,
    val stepsError: String? = null,
    val priceError: String? = null,
    val difficultyError: String? = null,
    val prepTimeError: String? = null,
    val servingsError: String? = null,
    val typeError: String? = null,
    val imageError: String? = null,
    val genericError: String? = null
) {
    fun hasErrors(): Boolean {
        return imageError != null || titleError != null || priceError != null ||
                difficultyError != null || prepTimeError != null || descriptionError != null ||
                ingredientsError != null || servingsError != null || typeError != null ||
                stepsError != null || genericError != null
    }

    fun getFirstErrorMessage(): String? {
        return imageError ?: titleError ?: priceError ?: difficultyError ?: prepTimeError ?:
                descriptionError ?: ingredientsError ?: servingsError ?: typeError ?:
                stepsError ?: genericError
    }
}