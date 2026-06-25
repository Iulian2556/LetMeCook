package com.example.letmecook.ui.components.editComponents

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults.colors
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp

@Composable
fun StyledTextField(
    text: String,
    onTextChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isError: Boolean = false,
    singleLine: Boolean = true,
    maxLength: Int? = null,
    placeholderText: String? = null,
    leadingIcon: ImageVector? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    visualTransformation: VisualTransformation = VisualTransformation.None,
) {
    val colorScheme = MaterialTheme.colorScheme
    Column(modifier = modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = text,
            onValueChange = { newlyTypedText: String ->
                if (maxLength == null || newlyTypedText.length <= maxLength) {
                    onTextChange(newlyTypedText)
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled,
            singleLine = singleLine,
            minLines = if (singleLine) 1 else 4,
            shape = RoundedCornerShape(9.dp),
            leadingIcon = leadingIcon?.let {
                {
                    Icon(
                        imageVector = it,
                        contentDescription = null,
                        tint = if (enabled) colorScheme.primary else colorScheme.primary.copy(alpha = 0.5f)
                    )
                }
            },
            trailingIcon = trailingIcon,
            placeholder = placeholderText?.let {
                {
                    Text(
                        text = it,
                        color = if (enabled) colorScheme.primary.copy(alpha = 0.5f) else colorScheme.primary.copy(alpha = 0.3f)
                    )
                }
            },
            isError = isError,
            visualTransformation = visualTransformation,
            colors = colors(
                focusedContainerColor = colorScheme.primary.copy(alpha = 0.1f),
                unfocusedContainerColor = colorScheme.primary.copy(alpha = 0.1f),
                disabledContainerColor = colorScheme.primary.copy(alpha = 0.05f),
                focusedTextColor = colorScheme.primary,
                unfocusedTextColor = colorScheme.primary,
                disabledTextColor = colorScheme.primary.copy(alpha = 0.6f),
                focusedBorderColor = colorScheme.primary,
                unfocusedBorderColor = colorScheme.primary,
                disabledBorderColor = colorScheme.primary.copy(alpha = 0.3f),
            ),
        )

        if (maxLength != null) {
            Text(
                text = "${text.length}/$maxLength",
                modifier = Modifier
                    .align(Alignment.End)
                    .padding(top = 4.dp),
                style = MaterialTheme.typography.bodySmall,
                color = if (enabled) colorScheme.primary else colorScheme.primary.copy(alpha = 0.5f)
            )
        }
    }
}

@Composable
fun LabeledTextField(
    label: String,
    text: String?,
    onTextChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    errorMessage: String? = null,
    singleLine: Boolean = true,
    maxLength: Int? = null,
    placeholderText: String? = null,
    leadingIcon: ImageVector? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    visualTransformation: VisualTransformation = VisualTransformation.None,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = label,
            color = if (enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
            style = MaterialTheme.typography.labelSmall
        )
        StyledTextField(
            text = text ?: "",
            onTextChange = onTextChange,
            enabled = enabled,
            isError = !errorMessage.isNullOrBlank(),
            singleLine = singleLine,
            maxLength = maxLength,
            placeholderText = placeholderText,
            leadingIcon = leadingIcon,
            trailingIcon = trailingIcon,
            visualTransformation = visualTransformation
        )
        if (!errorMessage.isNullOrBlank())
            Text(
                text = errorMessage,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 4.dp)
            )
    }
}