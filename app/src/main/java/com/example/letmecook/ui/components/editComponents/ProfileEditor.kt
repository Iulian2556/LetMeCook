package com.example.letmecook.ui.components.editComponents

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.letmecook.ui.components.common.ImagePickerBottomSheet
import com.example.letmecook.ui.components.profileComponents.ProfilePic
import com.example.letmecook.ui.theme.SecondaryWhite
import com.example.letmecook.ui.theme.White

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
        ImagePickerBottomSheet(
            onDismiss = { showBottomSheet = false },
            onTakePhoto = onCameraClick,
            onChooseFromGallery = onGalleryClick,
            onRemovePhoto = if (!imageUri.isNullOrEmpty()) onRemoveClick else null,
            title = "Update Profile Picture"
        )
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
                .border(2.dp, White, CircleShape)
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