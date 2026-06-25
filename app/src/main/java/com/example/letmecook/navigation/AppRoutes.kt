package com.example.letmecook.navigation

import kotlinx.serialization.Serializable

// GRAPH ROOTS
@Serializable
object AuthGraph

@Serializable
object HomeGraph

@Serializable
object RecipesGraph

@Serializable
object NotificationsGraph

@Serializable
data class ProfileTabGraph(val userId: String?)

@Serializable
data class RecipeGraph(val recipeId: String, val authorId: String)

// ROUTES

@Serializable
object HomeRoute

@Serializable
object NotificationsRoute


// AUTH DESTINATIONS
@Serializable
object LoginRoute

@Serializable
object SignupRoute

@Serializable
object EmailSignupRoute

@Serializable
object ResetPasswordRoute


// PROFILE DESTINATIONS
@Serializable
object ProfileRoute

@Serializable
object EditProfileRoute

@Serializable
object FavouritesRoute

@Serializable
object CompletedRoute

@Serializable
object MyReviewsRoute

@Serializable
object ChangePasswordRoute

// RECIPE DESTINATIONS
@Serializable
object RecipeDetailsRoute

@Serializable
object RecipeTipsRoute

@Serializable
object RecipeReviewsRoute


// OTHER DESTINATIONS
@Serializable
data class RecipeListRoute(
    val culture: String? = null,
)

@Serializable
object CreateRecipeRoute

@Serializable
data class EditRecipeRoute(val recipeId: String)

@Serializable
data class DuplicateRecipeRoute(val duplicateRecipeId: String)

@Serializable
object CameraRoute
@Serializable
data class UserProfileGraph(val userId: String?)