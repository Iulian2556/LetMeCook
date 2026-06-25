package com.example.letmecook.ui.homePage

import com.example.letmecook.data.recipe.Recipe
import com.example.letmecook.data.user.User

data class HomePageUiState (
    val currentUser: User? = null,
    val isGuest: Boolean = false,
    val featuredRecipes: List<Recipe> = emptyList(),
    val cultures: List<HomeCultureUi> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)

data class HomeCultureUi(
    val name: String,
    val description: String,
    val recipesCount: Int
)