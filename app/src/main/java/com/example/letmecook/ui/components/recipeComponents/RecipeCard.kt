package com.example.letmecook.ui.components.recipeComponents

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import coil3.compose.SubcomposeAsyncImage
import com.example.letmecook.data.recipe.CompactRecipe
import com.example.letmecook.data.recipe.Recipe
import com.example.letmecook.ui.components.profileComponents.ProfilePic
import com.example.letmecook.ui.theme.StarGrey
import com.example.letmecook.ui.theme.StarYellow
import com.example.letmecook.ui.theme.White
import com.example.letmecook.utilities.toTimeLabel

@Composable
fun RecipeCard(
    recipe: Recipe,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    onClick: () -> Unit = {}
) {
    RecipeCardImpl(
        modifier = modifier,
        title = recipe.title,
        imageUrl = recipe.image,
        profilePic = recipe.author.profilePicUrl,
        firstName = recipe.author.firstName,
        lastName = recipe.author.lastName,
        timeMinutes = recipe.prepMinTime,
        priceLevel = recipe.costRange,
        rating = recipe.rating,
        reviewCount = recipe.numReviews,
        compact = compact,
        onClick = onClick
    )
}

@Composable
fun RecipeCard(
    recipe: CompactRecipe,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    onClick: () -> Unit = {}
) {
    RecipeCardImpl(
        modifier = modifier,
        title = recipe.title,
        imageUrl = recipe.image,
        profilePic = recipe.author.profilePicUrl,
        firstName = recipe.author.firstName,
        lastName = recipe.author.lastName,
        timeMinutes = recipe.prepMinTime,
        priceLevel = recipe.costRange,
        rating = recipe.rating,
        reviewCount = recipe.numReviews,
        compact = compact,
        onClick = onClick
    )
}

@Composable
fun RecipeCardImpl(
    modifier: Modifier = Modifier,
    title: String,
    imageUrl: String? = null,
    profilePic : String? = null,
    firstName: String,
    lastName: String,
    timeMinutes: Int,
    priceLevel: Int,
    rating: Float,
    reviewCount: Int,
    compact: Boolean = false,
    onClick: () -> Unit = {}
) {
    val imageHeight = if (compact) 80.dp else 110.dp
    val cornerRadius = if (compact) 12.dp else 16.dp
    val avatarSize = if (compact) 30 else 36
    val avatarBorder = if (compact) 1.5.dp else 2.dp
    val avatarPadding = if (compact) 6.dp else 10.dp
    val starSize = if (compact) 16.dp else 24.dp
    val ratingFontSize = if (compact) 14.sp else 18.sp
    val ratingPadding = if (compact) 4.dp else 8.dp
    val contentPadding = if (compact) 8.dp else 14.dp
    val contentSpacing = if (compact) 6.dp else 8.dp
    val metaIconSize = if (compact) 14.dp else 18.dp
    val titleStyle = if (compact) MaterialTheme.typography.labelSmall
    else MaterialTheme.typography.titleSmall
    val metaStyle = if (compact) MaterialTheme.typography.labelSmall
    else MaterialTheme.typography.labelMedium
    val metaSpacing = 16.dp
    val metaIconSpacing = 4.dp

    val priceText = Recipe.CostLevel.entries.firstOrNull { it.dbValue == priceLevel }
        ?: Recipe.CostLevel.EXPENSIVE

    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(cornerRadius),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(imageHeight)
                    .background(MaterialTheme.colorScheme.secondaryContainer)
            ) {
                if (!imageUrl.isNullOrBlank()) {
                    SubcomposeAsyncImage(
                        model = imageUrl,
                        contentDescription = title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                        error = {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Restaurant,
                                    contentDescription = null,
                                    modifier = Modifier.size(if (compact) 32.dp else 48.dp),
                                    tint = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.4f)
                                )
                            }
                        },
                        loading = {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Restaurant,
                                    contentDescription = null,
                                    modifier = Modifier.size(if (compact) 32.dp else 48.dp),
                                    tint = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.4f)
                                )
                            }
                        }
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Restaurant,
                        contentDescription = null,
                        modifier = Modifier
                            .size(if (compact) 32.dp else 48.dp)
                            .align(Alignment.Center),
                        tint = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.4f)
                    )
                }

                Box(
                    modifier = Modifier
                        .padding(avatarPadding)
                        .clip(CircleShape)
                        .border(avatarBorder, White, CircleShape)
                        .align(Alignment.TopStart),
                    contentAlignment = Alignment.Center
                ) {
                    ProfilePic(
                        photoUrl = profilePic,
                        firstName = firstName,
                        lastName = lastName,
                        size = avatarSize
                    )
                }

                Row(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(ratingPadding)
                        .background(
                            MaterialTheme.colorScheme.primaryContainer,
                            RoundedCornerShape(4.dp)
                        )
                        .padding(horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    FlexibleStarRating(rating = rating, maxStars = 5, starSize = starSize)
                    Text(
                        text = "($reviewCount)",
                        style = MaterialTheme.typography.labelMedium.copy(fontSize = ratingFontSize),
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }

            Column(
                modifier = Modifier.padding(horizontal = contentPadding, vertical = contentPadding),
                verticalArrangement = Arrangement.spacedBy(contentSpacing)
            ) {
                Text(
                    text = title,
                    maxLines = 2,
                    style = titleStyle,
                    color = MaterialTheme.colorScheme.secondary
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(metaSpacing),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(metaIconSpacing)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Info,
                            contentDescription = "Time",
                            modifier = Modifier.size(metaIconSize),
                            tint = MaterialTheme.colorScheme.secondary
                        )
                        Text(
                            text = timeMinutes.toFloat().toTimeLabel(),
                            style = metaStyle,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(metaIconSpacing)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ShoppingCart,
                            contentDescription = "Price",
                            modifier = Modifier.size(metaIconSize),
                            tint = MaterialTheme.colorScheme.secondary
                        )
                        Text(
                            text = priceText.uiLabel,
                            style = metaStyle,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun FlexibleStarRating(
    modifier: Modifier = Modifier,
    rating: Float,
    maxStars: Int = 5,
    starSize: Dp = 24.dp,
) {
    Row(
        modifier = modifier.padding(2.dp),
        horizontalArrangement = Arrangement.spacedBy(1.dp)
    ) {
        for (i in 1..maxStars) {
            Icon(
                imageVector = if (i <= rating) Icons.Filled.Star else Icons.Outlined.Star,
                contentDescription = null,
                tint = if (i <= rating) StarYellow else StarGrey,
                modifier = Modifier.size(starSize)
            )
        }
    }
}
