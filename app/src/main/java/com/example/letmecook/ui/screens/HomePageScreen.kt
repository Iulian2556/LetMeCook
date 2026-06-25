package com.example.letmecook.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.letmecook.data.recipe.Recipe
import com.example.letmecook.ui.homePage.CulturesSection
import com.example.letmecook.ui.homePage.HomeCultureUi
import com.example.letmecook.ui.homePage.HomeLoggedHeader
import com.example.letmecook.ui.homePage.HomePageUiState
import com.example.letmecook.ui.homePage.FeaturedRecipesSection
import com.example.letmecook.ui.homePage.HomeGuestHeader


@Composable
fun HomePageScreen(
    uiState: HomePageUiState,
    onRecipeClick: (Recipe) -> Unit,
    onCultureClick: (HomeCultureUi) -> Unit,
    modifier: Modifier = Modifier
) {
    when {
        uiState.isLoading -> {
            HomePageLoadingContent(modifier = modifier)
        }

        uiState.errorMessage != null -> {
            HomePageErrorContent(
                message = uiState.errorMessage,
                modifier = modifier
            )
        }

        else -> {
            HomePageContent(
                uiState = uiState,
                onRecipeClick = onRecipeClick,
                onCultureClick = onCultureClick,
                modifier = modifier
            )
        }
    }
}

@Composable
private fun HomePageContent(
    uiState: HomePageUiState,
    onRecipeClick: (Recipe) -> Unit,
    onCultureClick: (HomeCultureUi) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 17.dp, end = 16.dp, top = 16.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.Top
    ) {
        if(uiState.isGuest) {
            HomeGuestHeader()
        } else {
            HomeLoggedHeader(
                firstName = uiState.currentUser?.firstName ?: "",
                lastName = uiState.currentUser?.lastName ?: "",
                profilePicUrl = uiState.currentUser?.profilePicUrl
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        FeaturedRecipesSection(
            title = if(uiState.isGuest) "Most popular" else "Recommended for you",
            description = if(uiState.isGuest) {
                "There’s a selection of recipes going viral in the last two weeks, take a look"
            } else {
                "There’s a selection of recipes you could appreciate, based on your tastes"
            },
            recipes = uiState.featuredRecipes,
            onRecipeClick = onRecipeClick
        )

        Spacer(modifier = Modifier.height(24.dp))

        CulturesSection(
            cultures = uiState.cultures,
            onCultureClick = onCultureClick
        )
    }
}

@Composable
private fun HomePageLoadingContent(
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(start = 17.dp, end = 16.dp, top = 16.dp, bottom = 16.dp)
    ) {
        Text(
            text = "Loading home page...",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
private fun HomePageErrorContent(
    message: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(start = 17.dp, end = 16.dp, top = 16.dp, bottom = 16.dp)
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.error
        )
    }
}