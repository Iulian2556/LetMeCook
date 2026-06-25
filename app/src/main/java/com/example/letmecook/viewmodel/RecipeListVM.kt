package com.example.letmecook.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.letmecook.LetMeCookApplication
import com.example.letmecook.data.ActiveFilter
import com.example.letmecook.data.AppState
import com.example.letmecook.data.DEF_SERVING
import com.example.letmecook.data.DEF_TIME_RANGE
import com.example.letmecook.data.Filters
import com.example.letmecook.data.SortOrder
import com.example.letmecook.data.preferenceOptions.PreferenceOptions
import com.example.letmecook.data.recipe.Recipe
import com.example.letmecook.data.user.User
import com.example.letmecook.domain.AuthRepository
import com.example.letmecook.domain.PreferenceOptionsRepository
import com.example.letmecook.domain.RecipeRepository
import com.example.letmecook.domain.UserRepository
import com.example.letmecook.utilities.toggle
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

const val DEBOUNCE_TIME = 150L

class RecipeListVM(
    private val recipeRepository: RecipeRepository,
    private val userRepository: UserRepository,
    private val authRepository: AuthRepository,
    private val preferenceOptionsRepository: PreferenceOptionsRepository,
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _sortOrder = MutableStateFlow(SortOrder.DEFAULT)
    val sortOrder = _sortOrder.asStateFlow()

    @OptIn(FlowPreview::class)
    private val debouncedSearch = _searchQuery.debounce(DEBOUNCE_TIME).distinctUntilChanged()

    private val _activeFilters = MutableStateFlow<Filters>(Filters())
    val activeFilters = _activeFilters.asStateFlow()

    private val _draftFilters = MutableStateFlow<Filters>(Filters())
    val draftFilters = _draftFilters.asStateFlow()

    private val _draftArePreferencesApplied = MutableStateFlow(false)
    val draftArePreferencesApplied = _draftArePreferencesApplied.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    private val _userResult: StateFlow<Result<User?>> =
        authRepository.authState.flatMapLatest { auth ->
            val userId = auth.userId
            if (userId != null) {
                userRepository.getUserFlow(userId)
            } else {
                flowOf(Result.success(null))
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = Result.success(null)
        )

    private val _recipesResult: StateFlow<Result<List<Recipe>>> =
        recipeRepository.getAllRecipes().stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = Result.success(emptyList())
        )

    val state: StateFlow<AppState> =
        combine(_userResult, _recipesResult) { userResult, recipesResult ->
            when {
                userResult.isFailure || recipesResult.isFailure -> AppState.Error("Error loading data")
                else -> AppState.Success
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = AppState.Loading
        )

    val currentUser: StateFlow<User?> = _userResult.map { it.getOrNull() }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    val availableOptions: StateFlow<PreferenceOptions?> = preferenceOptionsRepository.options
        .map { it?.getOrNull() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    private val _arePreferencesApplied = MutableStateFlow(false)

    fun syncDrafts() {
        _draftFilters.value = _activeFilters.value
        _draftArePreferencesApplied.value = _arePreferencesApplied.value
    }

    fun applyDrafts() {
        _activeFilters.value = _draftFilters.value
        _arePreferencesApplied.value = _draftArePreferencesApplied.value
    }
    fun onFilterChange(filter: ActiveFilter, isDraft: Boolean = false) {
        val updateLogic = { current: Filters ->
            val newState = when (filter) {
                is ActiveFilter.Cost -> current.copy(costRanges = current.costRanges.toggle(filter.value))
                is ActiveFilter.Difficulty -> current.copy(difficulties = current.difficulties.toggle(filter.level))
                is ActiveFilter.Stars -> current.copy(stars = current.stars.toggle(filter.count))
                is ActiveFilter.Time -> current.copy(timeRange = filter.range)
                is ActiveFilter.ResetTime -> current.copy(timeRange = DEF_TIME_RANGE)
                is ActiveFilter.CultureFilter -> current.copy(cultures = current.cultures.toggle(filter.culture))
                is ActiveFilter.TypeFilter -> current.copy(types = current.types.toggle(filter.type))
                is ActiveFilter.DietaryRestrictionFilter -> current.copy(dietaryRestrictions = current.dietaryRestrictions.toggle(filter.diet))
                is ActiveFilter.StoringOptionFilter -> current.copy(storingOptions = current.storingOptions.toggle(filter.storingOpt))
                is ActiveFilter.ToggleIngredients -> current.copy(ingredients = current.ingredients.toggle(filter.ingredient))
                is ActiveFilter.ToggleAllergies -> current.copy(allergies = current.allergies.toggle(filter.allergy))
                is ActiveFilter.SearchIngredients -> current.copy(ingredientSearchText = filter.text)
                is ActiveFilter.SearchAllergies -> current.copy(allergySearchText = filter.text)
                is ActiveFilter.ClearAll -> Filters()
                is ActiveFilter.ApplyUserPreferences -> {
                    currentUser.value?.let { user ->
                        Filters(
                            cultures = if (user.favoriteCuisine?.name?.isNotEmpty() == true) setOf(user.favoriteCuisine) else emptySet(),
                            dietaryRestrictions = user.dietaryRestrictions.toSet(),
                            types = user.types.toSet(),
                            ingredients = user.favoriteIngredients.toSet(),
                            allergies = user.allergies.toSet()
                        )
                    } ?: current
                }
                is ActiveFilter.ResetServings -> current.copy(servings = DEF_SERVING)
                is ActiveFilter.Servings -> current.copy(servings = if (filter.servings < 1) 1 else filter.servings)
            }

            val isPrefsApplied = filter is ActiveFilter.ApplyUserPreferences && currentUser.value != null
            if (isDraft) {
                _draftArePreferencesApplied.value = isPrefsApplied
            } else {
                _arePreferencesApplied.value = isPrefsApplied
            }

            newState
        }

        if (isDraft) {
            _draftFilters.update(updateLogic)
        } else {
            _activeFilters.update(updateLogic)
            _draftFilters.update(updateLogic)
        }
    }

    fun updateSearchQuery(newQuery: String) {
        _searchQuery.value = newQuery
    }

    fun updateSortOrder(order: SortOrder) {
        _sortOrder.value = order
    }

    val recipes: StateFlow<List<Recipe>?> = combine(
        _recipesResult,
        debouncedSearch,
        _sortOrder,
        _activeFilters
    ) { allRecipesResult, search, sort, filters ->
        val allRecipes = allRecipesResult.getOrDefault(emptyList())
        allRecipes.filter { recipe ->
            val matchesSearch = search.isBlank() || recipe.title.contains(search, ignoreCase = true)
            val matchesCost = filters.costRanges.isEmpty() || filters.costRanges.any { it.dbValue == recipe.costRange }
            val matchesDifficulty = filters.difficulties.isEmpty() || filters.difficulties.any { it.dbValue == recipe.difficulty }
            val matchesStars = filters.stars.isEmpty() || recipe.rating.toInt() in filters.stars
            val matchesTime = recipe.prepMinTime.toFloat() <= filters.timeRange.endInclusive
            val matchesCulture = filters.cultures.isEmpty() || filters.cultures.any { it.id == recipe.culture.id }
            val matchesType = filters.types.isEmpty() || filters.types.any { it.id == recipe.type.id }
            val matchesDiet = filters.dietaryRestrictions.isEmpty() || filters.dietaryRestrictions.all { diet -> recipe.dietaryRestrictions.any { it.id == diet.id } }
            val matchesStoring = filters.storingOptions.isEmpty() || filters.storingOptions.all { opt -> recipe.storingOptions.any { it.id == opt.id } }
            val matchesIngredients = filters.ingredients.isEmpty() || filters.ingredients.all { ing -> recipe.ingredients.any { it.id == ing.id } }
            val matchesAllergies = filters.allergies.isEmpty() || !recipe.allergens.any { allergen -> filters.allergies.any { it.id == allergen.id } }

            matchesSearch && matchesCost && matchesDifficulty && matchesStars && matchesTime &&
                    matchesCulture && matchesType && matchesDiet && matchesStoring &&
                    matchesIngredients && matchesAllergies
        }.let { filteredList ->
            when (sort) {
                SortOrder.STARS_HIGH_TO_LOW -> filteredList.sortedByDescending { it.rating }
                SortOrder.STARS_LOW_TO_HIGH -> filteredList.sortedBy { it.rating }
                SortOrder.TIME_FASTEST -> filteredList.sortedBy { it.prepMinTime }
                SortOrder.PRICE_CHEAPEST -> filteredList.sortedBy { it.costRange }
                SortOrder.PRICE_HIGHEST -> filteredList.sortedByDescending { it.costRange }
                else -> filteredList
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    fun applyCultureFilter(culture: String?) {
        if (culture == null) return
        viewModelScope.launch {
            val result = preferenceOptionsRepository.options.filterNotNull().first()
            val options = result.getOrNull()

            options?.cultures?.find { it.name.equals(culture, ignoreCase = true) }?.let {
                onFilterChange(ActiveFilter.CultureFilter(it))
            }
        }
    }

    fun reset() {
        _searchQuery.value = ""
        _sortOrder.value = SortOrder.DEFAULT
        _activeFilters.value = Filters()
        _arePreferencesApplied.value = false
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = (this[APPLICATION_KEY] as LetMeCookApplication)
                val recipeRepository = application.container.recipeRepository
                val userRepository = application.container.userRepository
                val preferenceOptionsRepository = application.container.preferenceOptionsRepository
                val authRepository = application.container.authRepository
                RecipeListVM(
                    recipeRepository = recipeRepository,
                    authRepository = authRepository,
                    userRepository = userRepository,
                    preferenceOptionsRepository = preferenceOptionsRepository
                )
            }
        }
    }
}
