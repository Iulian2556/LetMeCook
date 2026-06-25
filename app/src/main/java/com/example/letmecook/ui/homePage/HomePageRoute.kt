package com.example.letmecook.ui.homePage

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.example.letmecook.data.recipe.Recipe
import com.example.letmecook.ui.screens.HomePageScreen
import com.example.letmecook.viewmodel.HomePageVM

@Composable
fun HomePageRoute(
    vm: HomePageVM,
    onRecipeClick: (Recipe) -> Unit,
    onCultureClick: (HomeCultureUi) -> Unit,
    modifier: Modifier = Modifier
) {

    val uiState by vm.uiState.collectAsState()

    HomePageScreen(
        uiState = uiState,
        onRecipeClick = onRecipeClick,
        onCultureClick = onCultureClick,
        modifier = modifier
    )
}