package com.example.letmecook.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.letmecook.data.AppState
import com.example.letmecook.ui.components.common.CustomButton
import com.example.letmecook.ui.components.editComponents.LabeledTextField
import com.example.letmecook.ui.theme.RedPrimary
import com.example.letmecook.utilities.UiEvent
import com.example.letmecook.viewmodel.AuthVM

@Composable
fun ResetPasswordScreen(
    vm: AuthVM,
    onSendEmailClick: (String) -> Unit,
    onShowSnackbar: (String, String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val email by vm.resetPasswordEmail.collectAsStateWithLifecycle()
    val uiState by vm.uiState.collectAsState()
    val isLoading = uiState is AppState.Loading

    LaunchedEffect(Unit) {
        vm.uiEvents.collect { event ->
            when (event) {
                is UiEvent.ShowSnackbarInfo -> {
                    onShowSnackbar(event.message, "0")
                }
                is UiEvent.ShowSnackbarSuccess -> {
                    onShowSnackbar(event.message, "1")
                    onBack()
                }
                is UiEvent.ShowSnackbarWarning -> {
                    onShowSnackbar(event.message, "2")
                }
                is UiEvent.ShowSnackbarError -> {
                    onShowSnackbar(event.message, "3")
                }
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 25.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        Text(
            text = "Reset your password",
            modifier = Modifier.fillMaxWidth(),
            style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = FontWeight.Bold,
                color = RedPrimary
            )
        )
        Text(
            text = "Forgot your password? No problem, insert your email and we will provide to send you a reset procedure",
            modifier = Modifier.fillMaxWidth(),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.secondary
        )

        Spacer(modifier = Modifier.height(15.dp))

        LabeledTextField(
            label = "Email",
            text = email,
            onTextChange = vm::setResetPasswordEmail,
            placeholderText = "example@bla.com",
            enabled = !isLoading
        )

        Spacer(modifier = Modifier.height(20.dp))

        CustomButton(
            text = if (isLoading) "Sending..." else "Send email",
            onClick = { onSendEmailClick(email) },
            modifier = Modifier.fillMaxWidth(),
            enabled = email.isNotBlank() && !isLoading
        )
    }
}
