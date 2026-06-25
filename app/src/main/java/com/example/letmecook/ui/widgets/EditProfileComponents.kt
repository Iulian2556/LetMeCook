package com.example.letmecook.ui.widgets

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.PopupProperties
import com.example.letmecook.model.CookingRole
import com.example.letmecook.ui.theme.CustomButton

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
                        headlineContent = { Text("Remove Picture", color = MaterialTheme.colorScheme.error) },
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
        ) {
            Icon(
                imageVector = Icons.Filled.CameraAlt,
                contentDescription = "Change Picture",
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.padding(6.dp)
            )
        }
    }
}

@Composable
fun StyledTextField(
    text: String,
    onTextChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    isError: Boolean = false,
    singleLine: Boolean = true,
    maxLength: Int? = null,
    placeholderText: String? = null,
    icon: ImageVector? = null,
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
            singleLine = singleLine,
            minLines = if (singleLine) 1 else 4,
            shape = RoundedCornerShape(9.dp),
            leadingIcon = icon?.let {
                {
                    Icon(
                        imageVector = it,
                        contentDescription = null,
                        tint = colorScheme.primary
                    )
                }
            },
            placeholder = placeholderText?.let {
                {
                    Text(
                        text = it,
                        color = colorScheme.primary
                    )
                }
            },
            isError = isError,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.Red.copy(alpha = 0.1f),
                unfocusedContainerColor = Color.Red.copy(alpha = 0.1f),
                focusedTextColor = colorScheme.primary,
                unfocusedTextColor = colorScheme.primary,
                focusedBorderColor = colorScheme.primary,
                unfocusedBorderColor = colorScheme.primary,
            ),
        )

        if (maxLength != null) {
            Text(
                text = "${text.length}/$maxLength",
                modifier = Modifier
                    .align(Alignment.End)
                    .padding(top = 4.dp),
                style = MaterialTheme.typography.bodySmall,
                color = colorScheme.primary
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
    errorMessage: String? = null,
    singleLine: Boolean = true,
    maxLength: Int? = null,
    placeholderText: String? = null,
    icon: ImageVector? = null,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = label,
            color = MaterialTheme.colorScheme.primary,
            style = MaterialTheme.typography.labelSmall
        )
        StyledTextField(
            text ?: "",
            onTextChange,
            modifier,
            isError = !errorMessage.isNullOrBlank(),
            singleLine = singleLine,
            maxLength = maxLength,
            placeholderText = placeholderText,
            icon = icon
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

@Composable
fun SelectableChip(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    FilterChip(
        selected = isSelected,
        onClick = onClick,
        label = {
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium,
            )
        },
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = isSelected,
            borderColor = if (isSelected) colorScheme.primary else colorScheme.outline,
            borderWidth = 1.dp
        ),
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = colorScheme.primary,
            selectedLabelColor = colorScheme.onPrimary,
            containerColor = colorScheme.surfaceVariant,
            labelColor = colorScheme.onSurfaceVariant
        )
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ChipSelectionGroup(
    title: String,
    items: Set<String>,
    selectedItems: Set<String>,
    onItemToggle: (String) -> Unit,
    modifier: Modifier = Modifier,
    maxItemsRow: Int = 3
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold
        )

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            maxItemsInEachRow = maxItemsRow
        ) {
            items.forEach { name ->
                SelectableChip(
                    text = name,
                    isSelected = name in selectedItems,
                    onClick = { onItemToggle(name) },
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SearchableAddGroup(
    title: String,
    currentSearchText: String,
    items: Set<String>,
    suggestedItems: Set<String>,
    selectedItems: Set<String>,
    onSearchTextChange: (String) -> Unit,
    onItemToggle: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholderText: String? = null,
    maxItemsRow: Int = 3
) {
    var expanded by remember { mutableStateOf(false) }
    val filteredItems = remember(currentSearchText, items, selectedItems) {
        if (currentSearchText.isBlank()) emptyList()
        else {
            val startsWith = items.filter {
                it !in selectedItems && it.startsWith(currentSearchText, ignoreCase = true)
            }.sorted()

            val contains = items.filter {
                it !in selectedItems &&
                        it.contains(currentSearchText, ignoreCase = true) &&
                        !it.startsWith(currentSearchText, ignoreCase = true)
            }.sorted()

            (startsWith + contains).take(3)
        }
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 6.dp),
        )

        Box(modifier = Modifier.fillMaxWidth()) {
            StyledTextField(
                text = currentSearchText,
                onTextChange = { newText ->
                    expanded = newText.isNotBlank()
                    onSearchTextChange(newText)
                },
                placeholderText = placeholderText,
                icon = Icons.Filled.Search,
            )

            if (filteredItems.isNotEmpty()) {
                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false },
                    properties = PopupProperties(
                        focusable = false,
                        dismissOnBackPress = true,
                        dismissOnClickOutside = true
                    ),
                    modifier = Modifier.fillMaxWidth(0.9f)
                ) {
                    filteredItems.forEach { item ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = item,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium
                                )
                            },
                            onClick = {
                                onItemToggle(item)
                                onSearchTextChange("")
                                expanded = false
                            }
                        )
                    }
                }
            }
        }

        if (selectedItems.isNotEmpty()) {
            FlowRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                maxItemsInEachRow = maxItemsRow
            ) {
                selectedItems.forEach { item ->
                    SelectableChip(
                        text = item,
                        isSelected = true,
                        onClick = { onItemToggle(item) }
                    )
                }
            }
        }

        val visibleSuggested = suggestedItems.filter { it !in selectedItems }
        if (visibleSuggested.isNotEmpty()) {
            Text(
                text = "Most common",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 12.dp, bottom = 4.dp)
            )
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                maxItemsInEachRow = maxItemsRow
            ) {
                visibleSuggested.forEach { name ->
                    SelectableChip(
                        text = name,
                        isSelected = false,
                        onClick = { onItemToggle(name) }
                    )
                }
            }
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LabeledDropDown(
    label: String,
    text: String?,
    onTextChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    errorMessage: String? = null,
    placeholderText: String? = null,
    icon: ImageVector? = null,
) {
    var expanded by remember { mutableStateOf(false) }
    val colorScheme = MaterialTheme.colorScheme

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = label,
            color = colorScheme.primary,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(bottom = 4.dp)
        )

        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = it }
        ) {
            OutlinedTextField(
                value = text ?: "",
                onValueChange = {},
                readOnly = true,
                isError = !errorMessage.isNullOrBlank(),
                placeholder = {
                    if (placeholderText != null) Text(placeholderText)
                },
                leadingIcon = icon?.let { { Icon(it, contentDescription = null) } },
                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                },
                modifier = Modifier
                    .menuAnchor(
                        type = MenuAnchorType.PrimaryNotEditable,
                        enabled = true
                    )
                    .fillMaxWidth(),
                colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(
                    focusedContainerColor = Color.Red.copy(alpha = 0.1f),
                    unfocusedContainerColor = Color.Red.copy(alpha = 0.1f),
                    focusedTextColor = colorScheme.primary,
                    unfocusedTextColor = colorScheme.primary,
                    focusedBorderColor = colorScheme.primary,
                    unfocusedBorderColor = colorScheme.primary,
                )
            )

            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                CookingRole.entries.forEach { role ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = role.displayName,
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        },
                        onClick = {
                            onTextChange(role.displayName)
                            expanded = false
                        },
                        colors = MenuDefaults.itemColors(
                            textColor = colorScheme.primary,
                            leadingIconColor = colorScheme.primary,
                            trailingIconColor = colorScheme.primary
                        )
                    )
                }
            }
        }
    }
}

@Composable
fun UnsavedChangesDialog(
    onDismiss: () -> Unit,
    onDiscard: () -> Unit,
    onSave: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(10.dp),
        containerColor = MaterialTheme.colorScheme.primaryContainer,
        title = { Text(text = "Unsaved Changes", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.secondary) },
        text = { Text(text = "You have unsaved changes. Do you want to save them before leaving?", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.secondary) },
        confirmButton = {
            TextButton(onClick = onSave) {
                CustomButton("Save", onClick = onSave, widthFraction = 0.37f)
            }
        },
        dismissButton = {
            TextButton(onClick = onSave) {
                CustomButton("Discard", onClick = onDiscard, widthFraction = 0.5f, color = Color.White, contentColor = MaterialTheme.colorScheme.primary)
            }
        }
    )
}
