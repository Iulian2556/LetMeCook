package com.example.letmecook.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.letmecook.SessionManager
import com.example.letmecook.data.ActiveFilter
import com.example.letmecook.data.DEF_SERVING
import com.example.letmecook.data.DEF_TIME_RANGE
import com.example.letmecook.data.FilterOptions
import com.example.letmecook.data.FilterState
import com.example.letmecook.data.PreferenceOptions
import com.example.letmecook.data.SortOrder
import com.example.letmecook.data.recipe.Recipe
import com.example.letmecook.data.toggle
import com.example.letmecook.data.user.User
import com.example.letmecook.domain.IngredientRepository
import com.example.letmecook.domain.RecipeRepository
import com.example.letmecook.domain.UserRepository
import com.example.letmecook.domain.CultureRepository
import com.example.letmecook.domain.DietaryRestrictionRepository
import com.example.letmecook.domain.TypeRepository
import kotlinx.coroutines.FlowPreview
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
import kotlinx.coroutines.launch

const val DEBOUNCE_TIME = 150L

class RecipeListVM(
    private val recipeRepository: RecipeRepository,
    private val ingredientRepository: IngredientRepository,
    private val userRepository: UserRepository,
    private val cultureRepository: CultureRepository,
    private val typeRepository: TypeRepository,
    private val dietaryRestrictionRepository: DietaryRestrictionRepository
) : ViewModel() {
    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _sortOrder = MutableStateFlow(SortOrder.DEFAULT)
    val sortOrder = _sortOrder.asStateFlow()

    private val _filterState = MutableStateFlow(FilterState())
    val filterState = _filterState.asStateFlow()

    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser = _currentUser.asStateFlow()

    init {
        viewModelScope.launch {
            userRepository.getUserFlow(SessionManager.currentUserId).collect { user ->
                _currentUser.value = user
            }
        }
    }

    val filterOptions: StateFlow<FilterOptions> = combine(
        ingredientRepository.getAllIngredients(),
        cultureRepository.getAllCultures(),
        typeRepository.getAllTypes(),
        dietaryRestrictionRepository.getAllDietaryRestrictions()
    ) { ingredients, cultures, types, dietaries ->
        FilterOptions(
            preferenceOptions = PreferenceOptions(
                ingredients = ingredients.map { it.name }.toSortedSet(),
                cultures = cultures.map { it.name }.toSortedSet(),
                types = types.map { it.name }.toSortedSet(),
                dietaryRestrictions = dietaries.map { it.name }.toSortedSet()
            )
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = FilterOptions()
    )

    @OptIn(FlowPreview::class)
    private val debouncedSearch = _searchQuery.debounce(DEBOUNCE_TIME).distinctUntilChanged()

    val recipes: StateFlow<List<Recipe>?> = combine(
        recipeRepository.getAllRecipes(),
        debouncedSearch,
        _sortOrder,
        _filterState,
        filterOptions
    ) { allRecipes, search, sort, filters, options ->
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
        if (filters.preferences.dietaryRestrictions.isNotEmpty()) {
            filteredList = filteredList.filter { recipe ->
                filters.preferences.dietaryRestrictions.all { recipe.dietaryRestrictions.contains(it) }
            }
        }
        if (filters.preferences.types.isNotEmpty()) {
            filteredList = filteredList.filter { filters.preferences.types.contains(it.type) }
        }
        if (filters.preferences.cultures.isNotEmpty()) {
            filteredList = filteredList.filter { filters.preferences.cultures.contains(it.culture) }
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
        if (filters.servings != options.servings) {
            filteredList = filteredList.filter { it.servings == filters.servings }
        }

        if (filters.preferences.ingredients.isNotEmpty()) {
            filteredList = filteredList.filter { recipe ->
                val recipeIngredientNames = recipe.ingredients.map { it.name }
                filters.preferences.ingredients.all { requiredIng ->
                    recipeIngredientNames.contains(
                        requiredIng
                    )
                }
            }
        }

        if (filters.preferences.allergies.isNotEmpty()) {
            filteredList = filteredList.filter { recipe ->
                recipe.allergens.intersect(filters.preferences.allergies).isEmpty()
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
        initialValue = null
    )

    fun updateSearchQuery(newQuery: String) {
        _searchQuery.value = newQuery
    }

    fun updateSortOrder(order: SortOrder) {
        _sortOrder.value = order
    }

    fun applyFilters(culture: String? = null) {
        val pref = filterState.value.preferences
        _searchQuery.value = ""
        _sortOrder.value = SortOrder.DEFAULT
        _filterState.value = FilterState(
            preferences = pref.copy(
                cultures = culture?.let { setOf(culture) } ?: pref.cultures
            )
        )
    }

    fun onFilterChange(event: ActiveFilter) {
        _filterState.update { currentState ->
            val p = currentState.preferences

            when (event) {
                is ActiveFilter.Cost -> currentState.copy(
                    costRanges = currentState.costRanges.toggle(event.value)
                )

                is ActiveFilter.Culture -> currentState.copy(
                    preferences = p.copy(
                        cultures = p.cultures.toggle(event.culture)
                    )
                )

                is ActiveFilter.Dietary -> currentState.copy(
                    preferences = p.copy(
                        dietaryRestrictions = p.dietaryRestrictions.toggle(event.diet)
                    )
                )

                is ActiveFilter.Difficulty -> currentState.copy(
                    difficulties = currentState.difficulties.toggle(event.level)
                )

                is ActiveFilter.SearchAllergies -> currentState.copy(
                    preferences = p.copy(
                        allergySearchText = event.text
                    )
                )

                is ActiveFilter.SearchIngredients -> currentState.copy(
                    preferences = p.copy(
                        ingredientSearchText = event.text
                    )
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
                    preferences = p.copy(
                        allergies = p.allergies.toggle(event.allergy)
                    )
                )

                is ActiveFilter.ToggleIngredients -> currentState.copy(
                    preferences = p.copy(
                        ingredients = p.ingredients.toggle(event.ingredient)
                    )
                )

                is ActiveFilter.Type -> currentState.copy(
                    preferences = p.copy(
                        types = p.types.toggle(event.type)
                    )
                )

                is ActiveFilter.ApplyUserPreferences -> {
                    val user = currentUser.value
                    if (user != null) {
                        currentState.copy(
                            preferences = user.userPreferences.toPreferenceState()
                        )
                    } else {
                        currentState
                    }
                }

                is ActiveFilter.ResetServings -> currentState.copy(servings = DEF_SERVING)
                is ActiveFilter.ResetTime -> currentState.copy(timeRange = DEF_TIME_RANGE)

                is ActiveFilter.ClearAll -> FilterState()
            }
        }
    }

    fun reset() {
        _searchQuery.value = ""
        _sortOrder.value = SortOrder.DEFAULT
        _filterState.value = FilterState()
    }

    companion object {
        fun provideFactory(
            recipeRepository: RecipeRepository,
            ingredientRepository: IngredientRepository,
            userRepository: UserRepository,
            cultureRepository: CultureRepository,
            typeRepository: TypeRepository,
            dietaryRestrictionRepository: DietaryRestrictionRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return RecipeListVM(recipeRepository, ingredientRepository, userRepository, cultureRepository, typeRepository, dietaryRestrictionRepository) as T
            }
        }
    }
}
