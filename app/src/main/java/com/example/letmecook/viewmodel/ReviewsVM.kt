package com.example.letmecook.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.letmecook.SessionManager
import com.example.letmecook.data.review.Review
import com.example.letmecook.data.review.ReviewForm
import com.example.letmecook.domain.RecipeRepository
import com.example.letmecook.domain.ReviewRepository
import com.example.letmecook.domain.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.uuid.ExperimentalUuidApi
import kotlinx.coroutines.flow.map
@OptIn(ExperimentalUuidApi::class)
class ReviewsVM(
    private val recipeId: String,
    private val reviewRepository: ReviewRepository,
    private val userRepository: UserRepository,
    private val recipeRepository: RecipeRepository
) : ViewModel() {
    val reviews: StateFlow<List<Review>> = reviewRepository.getReviewsByRecipeId(recipeId)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _reviewForm = MutableStateFlow(ReviewForm())
    val reviewForm: StateFlow<ReviewForm> = _reviewForm.asStateFlow()

    val userHasReviewed: StateFlow<Boolean> = reviews.map { list ->
        list.any { it.userId == SessionManager.currentUserId }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)
    fun onShowReviewForm(show: Boolean) {
        if (SessionManager.currentUserId == null) return
        _reviewForm.update { it.copy(isVisible = show) }
    }

    fun onRatingChanged(rating: Int) {
        _reviewForm.update { it.copy(rating = rating, ratingError = null) }
    }

    fun onCommentChanged(comment: String) {
        _reviewForm.update { it.copy(comment = comment, commentError = null) }
    }

    fun onImageChanged(image: Uri?) {
        _reviewForm.update { it.copy(imageUrl = image) }
    }

    fun postReview(onSuccess: () -> Unit = {}) {
        val userId = SessionManager.currentUserId ?: return

        if (reviewForm.value.rating == 0) {
            _reviewForm.update { it.copy(ratingError = "Rating is required") }
            return
        }
        if (reviewForm.value.comment.isBlank()) {
            _reviewForm.update { it.copy(commentError = "Comment is required") }
            return
        }

        viewModelScope.launch {
            _reviewForm.update { it.copy(isSubmitting = true) }

            val currentUser = userRepository.getUserById(userId)
            val currentRecipe = recipeRepository.getRecipeById(recipeId) ?: return@launch

            val newReview = Review(
                recipeId = recipeId,
                userId = userId,
                userName = currentUser?.nickname ?: "",
                firstName = currentUser?.firstName ?: "",
                lastName = currentUser?.lastName ?: "",
                userAvatar = currentUser?.profilePicUrl ?: "",
                rating = _reviewForm.value.rating,
                comment = _reviewForm.value.comment,
                imageUrl = _reviewForm.value.imageUrl?.toString() ?: "",
                createdAt = System.currentTimeMillis()
            )

            reviewRepository.addReview(newReview)

            val updatedRecipe = currentRecipe.copy(
                lastReviews = (listOf(newReview) + currentRecipe.lastReviews).take(5),
                numReviews = currentRecipe.numReviews + 1,
                numStars = currentRecipe.numStars + newReview.rating
            )

            recipeRepository.updateRecipe(updatedRecipe)

            _reviewForm.value = ReviewForm() // reset form

            onSuccess()
        }
    }

    companion object {
        fun provideFactory(
            recipeId: String,
            recipeRepository: RecipeRepository,
            userRepository: UserRepository,
            reviewRepository: ReviewRepository,
        ) = viewModelFactory {
            initializer {
                ReviewsVM(
                    recipeId = recipeId,
                    reviewRepository = reviewRepository,
                    userRepository = userRepository,
                    recipeRepository = recipeRepository
                )
            }
        }
    }
}
