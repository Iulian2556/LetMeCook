package com.example.letmecook.ui.screens

import android.content.ActivityNotFoundException
import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.letmecook.data.auth.AuthState
import com.example.letmecook.ui.components.common.AppStateWrapper
import com.example.letmecook.ui.components.common.GuestDialog
import com.example.letmecook.ui.components.common.ImagePickerBottomSheet
import com.example.letmecook.ui.components.recipeDetailsComponents.AddReviewCard
import com.example.letmecook.ui.components.recipeDetailsComponents.AddTipCard
import com.example.letmecook.ui.components.recipeDetailsComponents.InfoChipData
import com.example.letmecook.ui.components.recipeDetailsComponents.IngredientsSection
import com.example.letmecook.ui.components.recipeDetailsComponents.RecipeActionButtonsRow
import com.example.letmecook.ui.components.recipeDetailsComponents.RecipeAuthorSection
import com.example.letmecook.ui.components.recipeDetailsComponents.RecipeDescriptionSection
import com.example.letmecook.ui.components.recipeDetailsComponents.RecipeDuplicatedSection
import com.example.letmecook.ui.components.recipeDetailsComponents.RecipeHeroSection
import com.example.letmecook.ui.components.recipeDetailsComponents.RecipeTitleSection
import com.example.letmecook.ui.components.recipeDetailsComponents.ReviewsSection
import com.example.letmecook.ui.components.recipeDetailsComponents.StepsSection
import com.example.letmecook.ui.components.recipeDetailsComponents.StoringDisclaimerCard
import com.example.letmecook.ui.components.recipeDetailsComponents.TipSection
import com.example.letmecook.utilities.UiEvent
import com.example.letmecook.viewmodel.RecipeDetailsVM
import com.example.letmecook.viewmodel.ReviewsVM
import com.example.letmecook.viewmodel.TipsVM

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipeDetailsScreen(
    modifier: Modifier = Modifier,
    detailsVM: RecipeDetailsVM,
    reviewsVM: ReviewsVM,
    tipsVM: TipsVM,
    onUserClick: (String) -> Unit,
    onShowOriginalAuthor: (String) -> Unit,
    onViewAllTipsClick: () -> Unit,
    onViewAllReviewsClick: () -> Unit,
    onGalleryClick: () -> Unit,
    onCameraClick: () -> Unit,
    onImportDuplicateClick: (String) -> Unit,
    onShowSnackbar: (String, String) -> Unit,
    onBack: () -> Unit
) {

    LaunchedEffect(Unit) {
        tipsVM.uiEvents.collect { event ->
            when (event) {
                is UiEvent.ShowSnackbarInfo -> onShowSnackbar(event.message, "0")
                is UiEvent.ShowSnackbarSuccess -> onShowSnackbar(event.message, "1")
                is UiEvent.ShowSnackbarWarning -> onShowSnackbar(event.message, "2")
                is UiEvent.ShowSnackbarError -> onShowSnackbar(event.message, "3")
            }
        }
    }

    LaunchedEffect(Unit) {
        reviewsVM.uiEvents.collect { event ->
            when (event) {
                is UiEvent.ShowSnackbarInfo -> onShowSnackbar(event.message, "0")
                is UiEvent.ShowSnackbarSuccess -> onShowSnackbar(event.message, "1")
                is UiEvent.ShowSnackbarWarning -> onShowSnackbar(event.message, "2")
                is UiEvent.ShowSnackbarError -> onShowSnackbar(event.message, "3")
            }
        }
    }

    val context = LocalContext.current

    LaunchedEffect(Unit) {
        detailsVM.shareRecipeEvents.collect { shareText ->
            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, shareText)
            }

            val shareIntent = Intent.createChooser(sendIntent, "Share recipe")

            try {
                context.startActivity(shareIntent)
            } catch (_: ActivityNotFoundException) {
                onShowSnackbar("No app available to share this recipe", "3")
            }
        }
    }

    var showGuestDialog by remember { mutableStateOf(false) }
    var showBottomSheet by remember { mutableStateOf(false) }
    val isLiked by detailsVM.isLiked.collectAsStateWithLifecycle()
    val currentRecipe by detailsVM.recipe.collectAsStateWithLifecycle()
    val isOwner by detailsVM.isOwner.collectAsStateWithLifecycle()
    val isCompleted by detailsVM.isCompleted.collectAsStateWithLifecycle()
    val state by detailsVM.state.collectAsStateWithLifecycle()
    val reviewForm by reviewsVM.reviewForm.collectAsStateWithLifecycle()
    val tipForm by tipsVM.tipForm.collectAsStateWithLifecycle()
    val userHasReviewed by reviewsVM.userHasReviewed.collectAsStateWithLifecycle()
    val currentUserState by detailsVM.currentUserState.collectAsStateWithLifecycle()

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
        ImagePickerBottomSheet(
            onDismiss = { showBottomSheet = false },
            onTakePhoto = onCameraClick,
            onChooseFromGallery = {
                onGalleryClick()
            },
            onRemovePhoto = if (reviewForm.imageUrl != null) {
                { reviewsVM.onImageChanged(null) }
            } else null,
            title = "Update Review Picture"
        )
    }

    AppStateWrapper(
        state = state,
        onBack = { onBack() },
        content = {
            val recipe = currentRecipe ?: return@AppStateWrapper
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
                    isLiked = isLiked,
                    onShareClick = {
                        detailsVM.onShareClicked()
                    },
                    onLikeClick = {
                        if (currentUserState is AuthState.Authenticated) detailsVM.onLikeClicked()
                        else showGuestDialog = true
                    },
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
                        onShowOriginal = { onShowOriginalAuthor(recipe.originalAuthor.userId) }
                    )
                }

                RecipeActionButtonsRow(
                    completedText = if (isCompleted) "Completed!" else "Complete",
                    completedIcon = if (isCompleted) Icons.Outlined.CheckCircle else Icons.Outlined.Circle,
                    onCompletedClick = {
                        if (currentUserState is AuthState.Authenticated) detailsVM.onCompletedClicked()
                        else showGuestDialog = true
                    },
                    onImportDuplicateClick = {
                        if (currentUserState is AuthState.Authenticated) onImportDuplicateClick(recipe.id)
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
                        onDismissRequest = { tipsVM.onShowTipForm(false) }
                    ) {
                        AddTipCard(
                            tipFormState = tipForm,
                            onContentChange = { tipsVM.onContentChanged(it) },
                            onPostTip = { tipsVM.postTip() },
                            onCancel = {tipsVM.onShowTipForm(false)}
                        )
                    }
                }

                TipSection(
                    tips = recipe.lastTips,
                    onAddTipClick = {
                        if (currentUserState is AuthState.Authenticated) tipsVM.onShowTipForm(true)
                        else showGuestDialog = true
                    },
                    onViewMoreTipsClick = onViewAllTipsClick,
                    onUserClick = onUserClick
                )

                if (reviewForm.isVisible) {
                    Dialog(
                        onDismissRequest = { reviewsVM.onShowReviewForm(false) }
                    ) {
                        AddReviewCard(
                            formState = reviewForm,
                            onRatingChange = reviewsVM::onRatingChanged,
                            onCommentChange = reviewsVM::onCommentChanged,
                            onImageClick = { showBottomSheet = true },
                            onPostReview = reviewsVM::postReview,
                            onCancel = { reviewsVM.onShowReviewForm(false) }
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
                            if (currentUserState is AuthState.Authenticated) reviewsVM.onShowReviewForm(true)
                            else showGuestDialog = true
                        }
                    },
                    onViewAllClick = onViewAllReviewsClick,
                    onUserClick = onUserClick,
                    modifier = Modifier.padding(top = 16.dp)
                )
            }
        }
    )
}
