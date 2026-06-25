package com.example.letmecook.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination

class AppNavigationActions(val navController: NavController) {
    fun goBack() {
        navController.popBackStack()
    }

    fun goTo(route: Any) {
        navController.navigate(route) {
            launchSingleTop = true
        }
    }

    fun goHomeAfterLogin() {
        navController.navigate(HomeGraph) {
            popUpTo(AuthGraph) {
                inclusive = true
                saveState = false
            }
            launchSingleTop = true
            restoreState = false
        }
    }

    fun goViewRecipe(recipeId: String, authorId: String) {
        navController.navigate(RecipeGraph(recipeId = recipeId, authorId = authorId)) {
            launchSingleTop = true
        }
    }

    fun goEditRecipe(recipeId: String) {
        navController.navigate(EditRecipeRoute(recipeId = recipeId)) {
            launchSingleTop = true
        }
    }

    fun goDuplicateRecipe(recipeId: String) {
        navController.navigate(DuplicateRecipeRoute(duplicateRecipeId = recipeId)) {
            launchSingleTop = true
        }
    }

    fun navigateFromBottomBar(route: Any) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun resetToRoot(route: Any) {
        navController.navigate(route) {
            popUpTo(route) {
                saveState = false
                inclusive = false
            }
            launchSingleTop = true
            restoreState = false
        }
    }

    fun navigateToRecipesList(culture: String? = null) {
        navController.navigate(RecipeListRoute(culture = culture)) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = false
        }
    }
}