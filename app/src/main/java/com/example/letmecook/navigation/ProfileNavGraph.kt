package com.example.letmecook.navigation

import android.net.Uri
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import com.example.letmecook.domain.AuthRepository
import com.example.letmecook.ui.screens.ChangePasswordScreen
import com.example.letmecook.ui.screens.CompletedScreen
import com.example.letmecook.ui.screens.EditProfileScreen
import com.example.letmecook.ui.screens.FavouritesScreen
import com.example.letmecook.ui.screens.MyReviewsScreen
import com.example.letmecook.ui.screens.UserProfileScreen
import com.example.letmecook.viewmodel.AuthVM
import com.example.letmecook.viewmodel.EditUserProfileVM
import com.example.letmecook.viewmodel.UserCompletedVM
import com.example.letmecook.viewmodel.UserFavouritesVM
import com.example.letmecook.viewmodel.UserProfileVM
import com.example.letmecook.viewmodel.UserReviewsVM
import kotlinx.coroutines.launch

fun NavGraphBuilder.profileGraph(
    navActions: AppNavigationActions,
    authRepository: AuthRepository,
    onShowSnackbar: (String, String) -> Unit,
    openGallery: ((Uri) -> Unit) -> Unit,
    modifier: Modifier = Modifier,
) {
    navigation<ProfileTabGraph>(startDestination = ProfileRoute) {
        profileDestinations(navActions, authRepository, onShowSnackbar, openGallery, modifier)
    }
}

fun NavGraphBuilder.userProfileGraph(
    navActions: AppNavigationActions,
    authRepository: AuthRepository,
    onShowSnackbar: (String, String) -> Unit,
    openGallery: ((Uri) -> Unit) -> Unit,
    modifier: Modifier = Modifier,
) {
    navigation<UserProfileGraph>(startDestination = ProfileRoute) {
        profileDestinations(navActions, authRepository, onShowSnackbar, openGallery, modifier)
    }
}

private fun NavGraphBuilder.profileDestinations(
    navActions: AppNavigationActions,
    authRepository: AuthRepository,
    onShowSnackbar: (String, String) -> Unit,
    openGallery: ((Uri) -> Unit) -> Unit,
    modifier: Modifier = Modifier,
) {
    composable<ProfileRoute> {
        val userProfileVM: UserProfileVM = viewModel(
            factory = UserProfileVM.Factory
        )
        val scope = rememberCoroutineScope()

        UserProfileScreen(
            userViewModel = userProfileVM,
            onRecipeClick = { recipe ->
                navActions.goViewRecipe(recipe.id, recipe.author.userId)
            },
            onFavouritesClick = {
                navActions.goTo(FavouritesRoute)
            },
            onCompletedClick = {
                navActions.goTo(CompletedRoute)
            },
            onAddNewRecipeClick = {
                navActions.goTo(CreateRecipeRoute)
            },
            onLoginClick = {
                scope.launch {
                    authRepository.logOut()
                }
            },
            onShowSnackbar = onShowSnackbar,
            onBack = { navActions.goBack() },
            modifier = modifier
        )
    }

    composable<EditProfileRoute> { backStackEntry ->
        val userProfileVM: EditUserProfileVM = viewModel(
            factory = EditUserProfileVM.Factory
        )

        val cameraPhotoUri = backStackEntry.savedStateHandle.get<String>("photoUri")
        LaunchedEffect(cameraPhotoUri) {
            cameraPhotoUri?.let {
                userProfileVM.updatePhoto(it)
                backStackEntry.savedStateHandle.remove<String>("photoUri")
            }
        }

        EditProfileScreen(
            vm = userProfileVM,
            onGalleryClick = {
                openGallery { uri ->
                    userProfileVM.updatePhoto(uri.toString())
                }
            },
            onCameraClick = { navActions.goTo(CameraRoute) },
            onShowSnackbar = onShowSnackbar,
            onBack = { navActions.goBack() },
            modifier = modifier
        )
    }

    composable<FavouritesRoute> { backStackEntry ->
        val favouritesVM: UserFavouritesVM = viewModel(
            factory = UserFavouritesVM.Factory
        )
        val favoriteRecipes by favouritesVM.favoriteRecipes.collectAsStateWithLifecycle()

        FavouritesScreen(
            favouriteRecipes = favoriteRecipes,
            onRecipeClick = { recipe ->
                navActions.goViewRecipe(recipe.id, recipe.author.userId)
            },
            modifier = modifier
        )
    }

    composable<CompletedRoute> { backStackEntry ->
        val completedVM: UserCompletedVM = viewModel(
            factory = UserCompletedVM.Factory
        )
        val completedRecipes by completedVM.completedRecipes.collectAsStateWithLifecycle()

        CompletedScreen(
            completedRecipes = completedRecipes,
            onRecipeClick = { recipe ->
                navActions.goViewRecipe(recipe.id, recipe.author.userId)
            },
            modifier = modifier
        )
    }

    composable<MyReviewsRoute> {
        val reviewsVM: UserReviewsVM = viewModel(
            factory = UserReviewsVM.Factory
        )
        val myReviews by reviewsVM.myReviews.collectAsStateWithLifecycle()

        MyReviewsScreen(
            reviews = myReviews,
            onUserClick = { userId ->
                navActions.goTo(UserProfileGraph(userId))
            },
            modifier = modifier,
        )
    }

    composable<ChangePasswordRoute> {
        val authVM: AuthVM = viewModel(
            factory = AuthVM.Factory
        )
        ChangePasswordScreen(
            vm = authVM,
            onShowSnackbar = onShowSnackbar,
            onBack = { navActions.goBack() },
            modifier = modifier
        )
    }
}
