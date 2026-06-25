package com.example.letmecook.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.letmecook.LetMeCookApplication
import com.example.letmecook.data.AppState
import com.example.letmecook.data.recipe.Recipe
import com.example.letmecook.data.review.MyReviewEntry
import com.example.letmecook.data.review.Review
import com.example.letmecook.domain.AuthRepository
import com.example.letmecook.domain.RecipeRepository
import com.example.letmecook.domain.ReviewRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn

class UserReviewsVM(
    private val recipeRepository: RecipeRepository,
    private val reviewRepository: ReviewRepository,
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _recipesResult: StateFlow<Result<List<Recipe>>> =
        recipeRepository.getAllRecipes().stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = Result.success(emptyList())
        )

    @OptIn(ExperimentalCoroutinesApi::class)
    private val _reviewsResult: StateFlow<Result<List<Review>>> =
        authRepository.authState.flatMapLatest { authState ->
            val userId = authState.userId
            if (userId != null) {
                reviewRepository.getReviewsByUserId(userId)
            } else {
                flowOf(Result.success(emptyList()))
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = Result.success(emptyList())
        )

    val state: StateFlow<AppState> =
        combine(_recipesResult, _reviewsResult) { recipesResult, reviewsResult ->
            when {
                recipesResult.isFailure || reviewsResult.isFailure -> AppState.Error("Error loading reviews")
                else -> AppState.Success
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = AppState.Loading
        )

    val myReviews: StateFlow<List<MyReviewEntry>> = combine(
        _recipesResult, _reviewsResult
    ) { recResult, revResult ->
        val recipes = recResult.getOrDefault(emptyList())
        val reviewsList = revResult.getOrDefault(emptyList())

        reviewsList.map { review ->
            val recipe = recipes.find { it.id == review.recipeId }

            MyReviewEntry(
                review = review,
                recipeTitle = recipe?.title ?: "Unknown Recipe",
                recipeAuthorName = recipe?.author?.firstName ?: "Unknown"
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = (this[APPLICATION_KEY] as LetMeCookApplication)
                val recipeRepository = application.container.recipeRepository
                val reviewRepository = application.container.reviewRepository
                val authRepository = application.container.authRepository
                UserReviewsVM(
                    recipeRepository = recipeRepository,
                    authRepository = authRepository,
                    reviewRepository = reviewRepository
                )
            }
        }
    }
}
