package com.example.letmecook.data.recipe

import com.example.letmecook.data.review.Review
import com.example.letmecook.domain.RecipeRepository
import io.paperdb.Paper
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

class RecipeRepositoryImpl : RecipeRepository {

    private val recipeBook = Paper.book("recipes")

    private val _recipes = MutableStateFlow(loadRecipesFromDb())
    val recipes = _recipes.asStateFlow()

    private fun loadRecipesFromDb(): List<Recipe> {
        val keys = recipeBook.allKeys
        return keys.mapNotNull { key -> recipeBook.read<Recipe>(key) }
    }

    override fun getRecipeFlow(recipeId: String): Flow<Recipe?> {
        return recipes.map { list ->
            list.find { it.id == recipeId }
        }
    }

    override fun getAllRecipes(): Flow<List<Recipe>> {
        return recipes
    }

    override fun getRecipesByOwner(ownerId: String?): Flow<List<Recipe>> {
        return recipes.map { list ->
            list.filter { it.author.userId == ownerId }
        }
    }

    override fun getRecipeById(recipeId: String): Recipe? {
        return recipeBook.read(recipeId)
    }

    override suspend fun addRecipe(recipe: Recipe) {
        recipeBook.write(recipe.id, recipe)
        _recipes.update { currentList ->
            currentList + recipe
        }
    }

    override suspend fun updateRecipe(recipe: Recipe) {
        recipeBook.write(recipe.id, recipe)
        _recipes.update { currentList ->
            currentList.map { currentRecipe ->
                if (currentRecipe.id == recipe.id) recipe else currentRecipe
            }
        }
    }

    override suspend fun deleteRecipe(recipeId: String) {
        recipeBook.delete(recipeId)
        _recipes.update { currentList ->
            currentList.filterNot { recipe ->
                recipe.id == recipeId
            }
        }
    }

    override suspend fun addReviewToRecipe(review: Review) {
        val recipe = getRecipeById(review.recipeId)
        recipe?.let {
            val updated = it.copy(
                numReviews = it.numReviews + 1,
                numStars = it.numStars + review.rating,
                lastReviews = (listOf(review) + it.lastReviews).take(5)
            )
            updateRecipe(updated)
        }
    }
}