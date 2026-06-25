package com.example.letmecook.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.letmecook.data.review.Review
import com.example.letmecook.domain.ReviewRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlin.uuid.ExperimentalUuidApi

@OptIn(ExperimentalUuidApi::class)
class AllReviewsVM(
    reviewRepository: ReviewRepository,
    recipeId: String
) : ViewModel() {

    val reviews: StateFlow<List<Review>> = reviewRepository.getReviewsByRecipeId(recipeId)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun addReview() {
        //TODO: add review to db
    }

    companion object {
        fun provideFactory(
            reviewRepository: ReviewRepository,
            recipeId: String
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return AllReviewsVM(reviewRepository, recipeId) as T
            }
        }
    }
}
