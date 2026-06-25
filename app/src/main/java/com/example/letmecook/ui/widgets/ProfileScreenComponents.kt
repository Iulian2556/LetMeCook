package com.example.letmecook.ui.widgets

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.example.letmecook.R
import com.example.letmecook.model.UserProfile

@Composable
fun ProfileHeader(
    modifier: Modifier = Modifier,
    userProfile: UserProfile
) {
    Column(
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            ProfilePic(
                photoUrl = userProfile.photoURL,
                firstName = userProfile.firstName,
                lastName = userProfile.lastName,
                size = 100
            )

            Spacer(modifier = Modifier.width(15.dp))

            ProfileInfo(
                modifier = Modifier,
                userProfile = userProfile
            )
        }
    }
}
@Composable
fun ProfilePic(modifier: Modifier = Modifier, photoUrl: String?, firstName: String, lastName: String, size: Int = 100) {
    if (photoUrl.isNullOrEmpty()){
        val initials: String = (if (firstName.isNotEmpty()) firstName.first().uppercase() else "") +
                               (if (lastName.isNotEmpty()) lastName.first().uppercase() else "")

        Box(
            modifier = modifier
                .size(size.dp)
                .clip(CircleShape)
                .background(color = MaterialTheme.colorScheme.secondaryContainer),
            contentAlignment = Alignment.Center) {
            Text(text = initials, color = Color.White, style = MaterialTheme.typography.titleLarge)
        }
    }
    else{
        AsyncImage(
            model = photoUrl,
            contentDescription = "Profile Picture",
            contentScale = ContentScale.Crop,
            modifier = modifier
                .size(size.dp)
                .clip(CircleShape)
        )
    }

}

@Composable
fun ProfileInfo(
    modifier: Modifier = Modifier,
    userProfile: UserProfile
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.Start,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${userProfile.firstName} ${userProfile.lastName}",
                modifier = Modifier.weight(1f, fill = false),
                style = MaterialTheme.typography.labelMedium.copy(fontSize = 13.sp),
                color = MaterialTheme.colorScheme.secondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.width(4.dp))

        }

        FlowRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 5.dp),
            horizontalArrangement = Arrangement.Start
        ) {
            Text(
                text = "Favorite Cuisine: ",
                style = MaterialTheme.typography.labelMedium.copy(fontSize = 13.sp),
                color = MaterialTheme.colorScheme.secondary
            )
            Text(
                text = if (userProfile.favoriteCuisine.isEmpty()) {
                    "N/a"
                } else {
                    userProfile.favoriteCuisine.joinToString(", ")
                },
                style = MaterialTheme.typography.labelMedium.copy(fontSize = 13.sp),
                color = MaterialTheme.colorScheme.primary
            )
        }

        FlowRow (
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 5.dp),
            horizontalArrangement = Arrangement.Start
        ) {
            Text(
                text = "Crazy for: ",
                style = MaterialTheme.typography.labelMedium.copy(fontSize = 13.sp),
                color = MaterialTheme.colorScheme.secondary
            )
            Text(
                text = if (userProfile.preferences.isEmpty()) {
                    "N/a"
                } else {
                    userProfile.preferences.joinToString(", ")
                },
                style = MaterialTheme.typography.labelMedium.copy(fontSize = 13.sp),
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun AdditionalInfoLine(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Text(
        modifier = modifier.fillMaxWidth(),
        text = buildAnnotatedString {
            withStyle(
                style = SpanStyle(color = MaterialTheme.colorScheme.secondary)
            ) {
                append(label)
            }
            withStyle(
                style = SpanStyle(color = MaterialTheme.colorScheme.primary)
            ) {
                append(value)
            }
        },
        style = MaterialTheme.typography.labelMedium.copy(
            fontSize = 13.sp,
            lineHeight = 18.sp
        )
    )
}

@Composable
fun AdditionalProfileInfo(
    modifier: Modifier = Modifier,
    userProfile: UserProfile
) {
    val dietaryRestrictionsText =
        if (userProfile.dietaryRestrictions.isEmpty()) {
            "N/a"
        } else {
            userProfile.dietaryRestrictions.joinToString(", ")
        }

    val allergiesText =
        if (userProfile.allergies.isEmpty()) {
            "N/a"
        } else {
            userProfile.allergies.joinToString(", ")
        }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = "Additional Info",
            style = MaterialTheme.typography.labelMedium.copy(fontSize = 13.sp),
            color = MaterialTheme.colorScheme.primary
        )

        AdditionalInfoLine(
            label = "Dietary Restrictions: ",
            value = dietaryRestrictionsText
        )

        AdditionalInfoLine(
            label = "Allergies: ",
            value = allergiesText
        )
    }
}

@Composable
fun ProfileBio(modifier: Modifier = Modifier, bio: String) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.Start
    ) {
        Text(
            text = "Bio",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = if (bio.isBlank()) "N/a" else bio,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.secondary,
        )
    }
}

@Composable
fun RecipeCard(
    modifier: Modifier = Modifier,
    title: String,
    timeMinutes: Int,
    priceLevel: String,
    rating: Float,
    reviewCount: Int,
    compact: Boolean = false
) {
    val imageHeight      = if (compact) 80.dp  else 110.dp
    val cornerRadius     = if (compact) 12.dp  else 16.dp
    val avatarSize       = if (compact) 30.dp  else 36.dp
    val avatarIconSize   = if (compact) 16.dp  else 20.dp
    val avatarBorder     = if (compact) 1.5.dp else 2.dp
    val avatarPadding    = if (compact) 6.dp   else 10.dp
    val starSize         = if (compact) 16.dp  else 24.dp
    val ratingFontSize   = if (compact) 14.sp  else 18.sp
    val ratingPadding    = if (compact) 4.dp   else 8.dp
    val contentPadding   = if (compact) 8.dp   else 14.dp
    val contentSpacing   = if (compact) 6.dp   else 8.dp
    val metaIconSize     = if (compact) 14.dp  else 18.dp
    val titleStyle       = if (compact) MaterialTheme.typography.labelSmall
    else        MaterialTheme.typography.titleSmall
    val metaStyle        = if (compact) MaterialTheme.typography.labelSmall
    else        MaterialTheme.typography.labelMedium
    val metaSpacing = 16.dp
    val metaIconSpacing  = 4.dp

    Card(
        modifier = modifier,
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
                Box(
                    modifier = Modifier
                        .padding(avatarPadding)
                        .size(avatarSize)
                        .clip(CircleShape)
                        .background(Color(0xFFE0A97A))
                        .border(avatarBorder, Color.White, CircleShape)
                        .align(Alignment.TopStart),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Avatar",
                        tint = Color.White,
                        modifier = Modifier.size(avatarIconSize)
                    )
                }

                Row(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(ratingPadding)
                        .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(4.dp)),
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
                        Text(text = "$timeMinutes min", style = metaStyle, color = MaterialTheme.colorScheme.secondary)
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
                        Text(text = priceLevel, style = metaStyle, color = MaterialTheme.colorScheme.secondary)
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
                tint = if (i <= rating) Color(0xFFFFB800) else Color(0xFFCCCCCC),
                modifier = Modifier.size(starSize)
            )
        }
    }
}

@Composable
fun OtherUserRecipes(
    modifier: Modifier = Modifier,
    nickname: String
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            painter = painterResource(id = R.drawable.cat_chef),
            contentDescription = "Cat Chef Icon",
            modifier = Modifier.size(100.dp)
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "$nickname's Recipes",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "You can see, save and start from these recipes to create your own",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.secondary
            )
        }
    }
}
