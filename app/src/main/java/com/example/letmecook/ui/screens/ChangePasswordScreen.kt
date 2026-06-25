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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.letmecook.ui.components.common.CustomButton
import com.example.letmecook.ui.components.editComponents.LabeledTextField
import com.example.letmecook.utilities.UiEvent
import com.example.letmecook.viewmodel.AuthVM
import com.example.letmecook.viewmodel.LoadingType

@Composable
fun ChangePasswordScreen(
    vm: AuthVM,
    onShowSnackbar: (String, String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    LaunchedEffect(Unit) {
        vm.uiEvents.collect { event ->
            when (event) {
                is UiEvent.ShowSnackbarInfo -> onShowSnackbar(event.message, "0")
                is UiEvent.ShowSnackbarSuccess -> {
                    onShowSnackbar(event.message, "1")
                    onBack()
                }
                is UiEvent.ShowSnackbarWarning -> onShowSnackbar(event.message, "2")
                is UiEvent.ShowSnackbarError -> onShowSnackbar(event.message, "3")
            }
        }
    }

    val loadingType by vm.loadingType.collectAsStateWithLifecycle()
    val isChanging = loadingType == LoadingType.CHANGE_PASSWORD

    val oldPassword by vm.oldPassword.collectAsStateWithLifecycle()
    val newPassword by vm.newPassword.collectAsStateWithLifecycle()
    val repeatNewPassword by vm.repeatNewPassword.collectAsStateWithLifecycle()
    var oldPasswordVisible by remember { mutableStateOf(false) }
    var newPasswordVisible by remember { mutableStateOf(false) }
    var repeatNewPasswordVisible by remember { mutableStateOf(false) }

    val passwordsMatch = newPassword == repeatNewPassword
    val showPasswordError = repeatNewPassword.isNotEmpty() && !passwordsMatch

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 25.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        Text(
            text = "Change your password",
            modifier = Modifier.fillMaxWidth(),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = "To change your password, insert your old password and your new password, then confirm.",
            modifier = Modifier.fillMaxWidth(),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.secondary
        )

        Spacer(modifier = Modifier.height(15.dp))

        LabeledTextField(
            label = "Old Password",
            text = oldPassword,
            onTextChange = vm::setOldPassword,
            placeholderText = "Insert your old password...",
            visualTransformation = if (oldPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                val image = if (oldPasswordVisible)
                    Icons.Filled.Visibility
                else Icons.Filled.VisibilityOff

                IconButton(onClick = { oldPasswordVisible = !oldPasswordVisible }) {
                    Icon(imageVector = image, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                }
            },
            modifier = Modifier.padding(bottom = 10.dp)
        )

        LabeledTextField(
            label = "New Password",
            text = newPassword,
            onTextChange = vm::setNewPassword,
            placeholderText = "Insert your new password...",
            visualTransformation = if (newPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                val image = if (newPasswordVisible)
                    Icons.Filled.Visibility
                else Icons.Filled.VisibilityOff

                IconButton(onClick = { newPasswordVisible = !newPasswordVisible }) {
                    Icon(imageVector = image, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                }
            },
            modifier = Modifier.padding(bottom = 10.dp)
        )

        LabeledTextField(
            label = "Repeat New Password",
            text = repeatNewPassword,
            onTextChange = vm::setRepeatNewPassword,
            placeholderText = "Repeat your new password...",
            errorMessage = if (showPasswordError) "Passwords do not match" else null,
            visualTransformation = if (repeatNewPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                val image = if (repeatNewPasswordVisible)
                    Icons.Filled.Visibility
                else Icons.Filled.VisibilityOff

                IconButton(onClick = { repeatNewPasswordVisible = !repeatNewPasswordVisible }) {
                    Icon(imageVector = image, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                }
            },
            modifier = Modifier.padding(bottom = 10.dp)
        )

        CustomButton(
            text = if (isChanging) "Changing..." else "Confirm",
            onClick = {
                if (passwordsMatch) {
                    vm.changePassword(oldPassword, newPassword)
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !isChanging && oldPassword.isNotBlank() && newPassword.isNotBlank() && repeatNewPassword.isNotBlank() && passwordsMatch
        )
    }
}
