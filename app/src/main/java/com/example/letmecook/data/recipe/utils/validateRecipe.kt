package com.example.letmecook.data.recipe.utils

import com.example.letmecook.data.recipe.Recipe

fun validateRecipe(recipe: Recipe): RecipeValidation {
    var validation = RecipeValidation()

    val title = recipe.title
    val price = recipe.costRange
    val difficultyLevel = recipe.difficulty
    val cookingTime = recipe.prepMinTime
    val description = recipe.description
    val ingredients = recipe.ingredients
    val steps = recipe.steps
    val servings = recipe.servings
    val type = recipe.type


    if (title.isBlank() || title.length > 30) {
        validation = validation.copy(titleError = "Name cannot be empty, and must be less than 30 characters")
    }
    if (price == -1) {
        validation = validation.copy(priceError = "Price cannot be empty")
    }
    if (difficultyLevel == -1) {
        validation = validation.copy(difficultyLevelError = "Difficulty cannot be empty")
    }
    if (cookingTime !in 1..360) {
        validation = validation.copy(cookingTimeError = "Cooking time should be within 1 to 360 minutes")
    }
    if (description.isBlank() || description.length > 50) {
        validation = validation.copy(descriptionError = "Description cannot be empty, and must be less than 50 characters")
    }
    if (ingredients.isEmpty()) {
        validation = validation.copy(ingredientsError = "Ingredients cannot be empty")
    } else {
        ingredients.find { it.quantityPerPersonUnit <= 0 }?.let {
            validation = validation.copy(ingredientsError = "${it.name} quantity per person cannot be empty")
        }
    }
    if (servings !in 1..30) {
        validation = validation.copy(servingsError = "Servings cannot be empty")
    }
    if (type.name.isBlank()) {
        validation = validation.copy(typeError = "Type cannot be empty")
    }
    if (steps.isEmpty() || steps.any { it.isBlank() }) {
        validation = validation.copy(stepsError = "Steps cannot be empty")
    }
    if (steps.size > 10) {
        validation = validation.copy(stepsError = "Maximum 10 steps allowed")
    }


    return validation
}
