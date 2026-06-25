package com.example.letmecook.domain

import com.example.letmecook.data.recipe.Recipe
import com.example.letmecook.data.review.Review
import com.example.letmecook.data.tip.Tip
import kotlinx.coroutines.flow.Flow

interface RecipeRepository {
    fun getRecipeFlow(recipeId: String): Flow<Result<Recipe?>>

    fun getAllRecipes(): Flow<Result<List<Recipe>>>
    fun getRecipesByOwner(ownerId: String?): Flow<Result<List<Recipe>>>
    suspend fun getRecipeById(recipeId: String): Result<Recipe>
    suspend fun addRecipe(recipe: Recipe): Result<String>
    suspend fun updateRecipe(recipe: Recipe): Result<Unit>
    suspend fun deleteRecipe(recipeId: String): Result<Unit>

    suspend fun uploadRecipeImage(recipeId: String, imageUri: String): Result<String>

    suspend fun updateAuthorInfo(userId: String, firstName: String, lastName: String, profilePicUrl: String): Result<Unit>

    suspend fun updateEmbeddedUserInfo(userId: String, nickname: String, firstName: String, lastName: String, profilePicUrl: String): Result<Unit>

    suspend fun updateRecipeTips(recipeId: String, tips: List<Tip>): Result<Unit>
    suspend fun updateRecipeReviews(recipeId: String, reviews: List<Review>, numStars: Double, numReviews: Int): Result<Unit>
}
