package com.example.letmecook.navigation

import android.net.Uri
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import com.example.letmecook.ui.screens.AllReviewsScreen
import com.example.letmecook.ui.screens.AllTipsScreen
import com.example.letmecook.ui.screens.RecipeDetailsScreen
import com.example.letmecook.viewmodel.ReviewsVM
import com.example.letmecook.viewmodel.TipsVM
import com.example.letmecook.viewmodel.RecipeDetailsVM
import androidx.core.net.toUri

fun NavGraphBuilder.recipeGraph(
    navActions: AppNavigationActions,
    onOpenGallery: ((Uri) -> Unit) -> Unit,
    onShowSnackbar: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    navigation<RecipeGraph>(startDestination = RecipeDetailsRoute) {
        composable<RecipeDetailsRoute> { backStackEntry ->
            val parentEntry = remember(backStackEntry) {
                navActions.navController.getBackStackEntry<RecipeGraph>()
            }

            val detailsVM: RecipeDetailsVM = viewModel(
                viewModelStoreOwner = parentEntry,
                factory = RecipeDetailsVM.Factory
            )

            val allTipsVM: TipsVM = viewModel(
                viewModelStoreOwner = parentEntry,
                factory = TipsVM.Factory
            )

            val allReviewsVM : ReviewsVM = viewModel(
                viewModelStoreOwner = parentEntry,
                factory = ReviewsVM.Factory
            )

            val cameraPhotoUri = backStackEntry.savedStateHandle.get<String>("photoUri")
            LaunchedEffect(cameraPhotoUri) {
                cameraPhotoUri?.let {
                    allReviewsVM.onImageChanged(it.toUri())
                    backStackEntry.savedStateHandle.remove<String>("photoUri")
                }
            }

            RecipeDetailsScreen(
                modifier = modifier,
                detailsVM = detailsVM,
                reviewsVM = allReviewsVM,
                tipsVM = allTipsVM,
                onUserClick = {userId ->
                    if(userId.isNotBlank()) {
                        navActions.goTo(UserProfileGraph(userId))
                    }
                },
                onShowOriginalAuthor = { originalAuthorId ->
                    if (originalAuthorId.isNotBlank()) {
                        navActions.goTo(UserProfileGraph(originalAuthorId))
                    }
                },
                onViewAllTipsClick = { navActions.goTo(RecipeTipsRoute) },
                onViewAllReviewsClick = { navActions.goTo(RecipeReviewsRoute) },
                onGalleryClick = {
                    onOpenGallery { uri ->
                        allReviewsVM.onImageChanged(uri)
                    }
                },
                onCameraClick = { navActions.goTo(CameraRoute) },
                onImportDuplicateClick = { recipeId ->
                    navActions.goDuplicateRecipe(recipeId)
                },
                onShowSnackbar = onShowSnackbar,
                onBack = { navActions.goBack() }
            )
        }

        composable<RecipeTipsRoute> { backStackEntry ->
            val parentEntry = remember(backStackEntry) {
                navActions.navController.getBackStackEntry<RecipeGraph>()
            }

            val allTipsVM: TipsVM = viewModel(
                viewModelStoreOwner = parentEntry,
                factory = TipsVM.Factory
            )

            AllTipsScreen(
                viewModel = allTipsVM,
                onUserClick = { userId ->
                    navActions.goTo(UserProfileGraph(userId))
                },
                onShowSnackbar = onShowSnackbar,
                modifier = modifier
            )
        }

        composable<RecipeReviewsRoute> { backStackEntry ->
            val parentEntry = remember(backStackEntry) {
                navActions.navController.getBackStackEntry<RecipeGraph>()
            }

            val allReviewsVM: ReviewsVM = viewModel(
                viewModelStoreOwner = parentEntry,
                factory = ReviewsVM.Factory
            )

            val detailsVM: RecipeDetailsVM = viewModel(
                viewModelStoreOwner = parentEntry,
                factory = RecipeDetailsVM.Factory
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
                    navActions.goTo(UserProfileGraph(userId))
                },
                onGalleryClick = {
                    onOpenGallery { uri ->
                        allReviewsVM.onImageChanged(uri)
                    }
                },
                onCameraClick = { navActions.goTo(CameraRoute) },
                onShowSnackbar = onShowSnackbar,
                modifier = modifier
            )
        }
    }
}
