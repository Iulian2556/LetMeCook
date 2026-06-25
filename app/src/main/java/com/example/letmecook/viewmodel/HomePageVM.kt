package com.example.letmecook.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.letmecook.LetMeCookApplication
import com.example.letmecook.data.AppState
import com.example.letmecook.data.auth.AuthState
import com.example.letmecook.data.preferenceOptions.Culture
import com.example.letmecook.data.recipe.Recipe
import com.example.letmecook.data.user.User
import com.example.letmecook.domain.AuthRepository
import com.example.letmecook.domain.PreferenceOptionsRepository
import com.example.letmecook.domain.RecipeRepository
import com.example.letmecook.domain.UserRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class HomePageVM(
    private val recipeRepository: RecipeRepository,
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository,
    private val preferenceOptionsRepository: PreferenceOptionsRepository
) : ViewModel() {
    val currentUserState: StateFlow<AuthState> = authRepository.authState
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = AuthState.Loading
        )

    val currentUserId: StateFlow<String?> = currentUserState
        .map { it.userId }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = authRepository.currentUserId
        )

    @OptIn(ExperimentalCoroutinesApi::class)
    private val _userResult: StateFlow<Result<User?>> = currentUserState.flatMapLatest { authState ->
        if (authState is AuthState.Authenticated) {
            userRepository.getUserFlow(authState.userId)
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

    val state: StateFlow<AppState> = combine(_userResult, _recipesResult, currentUserState)
    { userResult, recipesResult, authState ->
        val recipesFailure = recipesResult.isFailure
        val userFailure = authState is AuthState.Authenticated && userResult.isFailure

        when {
            recipesFailure || userFailure -> AppState.Error("Error loading data")
            authState is AuthState.Authenticated && userResult.getOrNull() == null -> AppState.Loading
            authState is AuthState.Loading -> AppState.Loading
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

    val recipes: StateFlow<List<Recipe>> = _recipesResult
        .map { it.getOrDefault(emptyList()) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val featuredRecipes: StateFlow<List<Recipe>> = combine(
        recipes,
        currentUser,
        currentUserId
    ) { allRecipes, user, userId ->
        if (user != null) {
            buildRecommendedRecipes(allRecipes, user, userId)
        } else {
            buildMostPopularRecipe(allRecipes)
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val cultures: StateFlow<List<Culture>> = combine(
        recipes,
        preferenceOptionsRepository.options
    ) { allRecipes, optionsResult ->
        val baseCultures = buildCultures(allRecipes)
        val enrichedCultures = optionsResult?.getOrNull()?.cultures ?: emptySet()

        baseCultures.map { base ->
            enrichedCultures.find { it.id == base.id || it.name == base.name } ?: base
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    private fun buildRecommendedRecipes(
        recipes: List<Recipe>,
        user: User,
        currentUserId: String?
    ): List<Recipe> {
        val recipeNotOwnedByCurrentUser = recipes.filter { recipe ->
            recipe.author.userId != currentUserId
        }

        val sourceRecipes = recipeNotOwnedByCurrentUser.ifEmpty { recipes }

        if (user.dietaryRestrictions.isEmpty() &&
            user.types.isEmpty() &&
            user.favoriteCuisine?.name?.isBlank() == true &&
            user.favoriteIngredients.isEmpty() &&
            user.allergies.isEmpty()
        ) {
            return buildMostPopularRecipe(sourceRecipes)
        }

        val safeRecipes = sourceRecipes.filter { recipe ->
            val containsAllergens = user.allergies.any { allergy ->
                recipe.ingredients.any { it.name.equals(allergy.name, ignoreCase = true) } ||
                        recipe.allergens.any { it.name.equals(allergy.name, ignoreCase = true) }
            }
            !containsAllergens
        }

        return safeRecipes
            .map { recipe ->
                var score = 0

                if (user.favoriteCuisine?.name?.isNotBlank() == true &&
                    recipe.culture.name.equals(user.favoriteCuisine.name, ignoreCase = true)
                ) {
                    score += 20
                }

                score += recipe.dietaryRestrictions.count { dr ->
                    user.dietaryRestrictions.any { pr ->
                        pr.name.equals(dr.name, ignoreCase = true)
                    }
                } * 10


                score += recipe.ingredients.count { ri ->
                    user.favoriteIngredients.any { fi ->
                        fi.name.equals(
                            ri.name,
                            ignoreCase = true
                        )
                    }
                } * 5

                if (user.types.any { it.name.equals(recipe.type.name, ignoreCase = true) }) {
                    score += 8
                }

                recipe to score
            }
            .sortedWith(
                compareByDescending<Pair<Recipe, Int>> { it.second }
                    .thenByDescending { it.first.rating }
                    .thenByDescending { it.first.numReviews }
            )
            .map { it.first }
            .take(5)
    }

    private fun buildMostPopularRecipe(recipes: List<Recipe>): List<Recipe> {
        return recipes
            .sortedWith(
                compareByDescending<Recipe> { recipe ->
                    recipe.rating
                }.thenByDescending { recipe ->
                    recipe.numReviews
                }
            )
            .take(5)
    }

    private fun buildCultures(recipes: List<Recipe>): List<Culture> {
        return recipes
            .asSequence()
            .filter { it.culture.name.isNotBlank() }
            .groupBy { it.culture }
            .map { it.key to it.value.size }
            .sortedByDescending { it.second }
            .take(5)
            .map { it.first }
            .toList()
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = (this[APPLICATION_KEY] as LetMeCookApplication)
                val recipeRepository = application.container.recipeRepository
                val userRepository = application.container.userRepository
                val authRepository = application.container.authRepository
                val preferenceOptionsRepository = application.container.preferenceOptionsRepository
                HomePageVM(
                    recipeRepository = recipeRepository,
                    authRepository = authRepository,
                    userRepository = userRepository,
                    preferenceOptionsRepository = preferenceOptionsRepository
                )
            }
        }
    }
}
