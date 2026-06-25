package com.example.letmecook.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.example.letmecook.ui.components.common.CustomButton
import com.example.letmecook.ui.components.common.CustomOutlinedButton
import com.example.letmecook.ui.components.editComponents.LabeledTextField
import com.example.letmecook.ui.theme.RedPrimary

@Composable
fun LoginScreen(
    onLoginClick: () -> Unit,
    onCreateAccountClick: () -> Unit,
    onContinueAsGuestClick: () -> Unit,
    onForgotPasswordClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 25.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        AsyncImage(
            model = "file:///android_asset/stickers/loginSticker.png",
            contentDescription = "Chef Cat",
            modifier = Modifier.size(220.dp)
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "Let your cooking begin!",
            modifier = Modifier.fillMaxWidth(),
            style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 26.sp,
                color = RedPrimary
            )
        )
        Text(
            text = "Discover recipes, follow simple steps, and create something delicious",
            modifier = Modifier.fillMaxWidth(),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.secondary
        )

        Spacer(modifier = Modifier.height(15.dp))

        LabeledTextField(
            label = "Email",
            text = "",
            onTextChange = {},
            placeholderText = "example@bla.com"
        )

        Spacer(modifier = Modifier.height(10.dp))

        LabeledTextField(
            label = "Password",
            text = "",
            onTextChange = {},
            placeholderText = "Insert your password...",
            trailingIcon = Icons.Default.Visibility
        )

        TextButton(
            onClick = onForgotPasswordClick,
            modifier = Modifier.align(Alignment.End),
            contentPadding = PaddingValues(0.dp)
        ) {
            Text(
                text = "Forgot your password?",
                style = MaterialTheme.typography.labelSmall,
                color = RedPrimary
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        CustomButton(
            text = "Login",
            onClick = onLoginClick,
            modifier = Modifier.fillMaxWidth(),
            widthFraction = 1f
        )

        Text(
            modifier = Modifier.padding(vertical = 10.dp),
            text = "Or",
            style = MaterialTheme.typography.bodySmall,
            color = RedPrimary
        )

        CustomOutlinedButton(
            text = "Login with Google",
            onClick = {},
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(10.dp))

        CustomOutlinedButton(
            text = "Continue as guest",
            onClick = onContinueAsGuestClick,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(20.dp))

        val annotatedString = buildAnnotatedString {
            withStyle(style = SpanStyle(color = MaterialTheme.colorScheme.secondary)) {
                append("Still don't have an account? ")
            }
            withStyle(style = SpanStyle(color = RedPrimary, fontWeight = FontWeight.Bold)) {
                append("Click here")
            }
        }

        TextButton(onClick = onCreateAccountClick) {
            Text(text = annotatedString, style = MaterialTheme.typography.bodySmall)
        }

        Spacer(modifier = Modifier.height(20.dp))
    }

}
