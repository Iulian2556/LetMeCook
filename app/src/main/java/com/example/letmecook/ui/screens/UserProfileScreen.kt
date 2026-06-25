package com.example.letmecook.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FoodBank
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.letmecook.data.recipe.Recipe
import com.example.letmecook.ui.components.common.CustomButton
import com.example.letmecook.ui.components.common.CustomOutlinedButton
import com.example.letmecook.ui.components.common.EmptyMessage
import com.example.letmecook.ui.components.common.StickerMessage
import com.example.letmecook.ui.profile.AdditionalProfileInfo
import com.example.letmecook.ui.profile.DeleteRecipeDialog
import com.example.letmecook.ui.profile.OwnedRecipeListItem
import com.example.letmecook.ui.profile.ProfileBio
import com.example.letmecook.ui.profile.ProfileHeader
import com.example.letmecook.ui.profile.RecipesSectionHeader
import com.example.letmecook.ui.profile.UserProfileUiState
import com.example.letmecook.ui.profile.UserProfileVM
import com.example.letmecook.ui.components.recipeComponents.RecipeCard

@Composable
fun UserProfileScreen(
    userViewModel: UserProfileVM,
    onEditRecipeClick: (String) -> Unit,
    onRecipeClick: (Recipe) -> Unit,
    onFavouritesClick: () -> Unit,
    onCompletedClick: () -> Unit,
    onAddNewRecipeClick: () -> Unit,
    onLoginClick: () -> Unit,
    onRegisterClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val profile by userViewModel.profileUiState.collectAsStateWithLifecycle()
    val allRecipes by userViewModel.allOwnedRecipes.collectAsStateWithLifecycle()
    val isOwner = userViewModel.isOwner

    if (profile == null && userViewModel.profileId != null) {
        // Show a spinner while loading
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    val recipes = allRecipes.take(userViewModel.visibleCount)
    val canLoadMore = userViewModel.canLoadMore

    BoxWithConstraints(
        modifier = modifier.fillMaxSize()
    ) {
        val isLandscape = maxWidth > maxHeight
        if (isOwner) {
            UserOwnProfileScreen(
                modifier = Modifier,
                profile = profile!!,
                recipes = recipes,
                canLoadMore = canLoadMore,
                isLandscape = isLandscape,
                userViewModel = userViewModel,
                onRecipeClick = onRecipeClick,
                onEditRecipeClick = onEditRecipeClick,
                onFavouritesClick = onFavouritesClick,
                onCompletedClick = onCompletedClick,
                onAddNewRecipeClick = onAddNewRecipeClick
            )
        } else if (userViewModel.profileId == null) {
            GuestUserProfileScreen(
                modifier = Modifier,
                onLoginClick = onLoginClick,
                onRegisterClick = onRegisterClick
            )
        } else {
            OtherUserProfileScreen(
                modifier = Modifier,
                profile = profile!!,
                recipes = recipes,
                canLoadMore = canLoadMore,
                isLandscape = isLandscape,
                userViewModel = userViewModel,
                onRecipeClick = onRecipeClick
            )
        }
    }
}

@Composable
fun UserOwnProfileScreen(
    modifier: Modifier = Modifier,
    profile: UserProfileUiState,
    recipes: List<Recipe>,
    canLoadMore: Boolean,
    isLandscape: Boolean,
    userViewModel: UserProfileVM,
    onRecipeClick: (Recipe) -> Unit,
    onEditRecipeClick: (String) -> Unit,
    onFavouritesClick: () -> Unit,
    onCompletedClick: () -> Unit,
    onAddNewRecipeClick: () -> Unit
) {
    var recipeToDelete by remember { mutableStateOf<Recipe?>(null) }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column {
                    Text(
                        text = profile.nickname,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.secondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = profile.cookingRole,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (isLandscape) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(24.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        ProfileHeader(profile = profile, modifier = Modifier.weight(1f))

                        AdditionalProfileInfo(profile = profile, modifier = Modifier.weight(1f))
                    }
                }
            } else {
                item {
                    ProfileHeader(profile = profile)
                }

                item {
                    AdditionalProfileInfo(profile = profile)
                }
            }

            item {
                ProfileBio(bio = profile.bio)
            }

            item {
                if (isLandscape) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CustomOutlinedButton(
                            modifier = Modifier.weight(1f),
                            text = "Favourites",
                            onClick = onFavouritesClick,
                            imageVector = Icons.Outlined.Star
                        )
                        CustomOutlinedButton(
                            modifier = Modifier.weight(1f),
                            text = "Completed",
                            onClick = onCompletedClick,
                            imageVector = Icons.Outlined.CheckCircle
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        CustomOutlinedButton(
                            text = "Favourites",
                            onClick = onFavouritesClick,
                            imageVector = Icons.Outlined.Star
                        )
                        CustomOutlinedButton(
                            text = "Completed",
                            onClick = onCompletedClick,
                            imageVector = Icons.Outlined.CheckCircle
                        )
                    }
                }
            }

            item {
                RecipesSectionHeader(
                    own = true,
                    onAddClick = onAddNewRecipeClick
                )
            }

            if (recipes.isEmpty()) {
                item {
                    EmptyMessage(
                        icon = Icons.Default.FoodBank,
                        text = "Your recipe book is empty. Time to turn on the heat and start creating!"
                    )
                }
            } else {
                items(
                    items = recipes,
                    key = { recipe -> recipe.id }
                ) { recipe ->
                    OwnedRecipeListItem(
                        recipe = recipe,
                        onRecipeClick = onRecipeClick,
                        onEditClick = { clickedRecipe ->
                            onEditRecipeClick(clickedRecipe.id)
                        },
                        onDeleteClick = {
                            recipeToDelete = it
                        }
                    )
                }
            }

            if (canLoadMore) {
                item {
                    CustomButton(
                        text = "Load more",
                        onClick = userViewModel::loadMoreRecipes,
                        modifier = Modifier.fillMaxWidth(),
                        widthFraction = 1f
                    )
                }
            }
        }
        recipeToDelete?.let { recipe ->
            DeleteRecipeDialog(
                recipeTitle = recipe.title,
                onConfirm = {
                    userViewModel.deleteRecipe(recipe.id)
                    recipeToDelete = null
                },
                onDismiss = {
                    recipeToDelete = null
                }
            )
        }
    }
}

