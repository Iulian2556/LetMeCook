package com.example.letmecook.ui.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddCircleOutline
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.SubcomposeAsyncImage
import com.example.letmecook.ui.components.common.CustomIconButton
import com.example.letmecook.ui.theme.RedPrimary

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
            firstName = profile.firstName,
            lastName = profile.lastName,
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
    firstName: String,
    lastName: String,
    size: Int = 100,
    onClick: (() -> Unit)? = null
) {
    val initials: String = (if (firstName.isNotEmpty()) firstName.first().uppercase() else "") +
            (if (lastName.isNotEmpty()) lastName.first().uppercase() else "")

    val clickableModifier = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier

    val placeholder = @Composable {
        Box(
            modifier = modifier
                .size(size.dp)
                .clip(CircleShape)
                .then(clickableModifier)
                .background(RedPrimary),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = initials,
                color = Color.White,
                style = MaterialTheme.typography.labelMedium.copy(fontSize = (size / 3).sp)
            )
        }
    }

    if (photoUrl.isNullOrBlank()) {
        placeholder()
    } else {
        val model = if (photoUrl.startsWith("content://") || photoUrl.startsWith("file://")) {
            photoUrl
        } else {
            "file:///android_asset/users/${photoUrl}.jpg"
        }

        SubcomposeAsyncImage(
            model = model,
            contentDescription = "Profile Picture",
            contentScale = ContentScale.Crop,
            modifier = modifier
                .size(size.dp)
                .clip(CircleShape)
                .then(clickableModifier),
            error = { placeholder() },
            loading = { placeholder() }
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
                text = "${profile.firstName} ${profile.lastName}",
                modifier = Modifier.weight(1f, fill = false),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.secondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        AdditionalInfoLine(
            label = "Favorite Cuisine: ",
            value = if (profile.preferences.cultures.isEmpty()) {
                "N/a"
            } else {
                profile.preferences.cultures.joinToString(", ")
            }
        )

        AdditionalInfoLine(
            label = "Crazy for: ",
            value = if (profile.preferences.types.isEmpty()) {
                "N/a"
            } else {
                profile.preferences.types.joinToString(", ")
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
        if (profile.preferences.dietaryRestrictions.isEmpty()) {
            "N/a"
        } else {
            profile.preferences.dietaryRestrictions.joinToString(", ")
        }

    val allergiesText =
        if (profile.preferences.allergies.isEmpty()) {
            "N/a"
        } else {
            profile.preferences.allergies.joinToString(", ")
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
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f)
    )
}

@Composable
fun RecipesSectionHeader(
    modifier: Modifier = Modifier,
    own: Boolean,
    onAddClick: () -> Unit = {}
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        if (own) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Start
            ) {
                Text(
                    text = "Your Recipes",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )
                CustomIconButton(
                    onClick = onAddClick,
                    text = "Add New",
                    imageVector = Icons.Outlined.AddCircleOutline,
                    iconSize = 20.dp,
                    layout = 1
                )
            }
        } else {
            Text(
                text = "Recipes",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary
            )
        }

        Text(
            text = if (own) "You can manage all of your recipes here" else "Explore all the recipes created by this user",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.secondary
        )
    }
}
