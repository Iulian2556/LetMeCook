package com.example.letmecook.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.letmecook.data.recipe.Recipe
import com.example.letmecook.ui.recipedetails.InfoChipData
import com.example.letmecook.ui.recipedetails.IngredientsSection
import com.example.letmecook.ui.recipedetails.RecipeActionButtonsRow
import com.example.letmecook.ui.recipedetails.RecipeAuthorSection
import com.example.letmecook.ui.recipedetails.RecipeDescriptionSection
import com.example.letmecook.ui.recipedetails.RecipeDuplicatedSection
import com.example.letmecook.ui.recipedetails.RecipeHeroSection
import com.example.letmecook.ui.recipedetails.RecipeTitleSection
import com.example.letmecook.ui.recipedetails.ReviewsSection
import com.example.letmecook.ui.recipedetails.StepsSection
import com.example.letmecook.ui.recipedetails.TipSection

@Composable
fun RecipeDetailsScreen(
    recipe: Recipe,
    onCompletedClick: () -> Unit,
    onImportDuplicateClick: () -> Unit,
    onViewAllTipsClick: () -> Unit,
    onViewAllReviewsClick: () -> Unit,
    onShowOriginalAuthor: () -> Unit,
    isOwner: Boolean,
    modifier: Modifier = Modifier
) {
    var currentServings by remember { mutableIntStateOf(recipe.servings) }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        RecipeHeroSection(
            imageUrl = recipe.image,
            time = InfoChipData.Time(recipe.prepMinTime),
            cost = InfoChipData.Cost(recipe.costRange),
            difficulty = InfoChipData.Difficulty(recipe.difficulty),
            isLiked = false,
            onShareClick = {},
            onLikeClick = {}
        )

        RecipeTitleSection(recipe.title, recipe.lastReviews)

        RecipeAuthorSection(
            authorFirstName = recipe.author.firstName,
            authorLastName = recipe.author.lastName,
            profilePicUrl = recipe.author.profilePicUrl
        )

        if (recipe.originalAuthor != null) {
            RecipeDuplicatedSection(
                authorFirstName = recipe.originalAuthor.firstName,
                authorLastName = recipe.originalAuthor.lastName,
                profilePicUrl = null, // Using null as placeholder
                onShowOriginal = onShowOriginalAuthor
            )
        }

        RecipeActionButtonsRow(
            onCompletedClick = onCompletedClick,
            onImportDuplicateClick = onImportDuplicateClick,
            showDuplicateButton = !isOwner,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp)
        )

        RecipeDescriptionSection(recipe.description)

        IngredientsSection(
            ingredients = recipe.ingredients,
            servings = currentServings,
            onServingsChange = { currentServings = it }
        )

        StepsSection(steps = recipe.steps)

        TipSection(
            tips = recipe.lastTips,
            onAddTipClick = {},
            onViewMoreTipsClick = onViewAllTipsClick,
        )

        ReviewsSection(
            reviews = recipe.lastReviews,
            onAddReviewClick = { },
            onViewAllClick = onViewAllReviewsClick,
            modifier = Modifier.padding(top = 16.dp)
        )
    }
}
