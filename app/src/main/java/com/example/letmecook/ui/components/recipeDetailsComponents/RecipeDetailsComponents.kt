package com.example.letmecook.ui.components.recipeDetailsComponents

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Reply
import androidx.compose.material.icons.automirrored.outlined.FactCheck
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Balance
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.AcUnit
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.FileCopy
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil3.compose.AsyncImage
import coil3.compose.SubcomposeAsyncImage
import com.example.letmecook.data.preferenceOptions.Ingredient
import com.example.letmecook.data.preferenceOptions.StoringOption
import com.example.letmecook.data.review.Reply
import com.example.letmecook.data.review.ReplyForm
import com.example.letmecook.data.review.Review
import com.example.letmecook.data.review.ReviewForm
import com.example.letmecook.data.tip.Tip
import com.example.letmecook.data.tip.TipForm
import com.example.letmecook.ui.components.common.CustomButton
import com.example.letmecook.ui.components.common.CustomIconButton
import com.example.letmecook.ui.components.common.CustomOutlinedButton
import com.example.letmecook.ui.components.common.EmptyMessage
import com.example.letmecook.ui.components.editComponents.EditableServingsRow
import com.example.letmecook.ui.components.editComponents.StyledTextField
import com.example.letmecook.ui.components.newRecipeProposalComponents.SetImageSection
import com.example.letmecook.ui.components.profileComponents.ProfilePic
import com.example.letmecook.ui.theme.Black
import com.example.letmecook.ui.theme.DarkGrey
import com.example.letmecook.ui.theme.InfoChipCost
import com.example.letmecook.ui.theme.InfoChipDifficulty
import com.example.letmecook.ui.theme.InfoChipTime
import com.example.letmecook.ui.theme.LightGrey
import com.example.letmecook.ui.theme.StarGrey
import com.example.letmecook.ui.theme.StarYellow
import com.example.letmecook.ui.theme.StorageDisclaimerColor
import com.example.letmecook.ui.theme.TipCardBackground
import com.example.letmecook.ui.theme.Typography
import com.example.letmecook.ui.theme.White
import com.example.letmecook.utilities.formatTimestamp
import java.util.Locale

/**
 * Data models for InfoChip
 */
sealed class InfoChipData {
    data class Time(val minutes: Int) : InfoChipData()
    data class Cost(val level: Int) : InfoChipData()
    data class Difficulty(val level: Int) : InfoChipData()
}

/**
 * Recipe chips components
 */

@Composable
fun InfoChip(
    data: InfoChipData,
    modifier: Modifier = Modifier
) {
    val (icon, text, background) = when (data) {
        is InfoChipData.Time -> Triple(
            Icons.Outlined.AccessTime,
            "${data.minutes} min",
            InfoChipTime
        )

        is InfoChipData.Cost -> Triple(
            Icons.Default.AttachMoney,
            when (data.level) {
                0 -> "$"
                1 -> "$$"
                2 -> "$$$"
                else -> "$$$"
            },
            InfoChipCost
        )

        is InfoChipData.Difficulty -> Triple(
            Icons.Default.Balance,
            when (data.level) {
                0 -> "Easy"
                1 -> "Medium"
                else -> "Hard"
            },
            InfoChipDifficulty
        )
    }

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(background)
            .border(1.dp, Black.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
            tint = Black
        )
        Text(
            text = text,
            style = Typography.labelSmall,
            color = Black
        )
    }
}

@Composable
fun RecipeInfoChipsRow(
    time: InfoChipData.Time,
    cost: InfoChipData.Cost,
    difficulty: InfoChipData.Difficulty,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        InfoChip(data = time)
        InfoChip(data = cost)
        InfoChip(data = difficulty)
    }
}

/**
 * Shared container for recipe action buttons
 */
@Composable
fun RecipeActionButtonContainer(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
    content: @Composable RowScope.() -> Unit
) {
    Row(
        modifier = modifier
            .shadow(
                elevation = 4.dp,
                shape = RoundedCornerShape(10.dp),
                clip = false
            )
            .clip(RoundedCornerShape(10.dp))
            .background(White)
            .clickable(onClick = onClick)
            .padding(contentPadding),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        content = content
    )
}

/**
 * Recipe side action button
 */