@Composable
fun OtherUserProfileScreen(
    modifier: Modifier = Modifier,
    profile: UserProfileUiState,
    recipes: List<Recipe>,
    canLoadMore: Boolean,
    isLandscape: Boolean,
    userViewModel: UserProfileVM,
    onRecipeClick: (Recipe) -> Unit
) {
    Box(modifier = modifier.fillMaxSize()) {
        val columns = if (isLandscape) 3 else 2
        LazyVerticalGrid(
            columns = GridCells.Fixed(columns),
            contentPadding = PaddingValues(bottom = 16.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column {
                    Text(
                        text = profile.nickname,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.secondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = profile.cookingRole,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            item(span = { GridItemSpan(maxLineSpan) }) {
                if (isLandscape) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(24.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        ProfileHeader(profile = profile, modifier = Modifier.weight(1f))

                        AdditionalProfileInfo(profile = profile, modifier = Modifier.weight(1f))
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        ProfileHeader(profile = profile)
                        AdditionalProfileInfo(profile = profile)
                    }
                }
            }

            item(span = { GridItemSpan(maxLineSpan) }) {
                ProfileBio(bio = profile.bio)
            }

            item(span = { GridItemSpan(maxLineSpan) }) {
                RecipesSectionHeader(own = false)
            }

            if (recipes.isEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    EmptyMessage(
                        icon = Icons.Default.FoodBank,
                        text = "Your recipe book is empty. Time to turn on the heat and start creating!"
                    )
                }
            } else {
                items(
                    items = recipes,
                    key = { recipe -> recipe.id }
                ) { recipe ->
                    RecipeCard(
                        recipe = recipe,
                        modifier = Modifier
                            .fillMaxWidth()
                            .animateItem()
                            .padding(bottom = 4.dp),
                        compact = true,
                        onClick = { onRecipeClick(recipe) }
                    )
                }
            }

            if (canLoadMore) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    CustomButton(
                        text = "Load more",
                        onClick = userViewModel::loadMoreRecipes,
                        modifier = Modifier.fillMaxWidth(),
                        widthFraction = 1f
                    )
                }
            }

            item(span = { GridItemSpan(maxLineSpan) }) {
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
fun GuestUserProfileScreen(
    modifier: Modifier = Modifier,
    onLoginClick: () -> Unit,
    onRegisterClick: () -> Unit,
) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            StickerMessage(
                stickerImage = "file:///android_asset/stickers/foodSticker.png",
                text = "Seems like you are not logged in. Join us and manage your profile!",
                modifier = Modifier.fillMaxWidth()
            )
            CustomButton(
                text = "Login",
                onClick = onLoginClick,
                modifier = Modifier.fillMaxWidth(),
                widthFraction = 1f
            )

            CustomButton(
                text = "Sign Up",
                onClick = onRegisterClick,
                modifier = Modifier.fillMaxWidth(),
                widthFraction = 1f
            )
        }
    }
}
