package com.example.letmecook.data.user

import com.example.letmecook.data.preferenceOptions.Culture
import com.example.letmecook.data.preferenceOptions.DietaryRestriction
import com.example.letmecook.data.preferenceOptions.Ingredient
import com.example.letmecook.data.recipe.CompactRecipe
import com.example.letmecook.data.preferenceOptions.Type
import com.google.firebase.firestore.DocumentId

data class User(
    @DocumentId
    val id: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val nickname: String = "",
    val profilePicUrl: String = "",
    val email: String = "",
    val cookingRole: String = CookingRole.NOVICE.name,
    val bio: String = "Hey there, I'm using LetMeCook!",
    val dietaryRestrictions: List<DietaryRestriction> = emptyList(),
    val types: List<Type> = emptyList(),
    val favoriteCuisine: Culture? = null,
    val favoriteIngredients: List<Ingredient> = emptyList(),
    val allergies: List<Ingredient> = emptyList(),
    val completedRecipes: List<CompactRecipe> = emptyList(),
    val favoriteRecipes: List<CompactRecipe> = emptyList(),
)
