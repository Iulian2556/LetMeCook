package com.example.letmecook.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LightbulbCircle
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.letmecook.ui.common.EmptyMessage
import com.example.letmecook.ui.recipedetails.TipCard
import com.example.letmecook.viewmodel.AllTipsVM

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AllTipsScreen(
    viewModel: AllTipsVM,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tips by viewModel.tips.collectAsState()

    if (tips.isEmpty()) {
        EmptyMessage(
            icon = Icons.Default.LightbulbCircle,
            text = "No tips yet... Seems like you're the first one looking for some inspiration!"
        )
    } else {
        LazyColumn(
            modifier = modifier
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(tips) { tip ->
                TipCard(tip = tip)
            }
        }
    }
}
