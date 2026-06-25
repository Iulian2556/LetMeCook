package com.example.letmecook.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.letmecook.data.recipe.Recipe
import com.example.letmecook.ui.common.CustomButton
import com.example.letmecook.ui.profile.AdditionalProfileInfo
import com.example.letmecook.ui.profile.DeleteRecipeDialog
import com.example.letmecook.ui.profile.OwnedRecipeListItem
import com.example.letmecook.ui.profile.ProfileBio
import com.example.letmecook.ui.profile.ProfileHeader
import com.example.letmecook.ui.profile.UserProfileViewModel
import com.example.letmecook.ui.profile.YourRecipesSectionHeader

@Composable
fun UserProfileScreen(
    userViewModel: UserProfileViewModel,
    onEditRecipeClick: (String) -> Unit,
    onRecipeClick: (Recipe) -> Unit,
    modifier: Modifier = Modifier
) {
    val profile = userViewModel.profileUiState
    val recipes = userViewModel.visibleOwnedRecipe
    val canLoadMore = userViewModel.canLoadMore
    var recipeToDelete by remember { mutableStateOf<Recipe?>(null) }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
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
            item {
                ProfileHeader(profile = profile)
            }

            item {
                AdditionalProfileInfo(profile = profile)
            }

            item {
                ProfileBio(bio = profile.bio)
            }

            item {
                YourRecipesSectionHeader()
            }

            if (recipes.isEmpty()) {
                item {
                    Text(
                        text = "No recipes found for this user.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onBackground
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
