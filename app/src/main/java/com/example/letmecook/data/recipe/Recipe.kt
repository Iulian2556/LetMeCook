package com.example.letmecook.data.recipe

import com.example.letmecook.data.review.Review
import com.example.letmecook.data.tip.Tip
import com.example.letmecook.data.ingredient.Ingredient
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
data class Recipe(
    val id: String = Uuid.random().toString(),
    val title: String = "",
    val author: RecipeAuthor = RecipeAuthor(),
    val originalAuthor: RecipeAuthor? = null,
    val image: String = "",
    val description: String = "",
    val difficulty: Int = -1,
    val costRange: Int = -1,
    val prepMinTime: Int = 0,
    val servings: Int = 0,
    val culture: String = "",
    val dietaryRestrictions: List<String> = emptyList(),
    val type: String = "",
    val storingOptions: List<Int> = emptyList(),
    val allergens: List<String> = emptyList(),
    val ingredients: List<Ingredient> = emptyList(),
    val steps: List<String> = emptyList(),
    val lastTips: List<Tip> = emptyList(),
    val lastReviews: List<Review> = emptyList(),
    val numStars: Double = 0.0,
    val numReviews: Int = 0
) {

    val rating: Float
        get() {
            if (numReviews == 0) return 0f
            return (numStars / numReviews).toFloat()
        }

    fun toCompactRecipe(): CompactRecipe {
        return CompactRecipe(
            id = id,
            title = title,
            author = author,
            image = image,
            costRange = costRange,
            prepMinTime = prepMinTime,
            numStars = numStars,
            numReviews = numReviews
        )
    }

    enum class DifficultyLevel(val dbValue: Int, val uiLabel: String) {
        EASY(0, "Easy"),
        MEDIUM(1, "Medium"),
        DIFFICULT(2, "Difficult")
    }

    enum class CostLevel(val dbValue: Int, val uiLabel: String) {
        CHEAP(0, "$"),
        AVERAGE(1, "$$"),
        EXPENSIVE(2, "$$$")
    }

    enum class StoringOption(val dbValue: Int, val uiLabel: String) {
        FRIDGE(0, "Fridge"),
        FREEZER(1, "Freezer")
    }
}