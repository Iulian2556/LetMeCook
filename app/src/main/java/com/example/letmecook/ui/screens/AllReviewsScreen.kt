package com.example.letmecook.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Comment
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.letmecook.ui.components.common.EmptyMessage
import com.example.letmecook.ui.components.recipedetails.ReviewCard
import androidx.compose.ui.window.Dialog
import com.example.letmecook.SessionManager
import com.example.letmecook.viewmodel.ReviewsVM
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PhotoLibrary
import com.example.letmecook.ui.components.common.GuestDialog
import com.example.letmecook.ui.components.recipedetails.AddReviewCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AllReviewsScreen(
    viewModel: ReviewsVM,
    isOwner: Boolean,
    onUserClick: (String) -> Unit,
    onPostReviewSuccess: () -> Unit,
    onGalleryClick: () -> Unit,
    onCameraClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val reviews by viewModel.reviews.collectAsState()
    val reviewForm by viewModel.reviewForm.collectAsState()
    val userHasReviewed by viewModel.userHasReviewed.collectAsState()
    var showGuestDialog by remember { mutableStateOf(false) }
    var showBottomSheet by remember { mutableStateOf(false) }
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
                    leadingContent = { Icon(Icons.Default.PhotoLibrary, null) },
                    modifier = Modifier.clickable {
                        showBottomSheet = false
                        onGalleryClick()
                    }
                )
                ListItem(
                    headlineContent = { Text("Take a Picture") },
                    leadingContent = { Icon(Icons.Default.CameraAlt, null) },
                    modifier = Modifier.clickable {
                        showBottomSheet = false
                        onCameraClick()
                    }
                )
                if (reviewForm.imageUrl != null) {
                    ListItem(
                        headlineContent = { Text("Remove Picture", color = MaterialTheme.colorScheme.error) },
                        leadingContent = { Icon(Icons.Default.Delete, null, tint = MaterialTheme.colorScheme.error) },
                        modifier = Modifier.clickable {
                            showBottomSheet = false
                            viewModel.onImageChanged(null)
                        }
                    )
                }
            }
        }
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

            if (!isOwner && !userHasReviewed){
                Text(
                    text = "+ Add a review",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.clickable {
                        if (SessionManager.currentUserId != null) {
                            viewModel.onShowReviewForm(true)
                        } else {
                            showGuestDialog = true
                        }
                    }
                )
            }

        }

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
                            onUserClick = onUserClick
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
                    viewModel.postReview(onSuccess = onPostReviewSuccess)
                },
                onCancel = { viewModel.onShowReviewForm(false) }
            )
        }
    }

}
