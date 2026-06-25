package com.example.letmecook.data

import com.example.letmecook.data.culture.Culture
import com.example.letmecook.data.dietaryRestiction.DietaryRestriction
import com.example.letmecook.data.ingredient.Ingredient
import com.example.letmecook.data.type.Type

/**
 * CORE DATA MODEL
 * Represents user choices persisted in the database.
 */
data class UserPreferences(
    val dietaryRestrictions: List<DietaryRestriction> = emptyList(),
    val preferences: List<Type> = emptyList(),
    val favoriteCuisine: Culture = Culture(),
    val favoriteIngredients: List<Ingredient> = emptyList(),
    val allergies: List<Ingredient> = emptyList()
) {
    fun toPreferenceState() = PreferenceState(
        dietaryRestrictions = dietaryRestrictions.map { it.name }.toSet(),
        types = preferences.map { it.name }.toSet(),
        cultures = if (favoriteCuisine.name.isBlank()) emptySet() else setOf(favoriteCuisine.name),
        ingredients = favoriteIngredients.map { it.name }.toSet(),
        allergies = allergies.map { it.name }.toSet()
    )
}

/**
 * UI STATE MODEL
 * Includes transient state like search bar text.
 */
data class PreferenceState(
    val dietaryRestrictions: Set<String> = emptySet(),
    val types: Set<String> = emptySet(),
    val cultures: Set<String> = emptySet(),

    val ingredientSearchText: String = "",
    val ingredients: Set<String> = emptySet(),

    val allergySearchText: String = "",
    val allergies: Set<String> = emptySet(),
)

/**
 * UI OPTIONS
 */
data class PreferenceOptions(
    val dietaryRestrictions: Set<String> = emptySet(),
    val types: Set<String> = emptySet(),
    val cultures: Set<String> = emptySet(),
    val ingredients: Set<String> = emptySet(),
    val allergies: Set<String> = emptySet(),

    val suggestedIngredients: Set<String> = emptySet(),
    val suggestedAllergies: Set<String> = emptySet(),
)
