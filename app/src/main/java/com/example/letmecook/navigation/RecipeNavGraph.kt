package com.example.letmecook.navigation

import android.net.Uri
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import androidx.navigation.toRoute
import com.example.letmecook.domain.RecipeRepository
import com.example.letmecook.domain.ReviewRepository
import com.example.letmecook.domain.TipsRepository
import com.example.letmecook.domain.UserRepository
import com.example.letmecook.ui.screens.AllReviewsScreen
import com.example.letmecook.ui.screens.AllTipsScreen
import com.example.letmecook.ui.screens.RecipeDetailsScreen
import com.example.letmecook.viewmodel.ReviewsVM
import com.example.letmecook.viewmodel.TipsVM
import com.example.letmecook.viewmodel.RecipeDetailsVM
import androidx.core.net.toUri

fun NavGraphBuilder.recipeGraph(
    navActions: AppNavigationActions,
    recipeRepository: RecipeRepository,
    reviewsRepository: ReviewRepository,
    tipsRepository: TipsRepository,
    userRepository: UserRepository,
    onOpenGallery: ((Uri) -> Unit) -> Unit,
    onShowSnackbar: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    navigation<RecipeGraph>(startDestination = RecipeDetailsRoute) {
        composable<RecipeDetailsRoute> { backStackEntry ->
            val parentEntry = remember(backStackEntry) {
                navActions.navController.getBackStackEntry<RecipeGraph>()
            }
            val recipeData = parentEntry.toRoute<RecipeGraph>()
            val recipeId = recipeData.recipeId

            val detailsVM: RecipeDetailsVM = viewModel(
                factory = RecipeDetailsVM.provideFactory(
                    recipeId,
                    recipeRepository,
                    userRepository
                )
            )

            val allTipsVM: TipsVM = viewModel(
                viewModelStoreOwner = parentEntry,
                factory = TipsVM.provideFactory(
                    recipeId = recipeId,
                    tipsRepository = tipsRepository,
                    userRepository = userRepository,
                    recipeRepository = recipeRepository
                )
            )

            val allReviewsVM : ReviewsVM = viewModel(
                viewModelStoreOwner = parentEntry,
                factory = ReviewsVM.provideFactory(
                    recipeId = recipeId,
                    recipeRepository,
                    userRepository,
                    reviewsRepository
                )
            )

            val recipe by detailsVM.recipe.collectAsStateWithLifecycle()
            val duplicatedRecipe by detailsVM.duplicatedRecipe.collectAsStateWithLifecycle()
            val isLiked by detailsVM.isLiked.collectAsStateWithLifecycle()
            val isCompleted by detailsVM.isCompleted.collectAsStateWithLifecycle()
            val reviewForm by allReviewsVM.reviewForm.collectAsState()
            val tipForm by allTipsVM.tipForm.collectAsState()
            val isOwner by detailsVM.isOwner.collectAsStateWithLifecycle()
            val userHasReviewed by allReviewsVM.userHasReviewed.collectAsStateWithLifecycle()

            val cameraPhotoUri = backStackEntry.savedStateHandle.get<String>("photoUri")
            LaunchedEffect(cameraPhotoUri) {
                cameraPhotoUri?.let {
                    allReviewsVM.onImageChanged(it.toUri())
                    backStackEntry.savedStateHandle.remove<String>("photoUri")
                }
            }

            LaunchedEffect(duplicatedRecipe) {
                duplicatedRecipe?.let {
                    navActions.goEditRecipe(it.id)
                    detailsVM.clearDuplicatedRecipe()
                }
            }

            if (recipe != null) {
                RecipeDetailsScreen(
                    recipe = recipe!!,
                    reviewForm = reviewForm,
                    tipForm = tipForm,
                    tipsViewModel = allTipsVM,
                    userHasReviewed = userHasReviewed,
                    isLiked = isLiked,
                    isCompleted = isCompleted,
                    onLikeClick = { detailsVM.onLikeClicked() },
                    onCompletedClick = { detailsVM.onCompletedClicked() },
                    onImportDuplicateClick = { detailsVM.onImportDuplicateClicked() },
                    onUserClick = {userId ->
                        if(userId.isNotBlank()) {
                            navActions.goTo(ProfileGraph(userId))
                        }
                    },
                    onShowOriginalAuthor = {
                        recipe?.originalAuthor?.userId?.let { userId ->
                            navActions.goTo(ProfileGraph(userId))
                        }
                    },
                    onViewAllTipsClick = { navActions.goTo(RecipeTipsRoute) },
                    onViewAllReviewsClick = { navActions.goTo(RecipeReviewsRoute) },
                    isOwner = isOwner,
                    onShowReviewForm = { allReviewsVM.onShowReviewForm(it) },
                    onRatingChange = { allReviewsVM.onRatingChanged(it) },
                    onCommentChange = { allReviewsVM.onCommentChanged(it) },
                    onImageChange = { allReviewsVM.onImageChanged(it) },
                    onPostReview = {
                        allReviewsVM.postReview(onSuccess = {
                            onShowSnackbar("Review posted successfully!", "1")
                        })
                    },
                    onPostTip = {
                        allTipsVM.postTip(onSuccess = {
                            onShowSnackbar("Tip added successfully!", "1")
                        })
                    },
                    onContentChange = { allTipsVM.onContentChanged(it) },
                    onShowTipForm = { allTipsVM.onShowTipForm(it) },
                    onGalleryClick = {
                        onOpenGallery { uri ->
                            allReviewsVM.onImageChanged(uri)
                        }
                    },
                    onCameraClick = { navActions.goTo(CameraRoute) },
                    modifier = modifier,
                )
            }
        }

        composable<RecipeTipsRoute> { backStackEntry ->
            val parentEntry = remember(backStackEntry) {
                navActions.navController.getBackStackEntry<RecipeGraph>()
            }
            val recipeData = parentEntry.toRoute<RecipeGraph>()

            val allTipsVM: TipsVM = viewModel(
                viewModelStoreOwner = parentEntry,
                factory = TipsVM.provideFactory(
                    recipeId = recipeData.recipeId,
                    tipsRepository = tipsRepository,
                    userRepository = userRepository,
                    recipeRepository = recipeRepository
                )
            )

            AllTipsScreen(
                viewModel = allTipsVM,
                onUserClick = { userId ->
                    navActions.goTo(ProfileGraph(userId))
                },
                onPostTipSuccess = {
                    onShowSnackbar("Tip added successfully!", "1")
                },
                modifier = modifier
            )
        }

        composable<RecipeReviewsRoute> { backStackEntry ->
            val parentEntry = remember(backStackEntry) {
                navActions.navController.getBackStackEntry<RecipeGraph>()
            }
            val recipeData = parentEntry.toRoute<RecipeGraph>()

            val allReviewsVM: ReviewsVM = viewModel(
                factory = ReviewsVM.provideFactory(
                    recipeId = recipeData.recipeId,
                    reviewRepository = reviewsRepository,
                    userRepository = userRepository,
                    recipeRepository = recipeRepository
                )
            )

            val detailsVM: RecipeDetailsVM = viewModel(
                viewModelStoreOwner = parentEntry,
                factory = RecipeDetailsVM.provideFactory(
                    recipeData.recipeId,
                    recipeRepository,
                    userRepository
                )
            )
            val cameraPhotoUri = backStackEntry.savedStateHandle.get<String>("photoUri")
            LaunchedEffect(cameraPhotoUri) {
                cameraPhotoUri?.let {
                    allReviewsVM.onImageChanged(it.toUri())
                    backStackEntry.savedStateHandle.remove<String>("photoUri")
                }
            }
            val isOwner by detailsVM.isOwner.collectAsStateWithLifecycle()
            AllReviewsScreen(
                viewModel = allReviewsVM,
                isOwner = isOwner,
                onUserClick = { userId ->
                    navActions.goTo(ProfileGraph(userId))
                },
                onPostReviewSuccess = {
                    onShowSnackbar("Review posted successfully!", "1")
                },
                onGalleryClick = {
                    onOpenGallery { uri ->
                        allReviewsVM.onImageChanged(uri)
                    }
                },
                onCameraClick = { navActions.goTo(CameraRoute) },
                modifier = modifier
            )
        }
    }
}
