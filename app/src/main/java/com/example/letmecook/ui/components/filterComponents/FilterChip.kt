package com.example.letmecook.ui.components.filterComponents

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.letmecook.ui.components.editComponents.SelectableChip

@Composable
fun FilterChip(
    label: @Composable (() -> Unit),
    onRemove: () -> Unit,
    modifier: Modifier = Modifier
) {
    SelectableChip(
        label = label,
        isSelected = false,
        onClick = onRemove,
        modifier = modifier,
        trailingIcon = Icons.Default.Close,
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun <T> FilterChipGroup(
    items: Iterable<T>,
    onRemove: (T) -> Unit,
    itemContent: @Composable (T) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (items.any()) {
        Row(
            modifier = modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items.forEach { item ->
                FilterChip(
                    label = { itemContent(item) },
                    onRemove = { onRemove(item) }
                )
            }
        }
    }
}
