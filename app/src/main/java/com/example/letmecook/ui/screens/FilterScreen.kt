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
import androidx.compose.material.icons.outlined.Stars
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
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
import com.example.letmecook.data.DEF_TIME_RANGE
import com.example.letmecook.data.recipe.Recipe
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
    val activeFilters by viewModel.draftFilters.collectAsStateWithLifecycle()
    val arePreferencesApplied by viewModel.draftArePreferencesApplied.collectAsStateWithLifecycle()
    val availableOptions by viewModel.availableOptions.collectAsStateWithLifecycle()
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
                        if (activeFilters.toActiveFiltersList().isNotEmpty())
                            TextButton(
                                onClick = { viewModel.onFilterChange(ActiveFilter.ClearAll, isDraft = true) }
                            ) {
                                Text(
                                    text = "Clear All",
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                    }
                }

                CustomIconButton(
                    onClick = {
                        if (user == null) {
                            showGuestDialog = true
                        } else {
                            viewModel.onFilterChange(ActiveFilter.ApplyUserPreferences, isDraft = true)
                        }
                    },
                    text = if (arePreferencesApplied) "Personal preferences applied" else "Apply your preferences",
                    imageVector = Icons.Outlined.Stars,
                    iconSize = 24.dp,
                    textSize = 16.sp,
                    layout = 1,
                    enabled = !arePreferencesApplied,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 5.dp)
                )

                ChipSelectionGroup(
                    title = "Cost Range",
                    items = Recipe.CostLevel.entries.toSet(),
                    selectedItems = activeFilters.costRanges,
                    onItemToggle = { viewModel.onFilterChange(ActiveFilter.Cost(it), isDraft = true) },
                    itemContent = { item ->
                        Text(
                            text = item.uiLabel,
                            style = MaterialTheme.typography.labelMedium,
                        )
                    },
                )
                ChipSelectionGroup(
                    title = "Difficulty",
                    items = Recipe.DifficultyLevel.entries.toSet(),
                    selectedItems = activeFilters.difficulties,
                    onItemToggle = { viewModel.onFilterChange(ActiveFilter.Difficulty(it), isDraft = true) },
                    itemContent = { item ->
                        Text(
                            text = item.uiLabel,
                            style = MaterialTheme.typography.labelMedium,
                        )
                    },
                )
                CustomRangeSlider(
                    title = "Time",
                    currentRange = activeFilters.timeRange,
                    valueRange = DEF_TIME_RANGE,
                    steps = 0,
                    onRangeChange = { viewModel.onFilterChange(ActiveFilter.Time(it), isDraft = true) },
                )
                ChipSelectionGroup(
                    title = "Star",
                    items = (1..5).toSet(),
                    selectedItems = activeFilters.stars,
                    onItemToggle = { viewModel.onFilterChange(ActiveFilter.Stars(it), isDraft = true) },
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
                    currentSearchText = activeFilters.ingredientSearchText,
                    items = availableOptions?.ingredients ?: emptySet(),
                    suggestedItems = availableOptions?.ingredients?.take(3)?.toSet() ?: emptySet(),
                    selectedItems = activeFilters.ingredients,
                    onSearchTextChange = {
                        viewModel.onFilterChange(
                            ActiveFilter.SearchIngredients(it), isDraft = true
                        )
                    },
                    onItemToggle = { viewModel.onFilterChange(ActiveFilter.ToggleIngredients(it), isDraft = true) },
                    placeholderText = "P.es. Butter",
                )

                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Number of servings",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold
                    )
                    EditableServingsRow(
                        servings = activeFilters.servings,
                        onServingsChange = { viewModel.onFilterChange(ActiveFilter.Servings(it), isDraft = true) },
                    )
                }

                ChipSelectionGroup(
                    title = "Dietary Restrictions",
                    items = availableOptions?.dietaryRestrictions ?: emptySet(),
                    selectedItems = activeFilters.dietaryRestrictions,
                    onItemToggle = { viewModel.onFilterChange(ActiveFilter.DietaryRestrictionFilter(it), isDraft = true) },
                    itemContent = { item ->
                        Text(
                            text = item.name,
                            style = MaterialTheme.typography.labelMedium,
                        )
                    },
                )
                ChipSelectionGroup(
                    title = "Type",
                    items = availableOptions?.types ?: emptySet(),
                    selectedItems = activeFilters.types,
                    onItemToggle = { viewModel.onFilterChange(ActiveFilter.TypeFilter(it), isDraft = true) },
                    itemContent = { item ->
                        Text(
                            text = item.name,
                            style = MaterialTheme.typography.labelMedium,
                        )
                    },
                )
                ChipSelectionGroup(
                    title = "Culture",
                    items = availableOptions?.cultures ?: emptySet(),
                    selectedItems = activeFilters.cultures,
                    onItemToggle = { viewModel.onFilterChange(ActiveFilter.CultureFilter(it), isDraft = true) },
                    itemContent = { item ->
                        Text(
                            text = item.name,
                            style = MaterialTheme.typography.labelMedium,
                        )
                    },
                )
                SearchableAddGroup(
                    title = "Allergies",
                    currentSearchText = activeFilters.allergySearchText,
                    items = availableOptions?.allergies ?: emptySet(),
                    suggestedItems = availableOptions?.allergies?.take(3)?.toSet() ?: emptySet(),
                    selectedItems = activeFilters.allergies,
                    onSearchTextChange = { viewModel.onFilterChange(ActiveFilter.SearchAllergies(it), isDraft = true) },
                    onItemToggle = { viewModel.onFilterChange(ActiveFilter.ToggleAllergies(it), isDraft = true) },
                    placeholderText = "P.es. Butter",
                    itemLabel = { allergy -> "No ${allergy.name}" }
                )
                ChipSelectionGroup(
                    title = "Storing Options",
                    items = availableOptions?.storingOptions ?: emptySet(),
                    selectedItems = activeFilters.storingOptions,
                    onItemToggle = { viewModel.onFilterChange(ActiveFilter.StoringOptionFilter(it), isDraft = true) },
                    itemContent = { item ->
                        Text(
                            text = item.name,
                            style = MaterialTheme.typography.labelMedium,
                        )
                    },
                )
            }
        }

        CustomOutlinedButton(
            text = "Show Results",
            onClick = {
                viewModel.applyDrafts()
                onShowResults()
            },
            widthFraction = 0.75F
        )
    }
}
