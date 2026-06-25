package com.example.letmecook.viewmodel

import android.net.Uri
import android.util.Log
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
import com.example.letmecook.data.review.Reply
import com.example.letmecook.data.review.ReplyForm
import com.example.letmecook.data.review.Review
import com.example.letmecook.data.review.ReviewForm
import com.example.letmecook.data.review.ReviewSortOrder
import com.example.letmecook.data.review.utils.validateReview
import com.example.letmecook.domain.AuthRepository
import com.example.letmecook.domain.NotificationRepository
import com.example.letmecook.domain.RecipeRepository
import com.example.letmecook.domain.ReviewRepository
import com.example.letmecook.domain.UserRepository
import com.example.letmecook.navigation.RecipeGraph
import com.example.letmecook.utilities.UiEvent
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.uuid.ExperimentalUuidApi

@OptIn(ExperimentalUuidApi::class, ExperimentalCoroutinesApi::class)
class ReviewsVM(
    private val reviewRepository: ReviewRepository,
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

    private val _sortOrder = MutableStateFlow(ReviewSortOrder.NEWEST)
    val sortOrder = _sortOrder.asStateFlow()

    private val _reviewsResult: StateFlow<Result<List<Review>>> =
        reviewRepository.getReviewsByRecipeId(recipeId)
            .flatMapLatest { result ->
                val reviews = result.getOrNull()
                if (reviews.isNullOrEmpty()) {
                    flowOf(result)
                } else {
                    val replyFlows = reviews.map { review ->
                        reviewRepository.getRepliesByReviewId(review.id)
                            .map { it.getOrDefault(emptyList()) }
                    }
                    combine(replyFlows) { repliesList ->
                        Result.success(reviews.mapIndexed { index, review ->
                            review.copy(replies = repliesList[index])
                        })
                    }
                }
            }
            .stateIn(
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

    val state: StateFlow<AppState> = combine(_reviewsResult, _recipeResult) { reviewsRes, recipeRes ->
        when {
            reviewsRes.isFailure || recipeRes.isFailure -> AppState.Error("Error loading reviews")
            else -> AppState.Success
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = AppState.Loading
    )

    val reviews: StateFlow<List<Review>> = combine(_reviewsResult, _sortOrder) { result, sortOrder ->
        val list = result.getOrDefault(emptyList())
        when (sortOrder) {
            ReviewSortOrder.NEWEST -> list.sortedByDescending { it.createdAt }
            ReviewSortOrder.OLDEST -> list.sortedBy { it.createdAt }
            ReviewSortOrder.RATING_HIGH_TO_LOW -> list.sortedByDescending { it.rating }
            ReviewSortOrder.RATING_LOW_TO_HIGH -> list.sortedBy { it.rating }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val currentUserState: StateFlow<AuthState> = authRepository.authState
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = AuthState.Loading
        )

    private val _reviewForm = MutableStateFlow(ReviewForm())
    val reviewForm: StateFlow<ReviewForm> = _reviewForm.asStateFlow()

    private val _replyForm = MutableStateFlow(ReplyForm())
    val replyForm: StateFlow<ReplyForm> = _replyForm.asStateFlow()

    val userHasReviewed: StateFlow<Boolean> = reviews.map { list ->
        list.any { it.userId == authRepository.currentUserId }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    fun updateSortOrder(order: ReviewSortOrder) {
        _sortOrder.value = order
    }

    fun onShowReviewForm(show: Boolean) {
        if (authRepository.currentUserId == null) return
        _reviewForm.value = ReviewForm(isVisible = show)
    }

    fun onShowReplyForm(show: Boolean, reviewId: String? = null) {
        if (authRepository.currentUserId == null) return
        _replyForm.value = ReplyForm(isVisible = show, reviewId = reviewId)
    }

    fun onRatingChanged(rating: Int) {
        _reviewForm.update { it.copy(rating = rating, ratingError = null) }
    }

    fun onCommentChanged(comment: String) {
        _reviewForm.update { it.copy(comment = comment, commentError = null) }
    }

    fun onReplyCommentChanged(comment: String) {
        _replyForm.update { it.copy(comment = comment, commentError = null) }
    }

    fun onImageChanged(image: Uri?) {
        _reviewForm.update { it.copy(imageUrl = image) }
    }

    fun postReply() {
        val userId = authRepository.currentUserId ?: return
        val reviewId = _replyForm.value.reviewId ?: return
        val comment = _replyForm.value.comment

        if (comment.isBlank()) {
            _replyForm.update { it.copy(commentError = "Comment cannot be empty") }
            return
        }

        viewModelScope.launch {
            _replyForm.update { it.copy(isSubmitting = true) }

            val currentUser = userRepository.getUserById(userId).getOrNull()
            val parentReview = reviews.value.find { it.id == reviewId }
            val currentRecipe = recipeRepository.getRecipeById(recipeId).getOrNull()

            if (currentUser == null || parentReview == null || currentRecipe == null) {
                _replyForm.update { it.copy(isSubmitting = false, isVisible = false) }
                _uiEvents.emit(UiEvent.ShowSnackbarError("Unable to post reply. Please try again."))
                return@launch
            }

            val generatedReplyId = kotlin.uuid.Uuid.random().toString()
            val newReply = Reply(
                id = generatedReplyId,
                reviewId = reviewId,
                userId = userId,
                userName = currentUser.nickname,
                firstName = currentUser.firstName,
                lastName = currentUser.lastName,
                userAvatar = currentUser.profilePicUrl,
                comment = comment,
                createdAt = System.currentTimeMillis()
            )

            reviewRepository.addReply(reviewId, newReply).onSuccess {
                notificationsRepository.addReplyNotification(newReply, recipeId, parentReview.userId)

                _replyForm.value = ReplyForm()
                _uiEvents.emit(UiEvent.ShowSnackbarSuccess("Reply posted successfully"))
            }.onFailure {
                _replyForm.update { it.copy(isSubmitting = false, isVisible = false) }
                _uiEvents.emit(UiEvent.ShowSnackbarError("Error posting reply"))
            }
        }
    }

    fun postReview() {
        val userId = authRepository.currentUserId ?: return

        val validation = validateReview(Review(rating = _reviewForm.value.rating, comment = _reviewForm.value.comment))
        if (!validation.isValid) {
            _reviewForm.update {
                it.copy(
                    ratingError = validation.ratingError,
                    commentError = validation.commentError
                )
            }
            return
        }

        viewModelScope.launch {
            _reviewForm.update { it.copy(isSubmitting = true) }

            val currentUser = userRepository.getUserById(userId).getOrNull()
            val currentRecipeResult = recipeRepository.getRecipeById(recipeId)
            val currentRecipe = currentRecipeResult.getOrNull()

            if (currentRecipe == null) {
                _reviewForm.update { it.copy(isSubmitting = false, isVisible = false) }
                _uiEvents.emit(UiEvent.ShowSnackbarError("Recipe not found"))
                return@launch
            }

            val generatedReviewId = kotlin.uuid.Uuid.random().toString()
            var imageUrl = ""
            val localImageUri = _reviewForm.value.imageUrl
            if (localImageUri != null) {
                reviewRepository.uploadReviewImage(generatedReviewId, localImageUri.toString()).onSuccess { downloadUrl ->
                    imageUrl = downloadUrl
                }.onFailure {
                    _reviewForm.update { it.copy(isSubmitting = false, isVisible = false) }
                    _uiEvents.emit(UiEvent.ShowSnackbarError("Failed to upload review image"))
                    return@launch
                }
            }

            val newReview = Review(
                id = generatedReviewId,
                recipeId = recipeId,
                userId = userId,
                userName = currentUser?.nickname ?: "",
                firstName = currentUser?.firstName ?: "",
                lastName = currentUser?.lastName ?: "",
                userAvatar = currentUser?.profilePicUrl ?: "",
                rating = _reviewForm.value.rating,
                comment = _reviewForm.value.comment,
                imageUrl = imageUrl,
                createdAt = System.currentTimeMillis()
            )

            reviewRepository.addReview(newReview).onSuccess {
                val newNumReviews = currentRecipe.numReviews + 1
                val newNumStars = currentRecipe.numStars + newReview.rating

                recipeRepository.updateRecipeReviews(recipeId, newNumStars, newNumReviews).onSuccess {
                    notificationsRepository.addReviewNotification(newReview, currentRecipe.author.userId)
                    _reviewForm.value = ReviewForm()
                    _uiEvents.emit(UiEvent.ShowSnackbarSuccess("Review posted successfully"))
                }.onFailure {
                    _reviewForm.update { it.copy(isSubmitting = false, isVisible = false) }
                    _uiEvents.emit(UiEvent.ShowSnackbarError("Review saved, but recipe stats not updated"))
                }
            }.onFailure { error ->
                _reviewForm.update { it.copy(isSubmitting = false, isVisible = false) }
                _uiEvents.emit(UiEvent.ShowSnackbarError("Error posting review"))
            }
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = (this[APPLICATION_KEY] as LetMeCookApplication)
                val recipeRepository = application.container.recipeRepository
                val userRepository = application.container.userRepository
                val reviewRepository = application.container.reviewRepository
                val authRepository = application.container.authRepository
                val notificationRepository = application.container.notificationRepository
                val savedStateHandle = createSavedStateHandle()
                ReviewsVM(recipeRepository = recipeRepository, authRepository = authRepository, userRepository = userRepository, reviewRepository = reviewRepository, notificationsRepository = notificationRepository, savedStateHandle = savedStateHandle)
            }
        }
    }
}
