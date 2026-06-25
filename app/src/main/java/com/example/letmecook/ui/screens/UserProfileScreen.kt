package com.example.letmecook.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.letmecook.model.UserProfile
import com.example.letmecook.ui.theme.CustomButton
import com.example.letmecook.ui.theme.CustomIconButton
import com.example.letmecook.ui.theme.CustomOutlinedButton
import com.example.letmecook.ui.widgets.AdditionalProfileInfo
import com.example.letmecook.ui.widgets.OtherUserRecipes
import com.example.letmecook.ui.widgets.ProfileBio
import com.example.letmecook.ui.widgets.ProfileHeader
import com.example.letmecook.ui.widgets.RecipeCard
import com.example.letmecook.viewmodel.UserProfileViewModel


@Composable
fun UserProfileScreen(type: Int, modifier: Modifier = Modifier, viewModel: UserProfileViewModel) {
    BoxWithConstraints(
        modifier = modifier.fillMaxSize()
    ) {
        val isLandscape = maxWidth > maxHeight
        if (type == 0) {
            UserOwnProfileScreen(Modifier, viewModel.user, isLandscape)
        } else {
            OtherUserProfileScreen(Modifier, viewModel.user, isLandscape)
        }
    }
}

@Composable
fun UserOwnProfileScreen(
    modifier: Modifier = Modifier,
    userProfile: UserProfile,
    isLandscape: Boolean
) {
    val recipes = listOf(
        Triple("Spaghetti Bolognese", 30 to "€", 4f to 87),
        Triple("Polpo e Patate", 60 to "€€€", 5f to 42),
        Triple("Tiramisù", 50 to "€", 5f to 5)
    )
    val columns = if (isLandscape) 2 else 1

    Column(
        horizontalAlignment = Alignment.Start,
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = userProfile.nickname,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.secondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = userProfile.cookingRole.displayName,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (isLandscape) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    ProfileHeader(
                        modifier = Modifier.weight(1f),
                        userProfile = userProfile
                    )

                    AdditionalProfileInfo(
                        modifier = Modifier.weight(1f),
                        userProfile = userProfile
                    )
                }
            } else {
                ProfileHeader(
                    modifier = Modifier.fillMaxWidth(),
                    userProfile = userProfile
                )

                AdditionalProfileInfo(
                    modifier = Modifier.fillMaxWidth(),
                    userProfile = userProfile
                )
            }

            ProfileBio(
                modifier = Modifier.fillMaxWidth(),
                bio = userProfile.bio ?: "Bio not available"
            )
        }

        if (isLandscape) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CustomOutlinedButton(
                    modifier = Modifier.weight(1f),
                    text = "Favourites",
                    onClick = {},
                    imageVector = Icons.Outlined.Star
                )
                CustomOutlinedButton(
                    modifier = Modifier.weight(1f),
                    text = "Completed",
                    onClick = {},
                    imageVector = Icons.Outlined.CheckCircle
                )
            }
        } else {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                CustomOutlinedButton(
                    text = "Favourites",
                    onClick = {},
                    imageVector = Icons.Outlined.Star
                )
                CustomOutlinedButton(
                    text = "Completed",
                    onClick = {},
                    imageVector = Icons.Outlined.CheckCircle
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            recipes.chunked(columns).forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rowItems.forEach { (title, timePrice, ratingReview) ->
                        Box(modifier = Modifier.weight(1f)) {
                            RecipeListItem(
                                title = title,
                                timeMinutes = timePrice.first,
                                priceLevel = timePrice.second,
                                rating = ratingReview.first,
                                reviewCount = ratingReview.second
                            )
                        }
                    }
                    repeat(columns - rowItems.size) {
                        Box(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        CustomButton(
            text = "View all",
            onClick = {},
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
    }
}

@Composable
fun RecipeListItem(
    title: String,
    timeMinutes: Int,
    priceLevel: String,
    rating: Float,
    reviewCount: Int
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {

        Box(modifier = Modifier.weight(1f)) {
            RecipeCard(
                title = title,
                timeMinutes = timeMinutes,
                priceLevel = priceLevel,
                rating = rating,
                reviewCount = reviewCount,
            )
        }

        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            CustomIconButton(
                onClick = {},
                text = "Edit",
                imageVector = Icons.Default.Edit,
                iconSize = 30.dp
            )
            CustomIconButton(
                onClick = {},
                text = "Delete",
                imageVector = Icons.Default.Delete,
                iconSize = 30.dp
            )
        }
    }
}

@Composable
fun OtherUserProfileScreen(
    modifier: Modifier = Modifier,
    userProfile: UserProfile,
    isLandscape: Boolean
) {
    val recipes = listOf(
        Triple("Spaghetti Bolognese", 30 to "€", 4f to 87),
        Triple("Polpo e Patate", 60 to "€€€", 5f to 42),
        Triple("Tiramisù", 50 to "€", 5f to 5)
    )
    val columns = if (isLandscape) 3 else 2

    Column(
        horizontalAlignment = Alignment.Start,
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = userProfile.nickname,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.secondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = userProfile.cookingRole.displayName,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (isLandscape) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    ProfileHeader(
                        modifier = Modifier.weight(1f),
                        userProfile = userProfile
                    )
                }
            } else {
                ProfileHeader(
                    modifier = Modifier.fillMaxWidth(),
                    userProfile = userProfile
                )
            }

            ProfileBio(
                modifier = Modifier.fillMaxWidth(),
                bio = userProfile.bio ?: "Bio not available"
            )

            OtherUserRecipes(nickname = userProfile.firstName)
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                recipes.chunked(columns).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        rowItems.forEach { (title, timePrice, ratingReview) ->
                            RecipeCard(
                                modifier = Modifier.weight(1f),
                                title = title,
                                timeMinutes = timePrice.first,
                                priceLevel = timePrice.second,
                                rating = ratingReview.first,
                                reviewCount = ratingReview.second,
                                compact = true,
                            )
                        }
                        repeat(columns - rowItems.size) {
                            Box(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
        CustomButton(
            text = "View all",
            onClick = {},
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
    }
}
