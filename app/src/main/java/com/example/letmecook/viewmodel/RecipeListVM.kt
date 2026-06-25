package com.example.letmecook.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.letmecook.data.ActiveFilter
import com.example.letmecook.data.FilterOptions
import com.example.letmecook.data.FilterState
import com.example.letmecook.data.SortOrder
import com.example.letmecook.data.recipe.Recipe
import com.example.letmecook.data.toggle
import com.example.letmecook.domain.IngredientRepository
import com.example.letmecook.domain.RecipeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

const val DEBOUNCE_TIME = 150L

class RecipeListVM(
    private val recipeRepository: RecipeRepository,
    private val ingredientRepository: IngredientRepository,
) : ViewModel() {

    // private val _recipes = MutableStateFlow<List<Recipe>>(emptyList())
    // val recipes: StateFlow<List<Recipe>> = _recipes.asStateFlow()

    private val _selectedRecipe = MutableStateFlow<Recipe?>(null)
    val selectedRecipe: StateFlow<Recipe?> = _selectedRecipe.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _sortOrder = MutableStateFlow(SortOrder.DEFAULT)
    val sortOrder = _sortOrder.asStateFlow()

    private val _filterState = MutableStateFlow(FilterState())
    val filterState = _filterState.asStateFlow()

    val filterOptions: StateFlow<FilterOptions> = ingredientRepository.getAllIngredients()
        .map { ingredientsList ->
            val namesSet = ingredientsList.map { it.name }.toSortedSet()
            FilterOptions(ingredients = namesSet)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = FilterOptions()
        )

    private val debouncedSearch = _searchQuery.debounce(DEBOUNCE_TIME).distinctUntilChanged()

    val recipes: StateFlow<List<Recipe>> = combine(
        recipeRepository.getAllRecipes(),
        debouncedSearch,
        _sortOrder,
        _filterState
    ) { allRecipes, search, sort, filters ->
        var filteredList = allRecipes

        // Main Search
        if (search.isNotBlank()) {
            filteredList = filteredList.filter { it.title.contains(search, ignoreCase = true) }
        }

        // Filters
        if (filters.costRanges.isNotEmpty()) {
            filteredList =
                filteredList.filter { filters.allowedCostInts.contains(it.costRange) }
        }
        if (filters.difficulties.isNotEmpty()) {
            filteredList =
                filteredList.filter { filters.allowedDifficultyInts.contains(it.difficulty) }
        }
        if (filters.dietaryRestrictions.isNotEmpty()) {
            filteredList = filteredList.filter { recipe ->
                filters.dietaryRestrictions.all { recipe.dietaryRestrictions.contains(it) }
            }
        }
        if (filters.types.isNotEmpty()) {
            filteredList = filteredList.filter { filters.types.contains(it.type) }
        }
        if (filters.cultures.isNotEmpty()) {
            filteredList = filteredList.filter { filters.cultures.contains(it.culture) }
        }
        if (filters.storingOptions.isNotEmpty()) {
            filteredList =
                filteredList.filter { recipe ->
                    recipe.storingOptions.intersect(filters.allowedStoringInts).isNotEmpty()
                }
        }

        filteredList = filteredList.filter { it.prepMinTime.toFloat() in filters.timeRange }
        if (filters.stars.isNotEmpty()) {
            filteredList = filteredList.filter { filters.stars.contains(it.rating.toInt()) }
        }
        if (filters.servings != filterOptions.value.servings) {
            filteredList = filteredList.filter { it.servings == filters.servings }
        }

        if (filters.ingredients.isNotEmpty()) {
            filteredList = filteredList.filter { recipe ->
                val recipeIngredientNames = recipe.ingredients.map { it.name }
                filters.ingredients.all { requiredIng -> recipeIngredientNames.contains(requiredIng) }
            }
        }

        if (filters.allergies.isNotEmpty()) {
            filteredList = filteredList.filter { recipe ->
                recipe.allergens.intersect(filters.allergies).isEmpty()
            }
        }

        filteredList = when (sort) {
            SortOrder.DEFAULT -> filteredList
            SortOrder.STARS_HIGH_TO_LOW -> filteredList.sortedByDescending { it.rating.toInt() }
            SortOrder.STARS_LOW_TO_HIGH -> filteredList.sortedBy { it.rating.toInt() }
            SortOrder.TIME_FASTEST -> filteredList.sortedBy { it.prepMinTime }
            SortOrder.PRICE_CHEAPEST -> filteredList.sortedBy { it.costRange }
            SortOrder.PRICE_HIGHEST -> filteredList.sortedByDescending { it.costRange }
        }

        filteredList
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // init {
    //     loadRecipes()
    // }

    // private fun loadRecipes() {
    //     viewModelScope.launch {
    //         _isLoading.value = true
    //         recipeRepository.getAllRecipes().collect { recipeList ->
    //             _recipes.value = recipeList

    //             _selectedRecipe.value?.let { currentSelected ->
    //                 _selectedRecipe.value = recipeList.find { it.id == currentSelected.id }
    //             }
    //             _isLoading.value = false
    //         }
    //     }
    // }

    fun onRecipeClicked(recipe: Recipe?) {
        _selectedRecipe.value = recipe
    }

    fun updateSearchQuery(newQuery: String) {
        _searchQuery.value = newQuery
    }

    fun updateSortOrder(order: SortOrder) {
        _sortOrder.value = order
    }

    fun onFilterChange(event: ActiveFilter) {
        _filterState.update { currentState ->
            when (event) {
                is ActiveFilter.Cost -> currentState.copy(
                    costRanges = currentState.costRanges.toggle(event.value)
                )

                is ActiveFilter.Culture -> currentState.copy(
                    cultures = currentState.cultures.toggle(event.culture)
                )

                is ActiveFilter.Dietary -> currentState.copy(
                    dietaryRestrictions = currentState.dietaryRestrictions.toggle(event.diet)
                )

                is ActiveFilter.Difficulty -> currentState.copy(
                    difficulties = currentState.difficulties.toggle(event.level)
                )

                is ActiveFilter.SearchAllergies -> currentState.copy(
                    allergySearchText = event.text
                )

                is ActiveFilter.SearchIngredients -> currentState.copy(
                    ingredientSearchText = event.text
                )

                is ActiveFilter.Servings -> currentState.copy(
                    servings = if (event.servings < 1) 1 else event.servings
                )

                is ActiveFilter.Stars -> currentState.copy(
                    stars = currentState.stars.toggle(event.count)
                )

                is ActiveFilter.Storing -> currentState.copy(
                    storingOptions = currentState.storingOptions.toggle(event.storingOpt)
                )

                is ActiveFilter.Time -> currentState.copy(
                    timeRange = event.range
                )

                is ActiveFilter.ToggleAllergies -> currentState.copy(
                    allergies = currentState.allergies.toggle(event.allergy)
                )

                is ActiveFilter.ToggleIngredients -> currentState.copy(
                    ingredients = currentState.ingredients.toggle(event.ingredient)
                )

                is ActiveFilter.Type -> currentState.copy(
                    types = currentState.types.toggle(event.type)
                )

                is ActiveFilter.ResetServings -> currentState.copy(servings = filterOptions.value.servings)
                is ActiveFilter.ResetTime -> currentState.copy(timeRange = filterOptions.value.timeRange)

                is ActiveFilter.ClearAll -> FilterState()

            }
        }
    }

    companion object {
        fun provideFactory(
            recipeRepository: RecipeRepository,
            ingredientRepository: IngredientRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return RecipeListVM(recipeRepository, ingredientRepository) as T
            }
        }
    }
}
