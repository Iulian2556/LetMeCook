package com.example.letmecook.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LightbulbCircle
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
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
import com.example.letmecook.ui.components.common.EmptyMessage
import com.example.letmecook.ui.components.recipeDetailsComponents.AddTipCard
import com.example.letmecook.ui.components.recipeDetailsComponents.TipCard
import com.example.letmecook.ui.components.common.CustomIconButton
import com.example.letmecook.ui.components.common.GuestDialog
import com.example.letmecook.utilities.UiEvent
import com.example.letmecook.viewmodel.TipsVM

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AllTipsScreen(
    viewModel: TipsVM,
    onUserClick: (String) -> Unit,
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

    val tips by viewModel.tips.collectAsStateWithLifecycle()
    val tipForm by viewModel.tipForm.collectAsStateWithLifecycle()
    val currentUserState by viewModel.currentUserState.collectAsState()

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

            CustomIconButton(
                onClick = {
                    if (currentUserState is AuthState.Authenticated) {
                        viewModel.onShowTipForm(true)
                    } else {
                        showGuestDialog = true
                    }
                },
                text = "Add a tip",
                imageVector = Icons.Outlined.AddCircleOutline,
                iconSize = 20.dp,
                layout = 1,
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
                onPostTip = { viewModel.postTip() },
                onCancel = { viewModel.onShowTipForm(false) }
            )
        }
    }
}
