package com.example.letmecook.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.letmecook.SessionManager
import com.example.letmecook.data.recipe.Recipe
import com.example.letmecook.data.recipe.RecipeAuthor
import com.example.letmecook.domain.RecipeRepository
import com.example.letmecook.domain.UserRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

class RecipeDetailsVM(
    private val recipeId: String,
    private val recipeRepository: RecipeRepository,
    private val userRepository: UserRepository
) : ViewModel() {
    val recipe: StateFlow<Recipe?> = recipeRepository.getRecipeFlow(recipeId).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    @OptIn(ExperimentalCoroutinesApi::class)
    val isLiked: StateFlow<Boolean> =
        SessionManager.currentUserIdFlow.flatMapLatest { userId ->
            if (userId == null) flowOf(false)
            else userRepository.getUserFlow(userId).map { user ->
                user?.favoriteRecipes?.any { it.id == recipeId } ?: false
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = false
        )

    @OptIn(ExperimentalCoroutinesApi::class)
    val isCompleted: StateFlow<Boolean> =
        SessionManager.currentUserIdFlow.flatMapLatest { userId ->
            if (userId == null) flowOf(false)
            else userRepository.getUserFlow(userId).map { user ->
                user?.completedRecipes?.any { it.id == recipeId } ?: false
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = false
        )

    private val _duplicatedRecipe = MutableStateFlow<Recipe?>(null)
    val duplicatedRecipe: StateFlow<Recipe?> = _duplicatedRecipe.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val isOwner: StateFlow<Boolean> = recipe.combine(SessionManager.currentUserIdFlow) { rec, userId ->
        rec?.author?.userId == userId
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)


    fun onLikeClicked() {
        val userId = SessionManager.currentUserId ?: return
        if (isOwner.value) return

        viewModelScope.launch {
            val user = userRepository.getUserById(userId) ?: return@launch
            val currentRecipe = recipe.value ?: return@launch
            val isCurrentlyLiked = isLiked.value

            val updatedFavorites = if (isCurrentlyLiked) {
                user.favoriteRecipes.filterNot { it.id == currentRecipe.id }
            } else {
                user.favoriteRecipes + currentRecipe.toCompactRecipe()
            }

            userRepository.updateUser(user.copy(favoriteRecipes = updatedFavorites))
        }
    }

    fun onCompletedClicked() {
        val userId = SessionManager.currentUserId ?: return
        if (isOwner.value) return

        viewModelScope.launch {
            val user = userRepository.getUserById(userId) ?: return@launch
            val currentRecipe = recipe.value ?: return@launch
            val isCurrentlyCompleted = isCompleted.value

            val updatedCompleted = if (isCurrentlyCompleted) {
                user.completedRecipes.filterNot { it.id == currentRecipe.id }
            } else {
                user.completedRecipes + currentRecipe.toCompactRecipe()
            }

            userRepository.updateUser(user.copy(completedRecipes = updatedCompleted))
        }
    }

    @OptIn(ExperimentalUuidApi::class)
    fun onImportDuplicateClicked() {
        val userId = SessionManager.currentUserId ?: return
        val currentRecipe = recipe.value ?: return

        if (isOwner.value) return

        viewModelScope.launch {
            val currentUser = userRepository.getUserById(userId) ?: return@launch

            val newRecipe = currentRecipe.copy(
                id = Uuid.random().toString(),
                author = RecipeAuthor(
                    userId = currentUser.id,
                    firstName = currentUser.firstName,
                    lastName = currentUser.lastName,
                    profilePicUrl = currentUser.profilePicUrl
                ),
                originalAuthor = currentRecipe.author,
                lastTips = emptyList(),
                lastReviews = emptyList(),
                numStars = 0.0,
                numReviews = 0
            )

            recipeRepository.addRecipe(newRecipe)
            _duplicatedRecipe.value = newRecipe
        }
    }

    fun clearDuplicatedRecipe() {
        _duplicatedRecipe.value = null
    }

    companion object {
        fun provideFactory(
            recipeId: String,
            recipeRepository: RecipeRepository,
            userRepository: UserRepository
        ) = viewModelFactory {
            initializer {
                RecipeDetailsVM(
                    recipeId = recipeId,
                    recipeRepository,
                    userRepository
                )
            }
        }
    }
}
