package com.example.letmecook.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.letmecook.SessionManager
import com.example.letmecook.data.UserPreferences
import com.example.letmecook.data.recipe.Recipe
import com.example.letmecook.domain.RecipeRepository
import com.example.letmecook.domain.UserRepository
import com.example.letmecook.ui.homePage.HomeCultureUi
import com.example.letmecook.ui.homePage.HomePageUiState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.launch

class HomePageVM(
    private val recipeRepository: RecipeRepository,
    private val userRepository: UserRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(HomePageUiState())
    val uiState = _uiState.asStateFlow()

    private val _userPreferences = MutableStateFlow(UserPreferences())

    init {
        observeHomeData()
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private fun observeHomeData() {
        viewModelScope.launch {
            SessionManager.currentUserIdFlow.flatMapLatest { userId ->
                combine(
                    recipeRepository.getAllRecipes(),
                    userRepository.getUserFlow(userId),
                    SessionManager.isGuestFlow
                ) { recipes, user, isGuest ->
                    val currentUser = if (isGuest) null else user
                    _userPreferences.value = currentUser?.userPreferences ?: UserPreferences()

                    HomePageUiState(
                        currentUser = currentUser,
                        isGuest = isGuest,
                        featuredRecipes = if (isGuest) {
                            buildMostPopularRecipe(recipes)
                        } else {
                            buildRecommendedRecipes(recipes, _userPreferences.value, userId)
                        },
                        cultures = buildCultures(recipes),
                        isLoading = false,
                        errorMessage = null
                    )
                }
            }
                .catch { e ->
                    e.printStackTrace()
                    _uiState.value = uiState.value.copy(
                        isLoading = false,
                        errorMessage = "Unable to load home page data"
                    )
                }
                .collect { homeState ->
                    _uiState.value = homeState
                }
        }
    }

    private fun buildRecommendedRecipes(
        recipes: List<Recipe>,
        userPreferences: UserPreferences,
        currentUserId: String?
    ): List<Recipe> {
        val recipeNotOwnedByCurrentUser = recipes.filter { recipe ->
            recipe.author.userId != currentUserId
        }

        val sourceRecipes = recipeNotOwnedByCurrentUser.ifEmpty { recipes }

        if (userPreferences.dietaryRestrictions.isEmpty() &&
            userPreferences.preferences.isEmpty() &&
            userPreferences.favoriteCuisine.name.isBlank() &&
            userPreferences.favoriteIngredients.isEmpty() &&
            userPreferences.allergies.isEmpty()
        ) {
            return buildMostPopularRecipe(sourceRecipes)
        }

        val safeRecipes = sourceRecipes.filter { recipe ->
            val containsAllergens = userPreferences.allergies.any { allergy ->
                recipe.ingredients.any { it.name.equals(allergy.name, ignoreCase = true) } ||
                        recipe.allergens.any { it.equals(allergy.name, ignoreCase = true) }
            }
            !containsAllergens
        }

        return safeRecipes
            .map { recipe ->
                var score = 0

                if (userPreferences.favoriteCuisine.name.isNotBlank() &&
                    recipe.culture.equals(userPreferences.favoriteCuisine.name, ignoreCase = true)
                ) {
                    score += 20
                }

                score += recipe.dietaryRestrictions.count { dr ->
                    userPreferences.dietaryRestrictions.any { pr ->
                        pr.name.equals(dr, ignoreCase = true)
                    }
                } * 10


                score += recipe.ingredients.count { ri ->
                    userPreferences.favoriteIngredients.any { fi ->
                        fi.name.equals(
                            ri.name,
                            ignoreCase = true
                        )
                    }
                } * 5

                if (userPreferences.preferences.any { it.name.equals(recipe.type, ignoreCase = true) }) {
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

    private fun buildCultures(recipes: List<Recipe>): List<HomeCultureUi> {
        return recipes
            .asSequence()
            .filter { recipe -> recipe.culture.isNotBlank() }
            .groupBy { recipe -> recipe.culture }
            .map { (culture, recipesForCulture) ->
                HomeCultureUi(
                    name = culture,
                    description = buildCultureDescription(culture, recipesForCulture.size),
                    recipesCount = recipesForCulture.size
                )
            }
            .sortedByDescending { culture -> culture.recipesCount }
            .take(5)
            .toList()
    }

    private fun buildCultureDescription(culture: String, recipesCount: Int): String {
        val recipeLabel = if (recipesCount == 1) "recipe" else "recipes"
        return "Discover $recipesCount $culture $recipeLabel from our community"
    }

    companion object {
        fun provideFactory(
            recipeRepository: RecipeRepository,
            userRepository: UserRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return HomePageVM(
                    recipeRepository = recipeRepository,
                    userRepository = userRepository
                ) as T
            }
        }
    }
}
