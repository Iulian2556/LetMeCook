package com.example.letmecook.ui.components.editComponents

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.letmecook.ui.profile.ProfilePic
import com.example.letmecook.ui.theme.SecondaryWhite

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileImageEditor(
    imageUri: String?,
    firstName: String,
    lastName: String,
    onGalleryClick: () -> Unit,
    onCameraClick: () -> Unit,
    onRemoveClick: () -> Unit
) {
    var showBottomSheet by remember { mutableStateOf(false) }

    EditableProfilePic(
        imageUri = imageUri,
        firstName = firstName,
        lastName = lastName,
        onClick = { showBottomSheet = true }
    )

    if (showBottomSheet) {
        ModalBottomSheet(
            onDismissRequest = { showBottomSheet = false },
            scrimColor = MaterialTheme.colorScheme.scrim.copy(alpha = 0.5f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 32.dp)
            ) {
                Text(
                    text = "Update Profile Picture",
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
                        showBottomSheet = false
                        onGalleryClick()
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
                        showBottomSheet = false
                        onCameraClick()
                    }
                )

                if (!imageUri.isNullOrEmpty()) {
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
                            showBottomSheet = false
                            onRemoveClick()
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun EditableProfilePic(
    imageUri: String?,
    firstName: String,
    lastName: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Int = 100,
) {
    Box(
        contentAlignment = Alignment.BottomEnd,
        modifier = Modifier.clickable { onClick() }
    ) {
        ProfilePic(
            modifier = modifier,
            photoUrl = imageUri,
            firstName = firstName,
            lastName = lastName,
            size = size
        )
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.align(Alignment.BottomEnd)
                .border(2.dp, Color.White, CircleShape)
        ) {
            Icon(
                imageVector = Icons.Filled.CameraAlt,
                contentDescription = "Change Picture",
                tint = SecondaryWhite,
                modifier = Modifier.padding(6.dp)
            )
        }
    }
}