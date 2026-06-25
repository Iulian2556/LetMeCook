package com.example.letmecook.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.letmecook.data.tip.Tip
import com.example.letmecook.domain.TipsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlin.uuid.ExperimentalUuidApi

@OptIn(ExperimentalUuidApi::class)
class AllTipsVM(
    private val tipsRepository: TipsRepository,
    private val recipeId: String
) : ViewModel() {

    val tips: StateFlow<List<Tip>> = tipsRepository.getTipsByRecipeId(recipeId)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun addTip() {
        //TODO: add tip to db
    }

    companion object {
        fun provideFactory(
            tipsRepository: TipsRepository,
            recipeId: String
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return AllTipsVM(tipsRepository, recipeId) as T
            }
        }
    }
}