package com.example.letmecook.navigation

import kotlinx.serialization.Serializable

// GRAPH ROOTS
@Serializable
object AuthGraph

@Serializable
data class ProfileGraph(val userId: String?)

@Serializable
data class RecipeGraph(val recipeId: String)


// ROUTES

@Serializable
object HomeRoute


// AUTH DESTINATIONS
@Serializable
object LoginRoute

@Serializable
object SignupRoute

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
object CameraRoute
