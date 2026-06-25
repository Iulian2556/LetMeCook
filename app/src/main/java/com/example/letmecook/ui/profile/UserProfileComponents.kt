package com.example.letmecook.ui.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage

@Composable
fun ProfileHeader(
    modifier: Modifier = Modifier,
    profile: UserProfileUiState
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        ProfilePic(
            photoUrl = profile.profilePicUrl,
            fullName = profile.fullName,
            size = 100
        )

        Spacer(modifier = Modifier.width(15.dp))

        ProfileInfo(
            modifier = Modifier.weight(1f),
            profile = profile
        )
    }
}

@Composable
fun ProfilePic(
    modifier: Modifier = Modifier,
    photoUrl: String?,
    fullName: String,
    size: Int = 100
) {
    if (photoUrl.isNullOrBlank()) {
        val initials = fullName
            .trim()
            .split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercase() }

        Box(
            modifier = modifier
                .size(size.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.secondaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = initials,
                color = Color.White,
                style = MaterialTheme.typography.titleLarge
            )
        }
    } else {
        AsyncImage(
            model = "file:///android_asset/${photoUrl}.jpg",
            contentDescription = "Profile Picture",
            contentScale = ContentScale.Crop,
            modifier = modifier
                .size(size.dp)
                .clip(CircleShape),

            )
    }
}

@Composable
fun ProfileInfo(
    modifier: Modifier = Modifier,
    profile: UserProfileUiState
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = profile.fullName,
                modifier = Modifier.weight(1f, fill = false),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.secondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        AdditionalInfoLine(
            label = "Favorite Cuisine: ",
            value = profile.favoriteCuisine.ifBlank { "N/a" }
        )

        AdditionalInfoLine(
            label = "Crazy for: ",
            value = if (profile.preferences.isEmpty()) {
                "N/a"
            } else {
                profile.preferences.joinToString(", ")
            }
        )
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
    profile: UserProfileUiState
) {
    val dietaryRestrictionsText =
        if (profile.dietaryRestrictions.isEmpty()) {
            "N/a"
        } else {
            profile.dietaryRestrictions.joinToString(", ")
        }

    val allergiesText =
        if (profile.allergies.isEmpty()) {
            "N/a"
        } else {
            profile.allergies.joinToString(", ")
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
fun ProfileBio(
    modifier: Modifier = Modifier,
    bio: String
) {
    Text(
        text = "\"${bio.ifBlank { "Bio not available" }}\"",
        modifier = modifier.fillMaxWidth(),
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.secondary
    )
}

@Composable
fun YourRecipesSectionHeader(
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = "Your Recipes",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary
        )

        Text(
            text = "You can see and manage all of your recipes here",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.secondary
        )
    }
}
