package com.example.letmecook.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.letmecook.data.recipe.CompactRecipe
import com.example.letmecook.data.recipe.Recipe
import com.example.letmecook.ui.components.common.EmptyMessage
import com.example.letmecook.ui.components.recipeComponents.RecipeCard

@Composable
fun CompletedScreen(
    completedRecipes: List<CompactRecipe>,
    onRecipeClick: (CompactRecipe) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Text(
            text = "Completed Recipes",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        Text(
            text = "Look at all the delicious meals you've prepared. You're a true chef!",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        if (completedRecipes.isEmpty()) {
            EmptyMessage(
                icon = Icons.Outlined.CheckCircle,
                text = "No completed recipes yet. Pick a recipe and start cooking!"
            )
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(completedRecipes) { compactRecipe ->
                    RecipeCard(
                        recipe = compactRecipe,
                        onClick = { onRecipeClick(compactRecipe) },
                        compact = true
                    )
                }
            }
        }
    }
}