@Composable
fun RecipeSideActionButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    RecipeActionButtonContainer(
        onClick = onClick,
        modifier = modifier,
        contentPadding = PaddingValues(8.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(22.dp)
        )
    }
}

@Composable
fun RecipeSideActions(
    modifier: Modifier = Modifier,
    isLiked: Boolean,
    onShareClick: () -> Unit,
    onLikeClick: () -> Unit,
    showLikeButton: Boolean = true
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        RecipeSideActionButton(
            icon = Icons.Outlined.Share,
            contentDescription = "Share recipe",
            onClick = onShareClick
        )

        if (showLikeButton) {
            RecipeSideActionButton(
                icon = if (isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                contentDescription = "Like recipe",
                onClick = onLikeClick
            )
        }
    }
}

/**
 * Recipe hero section
 */

@Composable
private fun ImagePlaceholder(error: Boolean = false) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(LightGrey),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.Image,
                contentDescription = "Recipe Image",
                modifier = Modifier.size(40.dp),
                tint = DarkGrey
            )
            Text(
                text = if (error) "Error loading image" else "No image provided",
                modifier = Modifier,
                style = Typography.labelMedium,
                color = DarkGrey
            )
        }
    }
}

@Composable
fun RecipeHeroSection(
    modifier: Modifier = Modifier,
    imageUrl: String?,
    time: InfoChipData.Time,
    cost: InfoChipData.Cost,
    difficulty: InfoChipData.Difficulty,
    isLiked: Boolean,
    onShareClick: () -> Unit,
    onLikeClick: () -> Unit,
    showLikeButton: Boolean = true
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(280.dp)
    ) {
        if (!imageUrl.isNullOrBlank()) {
            SubcomposeAsyncImage(
                model = imageUrl,
                contentDescription = "Recipe Image",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                loading = {
                    ImagePlaceholder()
                },
                error = {
                    ImagePlaceholder(error = true)
                }
            )
        } else {
            ImagePlaceholder()
        }

        // Info Chips
        RecipeInfoChipsRow(
            time = time,
            cost = cost,
            difficulty = difficulty,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 12.dp, bottom = 12.dp)
        )

        RecipeSideActions(
            isLiked = isLiked,
            onShareClick = onShareClick,
            onLikeClick = onLikeClick,
            showLikeButton = showLikeButton,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 12.dp, end = 12.dp)
        )
    }
}

/**
 * Recipe introduction components
 */
@Composable
fun RatingStars(
    rating: Int,
    modifier: Modifier = Modifier,
    starSize: Dp = 16.dp
) {
    val filledStars = rating.coerceIn(0, 5)

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(0.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(5) { index ->
            Icon(
                imageVector = if (index < filledStars) {
                    Icons.Filled.Star
                } else {
                    Icons.Outlined.StarOutline
                },
                contentDescription = null,
                tint = StarYellow,
                modifier = Modifier.size(starSize)
            )
        }
    }
}

@Composable
fun RecipeRatingStars(
    rating: Float,
    reviewsCount: Int,
    onViewAllReviewsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .padding(top = 4.dp)
            .clickable { onViewAllReviewsClick() },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Reviews $reviewsCount",
            style = Typography.labelMedium.copy(
                textDecoration = TextDecoration.Underline,
            ),
            color = MaterialTheme.colorScheme.secondary
        )

        Text(
            text = " • ",
            style = Typography.labelMedium,
            color = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.padding(horizontal = 4.dp)
        )

        RatingStars(
            rating = rating.toInt(),
            starSize = 20.dp
        )

        Text(
            text = String.format(Locale.US, " %.1f", rating),
            style = Typography.labelMedium,
            color = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.padding(start = 4.dp)
        )
    }
}

@Composable
fun RecipeTitleSection(
    title: String,
    rating: Float,
    numReviews: Int,
    onViewAllReviewsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.Top
    ) {
        Text(
            text = title,
            style = Typography.titleLarge.copy(
                fontSize = 24.sp,
                lineHeight = 30.sp
            ),
            color = MaterialTheme.colorScheme.secondary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )

        RecipeRatingStars(
            rating = rating,
            reviewsCount = numReviews,
            onViewAllReviewsClick = onViewAllReviewsClick
        )
    }
}

