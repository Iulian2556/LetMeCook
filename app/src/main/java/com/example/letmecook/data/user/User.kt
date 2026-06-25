package com.example.letmecook.data.user

import com.example.letmecook.data.UserPreferences
import com.example.letmecook.data.culture.Culture
import com.example.letmecook.data.dietaryRestiction.DietaryRestriction
import com.example.letmecook.data.ingredient.Ingredient
import com.example.letmecook.data.recipe.CompactRecipe
import com.example.letmecook.data.type.Type
import com.example.letmecook.ui.profile.UserProfileUiState
import com.google.gson.annotations.SerializedName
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
    val dietaryRestrictions: List<DietaryRestriction> = emptyList(),
    val types: List<Type> = emptyList(),
    val favoriteCuisine: Culture = Culture(),
    val favoriteIngredients: List<Ingredient> = emptyList(),
    val allergies: List<Ingredient> = emptyList(),
    val createdRecipes: List<CompactRecipe> = emptyList(),
    val completedRecipes: List<CompactRecipe> = emptyList(),
    val favoriteRecipes: List<CompactRecipe> = emptyList(),
) {
    val userPreferences: UserPreferences
        get() = UserPreferences(
            dietaryRestrictions = dietaryRestrictions,
            preferences = types,
            favoriteCuisine = favoriteCuisine,
            favoriteIngredients = favoriteIngredients,
            allergies = allergies
        )

    internal fun toUiState(): UserProfileUiState {
        return UserProfileUiState(
            firstName = firstName,
            lastName = lastName,
            profilePicUrl = profilePicUrl,
            nickname = nickname,
            email = email,
            cookingRole = cookingRole,
            bio = bio,
            preferences = userPreferences.toPreferenceState()
        )
    }
}
