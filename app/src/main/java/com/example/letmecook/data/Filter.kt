package com.example.letmecook.data

import com.example.letmecook.data.recipe.Recipe
import java.util.SortedSet

val DEF_TIME_RANGE: ClosedFloatingPointRange<Float> = 0f..360f
const val DEF_SERVING: Int = 1

data class FilterState(
    val costRanges: Set<Recipe.CostLevel> = emptySet(),
    val difficulties: Set<Recipe.DifficultyLevel> = emptySet(),
    val dietaryRestrictions: Set<String> = emptySet(),
    val types: Set<String> = emptySet(),
    val cultures: Set<String> = emptySet(),
    val storingOptions: Set<Recipe.StoringOption> = emptySet(),

    val timeRange: ClosedFloatingPointRange<Float> = 0f..360f,
    val stars: Set<Int> = emptySet(),
    val servings: Int = 1,

    val ingredientSearchText: String = "",
    val ingredients: Set<String> = emptySet(),
    val allergySearchText: String = "",
    val allergies: Set<String> = emptySet(),
) {
    val allowedDifficultyInts: Set<Int> = difficulties.map { it.dbValue }.toSet()
    val allowedCostInts: Set<Int> = costRanges.map { it.dbValue }.toSet()
    val allowedStoringInts: Set<Int> = storingOptions.map { it.dbValue }.toSet()

    fun toActiveFiltersList(
        defaultTimeRange: ClosedFloatingPointRange<Float> = DEF_TIME_RANGE,
        defaultServings: Int = DEF_SERVING,
    ): List<ActiveFilter> {
        val filters = mutableListOf<ActiveFilter>()

        costRanges.forEach { filters.add(ActiveFilter.Cost(it)) }
        difficulties.forEach { filters.add(ActiveFilter.Difficulty(it)) }
        dietaryRestrictions.forEach { filters.add(ActiveFilter.Dietary(it)) }
        types.forEach { filters.add(ActiveFilter.Type(it)) }
        cultures.forEach { filters.add(ActiveFilter.Culture(it)) }
        storingOptions.forEach { filters.add(ActiveFilter.Storing(it)) }

        if (timeRange != defaultTimeRange) filters.add(ActiveFilter.Time(timeRange))
        stars.forEach { filters.add(ActiveFilter.Stars(it)) }
        if (servings != defaultServings) filters.add(ActiveFilter.Servings(servings))

        ingredients.forEach { filters.add(ActiveFilter.ToggleIngredients(it)) }
        allergies.forEach { filters.add(ActiveFilter.ToggleAllergies(it)) }

        return filters
    }
}

data class FilterOptions(
    val costRanges: Set<Recipe.CostLevel> = Recipe.CostLevel.entries.toSet(),
    val difficulties: Set<Recipe.DifficultyLevel> = Recipe.DifficultyLevel.entries.toSet(),
    val dietaryRestrictions: Set<String> = sortedSetOf("Vegan", "Vegetarian", "Halal"),
    val types: Set<String> = sortedSetOf("Appetizer", "Pasta", "Meat", "Fish", "Soup", "Dessert"),
    val cultures: Set<String> = sortedSetOf(
        "Indian", "French", "Italian", "Spanish",
        "British", "Mexican", "Japanese"
    ),
    val storingOptions: Set<Recipe.StoringOption> = Recipe.StoringOption.entries.toSet(),

    val timeRange: ClosedFloatingPointRange<Float> = DEF_TIME_RANGE,
    val stars: Set<Int> = (1..5).toSet(),
    val servings: Int = DEF_SERVING,
    
    val ingredients: Set<String> = emptySet(),
    val allergies: Set<String> = sortedSetOf(
        "Milk", "Celiac", "Peanuts", "Eggs", "Fish", "Shellfish",
        "Tree Nuts", "Wheat", "Soy", "Sesame", "Mustard", "Celery",
        "Lupin", "Molluscs", "Sulphites", "Butter"
    ),

    // TODO: take the most common one
    val suggestedIngredients: Set<String> = emptySet(),
    val suggestedAllergies: Set<String> = sortedSetOf("Onion", "Garlic", "Eggs"),
)

sealed class ActiveFilter {
    data class Cost(val value: Recipe.CostLevel) : ActiveFilter()
    data class Difficulty(val level: Recipe.DifficultyLevel) : ActiveFilter()
    data class Dietary(val diet: String) : ActiveFilter()
    data class Type(val type: String) : ActiveFilter()
    data class Culture(val culture: String) : ActiveFilter()
    data class Storing(val storingOpt: Recipe.StoringOption) : ActiveFilter()

    data class Time(val range: ClosedFloatingPointRange<Float>) : ActiveFilter()
    data class Stars(val count: Int) : ActiveFilter()
    data class Servings(val servings: Int) : ActiveFilter()

    data class ToggleIngredients(val ingredient: String) : ActiveFilter()
    data class SearchIngredients(val text: String) : ActiveFilter()
    data class ToggleAllergies(val allergy: String) : ActiveFilter()
    data class SearchAllergies(val text: String) : ActiveFilter()

    object ResetTime : ActiveFilter()
    object ResetServings : ActiveFilter()
    object ClearAll : ActiveFilter()
}

enum class SortOrder(val uiLabel: String) {
    DEFAULT("Default"),
    STARS_HIGH_TO_LOW("Number of stars (High to Low)"),
    STARS_LOW_TO_HIGH("Number of stars (Low to High)"),
    TIME_FASTEST("Time (Fastest)"),
    PRICE_CHEAPEST("Price (Cheapest)"),
    PRICE_HIGHEST("Price (Highest)")
}

// A generic helper function to handle the toggle logic with sets
fun <T : Comparable<T>> Iterable<T>.toggle(item: T): SortedSet<T> {
    return this.toSortedSet().apply {
        // NOTE: the add returns true if item was added, returns false if the item is already in the set
        if (!add(item)) {
            remove(item)
        }
    }
}

fun Float.toTimeLabel(): String {
    val totalMinutes = this.toInt()
    val hours = totalMinutes / 60
    val minutes = totalMinutes % 60
    return when {
        hours > 0 && minutes > 0 -> "$hours h $minutes min"
        hours > 0 -> "$hours h"
        else -> "$minutes min"
    }
}
