package com.example.letmecook.model

import androidx.annotation.DrawableRes

/**
 * Recipe chips data
 */
enum class RecipeCost {
    LOW,
    MEDIUM,
    HIGH
}

enum class RecipeDifficulty {
    EASY,
    MEDIUM,
    HARD
}

sealed class InfoChipData {
    data class Time(val minutes: Int) : InfoChipData()
    data class Cost(val level: RecipeCost) : InfoChipData()
    data class Difficulty(val difficulty: RecipeDifficulty) : InfoChipData()
}

/**
 * Recipe ingredients data
 */

enum class IngredientUnit {
    G,
    KG,
    L,
    ML,
    TSP,
    TBSP,
    CUP,
    GLASS,
    PIECE,
    SLICE,
    CLOVE
}

sealed class IngredientAmount{
    data class Numeric(
        val value: Double,
        val unit: IngredientUnit? = null,
        val scalable: Boolean = true
    ) : IngredientAmount()

    data class Textual(
        val text: String
    ) : IngredientAmount()
}

data class IngredientItem(
    val name: String,
    val amount: IngredientAmount
)

/**
 * Recipe steps data
 */

data class StepItem(
    val description: String
)

/**
 * Recipe tips data
 */

data class TipItem(
    val author: UserPreview,
    val tip: String
)

/**
 * Recipe reviews data
 */

data class ReviewItem(
    val author: UserPreview,
    val review: String? = null,
    val timeLabel: String,
    val rating: Int,
    @DrawableRes val image: Int? = null,
    val answers: List<ReviewReply> = emptyList()
)

data class ReviewReply(
    val author: UserPreview,
    val text: String,
    val timeLabel: String,
    @DrawableRes val image: Int? = null
)

/**
 * Single recipe model
 */

data class SingleRecipe (
    val id: Int,
    val title: String,
    @DrawableRes val image: Int,
    val time: Int,
    val cost: RecipeCost,
    val difficulty: RecipeDifficulty,
    val author: UserPreview,
    val description: String,
    val servings: Int,
    val ingredients: List<IngredientItem>,
    val steps: List<StepItem>,
    val tips: List<TipItem> = emptyList(),
    val reviews: List<ReviewItem> = emptyList()
)