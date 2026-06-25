package com.example.letmecook.ui.profile

data class UserProfileUiState(
    val fullName: String = "",
    val nickname: String = "",
    val email: String = "",
    val cookingRole: String = "",
    val bio: String = "",
    val dietaryRestrictions: List<String> = emptyList(),
    val preferences: List<String> = emptyList(),
    val favoriteCuisine: String = "",
    val favoriteIngredients: List<String> = emptyList(),
    val allergies: List<String> = emptyList(),
    val profilePicUrl: String = ""
)