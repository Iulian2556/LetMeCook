package com.example.letmecook.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Comment
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.letmecook.ui.common.EmptyMessage
import com.example.letmecook.ui.recipedetails.ReviewCard
import com.example.letmecook.viewmodel.AllReviewsVM

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AllReviewsScreen(
    viewModel: AllReviewsVM,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val reviews by viewModel.reviews.collectAsState()

    if (reviews.isEmpty()) {
        EmptyMessage(
            icon = Icons.AutoMirrored.Filled.Comment,
            text = "No reviews yet... Be the first to share your experience!"
        )
    } else {
        LazyColumn(
            modifier = modifier
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            itemsIndexed(reviews) { index, review ->
                ReviewCard(review = review)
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
