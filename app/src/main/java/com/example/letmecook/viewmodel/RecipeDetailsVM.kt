package com.example.letmecook.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.toRoute
import com.example.letmecook.LetMeCookApplication
import com.example.letmecook.data.AppState
import com.example.letmecook.data.auth.AuthState
import com.example.letmecook.data.notification.NotificationAuthor
import com.example.letmecook.data.recipe.Recipe
import com.example.letmecook.data.user.User
import com.example.letmecook.domain.AuthRepository
import com.example.letmecook.domain.NotificationRepository
import com.example.letmecook.domain.RecipeRepository
import com.example.letmecook.domain.UserRepository
import com.example.letmecook.navigation.RecipeGraph
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class RecipeDetailsVM(
    private val recipeRepository: RecipeRepository,
    private val userRepository: UserRepository,
    private val authRepository: AuthRepository,
    private val notificationRepository: NotificationRepository,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val recipeRoute = savedStateHandle.toRoute<RecipeGraph>()
    private val recipeId = recipeRoute.recipeId

    @OptIn(ExperimentalCoroutinesApi::class)
    private val _userResult: StateFlow<Result<User?>> = authRepository.authState
        .flatMapLatest { authState ->
            val userId = authState.userId
            if (userId != null) {
                userRepository.getUserFlow(userId)
            } else {
                flowOf(Result.success(null))
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = Result.success(null)
        )

    val currentUserState: StateFlow<AuthState> = authRepository.authState
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = AuthState.Loading
        )

    private val _recipeResult: StateFlow<Result<Recipe?>> =
        recipeRepository.getRecipeFlow(recipeId).stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = Result.success(null)
        )

    val state: StateFlow<AppState> = combine(_userResult, _recipeResult) { userResult, recipesResult ->
        when {
            recipesResult.isFailure -> AppState.Error("Error loading recipe")
            else -> AppState.Success
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = AppState.Loading
    )

    val recipe: StateFlow<Recipe?> = _recipeResult.map { it.getOrNull() }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    private val _servings = savedStateHandle.getStateFlow<Int?>("servings", null)
    val servings: StateFlow<Int> = combine(recipe, _servings) { rec, manualServings ->
        manualServings ?: rec?.servings ?: 1
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 1)

    fun updateServings(newServings: Int) {
        savedStateHandle["servings"] = newServings
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val isLiked: StateFlow<Boolean> =
        authRepository.authState.flatMapLatest { authState ->
            val userId = authState.userId
            if (userId == null) flowOf(false)
            else userRepository.getUserFlow(userId).map { result ->
                result.getOrNull()?.favoriteRecipes?.any { it.id == recipeId } ?: false
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = false
        )

    @OptIn(ExperimentalCoroutinesApi::class)
    val isCompleted: StateFlow<Boolean> =
        authRepository.authState.flatMapLatest { authState ->
            val userId = authState.userId
            if (userId == null) flowOf(false)
            else userRepository.getUserFlow(userId).map { result ->
                result.getOrNull()?.completedRecipes?.any { it.id == recipeId } ?: false
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = false
        )

    val isOwner: StateFlow<Boolean> = recipe.combine(authRepository.authState) { rec, authState ->
        rec?.author?.userId == authState.userId
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    private val _shareRecipeEvents = MutableSharedFlow<String>()
    val shareRecipeEvents = _shareRecipeEvents.asSharedFlow()

    fun onLikeClicked() {
        val userId = authRepository.currentUserId ?: return
        if (isOwner.value) return

        viewModelScope.launch {
            val user = userRepository.getUserById(userId).getOrNull() ?: return@launch
            val currentRecipe = recipe.value ?: return@launch
            val isCurrentlyLiked = isLiked.value
            val updatedFavorites = if (isCurrentlyLiked) {
                user.favoriteRecipes.filterNot { it.id == currentRecipe.id }
            } else {
                user.favoriteRecipes + currentRecipe.toCompactRecipe()
            }
            userRepository.updateUser(user.copy(favoriteRecipes = updatedFavorites))
                .onSuccess {
                    if (!isCurrentlyLiked) {
                        val notificationAuthor = NotificationAuthor(
                            userId = user.id,
                            firstName = user.firstName,
                            lastName = user.lastName,
                            profilePictureUrl = user.profilePicUrl
                        )
                        notificationRepository.addRecipeToFavoritesNotification(currentRecipe, notificationAuthor)
                    }
                }
                .onFailure { error ->
                    android.util.Log.e("RecipeDetailsVM", "Errore aggiornamento preferiti", error)
                }
        }
    }

    fun onCompletedClicked() {
        val userId = authRepository.currentUserId ?: return
        if (isOwner.value) return

        viewModelScope.launch {
            val user = userRepository.getUserById(userId).getOrNull() ?: return@launch
            val currentRecipe = recipe.value ?: return@launch
            val isCurrentlyCompleted = isCompleted.value

            val updatedCompleted = if (isCurrentlyCompleted) {
                user.completedRecipes.filterNot { it.id == currentRecipe.id }
            } else {
                user.completedRecipes + currentRecipe.toCompactRecipe()
            }

            userRepository.updateUser(user.copy(completedRecipes = updatedCompleted))
                .onFailure { error ->
                    android.util.Log.e("RecipeDetailsVM", "Errore aggiornamento ricette completate", error)
                }
        }
    }

    fun onShareClicked() {
        val currentRecipe = recipe.value ?: return
        val currentServings = servings.value

        viewModelScope.launch {
            _shareRecipeEvents.emit(currentRecipe.toShareText(currentServings))
        }
    }

    private fun Recipe.toShareText(displayServings: Int): String {
        val ingredientsText = ingredients
            .joinToString(separator = "\n") { ingredient ->
                val quantity = ingredient.quantityPerPersonUnit * displayServings

                if (ingredient.unit.isNotBlank()) {
                    "- ${ingredient.name}: $quantity ${ingredient.unit}"
                } else {
                    "- ${ingredient.name}: $quantity"
                }
            }

        val stepsText = steps
            .mapIndexed { index, step ->
                "${index + 1}. $step"
            }
            .joinToString(separator = "\n")

        val difficultyText = when (difficulty) {
            Recipe.DifficultyLevel.EASY.dbValue -> Recipe.DifficultyLevel.EASY.uiLabel
            Recipe.DifficultyLevel.MEDIUM.dbValue -> Recipe.DifficultyLevel.MEDIUM.uiLabel
            Recipe.DifficultyLevel.DIFFICULT.dbValue -> Recipe.DifficultyLevel.DIFFICULT.uiLabel
            else -> "Not specified"
        }

        return buildString {
            appendLine("Check out this recipe on LetMeCook!")
            appendLine()
            appendLine(title)

            if (author.firstName.isNotBlank() || author.lastName.isNotBlank()) {
                appendLine("By ${author.firstName} ${author.lastName}".trim())
            }

            appendLine()
            appendLine("Time: $prepMinTime min")
            appendLine("Servings: $displayServings")
            appendLine("Difficulty: $difficultyText")

            if (description.isNotBlank()) {
                appendLine()
                appendLine(description)
            }

            if (ingredientsText.isNotBlank()) {
                appendLine()
                appendLine("Ingredients:")
                appendLine(ingredientsText)
            }

            if (stepsText.isNotBlank()) {
                appendLine()
                appendLine("Steps:")
                appendLine(stepsText)
            }

            appendLine()
            appendLine("Shared from LetMeCook")
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = (this[APPLICATION_KEY] as LetMeCookApplication)
                val recipeRepository = application.container.recipeRepository
                val userRepository = application.container.userRepository
                val authRepository = application.container.authRepository
                val notificationRepository = application.container.notificationRepository
                val savedStateHandle = createSavedStateHandle()
                RecipeDetailsVM(recipeRepository = recipeRepository, authRepository = authRepository, userRepository = userRepository, notificationRepository = notificationRepository, savedStateHandle = savedStateHandle)
            }
        }
    }
}
