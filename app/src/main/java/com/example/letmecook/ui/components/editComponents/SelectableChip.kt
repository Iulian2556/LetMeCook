package com.example.letmecook.ui.components.editComponents

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.letmecook.ui.theme.SecondaryDarkGrey
import com.example.letmecook.ui.theme.SecondaryWhite

@Composable
fun SelectableChip(
    label: @Composable (() -> Unit),
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    trailingIcon: ImageVector? = null,
) {
    val colorScheme = MaterialTheme.colorScheme
    FilterChip(
        selected = isSelected,
        onClick = onClick,
        label = label,
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        trailingIcon = trailingIcon?.let {
            {
                Icon(
                    imageVector = it,
                    contentDescription = null,
                    tint = colorScheme.primary
                )
            }
        },
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = isSelected,
            borderColor = if (isSelected) colorScheme.primary else colorScheme.outline,
            borderWidth = 1.dp
        ),
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = colorScheme.primary,
            selectedLabelColor = SecondaryWhite,
            containerColor = colorScheme.surfaceVariant,
            labelColor = colorScheme.secondary.copy(alpha = 0.8f)
        )
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun <T> ChipSelectionGroup(
    items: Iterable<T>,
    selectedItems: Set<T>,
    onItemToggle: (T) -> Unit,
    itemContent: @Composable (T) -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    maxItemsRow: Int = 3
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        if (!title.isNullOrBlank()) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold
            )
        }

        if (items.count() > 0) {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                maxItemsInEachRow = maxItemsRow
            ) {
                items.forEach { item ->
                    SelectableChip(
                        label = { itemContent(item) },
                        isSelected = item in selectedItems,
                        onClick = { onItemToggle(item) },
                        modifier = modifier
                    )
                }
            }
        }
    }
}
