package com.example.letmecook.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.letmecook.SessionManager
import com.example.letmecook.data.recipe.Recipe
import com.example.letmecook.data.recipe.RecipeAuthor
import com.example.letmecook.domain.RecipeRepository
import com.example.letmecook.domain.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

class RecipeDetailsVM(
    private val recipeRepository: RecipeRepository,
    private val userRepository: UserRepository,
    initialRecipe: Recipe
) : ViewModel() {

    private val _recipe = MutableStateFlow(initialRecipe)
    val recipe: StateFlow<Recipe> = _recipe.asStateFlow()

    private val _isLiked = MutableStateFlow(false)
    val isLiked: StateFlow<Boolean> = _isLiked.asStateFlow()

    private val _isCompleted = MutableStateFlow(false)
    val isCompleted: StateFlow<Boolean> = _isCompleted.asStateFlow()

    private val _duplicatedRecipe = MutableStateFlow<Recipe?>(null)
    val duplicatedRecipe: StateFlow<Recipe?> = _duplicatedRecipe.asStateFlow()

    val isOwner: Boolean
        get() = _recipe.value.author.userId == SessionManager.CURRENT_LOGGED_IN_USER_ID

    fun onLikeClicked() {
        //TODO: implement
    }

    fun onShareClicked() {
        //TODO: implement
    }

    fun onCompletedClicked() {
        //TODO: implement
    }

    @OptIn(ExperimentalUuidApi::class)
    fun onImportDuplicateClicked() {
        val currentRecipe = _recipe.value

        if (isOwner) return

        viewModelScope.launch {
            val currentUser = userRepository.getUserById(SessionManager.CURRENT_LOGGED_IN_USER_ID)

            val newRecipe = currentRecipe.copy(
                id = Uuid.random().toString(),
                author = RecipeAuthor(
                    userId = currentUser!!.id,
                    firstName = currentUser.firstName,
                    lastName = currentUser.lastName,
                    profilePicUrl = currentUser.profilePicUrl
                ),
                originalAuthor = currentRecipe.author,
                lastTips = emptyList(),
                lastReviews = emptyList()
            )

            recipeRepository.addRecipe(newRecipe)
            _duplicatedRecipe.value = newRecipe
        }
    }

    fun onServingsChanged(newServings: Int) {
        //TODO: implement
    }


    fun onAddTipClicked() {
        //TODO: implement
    }

    fun onViewMoreTipsClicked() {
        //TODO: implement
    }

    fun onAddReviewClicked() {
        //TODO: implement
    }

    fun onViewAllReviewsClicked() {
        //TODO: implement
    }

    companion object {
        fun provideFactory(
            recipeRepository: RecipeRepository,
            userRepository: UserRepository,
            recipe: Recipe
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return RecipeDetailsVM(recipeRepository, userRepository, recipe) as T
            }
        }
    }
}