@Composable
fun RecipeAuthorSection(
    authorFirstName: String,
    authorLastName: String,
    profilePicUrl: String?,
    onAuthorClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clickable(onClick = onAuthorClick),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        ProfilePic(
            photoUrl = profilePicUrl,
            firstName = authorFirstName,
            lastName = authorLastName,
            size = 40,
        )
        Text(
            text = "Recipe by $authorFirstName $authorLastName",
            style = Typography.bodySmall,
            color = MaterialTheme.colorScheme.secondary,
        )
    }
}

@Composable
fun RecipeDuplicatedSection(
    authorFirstName: String,
    authorLastName: String,
    profilePicUrl: String?,
    onShowOriginal: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    ElevatedCard(
        onClick = onShowOriginal,
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 3.dp
        ),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "You can find the original version of this recipe on",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.secondary
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ProfilePic(
                    photoUrl = profilePicUrl,
                    firstName = authorFirstName,
                    lastName = authorLastName,
                    size = 40,
                    onClick = onShowOriginal
                )
                Text(
                    text = "$authorFirstName $authorLastName",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        }
    }
}

@Composable
fun RecipeDescriptionSection(
    description: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = description,
        style = Typography.bodyLarge,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    )
}

/**
 * Recipe text action button
 */
@Composable
fun RecipeTextActionButton(
    text: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    RecipeActionButtonContainer(
        onClick = onClick,
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = text,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp)
        )

        Text(
            text = text,
            style = Typography.labelSmall,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

/**
 * Action buttons shown below the recipe author
 */
@Composable
fun RecipeActionButtonsRow(
    modifier: Modifier = Modifier,
    onCompletedClick: () -> Unit,
    onImportDuplicateClick: () -> Unit,
    showDuplicateButton: Boolean = true,
    showCompletedButton: Boolean = true,
    completedText: String = "Completed!",
    completedIcon: ImageVector = Icons.AutoMirrored.Outlined.FactCheck
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (showCompletedButton) {
            RecipeTextActionButton(
                text = completedText,
                icon = completedIcon,
                onClick = onCompletedClick
            )
        }

        if (showDuplicateButton) {
            if (showCompletedButton) {
                Spacer(modifier = Modifier.width(16.dp))
            }

            RecipeTextActionButton(
                text = "Import/Duplicate",
                icon = Icons.Outlined.FileCopy,
                onClick = onImportDuplicateClick
            )
        }
    }
}

/**
 * Recipe ingredients section
 */

private fun Double.toDisplayString(): String {
    return if (this % 1.0 == 0.0) {
        this.toInt().toString()
    } else {
        String.format(Locale.US, "%.1f", this).trimEnd('0').trimEnd('.')
    }
}


private fun formatIngredientQuantity(quantity: Double, unit: String): String {
    val displayValue = quantity.toDisplayString()
    return when (unit.lowercase()) {
        "ml", "l" -> {
            if (quantity >= 1000) "${(quantity / 1000).toDisplayString()} l"
            else "${quantity.toDisplayString()} ml"
        }

        "gr", "g", "kg" -> {
            if (quantity >= 1000) "${(quantity / 1000).toDisplayString()} kg"
            else "${quantity.toDisplayString()} gr"
        }

        else -> if (unit.isNotEmpty()) "$displayValue $unit" else displayValue
    }
}

@Composable
fun IngredientsHeader(
    servings: Int,
    onServingsChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = "Ingredients",
            style = Typography.titleMedium,
        )

        EditableServingsRow(
            servings = servings,
            onServingsChange = onServingsChange,
            modifier = Modifier.width(IntrinsicSize.Min)
        )
    }
}

@Composable
fun IngredientRow(
    ingredient: Ingredient,
    servings: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "•",
                style = Typography.bodySmall,
                color = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.padding(end = 8.dp)
            )
            Text(
                text = ingredient.name,
                style = Typography.bodySmall,
                color = MaterialTheme.colorScheme.secondary
            )
        }

        val totalQuantity = ingredient.quantityPerPersonUnit * servings
        Text(
            text = formatIngredientQuantity(totalQuantity, ingredient.unit),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.secondary
        )
    }
}

