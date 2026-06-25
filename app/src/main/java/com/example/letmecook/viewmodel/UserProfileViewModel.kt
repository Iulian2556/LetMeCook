package com.example.letmecook.viewmodel

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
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
import com.example.letmecook.data.CustomException
import com.example.letmecook.data.auth.AuthState
import com.example.letmecook.data.recipe.Recipe
import com.example.letmecook.data.user.User
import com.example.letmecook.domain.AuthRepository
import com.example.letmecook.domain.RecipeRepository
import com.example.letmecook.domain.UserRepository
import com.example.letmecook.navigation.ProfileTabGraph
import com.example.letmecook.utilities.UiEvent
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class UserProfileVM(
    savedStateHandle: SavedStateHandle,
    private val userRepository: UserRepository,
    private val recipeRepository: RecipeRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val profileRoute = savedStateHandle.toRoute< ProfileTabGraph>()
    private val profileId = profileRoute.userId

    private val _uiEvents = MutableSharedFlow<UiEvent>()
    val uiEvents: SharedFlow<UiEvent> = _uiEvents.asSharedFlow()

    val isOwner: StateFlow<Boolean> = authRepository.authState
        .map { state -> state.userId != null && state.userId == profileId }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = false
        )

    val isGuest: StateFlow<Boolean> = authRepository.authState
        .map { state -> state is AuthState.AuthAsGuest }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = false
        )
    @OptIn(ExperimentalCoroutinesApi::class)
    private val _userResult: StateFlow<Result<User?>> = authRepository.authState
        .flatMapLatest { authState ->
            if (profileId == null) {
                flowOf(Result.failure(CustomException("Profile ID is missing")))
            } else if (authState is AuthState.AuthAsGuest && authState.userId == profileId) {
                flowOf(Result.success(null))
            } else {
                userRepository.getUserFlow(profileId)
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = Result.success(null)
        )

    private val _recipesResult: StateFlow<Result<List<Recipe>>> =
        recipeRepository.getRecipesByOwner(profileId).stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = Result.success(emptyList())
        )

    val state: StateFlow<AppState> = combine(
        _userResult,
        _recipesResult,
        isGuest,
        isOwner
    ) { userRes, recRes, guest, owner ->
        when {
            userRes.isFailure || recRes.isFailure -> AppState.Error("Error loading profile")
            userRes.getOrNull() == null && !(guest && owner) -> AppState.Loading
            else -> AppState.Success
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppState.Loading)



    val userProfile: StateFlow<User?> = _userResult.map { it.getOrNull() }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    val allOwnedRecipes: StateFlow<List<Recipe>> =
        _recipesResult.map { it.getOrDefault(emptyList()) }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    var visibleCount by mutableIntStateOf(PAGE_SIZE)

    var showEnlargedPhoto by mutableStateOf(false)

    val canLoadMore: Boolean
        get() = allOwnedRecipes.value.size > visibleCount


    fun loadMoreRecipes() {
        if (canLoadMore) visibleCount += PAGE_SIZE
    }

    fun deleteRecipe(recipeId: String) {
        if (!isOwner.value) return
        viewModelScope.launch {
            recipeRepository.deleteRecipe(recipeId)
                .onSuccess {
                    _uiEvents.emit(UiEvent.ShowSnackbarSuccess("Recipe deleted successfully"))
                }
                .onFailure { error ->
                    _uiEvents.emit(UiEvent.ShowSnackbarError(error.message ?: "Something went wrong deleting the recipe, please try again"))
                }
        }
    }

    companion object {
        const val PAGE_SIZE = 10

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = (this[APPLICATION_KEY] as LetMeCookApplication)
                val recipeRepository = application.container.recipeRepository
                val userRepository = application.container.userRepository
                val authRepository = application.container.authRepository
                val savedStateHandle = createSavedStateHandle()
                UserProfileVM(
                    savedStateHandle = savedStateHandle,
                    recipeRepository = recipeRepository,
                    authRepository = authRepository,
                    userRepository = userRepository
                )
            }
        }
    }
}
