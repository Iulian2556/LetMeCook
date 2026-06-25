package com.example.letmecook.data.recipe

data class CompactRecipe (
    val id: String = "",
    val title: String = "",
    val author: RecipeAuthor = RecipeAuthor(),
    val image: String = "",
    val costRange: Int = -1,
    val prepMinTime: Int = 0,
    val numStars: Double = 0.0,
    val numReviews: Int = 0,
) {
    val rating: Float
        get() {
            if (numReviews == 0) return 0f
            return (numStars / numReviews).toFloat()
        }
}