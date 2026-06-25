package com.example.letmecook.ui.widgets

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Balance
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.automirrored.outlined.FactCheck
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.FileCopy
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.letmecook.ui.theme.*
import com.example.letmecook.model.*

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
            Color(0xFF8DE48D)
        )
        is InfoChipData.Cost -> Triple(
            Icons.Default.AttachMoney,
            when (data.level) {
                RecipeCost.LOW -> "$-$$"
                RecipeCost.MEDIUM -> "$$-$$$"
                RecipeCost.HIGH -> "$$$-$$$$"
            },
            Color(0xFFF8AA45)
        )
        is InfoChipData.Difficulty -> Triple(
            Icons.Default.Balance,
            when (data.difficulty) {
                RecipeDifficulty.EASY -> "Easy"
                RecipeDifficulty.MEDIUM -> "Medium"
                RecipeDifficulty.HARD -> "Hard"
            },
            Color(0xFF6FDEFC)
        )
    }

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(background)
            .border(1.dp, Color.Black.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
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
    isLiked: Boolean,
    onShareClick: () -> Unit,
    onLikeClick: () -> Unit,
    modifier: Modifier = Modifier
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

        RecipeSideActionButton(
            icon = if (isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
            contentDescription = "Like recipe",
            onClick = onLikeClick
        )
    }
}

/**
 * Recipe hero section
 */

@Composable
fun RecipeHeroSection(
    imageRes: Int,
    time: InfoChipData.Time,
    cost: InfoChipData.Cost,
    difficulty: InfoChipData.Difficulty,
    isLiked: Boolean,
    onShareClick: () -> Unit,
    onLikeClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(280.dp)
    ) {
        Image(
            painter = painterResource(id = imageRes),
            contentDescription = "Recipe Image",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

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
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(bottom = 12.dp, end = 12.dp)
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
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .padding(top = 3.dp, end = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RatingStars(
            rating = rating.toInt(),
            starSize = 16.dp
        )

        Text(
            text = "($reviewsCount)",
            style = Typography.labelSmall,
            color = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.padding(start = 4.dp)
        )
    }
}

@Composable
fun RecipeTitleSection(
    title: String,
    reviews: List<ReviewItem>,
    modifier: Modifier = Modifier
) {
    val averageRating = if (reviews.isNotEmpty()) {
        reviews.map { it.rating }.average().toFloat()
    } else {
        0f
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 16.dp),
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = title,
            modifier = Modifier
                .weight(1f)
                .padding(end = 8.dp),
            style = Typography.titleLarge.copy(
                fontSize = 24.sp,
                lineHeight = 30.sp
            ),
            color = MaterialTheme.colorScheme.secondary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )

        if (reviews.isNotEmpty()) {
            Box(
                modifier = Modifier.width(110.dp),
                contentAlignment = Alignment.TopEnd
            ) {
                RecipeRatingStars(
                    rating = averageRating,
                    reviewsCount = reviews.size,
                    modifier = Modifier.padding(top = 4.dp, end = 2.dp)
                )
            }
        }
    }
}

@Composable
fun RecipeAuthorSection(
    imageRes: Int,
    authorName: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Image(
            painter = painterResource(id = imageRes),
            contentDescription = "Author Image",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .border(1.dp, Color.LightGray, CircleShape)
        )
        Text(
            text = "Recipe by $authorName",
            style = Typography.bodySmall
        )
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
    onCompletedClick: () -> Unit,
    onImportDuplicateClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically
    ) {
        RecipeTextActionButton(
            text = "Completed!",
            icon = Icons.AutoMirrored.Outlined.FactCheck,
            onClick = onCompletedClick
        )

        Spacer(modifier = Modifier.width(16.dp))

        RecipeTextActionButton(
            text = "Import/Duplicate",
            icon = Icons.Outlined.FileCopy,
            onClick = onImportDuplicateClick
        )
    }
}

/**
 * Recipe ingredients section
 */

private fun Double.toDisplayString() : String {
    return if (this % 1.0 == 0.0) {
        this.toInt().toString()
    } else {
        "%.1f".format(this).trimEnd('0').trimEnd('.')
    }
}

fun IngredientUnit.toDisplayString(value: Double) : String {
    return when(this) {
        IngredientUnit.G -> "g"
        IngredientUnit.KG -> "kg"
        IngredientUnit.L -> "l"
        IngredientUnit.ML -> "ml"
        IngredientUnit.TSP -> "tsp"
        IngredientUnit.TBSP -> "tbsp"
        IngredientUnit.CUP -> if (value == 1.0) "cup" else "cups"
        IngredientUnit.GLASS -> if (value == 1.0) "glass" else "glasses"
        IngredientUnit.PIECE -> if (value == 1.0) "piece" else "pieces"
        IngredientUnit.SLICE -> if (value == 1.0) "slice" else "slices"
        IngredientUnit.CLOVE -> if (value == 1.0) "clove" else "cloves"
    }
}

fun IngredientAmount.toDisplayString() : String {
    return when(this) {
        is IngredientAmount.Numeric -> {
            val unitStr = unit?.toDisplayString(value)
            if (unitStr != null) "${value.toDisplayString()} $unitStr" else value.toDisplayString()
        }
        is IngredientAmount.Textual -> text
    }
}

