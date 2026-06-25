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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.letmecook.ui.components.common.CustomButton
import com.example.letmecook.ui.components.editComponents.LabeledTextField

@Composable
fun ChangePasswordScreen(
    modifier: Modifier = Modifier
    ){
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 25.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ){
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
            text = "",
            onTextChange = {},
            placeholderText = "Insert your old password...",
            trailingIcon = Icons.Default.Visibility,
            modifier = Modifier.padding(bottom = 10.dp)
        )

        LabeledTextField(
            label = "New Password",
            text = "",
            onTextChange = {},
            placeholderText = "Insert your new password...",
            trailingIcon = Icons.Default.Visibility,
            modifier = Modifier.padding(bottom = 10.dp)
        )

        CustomButton(
            text = "Confirm",
            onClick = {  }, //TODO when we implement login
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
