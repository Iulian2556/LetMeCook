package com.example.letmecook.ui.components.common

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImagePickerBottomSheet(
    onDismiss: () -> Unit,
    onTakePhoto: () -> Unit,
    onChooseFromGallery: () -> Unit,
    onRemovePhoto: (() -> Unit)? = null,
    title: String = "Select Image Source"
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        scrimColor = MaterialTheme.colorScheme.scrim.copy(alpha = 0.5f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 32.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(16.dp)
            )

            ListItem(
                headlineContent = { Text("Select from Gallery") },
                leadingContent = {
                    Icon(
                        Icons.Default.PhotoLibrary,
                        contentDescription = null
                    )
                },
                modifier = Modifier.clickable {
                    onDismiss()
                    onChooseFromGallery()
                }
            )
            ListItem(
                headlineContent = { Text("Take a Picture") },
                leadingContent = {
                    Icon(
                        Icons.Default.CameraAlt,
                        contentDescription = null
                    )
                },
                modifier = Modifier.clickable {
                    onDismiss()
                    onTakePhoto()
                }
            )
            if (onRemovePhoto != null) {
                ListItem(
                    headlineContent = {
                        Text(
                            "Remove Picture",
                            color = MaterialTheme.colorScheme.error
                        )
                    },
                    leadingContent = {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error
                        )
                    },
                    modifier = Modifier.clickable {
                        onDismiss()
                        onRemovePhoto()
                    }
                )
            }
        }
    }
}

