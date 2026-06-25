package com.example.letmecook.data

import com.example.letmecook.data.culture.Culture
import com.example.letmecook.data.dietaryRestiction.DietaryRestriction
import com.example.letmecook.data.ingredient.Ingredient
import com.example.letmecook.data.recipe.Recipe
import com.example.letmecook.data.recipe.StoringOption
import com.example.letmecook.data.review.Review
import com.example.letmecook.data.tip.Tip
import com.example.letmecook.data.type.Type
import com.example.letmecook.data.user.User

data class SeedData(
    val users: List<User> = emptyList(),
    val ingredients: List<Ingredient> = emptyList(),
    val cultures: List<Culture> = emptyList(),
    val types: List<Type> = emptyList(),
    val dietaryRestrictions: List<DietaryRestriction> = emptyList(),
    val storingOptions: List<StoringOption> = emptyList(),
    val tips: List<Tip> = emptyList(),
    val reviews: List<Review> = emptyList(),
    val recipes: List<Recipe> = emptyList()
)
