package com.example.letmecook.ui.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.letmecook.data.recipe.Recipe
import com.example.letmecook.ui.common.CustomDialog
import com.example.letmecook.ui.common.CustomIconButton
import com.example.letmecook.ui.recipeComponents.RecipeCard

@Composable
fun OwnedRecipeListItem(
    recipe: Recipe,
    onRecipeClick: (Recipe) -> Unit,
    onEditClick: (Recipe) -> Unit,
    onDeleteClick: (Recipe) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        RecipeCard(
            recipe = recipe,
            modifier = Modifier
                .weight(1f)
                .padding(bottom = 4.dp),
            compact = true,
            onClick = { onRecipeClick(recipe) }
        )

        Column(
            modifier = Modifier.width(92.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CustomIconButton(
                onClick = { onEditClick(recipe)},
                text = "Edit",
                imageVector = Icons.Default.Edit,
                iconSize = 30.dp
            )

            CustomIconButton(
                onClick = { onDeleteClick(recipe) },
                text = "Delete",
                imageVector = Icons.Default.Delete,
                iconSize = 30.dp
            )
        }
    }
}

@Composable
fun DeleteRecipeDialog(
    recipeTitle: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    CustomDialog(
        onDismiss = onDismiss,
        onDiscard = onDismiss,
        onConfirm = onConfirm,
        title = "Delete recipe",
        text = "Are you sure you want to delete \"$recipeTitle\"?",
        confirmButtonText = "Delete",
        dismissButtonText = "Cancel"
    )
}