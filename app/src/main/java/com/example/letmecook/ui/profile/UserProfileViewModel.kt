package com.example.letmecook.ui.profile

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.letmecook.SessionManager
import com.example.letmecook.data.User
import com.example.letmecook.data.recipe.Recipe
import com.example.letmecook.domain.RecipeRepository
import com.example.letmecook.domain.UserRepository
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class UserProfileViewModel(
    private val recipeRepository: RecipeRepository,
    private val userRepository: UserRepository
) : ViewModel() {
    companion object {
        private const val PAGE_SIZE = 10
    }

    var profileUiState by mutableStateOf(UserProfileUiState())

    /**
     * Contains all the owner's recipes taken from the repository
     */
    var allOwnedRecipes by mutableStateOf<List<Recipe>>(emptyList())
        private set

    /**
     * It contains only the ones that the UI needs to show now.
     * It is used for Load more button
     */
    var visibleOwnedRecipe by mutableStateOf<List<Recipe>>(emptyList())
        private set

    /**
     * Tells the UI whether to show the button or not
     */
    var canLoadMore by mutableStateOf(false)
        private set

    /**
     * Keeps track of how many recipes to make visible
     */
    private var visibleCount by mutableIntStateOf(PAGE_SIZE)

    init {
        loadCurrentUserProfile()
        observeOwnedRecipes()
    }

    private fun loadCurrentUserProfile() {
        val user = userRepository.getUserById(SessionManager.CURRENT_LOGGED_IN_USER_ID)
        profileUiState = user?.toUiState() ?: UserProfileUiState()
    }

    private fun User.toUiState(): UserProfileUiState {
        val fullName = listOf(firstName, lastName)
            .filter { it.isNotBlank() }
            .joinToString(" ")

        return UserProfileUiState(
            fullName = fullName,
            nickname = nickname,
            email = email,
            cookingRole = cookingRole,
            bio = bio,
            dietaryRestrictions = dietaryRestrictions,
            preferences = preferences,
            favoriteCuisine = favoriteCuisine,
            favoriteIngredients = favoriteIngredients.map { it.name },
            allergies = allergies.map { it.name },
            profilePicUrl = profilePicUrl
        )
    }

    private fun observeOwnedRecipes() {
        viewModelScope.launch {
            recipeRepository
                .getRecipesByOwner(SessionManager.CURRENT_LOGGED_IN_USER_ID)
                .collectLatest { recipes ->
                    allOwnedRecipes = recipes
                    visibleOwnedRecipe = recipes.take(visibleCount)
                    canLoadMore = recipes.size > visibleCount
                }
        }
    }

    fun loadMoreRecipes() {
        if (!canLoadMore) return

        visibleCount += PAGE_SIZE
        visibleOwnedRecipe = allOwnedRecipes.take(visibleCount)
        canLoadMore = allOwnedRecipes.size > visibleCount
    }

    fun deleteRecipe(recipeId: String) {
        viewModelScope.launch {
            recipeRepository.deleteRecipe(recipeId = recipeId)
        }
    }
}

