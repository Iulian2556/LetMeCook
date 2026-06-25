package com.example.letmecook.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.letmecook.LetMeCookApplication
import com.example.letmecook.data.AppState
import com.example.letmecook.data.recipe.CompactRecipe
import com.example.letmecook.data.user.User
import com.example.letmecook.domain.AuthRepository
import com.example.letmecook.domain.UserRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class UserCompletedVM(
    private val userRepository: UserRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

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

    val state: StateFlow<AppState> = _userResult.map { result ->
        when {
            result.isFailure -> AppState.Error("Error loading completed recipes")
            else -> AppState.Success
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = AppState.Loading
    )

    /**
     * Completed recipes of the current user
     */
    val completedRecipes: StateFlow<List<CompactRecipe>> = _userResult
        .map { result ->
            result.getOrNull()?.completedRecipes ?: emptyList()
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = (this[APPLICATION_KEY] as LetMeCookApplication)
                val userRepository = application.container.userRepository
                val authRepository = application.container.authRepository
                UserCompletedVM(authRepository = authRepository, userRepository = userRepository)
            }
        }
    }
}
