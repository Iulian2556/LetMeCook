package com.example.letmecook.ui.screens

import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Comment
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.letmecook.data.auth.AuthState
import com.example.letmecook.data.review.ReviewSortOrder
import com.example.letmecook.ui.components.common.CustomIconButton
import com.example.letmecook.ui.components.common.EmptyMessage
import com.example.letmecook.ui.components.common.GuestDialog
import com.example.letmecook.ui.components.common.ImagePickerBottomSheet
import com.example.letmecook.ui.components.filterComponents.OptionPicker
import com.example.letmecook.ui.components.recipeDetailsComponents.AddReplyCard
import com.example.letmecook.ui.components.recipeDetailsComponents.AddReviewCard
import com.example.letmecook.ui.components.recipeDetailsComponents.ReviewCard
import com.example.letmecook.utilities.UiEvent
import com.example.letmecook.viewmodel.ReviewsVM

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AllReviewsScreen(
    viewModel: ReviewsVM,
    isOwner: Boolean,
    onUserClick: (String) -> Unit,
    onGalleryClick: () -> Unit,
    onCameraClick: () -> Unit,
    onShowSnackbar: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    LaunchedEffect(Unit) {
        viewModel.uiEvents.collect { event ->
            when (event) {
                is UiEvent.ShowSnackbarInfo -> onShowSnackbar(event.message, "0")
                is UiEvent.ShowSnackbarSuccess -> {
                    onShowSnackbar(event.message, "1")
                }

                is UiEvent.ShowSnackbarWarning -> onShowSnackbar(event.message, "2")
                is UiEvent.ShowSnackbarError -> onShowSnackbar(event.message, "3")
            }
        }
    }

    val reviews by viewModel.reviews.collectAsStateWithLifecycle()
    val sortOrder by viewModel.sortOrder.collectAsStateWithLifecycle()
    val reviewForm by viewModel.reviewForm.collectAsStateWithLifecycle()
    val replyForm by viewModel.replyForm.collectAsStateWithLifecycle()
    val userHasReviewed by viewModel.userHasReviewed.collectAsStateWithLifecycle()
    val currentUserState by viewModel.currentUserState.collectAsStateWithLifecycle()

    var showGuestDialog by remember { mutableStateOf(false) }
    var showBottomSheet by remember { mutableStateOf(false) }
    if (showBottomSheet) {
        ImagePickerBottomSheet(
            onDismiss = { showBottomSheet = false },
            onTakePhoto = onCameraClick,
            onChooseFromGallery = onGalleryClick,
            onRemovePhoto = if (reviewForm.imageUrl != null) {
                { viewModel.onImageChanged(null) }
            } else null,
            title = "Update Review Picture"
        )
    }

    Column(modifier = modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Reviews",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.secondary,
            )

            if (!isOwner) {
                if (!userHasReviewed) {
                    CustomIconButton(
                        onClick = {
                            if (currentUserState is AuthState.Authenticated) {
                                viewModel.onShowReviewForm(true)
                            } else {
                                showGuestDialog = true
                            }
                        },
                        text = "Add a review",
                        imageVector = Icons.Outlined.AddCircleOutline,
                        iconSize = 20.dp,
                        layout = 1,
                    )
                } else {
                    Text(
                        text = "Already reviewed",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.outline
                    )
                }
            }

        }

        if (reviews.isNotEmpty()) {
            OptionPicker(
                label = "Order by: ",
                selectedItem = sortOrder,
                options = ReviewSortOrder.entries,
                itemLabel = { it.uiLabel },
                onItemSelected = { viewModel.updateSortOrder(it) },
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        Spacer(Modifier.padding(bottom = 10.dp))

        Box(modifier = Modifier.weight(1f)) {
            if (reviews.isEmpty()) {
                EmptyMessage(
                    icon = Icons.AutoMirrored.Filled.Comment,
                    text = "No reviews yet... Be the first to share your experience!"
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    itemsIndexed(reviews) { index, review ->
                        ReviewCard(
                            review = review,
                            onUserClick = onUserClick,
                            onReplyClick = {
                                if (currentUserState is AuthState.Authenticated) {
                                    viewModel.onShowReplyForm(true, review.id)
                                } else {
                                    showGuestDialog = true
                                }
                            }
                        )
                        if (index < reviews.lastIndex) {
                            HorizontalDivider(
                                modifier = Modifier.padding(top = 16.dp),
                                thickness = 1.dp,
                                color = MaterialTheme.colorScheme.outlineVariant
                            )
                        }
                    }
                }
            }
        }
    }
    if (showGuestDialog) {
        GuestDialog(
            onDismiss = { showGuestDialog = false },
            onDiscard = { showGuestDialog = false },
            title = "Logged Feature",
            text = "We are sorry, to complete this action, it requires you to be logged in.",
            dismissButtonText = "Go Back"
        )
    }
    if (reviewForm.isVisible) {
        Dialog(onDismissRequest = { viewModel.onShowReviewForm(false) }) {
            AddReviewCard(
                formState = reviewForm,
                onRatingChange = viewModel::onRatingChanged,
                onCommentChange = viewModel::onCommentChanged,
                onImageClick = { showBottomSheet = true },
                onPostReview = {
                    viewModel.postReview()
                },
                onCancel = { viewModel.onShowReviewForm(false) }
            )
        }
    }
    if (replyForm.isVisible) {
        Dialog(onDismissRequest = { viewModel.onShowReplyForm(false) }) {
            AddReplyCard(
                formState = replyForm,
                onCommentChange = viewModel::onReplyCommentChanged,
                onPostReply = viewModel::postReply,
                onCancel = { viewModel.onShowReplyForm(false) }
            )
        }
    }

}
