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
import com.example.letmecook.data.recipe.Recipe
import com.example.letmecook.data.tip.Tip
import com.example.letmecook.data.tip.TipForm
import com.example.letmecook.data.tip.utils.validateTip
import com.example.letmecook.domain.AuthRepository
import com.example.letmecook.domain.NotificationRepository
import com.example.letmecook.domain.RecipeRepository
import com.example.letmecook.domain.TipsRepository
import com.example.letmecook.domain.UserRepository
import com.example.letmecook.navigation.RecipeGraph
import com.example.letmecook.utilities.UiEvent
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.uuid.ExperimentalUuidApi

@OptIn(ExperimentalUuidApi::class)
class TipsVM(
    private val tipsRepository: TipsRepository,
    private val userRepository: UserRepository,
    private val authRepository: AuthRepository,
    private val recipeRepository: RecipeRepository,
    private val notificationsRepository: NotificationRepository,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val profileRoute = savedStateHandle.toRoute<RecipeGraph>()
    private val recipeId = profileRoute.recipeId

    private val _uiEvents = MutableSharedFlow<UiEvent>()
    val uiEvents: SharedFlow<UiEvent> = _uiEvents.asSharedFlow()

    private val _tipsResult: StateFlow<Result<List<Tip>>> =
        tipsRepository.getTipsByRecipeId(recipeId).stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = Result.success(emptyList())
        )

    private val _recipeResult: StateFlow<Result<Recipe?>> =
        recipeRepository.getRecipeFlow(recipeId).stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = Result.success(null)
        )

    val state: StateFlow<AppState> = combine(_tipsResult, _recipeResult) { tipsRes, recipeRes ->
        when {
            tipsRes.isFailure || recipeRes.isFailure -> AppState.Error("Error loading tips")
            else -> AppState.Success
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = AppState.Loading
    )

    val currentUserState: StateFlow<AuthState> = authRepository.authState
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = AuthState.Loading
        )

    val tips: StateFlow<List<Tip>> = _tipsResult.map { result ->
        result.getOrDefault(emptyList()).sortedByDescending { it.createdAt }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    private val _tipForm = MutableStateFlow(TipForm())
    val tipForm: StateFlow<TipForm> = _tipForm.asStateFlow()

    fun onShowTipForm(show: Boolean) {
        _tipForm.update { it.copy(isVisible = show) }
    }

    fun onContentChanged(comment: String) {
        _tipForm.update { it.copy(content = comment, contentError = null) }
    }

    fun postTip() {
        val userId = authRepository.currentUserId ?: return

        val validation = validateTip(Tip(content = _tipForm.value.content))
        if (!validation.isValid) {
            _tipForm.update { it.copy(contentError = validation.contentError) }
            return
        }

        viewModelScope.launch {
            _tipForm.update { it.copy(isSubmitting = true) }

            val currentUser = userRepository.getUserById(userId).getOrNull()
            val currentRecipeResult = recipeRepository.getRecipeById(recipeId)
            val currentRecipe = currentRecipeResult.getOrNull()

            if (currentRecipe == null) {
                val errorMsg = "Recipe not found or error loading recipe: ${currentRecipeResult.exceptionOrNull()?.message}"
                _tipForm.update { it.copy(isSubmitting = false, contentError = errorMsg) }
                return@launch
            }

            val newTip = Tip(
                recipeId = recipeId,
                userId = userId,
                userName = currentUser?.nickname ?: "",
                firstName = currentUser?.firstName ?: "",
                lastName = currentUser?.lastName ?: "",
                userAvatar = currentUser?.profilePicUrl ?: "",
                content = _tipForm.value.content,
                createdAt = System.currentTimeMillis()
            )

            val result = tipsRepository.addTip(newTip)
            result.onSuccess {
                val updatedTips = (listOf(newTip) + currentRecipe.lastTips).take(5)
                
                recipeRepository.updateRecipeTips(recipeId, updatedTips).onSuccess {
                    notificationsRepository.addTipNotification(newTip, currentRecipe.author.userId)
                    _tipForm.value = TipForm()
                    _uiEvents.emit(UiEvent.ShowSnackbarSuccess("Tip posted successfully"))
                }.onFailure { error ->
                    _tipForm.update { it.copy(isSubmitting = false) }
                    _uiEvents.emit(UiEvent.ShowSnackbarError(error.message ?: "Error updating recipe preview"))
                }
            }.onFailure { error ->
                _tipForm.update { it.copy(isSubmitting = false) }
                _uiEvents.emit(UiEvent.ShowSnackbarError(error.message ?: "Error posting tip"))
            }

        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = (this[APPLICATION_KEY] as LetMeCookApplication)
                val recipeRepository = application.container.recipeRepository
                val userRepository = application.container.userRepository
                val tipsRepository = application.container.tipsRepository
                val authRepository = application.container.authRepository
                val notificationRepository = application.container.notificationRepository
                val savedStateHandle = createSavedStateHandle()
                TipsVM(recipeRepository = recipeRepository, authRepository = authRepository, userRepository = userRepository, tipsRepository = tipsRepository, notificationsRepository = notificationRepository, savedStateHandle = savedStateHandle)
            }
        }
    }
}