@Composable
fun IngredientsSection(
    ingredients: List<Ingredient>,
    servings: Int,
    onServingsChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        IngredientsHeader(
            servings = servings,
            onServingsChange = onServingsChange
        )
        ingredients.forEach { ingredient ->
            IngredientRow(ingredient = ingredient, servings = servings)
        }
    }
}

/**
 * Recipe steps section
 */

@Composable
fun StepHeader(
    modifier: Modifier = Modifier
) {
    Text(
        text = "Recipe Steps",
        style = Typography.titleMedium,
        color = MaterialTheme.colorScheme.secondary,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    )
}

@Composable
fun StepRow(
    step: String,
    stepNumber: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 6.dp),
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = "$stepNumber.",
            style = Typography.bodySmall,
            color = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.width(28.dp)
        )

        Text(
            text = step,
            style = Typography.bodySmall,
            color = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun StepsSection(
    steps: List<String>,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        StepHeader()
        steps.forEachIndexed { index, step ->
            StepRow(
                step = step,
                stepNumber = index + 1
            )
        }
    }
}

/**
 * Storing disclaimer card
 */
@Composable
fun StoringDisclaimerCard(
    storingOptions: List<StoringOption>,
    modifier: Modifier = Modifier
) {
    if (storingOptions.isEmpty()) return

    val storageLabels = storingOptions.map { value ->
        value.name
    }

    if (storageLabels.isEmpty()) return

    val message = "This recipe can be safely stored in the ${
        storageLabels.joinToString(" and ").lowercase()
    }."

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .shadow(elevation = 2.dp, shape = RoundedCornerShape(12.dp))
            .clip(RoundedCornerShape(12.dp))
            .background(StorageDisclaimerColor)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(White),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.AcUnit,
                contentDescription = null,
                tint = StorageDisclaimerColor,
                modifier = Modifier.size(20.dp)
            )
        }
        Text(
            text = message,
            style = Typography.bodySmall.copy(fontWeight = FontWeight.Medium),
            color = Black,
            modifier = Modifier.weight(1f)
        )
    }
}

/**
 * Recipe tips section
 */

@Composable
fun TipsHeader(
    onAddTipClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Tips",
            style = Typography.titleMedium,
            color = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.padding(start = 16.dp)
        )


        CustomIconButton(
            onClick = onAddTipClick,
            text = "Add a tip",
            imageVector = Icons.Outlined.AddCircleOutline,
            iconSize = 20.dp,
            layout = 1,
            modifier = Modifier.padding(end = 16.dp)
        )

    }
}

@Composable
fun TipCard(
    tip: Tip,
    onUserClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 4.dp,
                shape = RoundedCornerShape(4.dp),
                clip = false
            )
            .clip(RoundedCornerShape(12.dp))
            .background(TipCardBackground)
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .padding(start = 8.dp)
                .size(36.dp)
                .clip(CircleShape)
                .background(White),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.Lightbulb,
                contentDescription = "Tip Icon",
                tint = StarYellow,
                modifier = Modifier.size(24.dp)
            )
        }

        Column(
            modifier = Modifier.weight(1f)
                .padding(horizontal = 5.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = tip.content,
                style = Typography.bodyMedium,
                color = Black
            )

            Box(
                modifier = Modifier
                    .clickable(onClick = { onUserClick(tip.userId) })
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ProfilePic(
                        photoUrl = tip.userAvatar,
                        firstName = tip.firstName,
                        lastName = tip.lastName,
                        size = 30,
                    )

                    Text(
                        text = tip.userName,
                        style = Typography.bodySmall,
                        color = Black,
                    )
                }
            }
        }
    }
}

@Composable
fun TipSection(
    tips: List<Tip>,
    onAddTipClick: () -> Unit,
    onViewMoreTipsClick: () -> Unit,
    onUserClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val visibleTips = tips.take(3)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        TipsHeader(
            onAddTipClick = onAddTipClick,
        )
        if (tips.isEmpty()) {
            EmptyMessage(
                icon = Icons.Filled.Lightbulb,
                text = "Hmm... Seems like there are no tips yet, is this recipe already perfect?"
            )
        } else {
            visibleTips.forEach { tip ->
                TipCard(
                    tip = tip,
                    onUserClick = onUserClick,
                    modifier = Modifier
                        .padding(start = 16.dp, end = 16.dp)
                )
            }
        }

        if (tips.size > 3) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 20.dp),
                contentAlignment = Alignment.Center
            ) {
                CustomButton(
                    text = "View all tips",
                    onClick = onViewMoreTipsClick
                )
            }
        }
    }
}

