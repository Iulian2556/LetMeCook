package com.example.letmecook.model

import java.util.SortedSet

enum class CookingRole(val displayName: String) {
    CHEF("Chef"),
    CONTENT_CREATOR("Content Creator"),
    HOME_COOK("Home Cook"),
    FOOD_LOVER("Food Lover"),
    NOVICE("Novice")
}

data class UserProfile(
    val id: Int,
    val firstName: String,
    val lastName: String,
    val nickname: String,
    val email: String,
    val photoURL: String? = null,
    val cookingRole: CookingRole,
    val bio: String? = null,

    // for now are list of Strings, but should be a list of Recipe data class
    val createdRecipes: List<String> = emptyList(),
    val completedRecipes: List<String> = emptyList(),
    val favoriteRecipes: List<String> = emptyList(),
    val dietaryRestrictions: Set<String> = emptySet(),
    val preferences: Set<String> = emptySet(),
    val favoriteCuisine: Set<String> = emptySet(),
    val favoriteIngredients: SortedSet<String> = sortedSetOf(),
    val allergies: SortedSet<String> = sortedSetOf(),
)

data class UserValidation(
    val nameError: String? = null,
    val surnameError: String? = null,
    val nicknameError: String? = null,
    val emailError: String? = null,
    val cookingRoleError: String? = null,
    val bioError: String? = null,
    val isValid: Boolean = true,
)

