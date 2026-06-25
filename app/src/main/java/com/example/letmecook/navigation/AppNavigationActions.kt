package com.example.letmecook.navigation

import android.util.Log
import androidx.navigation.NavController
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy

class AppNavigationActions(val navController: NavController) {
    fun goBack() {
        navController.popBackStack()
    }

    fun logout() {
        navController.navigate(AuthGraph) {
            popUpTo(navController.graph.id) {
                inclusive = true
                saveState = false
            }
            launchSingleTop = true
            restoreState = false
        }

        try {
            navController.clearBackStack(HomeRoute)
            navController.clearBackStack<RecipeListRoute>()
            navController.clearBackStack<ProfileGraph>()
            navController.clearBackStack<RecipeGraph>()
        } catch (e: Exception) {
            Log.e("NavActions", "Error clearing backstack: ${e.message}")
        }
    }

    fun goTo(route: Any) {
        navController.navigate(route) {
            launchSingleTop = true
        }
    }

    fun goHomeAfterLogin() {
        navController.navigate(HomeRoute) {
            popUpTo(AuthGraph) {
                inclusive = true
                saveState = false
            }
            launchSingleTop = true
            restoreState = false
        }
    }

    fun goViewRecipe(recipeId: String) {
        navController.navigate(RecipeGraph(recipeId = recipeId)) {
            restoreState = true
            launchSingleTop = true
        }
    }

    fun goEditRecipe(recipeId: String) {
        navController.navigate(EditRecipeRoute(recipeId = recipeId)) {
            restoreState = true
            launchSingleTop = true
        }
    }

    fun navigateFromBottomBar(route: Any, currentDestination: NavDestination? = null) {
        val isCurrentRoute = currentDestination?.hierarchy?.any { it.hasRoute(route::class) } == true

        navController.navigate(route) {
            if (isCurrentRoute) {
                popUpTo(route::class) {
                    inclusive = true
                }
            } else {
                popUpTo<HomeRoute> {
                    saveState = true
                }
                restoreState = true
            }
            launchSingleTop = true
        }
    }
}