/**
 * Reviews section
 */

@Composable
fun ReviewReplyItem(
    reply: Reply,
    onUserClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 44.dp, top = 8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        HorizontalDivider(
            thickness = 2.dp,
            color = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.2f)
        )
        Row(
            modifier = Modifier.padding(top = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ProfilePic(
                photoUrl = reply.userAvatar,
                firstName = reply.firstName,
                lastName = reply.lastName,
                size = 30,
                onClick = { onUserClick(reply.userId) }
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        text = reply.userName,
                        style = Typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier
                            .weight(1f)
                            .clickable {
                                onUserClick(reply.userId)
                            }
                    )
                    Text(
                        text = formatTimestamp(reply.createdAt),
                        style = Typography.labelSmall.copy(fontSize = 11.sp),
                        color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.6f)
                    )
                }
                Text(
                    text = reply.comment,
                    style = Typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        }
    }
}

@Composable
fun ReviewCard(
    modifier: Modifier = Modifier,
    review: Review,
    onUserClick: (String) -> Unit,
    onReplyClick: (() -> Unit)? = null,
) {
    var showEnlargedImage by remember { mutableStateOf(false) }
    var visibleRepliesCount by remember { mutableIntStateOf(0) }
    var prevRepliesSize by remember { mutableIntStateOf(review.replies.size) }

    LaunchedEffect(review.replies.size) {
        if (review.replies.size > prevRepliesSize) {
            visibleRepliesCount = review.replies.size
        }
        prevRepliesSize = review.replies.size
    }

    if (showEnlargedImage && review.imageUrl.isNotBlank() && review.imageUrl != "null") {
        Dialog(
            onDismissRequest = { showEnlargedImage = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Black.copy(alpha = 0.9f))
                    .clickable { showEnlargedImage = false },
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = review.imageUrl,
                    contentDescription = "Enlarged Review Image",
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    contentScale = ContentScale.Fit
                )
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            ProfilePic(
                photoUrl = review.userAvatar,
                firstName = review.firstName,
                lastName = review.lastName,
                size = 50,
                onClick = { onUserClick(review.userId) }
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        text = review.userName,
                        style = Typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier
                            .weight(1f)
                            .clickable {
                                onUserClick(review.userId)
                            }
                    )
                    Text(
                        text = formatTimestamp(review.createdAt),
                        style = Typography.labelSmall.copy(fontSize = 11.sp),
                        color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.6f)
                    )
                }

                RatingStars(
                    rating = review.rating,
                    starSize = 18.dp
                )

                if (review.comment.isNotBlank()) {
                    Text(
                        text = review.comment,
                        style = Typography.bodyMedium,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }
        }

        if (review.imageUrl.isNotBlank() && review.imageUrl != "null") {
            Spacer(modifier = Modifier.height(8.dp))
            AsyncImage(
                model = review.imageUrl,
                contentDescription = "Review Image",
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 200.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { showEnlargedImage = true },
                contentScale = ContentScale.Crop
            )
        }

        if (review.replies.isNotEmpty()) {
            review.replies.sortedBy { it.createdAt }.take(visibleRepliesCount).forEach { reply ->
                ReviewReplyItem(
                    reply = reply,
                    onUserClick = onUserClick
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (review.replies.isNotEmpty()) {
                    if (visibleRepliesCount < review.replies.size) {
                        TextButton(
                            onClick = {
                                visibleRepliesCount = (visibleRepliesCount + 3).coerceAtMost(review.replies.size)
                            },
                            contentPadding = PaddingValues(0.dp),
                            modifier = Modifier.padding(start = 44.dp)
                        ) {
                            Text(
                                text = if (visibleRepliesCount == 0) "Show replies (${review.replies.size})" else "Show more",
                                style = Typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    if (visibleRepliesCount > 0) {
                        TextButton(
                            onClick = { visibleRepliesCount = 0 },
                            contentPadding = PaddingValues(0.dp),
                            modifier = Modifier.padding(start = if (visibleRepliesCount >= review.replies.size) 44.dp else 0.dp)
                        ) {
                            Text(
                                text = "Hide",
                                style = Typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.6f)
                            )
                        }
                    }
                }
            }

            onReplyClick?.let { onClick ->
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onClick() }
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Reply,
                        contentDescription = "Reply",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Reply",
                        style = Typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
fun AddReviewCard(
    formState: ReviewForm,
    onRatingChange: (Int) -> Unit,
    onCommentChange: (String) -> Unit,
    onImageClick: () -> Unit,
    onPostReview: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {

    ElevatedCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
    ) {
        Column(
            modifier = Modifier
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                "Review",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                "Let people know if you liked this recipe",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.secondary
            )

            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                for (i in 1..5) {
                    Icon(
                        imageVector = if (i <= formState.rating) Icons.Filled.Star else Icons.Outlined.Star,
                        contentDescription = "Rate $i stars",
                        tint = if (i <= formState.rating) StarYellow else StarGrey,
                        modifier = Modifier
                            .size(36.dp)
                            .clickable { onRatingChange(i) }
                    )
                }
            }

            if (formState.ratingError != null) {
                Text(
                    text = formState.ratingError,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            StyledTextField(
                text = formState.comment,
                isError = formState.commentError != null,
                onTextChange = onCommentChange,
                modifier = Modifier.fillMaxWidth(),
                singleLine = false,
                maxLength = 150,
                placeholderText = "E.g. This recipe is delicious!"
            )


            if (formState.commentError != null) {
                Text(
                    text = formState.commentError,
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.bodySmall,
                )
            }

            SetImageSection(
                imageUri = formState.imageUrl?.toString() ?: "",
                onImageClick = onImageClick,
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                CustomButton(
                    text = if (formState.isSubmitting) "Posting..." else "Post Review",
                    onClick = onPostReview,
                    enabled = !formState.isSubmitting,
                    modifier = Modifier.fillMaxWidth()
                )

                CustomOutlinedButton(
                    text = "Undo",
                    onClick = onCancel,
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !formState.isSubmitting
                )
            }
        }

    }
}

@Composable
fun AddReplyCard(
    formState: ReplyForm,
    onCommentChange: (String) -> Unit,
    onPostReply: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    ElevatedCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
    ) {
        Column(
            modifier = Modifier
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                "Reply",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                "Reply to this review",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.secondary
            )

            StyledTextField(
                text = formState.comment,
                isError = formState.commentError != null,
                onTextChange = onCommentChange,
                modifier = Modifier.fillMaxWidth(),
                singleLine = false,
                maxLength = 150,
                placeholderText = "E.g. I agree with you!"
            )

            if (formState.commentError != null) {
                Text(
                    text = formState.commentError,
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.bodySmall,
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                CustomButton(
                    text = if (formState.isSubmitting) "Posting..." else "Post Reply",
                    onClick = onPostReply,
                    enabled = !formState.isSubmitting,
                    modifier = Modifier.fillMaxWidth()
                )

                CustomOutlinedButton(
                    text = "Undo",
                    onClick = onCancel,
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !formState.isSubmitting
                )
            }
        }
    }
}


@Composable
fun AddTipCard(
    tipFormState: TipForm,
    onContentChange: (String) -> Unit,
    onPostTip: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    ElevatedCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.elevatedCardColors(MaterialTheme.colorScheme.secondaryContainer)
    ) {
        Column(
            modifier = Modifier
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                "Tip",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Text("Help people with precious tips", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)

            StyledTextField(
                text = tipFormState.content,
                isError = tipFormState.contentError != null,
                onTextChange = onContentChange,
                modifier = Modifier.fillMaxWidth(),
                singleLine = false,
                maxLength = 150,
                placeholderText = "E.g. You should try using peppers too!"
            )

            if (tipFormState.contentError != null) {
                Text(
                    text = tipFormState.contentError,
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.bodySmall,
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                CustomButton(
                    text = if (tipFormState.isSubmitting) "Posting..." else "Post Tip",
                    onClick = onPostTip,
                    enabled = !tipFormState.isSubmitting,
                    modifier = Modifier.fillMaxWidth()
                )

                CustomOutlinedButton(
                    text = "Undo",
                    onClick = onCancel,
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !tipFormState.isSubmitting
                )
            }
        }
    }
}
