package com.example.letmecook.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LightbulbCircle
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
import androidx.compose.ui.window.Dialog
import com.example.letmecook.ui.components.common.EmptyMessage
import com.example.letmecook.ui.components.recipedetails.AddTipCard
import com.example.letmecook.ui.components.recipedetails.TipCard
import com.example.letmecook.SessionManager
import com.example.letmecook.ui.components.common.GuestDialog
import com.example.letmecook.viewmodel.TipsVM

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AllTipsScreen(
    viewModel: TipsVM,
    onUserClick: (String) -> Unit,
    onPostTipSuccess: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tips by viewModel.tips.collectAsState()
    val tipForm by viewModel.tipForm.collectAsState()
    var showGuestDialog by remember { mutableStateOf(false) }
    Column(modifier = modifier.fillMaxSize()) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Tips",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.secondary,
            )

            Text(
                text = "+ Add a tip",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.clickable {
                    if (SessionManager.currentUserId != null) {
                        viewModel.onShowTipForm(true)
                    } else {
                        showGuestDialog = true
                    }
                }
            )
        }

        Box(modifier = Modifier.weight(1f)) {
            if (tips.isEmpty()) {
                EmptyMessage(
                    icon = Icons.Default.LightbulbCircle,
                    text = "No tips yet... Be the first to add one!"
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(tips) { tip ->
                        TipCard(
                            tip = tip,
                            onUserClick = onUserClick
                        )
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
    if (tipForm.isVisible) {
        Dialog(onDismissRequest = { viewModel.onShowTipForm(false) }) {
            AddTipCard(
                tipFormState = tipForm,
                onContentChange = { viewModel.onContentChanged(it) },
                onPostTip = { viewModel.postTip(onSuccess = onPostTipSuccess) },
                onCancel = { viewModel.onShowTipForm(false) }
            )
        }
    }
}
