package com.example.letmecook.ui.components.editComponents

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.PopupProperties
import com.example.letmecook.data.preferenceOptions.Ingredient

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SearchableAddGroup(
    title: String,
    currentSearchText: String,
    items: Set<Ingredient>,
    suggestedItems: Set<Ingredient>,
    selectedItems: Set<Ingredient>,
    onSearchTextChange: (String) -> Unit,
    onItemToggle: (Ingredient) -> Unit,
    modifier: Modifier = Modifier,
    placeholderText: String? = null,
    maxItemsRow: Int = 3,
    itemLabel: (Ingredient) -> String = { it.name }
) {
    var expanded by remember { mutableStateOf(false) }
    val selectedIds = remember(selectedItems) { selectedItems.map { it.id }.toSet() }

    val filteredItems = remember(currentSearchText, items, selectedIds) {
        if (currentSearchText.isBlank()) emptyList()
        else {
            val startsWith = items.filter {
                it.id !in selectedIds && it.name.startsWith(currentSearchText, ignoreCase = true)
            }.sorted()

            val contains = items.filter {
                it.id !in selectedIds &&
                        it.name.contains(currentSearchText, ignoreCase = true) &&
                        !it.name.startsWith(currentSearchText, ignoreCase = true)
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
                leadingIcon = Icons.Filled.Search,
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
                                    text = item.name,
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
                        label = {
                            Text(
                                text = itemLabel(item),
                                style = MaterialTheme.typography.labelMedium,
                            )
                        },
                        isSelected = true,
                        onClick = { onItemToggle(item) }
                    )
                }
            }
        }

        val visibleSuggested = suggestedItems.filter { it.id !in selectedIds }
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
                        label = {
                            Text(
                                text = name.name,
                                style = MaterialTheme.typography.labelMedium,
                            )
                        },
                        isSelected = false,
                        onClick = { onItemToggle(name) }
                    )
                }
            }
        }
    }
}
