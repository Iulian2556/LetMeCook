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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.letmecook.data.auth.AuthState
import com.example.letmecook.data.preferenceOptions.Culture
import com.example.letmecook.data.recipe.Recipe
import com.example.letmecook.ui.components.common.AppStateWrapper
import com.example.letmecook.ui.components.homePageComponents.CulturesSection
import com.example.letmecook.ui.components.homePageComponents.HomeLoggedHeader
import com.example.letmecook.ui.components.homePageComponents.FeaturedRecipesSection
import com.example.letmecook.ui.components.homePageComponents.HomeGuestHeader
import com.example.letmecook.viewmodel.HomePageVM

@Composable
fun HomePageScreen(
    vm: HomePageVM,
    onRecipeClick: (Recipe) -> Unit,
    onCultureClick: (Culture) -> Unit,
    modifier: Modifier = Modifier
) {

    val currentUser = vm.currentUser.collectAsStateWithLifecycle()
    val featuredRecipes = vm.featuredRecipes.collectAsStateWithLifecycle()
    val cultures = vm.cultures.collectAsStateWithLifecycle()
    val currentUserState = vm.currentUserState.collectAsStateWithLifecycle()

    AppStateWrapper(
        state = vm.state.collectAsStateWithLifecycle().value,
        onBack = {},
        content = {
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(start = 17.dp, end = 16.dp, top = 16.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.Top
            ) {
                if(currentUserState.value is AuthState.AuthAsGuest) {
                    HomeGuestHeader()
                } else {
                    HomeLoggedHeader(
                        firstName = currentUser.value?.firstName ?: "",
                        lastName = currentUser.value?.lastName ?: "",
                        profilePicUrl = currentUser.value?.profilePicUrl
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                FeaturedRecipesSection(
                    title = if(currentUserState.value is AuthState.AuthAsGuest) "Most popular" else "Recommended for you",
                    description = if(currentUserState.value is AuthState.AuthAsGuest) {
                        "There’s a selection of recipes going viral in the last two weeks, take a look"
                    } else {
                        "There’s a selection of recipes you could appreciate, based on your tastes"
                    },
                    recipes = featuredRecipes.value,
                    onRecipeClick = onRecipeClick
                )

                Spacer(modifier = Modifier.height(24.dp))

                CulturesSection(
                    cultures = cultures.value,
                    onCultureClick = onCultureClick
                )
            }
        }
    )
}