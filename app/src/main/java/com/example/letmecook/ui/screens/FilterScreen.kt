package com.example.letmecook.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.Stars
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.letmecook.data.ActiveFilter
import com.example.letmecook.data.FilterState
import com.example.letmecook.ui.components.common.CustomIconButton
import com.example.letmecook.ui.components.common.CustomOutlinedButton
import com.example.letmecook.ui.components.common.GuestDialog
import com.example.letmecook.ui.components.editComponents.ChipSelectionGroup
import com.example.letmecook.ui.components.editComponents.CustomRangeSlider
import com.example.letmecook.ui.components.editComponents.EditableServingsRow
import com.example.letmecook.ui.components.editComponents.SearchableAddGroup
import com.example.letmecook.ui.components.recipeComponents.FlexibleStarRating
import com.example.letmecook.viewmodel.RecipeListVM

@Composable
fun FilterScreen(
    viewModel: RecipeListVM,
    onClose: () -> Unit,
    onShowResults: () -> Unit,
    modifier: Modifier = Modifier
) {
    val options by viewModel.filterOptions.collectAsStateWithLifecycle()
    val state by viewModel.filterState.collectAsStateWithLifecycle()
    val user by viewModel.currentUser.collectAsStateWithLifecycle()

    var showGuestDialog by remember { mutableStateOf(false) }

    if (showGuestDialog) {
        GuestDialog(
            onDismiss = { showGuestDialog = false },
            onDiscard = { showGuestDialog = false },
            title = "Logged Feature",
            text = "We are sorry, to apply your preferences, it requires you to be logged in.",
            dismissButtonText = "Go Back"
        )
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp),
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        ElevatedCard(
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(
                defaultElevation = 3.dp
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(16.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Filters",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (state != FilterState()) {
                            TextButton(
                                onClick = { viewModel.onFilterChange(ActiveFilter.ClearAll) }
                            ) {
                                Text(
                                    text = "Clear All",
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        }

                        IconButton(onClick = onClose) {
                            Icon(Icons.Default.Close, contentDescription = "Close Filters")
                        }
                    }
                }

                val arePreferencesApplied = user?.let {
                    state.preferences.copy(ingredientSearchText = "", allergySearchText = "") == it.userPreferences.toPreferenceState()
                } ?: false

                CustomIconButton(
                    onClick = {
                        if (user == null) {
                            showGuestDialog = true
                        } else {
                            viewModel.onFilterChange(ActiveFilter.ApplyUserPreferences)
                        }
                    },
                    text = if (arePreferencesApplied) "Personal preferences applied" else "Apply your preferences",
                    imageVector = Icons.Outlined.Stars,
                    iconSize = 24.dp,
                    textSize = 16.sp,
                    layout = 1,
                    horizontalPadding = 0.dp,
                    enabled = !arePreferencesApplied,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 5.dp)
                )

                ChipSelectionGroup(
                    title = "Cost Range",
                    items = options.costRanges,
                    selectedItems = state.costRanges,
                    onItemToggle = { viewModel.onFilterChange(ActiveFilter.Cost(it)) },
                    itemContent = { name ->
                        Text(
                            text = name.uiLabel,
                            style = MaterialTheme.typography.labelMedium,
                        )
                    },
                )
                ChipSelectionGroup(
                    title = "Difficulty",
                    items = options.difficulties,
                    selectedItems = state.difficulties,
                    onItemToggle = { viewModel.onFilterChange(ActiveFilter.Difficulty(it)) },
                    itemContent = { name ->
                        Text(
                            text = name.uiLabel,
                            style = MaterialTheme.typography.labelMedium,
                        )
                    },
                )
                CustomRangeSlider(
                    title = "Time",
                    currentRange = state.timeRange,
                    valueRange = options.timeRange,
                    steps = 0,
                    onRangeChange = { viewModel.onFilterChange(ActiveFilter.Time(it)) },
                )
                ChipSelectionGroup(
                    title = "Star",
                    items = options.stars,
                    selectedItems = state.stars,
                    onItemToggle = { viewModel.onFilterChange(ActiveFilter.Stars(it)) },
                    itemContent = { starCount ->
                        FlexibleStarRating(
                            rating = starCount.toFloat(),
                            maxStars = starCount,
                            starSize = 16.dp
                        )
                    }
                )
                SearchableAddGroup(
                    title = "Ingredients",
                    currentSearchText = state.preferences.ingredientSearchText,
                    items = options.preferenceOptions.ingredients,
                    suggestedItems = options.preferenceOptions.suggestedIngredients,
                    selectedItems = state.preferences.ingredients,
                    onSearchTextChange = {
                        viewModel.onFilterChange(
                            ActiveFilter.SearchIngredients(
                                it
                            )
                        )
                    },
                    onItemToggle = { viewModel.onFilterChange(ActiveFilter.ToggleIngredients(it)) },
                    placeholderText = "P.es. Butter",
                )

                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Number of servings",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold
                    )
                    EditableServingsRow(
                        servings = state.servings,
                        onServingsChange = { viewModel.onFilterChange(ActiveFilter.Servings(it)) },
                    )
                }

                ChipSelectionGroup(
                    title = "Dietary Restrictions",
                    items = options.preferenceOptions.dietaryRestrictions,
                    selectedItems = state.preferences.dietaryRestrictions,
                    onItemToggle = { viewModel.onFilterChange(ActiveFilter.Dietary(it)) },
                    itemContent = { name ->
                        Text(
                            text = name,
                            style = MaterialTheme.typography.labelMedium,
                        )
                    },
                )
                ChipSelectionGroup(
                    title = "Type",
                    items = options.preferenceOptions.types,
                    selectedItems = state.preferences.types,
                    onItemToggle = { viewModel.onFilterChange(ActiveFilter.Type(it)) },
                    itemContent = { name ->
                        Text(
                            text = name,
                            style = MaterialTheme.typography.labelMedium,
                        )
                    },
                )
                ChipSelectionGroup(
                    title = "Culture",
                    items = options.preferenceOptions.cultures,
                    selectedItems = state.preferences.cultures,
                    onItemToggle = { viewModel.onFilterChange(ActiveFilter.Culture(it)) },
                    itemContent = { name ->
                        Text(
                            text = name,
                            style = MaterialTheme.typography.labelMedium,
                        )
                    },
                )
                SearchableAddGroup(
                    title = "Allergies",
                    currentSearchText = state.preferences.allergySearchText,
                    items = options.preferenceOptions.allergies,
                    suggestedItems = options.preferenceOptions.suggestedAllergies,
                    selectedItems = state.preferences.allergies,
                    onSearchTextChange = { viewModel.onFilterChange(ActiveFilter.SearchAllergies(it)) },
                    onItemToggle = { viewModel.onFilterChange(ActiveFilter.ToggleAllergies(it)) },
                    placeholderText = "P.es. Butter",
                )
                ChipSelectionGroup(
                    title = "Storing Options",
                    items = options.storingOptions,
                    selectedItems = state.storingOptions,
                    onItemToggle = { viewModel.onFilterChange(ActiveFilter.Storing(it)) },
                    itemContent = { name ->
                        Text(
                            text = name.uiLabel,
                            style = MaterialTheme.typography.labelMedium,
                        )
                    },
                )
            }
        }

        CustomOutlinedButton(
            text = "Show Results",
            onClick = onShowResults,
            widthFraction = 0.75F
        )
    }
}
