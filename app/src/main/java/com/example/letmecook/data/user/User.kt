package com.example.letmecook.data

import com.example.letmecook.data.ingredient.Ingredient
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
data class User(
    val id: String = Uuid.random().toString(),
    val firstName: String = "",
    val lastName: String = "",
    val nickname: String = "",
    val profilePicUrl: String = "",
    val email: String = "",
    val cookingRole: String = "",
    val bio: String = "",
    val dietaryRestrictions: List<String> = emptyList(),
    val preferences: List<String> = emptyList(),
    val favoriteCuisine: String = "",
    val favoriteIngredients: List<Ingredient> = emptyList(),
    val allergies: List<Ingredient> = emptyList(),
)