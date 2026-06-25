package com.example.letmecook.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import com.example.letmecook.ui.widgets.*
import com.example.letmecook.viewmodel.SingleRecipeViewModel
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.letmecook.model.InfoChipData

@Composable
fun SingleRecipeScreen(
    viewModel: SingleRecipeViewModel,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        RecipeHeroSection(
            imageRes = viewModel.recipe.image,
            time = InfoChipData.Time(viewModel.recipe.time),
            cost = InfoChipData.Cost(viewModel.recipe.cost),
            difficulty = InfoChipData.Difficulty(viewModel.recipe.difficulty),
            isLiked = false,
            onShareClick = {},
            onLikeClick = {}
        )

        RecipeTitleSection(viewModel.recipe.title, viewModel.recipe.reviews)

        RecipeAuthorSection(
            imageRes = viewModel.recipe.author.imageRes,
            authorName = viewModel.recipe.author.fullname
        )

        RecipeActionButtonsRow(
            onCompletedClick = {},
            onImportDuplicateClick = {},
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp)
        )

        RecipeDescriptionSection(viewModel.recipe.description)

        IngredientsSection(
            ingredients = viewModel.recipe.ingredients,
            servings = viewModel.recipe.servings
        )

        StepsSection(steps = viewModel.recipe.steps)

        TipSection(
            tips = viewModel.recipe.tips,
            onAddTipClick = {},
            onViewMoreTipsClick = {},
        )

        ReviewsSection(
            reviews = viewModel.recipe.reviews,
            onAddReviewClick = { },
            onViewAllClick = { },
            modifier = Modifier.padding(top = 16.dp)
        )
    }
}

