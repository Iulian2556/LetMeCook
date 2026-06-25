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
import com.example.letmecook.domain.CultureRepository
import com.example.letmecook.domain.DietaryRestrictionRepository
import com.example.letmecook.domain.IngredientRepository
import com.example.letmecook.domain.RecipeRepository
import com.example.letmecook.domain.ReviewRepository
import com.example.letmecook.domain.TypeRepository
import com.example.letmecook.domain.UserRepository
import com.example.letmecook.ui.profile.EditUserProfileVM
import com.example.letmecook.ui.profile.UserCompletedVM
import com.example.letmecook.ui.profile.UserFavouritesVM
import com.example.letmecook.ui.profile.UserProfileVM
import com.example.letmecook.ui.profile.UserReviewVM
import com.example.letmecook.ui.screens.ChangePasswordScreen
import com.example.letmecook.ui.screens.CompletedScreen
import com.example.letmecook.ui.screens.EditProfileScreen
import com.example.letmecook.ui.screens.FavouritesScreen
import com.example.letmecook.ui.screens.MyReviewsScreen
import com.example.letmecook.ui.screens.UserProfileScreen

fun NavGraphBuilder.profileGraph(
    navActions: AppNavigationActions,
    userRepository: UserRepository,
    recipeRepository: RecipeRepository,
    ingredientRepository: IngredientRepository,
    reviewRepository: ReviewRepository,
    cultureRepository: CultureRepository,
    typeRepository: TypeRepository,
    dietaryRestrictionRepository: DietaryRestrictionRepository,
    openGallery: ((Uri) -> Unit) -> Unit,
    onTakePhoto: ((Uri) -> Unit) -> Unit,
    modifier: Modifier = Modifier,
) {
    navigation<ProfileGraph>(startDestination = ProfileRoute) {
        composable<ProfileRoute> { backStackEntry ->
            val parentEntry = remember(backStackEntry) {
                navActions.navController.getBackStackEntry<ProfileGraph>()
            }
            val profileData = parentEntry.toRoute<ProfileGraph>()

            val userProfileVM: UserProfileVM = viewModel(
                factory = UserProfileVM.provideFactory(
                    profileId = profileData.userId,
                    userRepository,
                    recipeRepository
                )
            )

            UserProfileScreen(
                userViewModel = userProfileVM,
                onEditRecipeClick = { recipeId ->
                    navActions.goEditRecipe(recipeId)
                },
                onRecipeClick = { recipe ->
                    navActions.goViewRecipe(recipe.id)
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
                    navActions.goTo(LoginRoute)
                },
                onRegisterClick = {
                    navActions.goTo(SignupRoute)
                },
                modifier = modifier
            )
        }

        composable<EditProfileRoute> { backStackEntry ->
            val userProfileVM: EditUserProfileVM = viewModel(
                factory = EditUserProfileVM.provideFactory(
                    userRepository,
                    ingredientRepository,
                    cultureRepository,
                    typeRepository,
                    dietaryRestrictionRepository
                )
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
                onSaveChanges = {
                    if (userProfileVM.isValid()) {
                        userProfileVM.saveChanges()
                        navActions.goBack()
                    }
                },
                onBack = { navActions.goBack() },
                modifier = modifier
            )
        }

        composable<FavouritesRoute> { backStackEntry ->
            val parentEntry = remember(backStackEntry) {
                navActions.navController.getBackStackEntry<ProfileGraph>()
            }
            val profileData = parentEntry.toRoute<ProfileGraph>()

            val favouritesVM: UserFavouritesVM = viewModel(
                factory = UserFavouritesVM.provideFactory(
                    profileId = profileData.userId,
                    userRepository
                )
            )
            val favoriteRecipes by favouritesVM.favoriteRecipes.collectAsStateWithLifecycle()

            FavouritesScreen(
                favouriteRecipes = favoriteRecipes,
                onRecipeClick = { recipeId ->
                    val recipe = recipeRepository.getRecipeById(recipeId)
                    if (recipe != null) {
                        navActions.goViewRecipe(recipeId)
                    }
                },
                modifier = modifier
            )
        }

        composable<CompletedRoute> { backStackEntry ->
            val parentEntry = remember(backStackEntry) {
                navActions.navController.getBackStackEntry<ProfileGraph>()
            }
            val profileData = parentEntry.toRoute<ProfileGraph>()

            val completedVM: UserCompletedVM = viewModel(
                factory = UserCompletedVM.provideFactory(
                    profileId = profileData.userId,
                    userRepository
                )
            )
            val completedRecipes by completedVM.completedRecipes.collectAsStateWithLifecycle()

            CompletedScreen(
                completedRecipes = completedRecipes,
                onRecipeClick = { recipeId ->
                    val recipe = recipeRepository.getRecipeById(recipeId)
                    if (recipe != null) {
                        navActions.goViewRecipe(recipeId)
                    }
                },
                modifier = modifier
            )
        }

        composable<MyReviewsRoute> {
            val reviewsVM: UserReviewVM = viewModel(
                factory = UserReviewVM.provideFactory(
                    recipeRepository,
                    reviewRepository
                )
            )

            val myReviews by reviewsVM.myReviews.collectAsState()

            MyReviewsScreen(
                reviews = myReviews,
                onUserClick = { userId ->
                    navActions.goTo(ProfileGraph(userId))
                },
                modifier = modifier,
            )
        }

        composable<ChangePasswordRoute> {
            ChangePasswordScreen(   //TODO add the viewmodel when we will implement the business logic in lab5
                modifier = modifier
            )
        }
    }
}
