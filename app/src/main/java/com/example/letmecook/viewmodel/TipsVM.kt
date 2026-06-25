package com.example.letmecook.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.letmecook.SessionManager
import com.example.letmecook.data.tip.Tip
import com.example.letmecook.data.tip.TipForm
import com.example.letmecook.domain.RecipeRepository
import com.example.letmecook.domain.TipsRepository
import com.example.letmecook.domain.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.collections.plus
import kotlin.collections.take
import kotlin.uuid.ExperimentalUuidApi

@OptIn(ExperimentalUuidApi::class)
class TipsVM(
    private val recipeId: String,
    private val tipsRepository: TipsRepository,
    private val userRepository: UserRepository,
    private val recipeRepository: RecipeRepository
) : ViewModel() {
    val tips: StateFlow<List<Tip>> = tipsRepository.getTipsByRecipeId(recipeId)
        .map { list -> list.sortedByDescending { it.createdAt } }
        .stateIn(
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

    fun postTip(onSuccess: () -> Unit) {
        val userId = SessionManager.currentUserId ?: return
        if (tipForm.value.content.isBlank()) {
            _tipForm.update { it.copy(contentError = "Content is required") }
            return
        }

        viewModelScope.launch {
            _tipForm.update { it.copy(isSubmitting = true) }

            val currentUser = userRepository.getUserById(userId)
            val currentRecipe = recipeRepository.getRecipeById(recipeId) ?: return@launch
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

            tipsRepository.addTip(newTip)

            val updatedRecipe = currentRecipe.copy(
                lastTips = (listOf(newTip) + currentRecipe.lastTips).take(5)
            )

            recipeRepository.updateRecipe(updatedRecipe)
            onSuccess()
            _tipForm.value = TipForm() // reset form
        }
    }

    companion object {
        fun provideFactory(
            recipeId: String,
            tipsRepository: TipsRepository,
            userRepository: UserRepository,
            recipeRepository: RecipeRepository
        ) = viewModelFactory {
            initializer {
                TipsVM(
                    recipeId = recipeId,
                    tipsRepository = tipsRepository,
                    userRepository = userRepository,
                    recipeRepository = recipeRepository
                )
            }
        }
    }
}
