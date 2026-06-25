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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.letmecook.ui.components.common.CustomButton
import com.example.letmecook.ui.components.editComponents.LabeledTextField
import com.example.letmecook.ui.theme.RedPrimary

@Composable
fun ResetPasswordScreen(
    onSendEmailClick: () -> Unit,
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
            text = "",
            onTextChange = {},
            placeholderText = "example@bla.com"
        )

        Spacer(modifier = Modifier.height(20.dp))

        CustomButton(
            text = "Send email",
            onClick = onSendEmailClick,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
