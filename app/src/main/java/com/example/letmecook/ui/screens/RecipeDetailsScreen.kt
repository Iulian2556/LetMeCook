package com.example.letmecook.ui.screens

import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.runtime.collectAsState
import com.example.letmecook.SessionManager
import com.example.letmecook.data.recipe.Recipe
import com.example.letmecook.data.review.ReviewForm
import com.example.letmecook.data.tip.TipForm
import com.example.letmecook.ui.components.common.GuestDialog
import com.example.letmecook.ui.components.recipedetails.AddReviewCard
import com.example.letmecook.ui.components.recipedetails.AddTipCard
import com.example.letmecook.ui.components.recipedetails.InfoChipData
import com.example.letmecook.ui.components.recipedetails.IngredientsSection
import com.example.letmecook.ui.components.recipedetails.RecipeActionButtonsRow
import com.example.letmecook.ui.components.recipedetails.RecipeAuthorSection
import com.example.letmecook.ui.components.recipedetails.RecipeDescriptionSection
import com.example.letmecook.ui.components.recipedetails.RecipeDuplicatedSection
import com.example.letmecook.ui.components.recipedetails.RecipeHeroSection
import com.example.letmecook.ui.components.recipedetails.RecipeTitleSection
import com.example.letmecook.ui.components.recipedetails.ReviewsSection
import com.example.letmecook.ui.components.recipedetails.StepsSection
import com.example.letmecook.ui.components.recipedetails.StoringDisclaimerCard
import com.example.letmecook.ui.components.recipedetails.TipSection
import com.example.letmecook.viewmodel.TipsVM

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipeDetailsScreen(
    recipe: Recipe,
    reviewForm: ReviewForm,
    tipForm: TipForm,
    tipsViewModel: TipsVM,
    userHasReviewed: Boolean,
    isLiked: Boolean,
    isCompleted: Boolean,
    onLikeClick: () -> Unit,
    onCompletedClick: () -> Unit,
    onImportDuplicateClick: () -> Unit,
    onViewAllTipsClick: () -> Unit,
    onViewAllReviewsClick: () -> Unit,
    onUserClick: (String) -> Unit,
    onShowOriginalAuthor: () -> Unit,
    onRatingChange: (Int) -> Unit,
    onCommentChange: (String) -> Unit,
    onImageChange: (Uri?) -> Unit,
    onShowReviewForm: (Boolean) -> Unit,
    onPostReview: () -> Unit,
    onContentChange: (String) -> Unit,
    onPostTip: () -> Unit,
    onShowTipForm: (Boolean) -> Unit,
    onGalleryClick: () -> Unit,
    onCameraClick: () -> Unit,
    isOwner: Boolean,
    modifier: Modifier = Modifier
) {
    var currentServings by remember { mutableIntStateOf(recipe.servings) }
    val tipForm by tipsViewModel.tipForm.collectAsState()

    var showGuestDialog by remember { mutableStateOf(false) }
    var showBottomSheet by remember { mutableStateOf(false) }

    if (showGuestDialog) {
        GuestDialog(
            onDismiss = { showGuestDialog = false },
            onDiscard = { showGuestDialog = false },
            title = "Logged Feature",
            text = "We are sorry, to complete this action, it requires you to be logged in.",
            dismissButtonText = "Go Back"
        )
    }

    if (showBottomSheet) {
        ModalBottomSheet(
            onDismissRequest = { showBottomSheet = false },
            scrimColor = MaterialTheme.colorScheme.scrim.copy(alpha = 0.5f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 32.dp)
            ) {
                Text(
                    text = "Update Review Picture",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(16.dp)
                )
                ListItem(
                    headlineContent = { Text("Select from Gallery") },
                    leadingContent = {
                        Icon(
                            Icons.Default.PhotoLibrary,
                            contentDescription = null
                        )
                    },
                    modifier = Modifier.clickable {
                        showBottomSheet = false
                        onGalleryClick()
                    }
                )

                ListItem(
                    headlineContent = { Text("Take a Picture") },
                    leadingContent = {
                        Icon(
                            Icons.Default.CameraAlt,
                            contentDescription = null
                        )
                    },
                    modifier = Modifier.clickable {
                        showBottomSheet = false
                        onCameraClick()
                    }
                )

                if (reviewForm.imageUrl != null) {
                    ListItem(
                        headlineContent = {
                            Text(
                                "Remove Picture",
                                color = MaterialTheme.colorScheme.error
                            )
                        },
                        leadingContent = {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error
                            )
                        },
                        modifier = Modifier.clickable {
                            showBottomSheet = false
                            onImageChange(null)
                        }
                    )
                }
            }
        }
    }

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
            isLiked = isLiked,
            onShareClick = {},
            onLikeClick = {if (SessionManager.currentUserId != null) onLikeClick() else showGuestDialog = true},
            showLikeButton = !isOwner
        )

        RecipeTitleSection(recipe.title, recipe.rating, recipe.numReviews)

        RecipeAuthorSection(
            authorFirstName = recipe.author.firstName,
            authorLastName = recipe.author.lastName,
            profilePicUrl = recipe.author.profilePicUrl,
            onAuthorClick = {
                onUserClick(recipe.author.userId)
            }
        )

        if (recipe.originalAuthor != null) {
            RecipeDuplicatedSection(
                authorFirstName = recipe.originalAuthor.firstName,
                authorLastName = recipe.originalAuthor.lastName,
                profilePicUrl = recipe.originalAuthor.profilePicUrl,
                onShowOriginal = onShowOriginalAuthor
            )
        }

        RecipeActionButtonsRow(
            completedText = if (isCompleted) "Completed!" else "Complete",
            completedIcon = if (isCompleted) Icons.Outlined.CheckCircle else Icons.Outlined.Circle,
            onCompletedClick = {
                if (SessionManager.currentUserId != null) onCompletedClick()
                else showGuestDialog = true
            },
            onImportDuplicateClick = {
                if (SessionManager.currentUserId != null) onImportDuplicateClick()
                else showGuestDialog = true
            },
            showDuplicateButton = !isOwner,
            showCompletedButton = !isOwner,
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

        StoringDisclaimerCard(storingOptions = recipe.storingOptions)

        if (tipForm.isVisible) {
            Dialog(
                onDismissRequest = { tipsViewModel.onShowTipForm(false) }
            ) {
                AddTipCard(
                    tipFormState = tipForm,
                    onContentChange = { tipsViewModel.onContentChanged(it) },
                    onPostTip = onPostTip,
                    onCancel = {tipsViewModel.onShowTipForm(false)}
                )
            }
        }

        TipSection(
            tips = recipe.lastTips,
            onAddTipClick = {
                if (SessionManager.currentUserId != null) tipsViewModel.onShowTipForm(true)
                else showGuestDialog = true
            },
            onViewMoreTipsClick = onViewAllTipsClick,
            onUserClick = onUserClick
        )

        if (reviewForm.isVisible) {
            Dialog(
                onDismissRequest = { onShowReviewForm(false) }
            ) {
                AddReviewCard(
                    formState = reviewForm,
                    onRatingChange = onRatingChange,
                    onCommentChange = onCommentChange,
                    onImageClick = { showBottomSheet = true },
                    onPostReview = onPostReview,
                    onCancel = { onShowReviewForm(false) }
                )
            }
        }

        ReviewsSection(
            reviews = recipe.lastReviews,
            numTotalReviews = recipe.numReviews,
            isOwner = isOwner,
            userHasReviewed = userHasReviewed,
            onAddReviewClick = {
                if (!isOwner && !userHasReviewed) {
                    if (SessionManager.currentUserId != null) onShowReviewForm(true)
                    else showGuestDialog = true
                }
            },
            onViewAllClick = onViewAllReviewsClick,
            onUserClick = onUserClick,
            modifier = Modifier.padding(top = 16.dp)
        )
    }
}
