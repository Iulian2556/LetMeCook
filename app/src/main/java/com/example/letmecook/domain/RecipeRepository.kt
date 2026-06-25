package com.example.letmecook.domain

import com.example.letmecook.data.recipe.Recipe
import kotlinx.coroutines.flow.Flow

interface RecipeRepository {
    fun getAllRecipes(): Flow<List<Recipe>>
    fun getRecipesByOwner(ownerId: String): Flow<List<Recipe>>
    fun getRecipeById(recipeId: String): Recipe?
    suspend fun addRecipe(recipe: Recipe)
    suspend fun updateRecipe(recipe: Recipe)
    suspend fun deleteRecipe(recipeId: String)
}
