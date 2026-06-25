package com.example.letmecook.viewmodel

sealed interface RecipeFormMode {
    data object Create : RecipeFormMode
    data object Duplicate : RecipeFormMode
    data class Edit(val recipeId: String) : RecipeFormMode
}