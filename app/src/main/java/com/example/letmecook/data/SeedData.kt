package com.example.letmecook.data

import com.example.letmecook.data.ingredient.Ingredient
import com.example.letmecook.data.recipe.Recipe
import com.example.letmecook.data.review.Review
import com.example.letmecook.data.tip.Tip

data class SeedData(
    val users: List<User> = emptyList(),
    val ingredients: List<Ingredient> = emptyList(),
    val tips: List<Tip> = emptyList(),
    val reviews: List<Review> = emptyList(),
    val recipes: List<Recipe> = emptyList()
)