@Composable
fun IngredientsHeader(
    servings: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Ingredients",
            style = Typography.titleMedium,
        )

        Spacer(modifier = Modifier.width(16.dp))

        Icon(
            imageVector = Icons.Default.Person,
            contentDescription = "Servings",
            tint = Color.Gray,
            modifier = Modifier.size(24.dp)
        )

        Spacer(modifier = Modifier.width(8.dp))

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(4.dp))
                .background(Color(0xFFD9D9D9))
                .border(1.dp, Color(0xFF9B9A9A), RoundedCornerShape(4.dp))
                .padding(horizontal = 12.dp, vertical = 2.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = servings.toString(),
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                color = Color.DarkGray
            )
        }
    }
}

@Composable
fun IngredientRow(
    ingredient: IngredientItem,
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

        Text(
            text = "(${ingredient.amount.toDisplayString()})",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.secondary
        )
    }
}

@Composable
fun IngredientsSection(
    ingredients: List<IngredientItem>,
    servings: Int,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        IngredientsHeader(servings = servings)
        ingredients.forEach { ingredient ->
            IngredientRow(ingredient = ingredient)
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
    step: StepItem,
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
            text = step.description,
            style = Typography.bodySmall,
            color = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun StepsSection(
    steps: List<StepItem>,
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

        Text(
            text = "+ Add a tip",
            style = Typography.labelSmall,
            color = MaterialTheme.colorScheme.secondary,
            modifier = Modifier
                .padding(end = 16.dp)
                .clickable(onClick = onAddTipClick)
        )
    }
}

@Composable
fun TipCard(
    tip: TipItem,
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
        Icon(
            imageVector = Icons.Filled.Lightbulb,
            contentDescription = "Tip Icon",
            tint = Color(0xFFFFECB3),
            modifier = Modifier
                .size(34.dp)
                .padding(top = 2.dp)
        )

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = tip.tip,
                style = Typography.bodyMedium,
                color = Black
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Image(
                    painter = painterResource(tip.author.imageRes),
                    contentDescription = tip.author.fullname,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                )

                Text(
                    text = tip.author.fullname,
                    style = Typography.bodyMedium,
                    color = Black
                )
            }
        }
    }
}

@Composable
fun TipSection(
    tips: List<TipItem>,
    onAddTipClick: () -> Unit,
    onViewMoreTipsClick: () -> Unit,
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

        visibleTips.forEach { tip ->
            TipCard(
                tip = tip,
                modifier = Modifier
                    .padding(start = 16.dp, end = 16.dp)
            )
        }

        if(tips.size > 3) {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                CustomButton(
                    text = "View more tips (${tips.size})",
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
fun ReviewsHeader(
    onAddReviewClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Reviews",
            style = Typography.titleMedium,
            color = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.padding(start = 16.dp)
        )

        Text(
            text = "+ Add a tip",
            style = Typography.labelSmall,
            color = MaterialTheme.colorScheme.secondary,
            modifier = Modifier
                .padding(end = 16.dp)
                .clickable(onClick = onAddReviewClick)
        )
    }
}

@Composable
fun ReviewReplyItem(
    reply: ReviewReply,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 44.dp, top = 8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Image(
                painter = painterResource(id = reply.author.imageRes),
                contentDescription = reply.author.fullname,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
            )

            Text(
                text = reply.author.fullname,
                style = Typography.labelSmall,
                color = MaterialTheme.colorScheme.secondary
            )

            Text(
                text = reply.timeLabel,
                style = Typography.bodySmall,
                color = MaterialTheme.colorScheme.tertiary
            )
        }

        Text(
            text = reply.text,
            style = Typography.bodySmall,
            color = MaterialTheme.colorScheme.secondary
        )

        reply.image?.let { imageRes ->
            Image(
                painter = painterResource(id = imageRes),
                contentDescription = "Reply image",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .clip(RoundedCornerShape(8.dp))
            )
        }
    }
}

@Composable
fun ReviewCard(
    review: ReviewItem,
    modifier: Modifier = Modifier
) {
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
            Image(
                painter = painterResource(id = review.author.imageRes),
                contentDescription = review.author.fullname,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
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
                        text = review.author.fullname,
                        style = Typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.weight(1f)
                    )

                    Text(
                        text = review.timeLabel,
                        style = Typography.bodySmall,
                        color = MaterialTheme.colorScheme.tertiary
                    )
                }

                RatingStars(
                    rating = review.rating,
                    starSize = 18.dp
                )

                if (!review.review.isNullOrBlank()) {
                    Text(
                        text = review.review,
                        style = Typography.bodyMedium,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }

                review.image?.let { imageRes ->
                    Image(
                        painter = painterResource(id = imageRes),
                        contentDescription = "Review image",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                            .clip(RoundedCornerShape(8.dp))
                    )
                }
            }
        }

        if (review.answers.isNotEmpty()) {
            review.answers.forEach { reply ->
                ReviewReplyItem(reply = reply)
            }
        }
    }
}

@Composable
fun ReviewsSection(
    reviews: List<ReviewItem>,
    onAddReviewClick: () -> Unit,
    onViewAllClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val visibleReviews = reviews.take(3)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        ReviewsHeader(
            onAddReviewClick = onAddReviewClick
        )

        visibleReviews.forEachIndexed { index, review ->
            ReviewCard(review = review)

            if (index < visibleReviews.lastIndex) {
                HorizontalDivider(
                    thickness = 1.dp,
                    color = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.2f)
                )
            }
        }

        if (reviews.size > 3) {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                CustomButton(
                    text = "View all (${reviews.size})",
                    onClick = onViewAllClick
                )
            }
        } else {
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}
