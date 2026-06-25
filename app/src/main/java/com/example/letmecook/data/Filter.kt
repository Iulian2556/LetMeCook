package com.example.letmecook.data

import com.example.letmecook.data.preferenceOptions.Culture
import com.example.letmecook.data.preferenceOptions.DietaryRestriction
import com.example.letmecook.data.preferenceOptions.Ingredient
import com.example.letmecook.data.preferenceOptions.StoringOption
import com.example.letmecook.data.preferenceOptions.Type
import com.example.letmecook.data.recipe.Recipe

val DEF_TIME_RANGE: ClosedFloatingPointRange<Float> = 0f..360f
const val DEF_SERVING: Int = 1

data class Filters(
    val costRanges: Set<Recipe.CostLevel> = emptySet(),
    val difficulties: Set<Recipe.DifficultyLevel> = emptySet(),
    val timeRange: ClosedFloatingPointRange<Float> = DEF_TIME_RANGE,
    val stars: Set<Int> = emptySet(),
    val servings: Int = DEF_SERVING,
    val ingredients: Set<Ingredient> = emptySet(),
    val types: Set<Type> = emptySet(),
    val cultures: Set<Culture> = emptySet(),
    val dietaryRestrictions: Set<DietaryRestriction> = emptySet(),
    val storingOptions: Set<StoringOption> = emptySet(),
    val allergies: Set<Ingredient> = emptySet(),
    val ingredientSearchText: String = "",
    val allergySearchText: String = "",
) {
    fun toActiveFiltersList(): List<ActiveFilter> {
        val activeFilters = mutableListOf<ActiveFilter>()
        costRanges.forEach { activeFilters.add(ActiveFilter.Cost(it)) }
        difficulties.forEach { activeFilters.add(ActiveFilter.Difficulty(it)) }
        if (timeRange != DEF_TIME_RANGE) {
            activeFilters.add(ActiveFilter.Time(timeRange))
        }
        stars.forEach { activeFilters.add(ActiveFilter.Stars(it)) }
        if (servings != DEF_SERVING) {
            activeFilters.add(ActiveFilter.Servings(servings))
        }
        ingredients.forEach { activeFilters.add(ActiveFilter.ToggleIngredients(it)) }
        types.forEach { activeFilters.add(ActiveFilter.TypeFilter(it)) }
        cultures.forEach { activeFilters.add(ActiveFilter.CultureFilter(it)) }
        dietaryRestrictions.forEach { activeFilters.add(ActiveFilter.DietaryRestrictionFilter(it)) }
        storingOptions.forEach { activeFilters.add(ActiveFilter.StoringOptionFilter(it)) }
        allergies.forEach { activeFilters.add(ActiveFilter.ToggleAllergies(it)) }
        return activeFilters
    }
}

sealed class ActiveFilter {
    data class Cost(val value: Recipe.CostLevel) : ActiveFilter()
    data class Difficulty(val level: Recipe.DifficultyLevel) : ActiveFilter()
    data class Time(val range: ClosedFloatingPointRange<Float>) : ActiveFilter()
    data class Stars(val count: Int) : ActiveFilter()
    data class Servings(val servings: Int) : ActiveFilter()

    data class DietaryRestrictionFilter(val diet: DietaryRestriction) : ActiveFilter()
    data class TypeFilter(val type: Type) : ActiveFilter()
    data class CultureFilter(val culture: Culture) : ActiveFilter()
    data class StoringOptionFilter(val storingOpt: StoringOption) : ActiveFilter()
    data class ToggleIngredients(val ingredient: Ingredient) : ActiveFilter()
    data class SearchIngredients(val text: String) : ActiveFilter()
    data class ToggleAllergies(val allergy: Ingredient) : ActiveFilter()
    data class SearchAllergies(val text: String) : ActiveFilter()

    object ResetTime : ActiveFilter()
    object ResetServings : ActiveFilter()
    object ClearAll : ActiveFilter()
    object ApplyUserPreferences : ActiveFilter()
}

enum class SortOrder(val uiLabel: String) {
    DEFAULT("Default"),
    STARS_HIGH_TO_LOW("Number of stars (High to Low)"),
    STARS_LOW_TO_HIGH("Number of stars (Low to High)"),
    TIME_FASTEST("Time (Fastest)"),
    PRICE_CHEAPEST("Price (Cheapest)"),
    PRICE_HIGHEST("Price (Highest)")
}
