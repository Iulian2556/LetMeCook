package com.example.letmecook.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.example.letmecook.data.AppState
import com.example.letmecook.ui.components.common.CustomButton
import com.example.letmecook.ui.components.editComponents.LabeledTextField
import com.example.letmecook.ui.theme.RedPrimary
import com.example.letmecook.utilities.UiEvent
import com.example.letmecook.viewmodel.AuthVM
import com.example.letmecook.viewmodel.LoadingType

@Composable
fun SignupScreen(
    vm: AuthVM,
    onSignupClick: (String, String) -> Unit,
    onLoginClick: () -> Unit,
    onShowSnackbar: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {

    val uiState by vm.uiState.collectAsState()
    val loadingType by vm.loadingType.collectAsState()

    LaunchedEffect(Unit) {
        vm.uiEvents.collect { event ->
            when (event) {
                is UiEvent.ShowSnackbarInfo -> {
                    onShowSnackbar(event.message, "0")
                }
                is UiEvent.ShowSnackbarSuccess -> {
                    onShowSnackbar(event.message, "1")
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

    val email by vm.signupEmail.collectAsStateWithLifecycle()
    val password by vm.signupPassword.collectAsStateWithLifecycle()
    val repeatPassword by vm.signupRepeatPassword.collectAsStateWithLifecycle()
    var passwordVisible by remember { mutableStateOf(false) }
    var repeatPasswordVisible by remember { mutableStateOf(false) }

    val passwordsMatch = password == repeatPassword
    val showPasswordError = repeatPassword.isNotEmpty() && !passwordsMatch

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 25.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        AsyncImage(
            model = "https://firebasestorage.googleapis.com/v0/b/g01-letmecook.firebasestorage.app/o/stickers%2FloginSticker.png?alt=media&token=c0f11a08-d822-499a-ac27-daf18af09b84",
            contentDescription = "Chef Cat",
            modifier = Modifier.size(200.dp)
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "Join Let Me Cook!",
            modifier = Modifier.fillMaxWidth(),
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = FontWeight.Bold,
                color = RedPrimary
            )
        )
        Text(
            text = "Create an account to start your culinary journey and save your favorite recipes",
            modifier = Modifier.fillMaxWidth(),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.secondary
        )

        Spacer(modifier = Modifier.height(30.dp))

        LabeledTextField(
            label = "Email",
            text = email,
            onTextChange = vm::setSignupEmail,
            placeholderText = "example@bla.com"
        )

        Spacer(modifier = Modifier.height(10.dp))

        LabeledTextField(
            label = "Password",
            text = password,
            onTextChange = vm::setSignupPassword,
            placeholderText = "Insert your password...",
            visualTransformation = if (passwordVisible) {
                VisualTransformation.None
            } else {
                PasswordVisualTransformation()
            },
            trailingIcon = {
                val image = if (passwordVisible) {
                    Icons.Filled.Visibility
                } else {
                    Icons.Filled.VisibilityOff
                }

                IconButton(
                    onClick = { passwordVisible = !passwordVisible }
                ) {
                    Icon(
                        imageVector = image,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        )

        Spacer(modifier = Modifier.height(10.dp))

        LabeledTextField(
            label = "Repeat Password",
            text = repeatPassword,
            onTextChange = vm::setSignupRepeatPassword,
            placeholderText = "Repeat your password...",
            errorMessage = if (showPasswordError) {
                "Passwords do not match"
            } else {
                null
            },
            visualTransformation = if (repeatPasswordVisible) {
                VisualTransformation.None
            } else {
                PasswordVisualTransformation()
            },
            trailingIcon = {
                val image = if (repeatPasswordVisible) {
                    Icons.Filled.Visibility
                } else {
                    Icons.Filled.VisibilityOff
                }

                IconButton(
                    onClick = {
                        repeatPasswordVisible = !repeatPasswordVisible
                    }
                ) {
                    Icon(
                        imageVector = image,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        )

        Spacer(modifier = Modifier.height(30.dp))

        CustomButton(
            text = if (loadingType == LoadingType.EMAIL_SIGNUP) "Signing up..." else "Sign Up",
            onClick = {
                if (passwordsMatch) {
                    onSignupClick(email, password)
                }
            },
            modifier = Modifier.fillMaxWidth(),
            widthFraction = 1f,
            enabled = email.isNotBlank() && password.isNotBlank() && repeatPassword.isNotBlank() && passwordsMatch && uiState !is AppState.Loading
        )

        Spacer(modifier = Modifier.height(20.dp))

        val annotatedString = buildAnnotatedString {
            withStyle(style = SpanStyle(color = MaterialTheme.colorScheme.secondary)) {
                append("Already have an account? ")
            }
            withStyle(style = SpanStyle(color = RedPrimary, fontWeight = FontWeight.Bold)) {
                append("Login here")
            }
        }

        TextButton(
            onClick = onLoginClick,
            enabled = uiState !is AppState.Loading
        ) {
            Text(text = annotatedString, style = MaterialTheme.typography.bodySmall)
        }

        Spacer(modifier = Modifier.height(20.dp))
    }
}
