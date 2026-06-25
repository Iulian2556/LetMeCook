package com.example.letmecook.ui.screens

import android.content.res.Configuration
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.letmecook.data.ActiveFilter
import com.example.letmecook.data.SortOrder
import com.example.letmecook.data.recipe.Recipe
import com.example.letmecook.ui.components.common.EmptyMessage
import com.example.letmecook.ui.components.editComponents.SelectableChip
import com.example.letmecook.ui.components.filterComponents.CustomizableSearchBar
import com.example.letmecook.ui.components.filterComponents.FilterChipGroup
import com.example.letmecook.ui.components.filterComponents.OptionPicker
import com.example.letmecook.ui.components.recipeComponents.RecipeCard
import com.example.letmecook.ui.theme.StarYellow
import com.example.letmecook.utilities.toTimeLabel
import com.example.letmecook.viewmodel.RecipeListVM

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipeListScreen(
    viewModel: RecipeListVM,
    onRecipeClick: (Recipe) -> Unit,
    modifier: Modifier = Modifier
) {
    val recipes by viewModel.recipes.collectAsStateWithLifecycle()
    val query by viewModel.searchQuery.collectAsStateWithLifecycle()

    val activeFilters by viewModel.activeFilters.collectAsStateWithLifecycle()
    val sortOrder by viewModel.sortOrder.collectAsStateWithLifecycle()
    val availableOptions by viewModel.availableOptions.collectAsStateWithLifecycle()

    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    var showFilterScreen by rememberSaveable { mutableStateOf(false) }

    val gridState = rememberLazyGridState()

    LaunchedEffect(sortOrder, query, activeFilters) {
        gridState.scrollToItem(0)
    }

    if (recipes == null) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
    } else {
        val currentRecipes = recipes!!
        Box(modifier = modifier.fillMaxSize()) {
            if (showFilterScreen) {
                ModalBottomSheet(
                    onDismissRequest = { showFilterScreen = false },
                    sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
                    dragHandle = null,
                    containerColor = MaterialTheme.colorScheme.surface,
                ) {
                    Box(modifier = Modifier.fillMaxHeight(0.80f)) {
                        FilterScreen(
                            viewModel = viewModel,
                            onClose = { showFilterScreen = false },
                            onShowResults = { showFilterScreen = false }
                        )
                    }
                }
            }

            // Track expanded state of search bar
            var isSearchExpanded by rememberSaveable { mutableStateOf(false) }
            val activeFiltersList = remember(activeFilters) { activeFilters.toActiveFiltersList() }

            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    CustomizableSearchBar(
                        query = query,
                        onQueryChange = { viewModel.updateSearchQuery(it) },
                        searchResults = currentRecipes.map { it.title }
                            .sortedWith(compareBy<String> {
                                !it.startsWith(query, ignoreCase = true)
                            }.thenBy { it }).take(5),
                        onResultClick = { clickedTitle ->
                            viewModel.updateSearchQuery(clickedTitle)
                            isSearchExpanded = false
                        },
                        expanded = isSearchExpanded,
                        onExpandedChange = { isSearchExpanded = it },
                        modifier = Modifier.weight(1f),
                        onSearch = { isSearchExpanded = false },
                        leadingIcon = {
                            if (isSearchExpanded) {
                                IconButton(onClick = { isSearchExpanded = false }) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = "Back"
                                    )
                                }
                            } else {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = "Search"
                                )
                            }
                        },
                        trailingIcon = {
                            if (query.isNotEmpty()) {
                                IconButton(
                                    onClick = {
                                        viewModel.updateSearchQuery("")
                                        isSearchExpanded = false
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Clear search"
                                    )
                                }
                            }
                        }
                    )

                    if (!isSearchExpanded) {
                        IconButton(onClick = {
                            viewModel.syncDrafts()
                            showFilterScreen = true
                        }) {
                            Icon(
                                imageVector = Icons.Default.Tune,
                                contentDescription = "Filters",
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                }

                if (!isSearchExpanded && query.isEmpty()) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(5.dp),
                        horizontalAlignment = Alignment.Start
                    ) {
                        Text(
                            text = "Suggested filters",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f)
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val isEasySelected =
                                activeFilters.difficulties.contains(Recipe.DifficultyLevel.EASY)
                            SelectableChip(
                                label = {
                                    Text(
                                        "Easy",
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                },
                                isSelected = isEasySelected,
                                onClick = { viewModel.onFilterChange(ActiveFilter.Difficulty(Recipe.DifficultyLevel.EASY)) }
                            )

                            val isCheapSelected =
                                activeFilters.costRanges.contains(Recipe.CostLevel.CHEAP)
                            SelectableChip(
                                label = {
                                    Text(
                                        "Cheap",
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                },
                                isSelected = isCheapSelected,
                                onClick = { viewModel.onFilterChange(ActiveFilter.Cost(Recipe.CostLevel.CHEAP)) }
                            )

                            availableOptions?.types?.take(10)?.forEach { type ->
                                val isTypeSelected = activeFilters.types.contains(type)
                                SelectableChip(
                                    label = {
                                        Text(
                                            type.name,
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                    },
                                    isSelected = isTypeSelected,
                                    onClick = {
                                        viewModel.onFilterChange(
                                            ActiveFilter.TypeFilter(
                                                type
                                            )
                                        )
                                    }
                                )
                            }
                        }
                    }
                }

                if (activeFiltersList.isNotEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FilterChipGroup(
                            items = activeFiltersList,
                            onRemove = { filter ->
                                when (filter) {
                                    is ActiveFilter.Time -> viewModel.onFilterChange(
                                        ActiveFilter.ResetTime
                                    )

                                    is ActiveFilter.Servings -> viewModel.onFilterChange(
                                        ActiveFilter.ResetServings
                                    )

                                    else -> viewModel.onFilterChange(filter)
                                }
                            },
                            itemContent = { filter ->
                                when (filter) {
                                    is ActiveFilter.Stars -> {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                filter.count.toString(),
                                                style = MaterialTheme.typography.labelMedium
                                            )
                                            Icon(
                                                imageVector = Icons.Default.Star,
                                                contentDescription = null,
                                                tint = StarYellow,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }

                                    is ActiveFilter.Cost -> {
                                        Text(
                                            filter.value.uiLabel,
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                    }

                                    is ActiveFilter.CultureFilter -> {
                                        Text(
                                            filter.culture.name,
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                    }

                                    is ActiveFilter.DietaryRestrictionFilter -> {
                                        Text(
                                            filter.diet.name,
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                    }

                                    is ActiveFilter.Difficulty -> {
                                        Text(
                                            filter.level.uiLabel,
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                    }

                                    is ActiveFilter.Servings -> {
                                        Text(
                                            filter.servings.toString(),
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                    }

                                    is ActiveFilter.StoringOptionFilter -> {
                                        Text(
                                            filter.storingOpt.name,
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                    }

                                    is ActiveFilter.Time -> {
                                        val startText = filter.range.start.toTimeLabel()
                                        val endText =
                                            filter.range.endInclusive.toTimeLabel()

                                        Text(
                                            text = "$startText - $endText",
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                    }

                                    is ActiveFilter.ToggleAllergies -> {
                                        Text(
                                            text = "No ${filter.allergy.name}",
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                    }

                                    is ActiveFilter.ToggleIngredients -> {
                                        Text(
                                            filter.ingredient.name,
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                    }

                                    is ActiveFilter.TypeFilter -> {
                                        Text(
                                            filter.type.name,
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                    }

                                    else -> {}
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )

                        TextButton(
                            onClick = { viewModel.onFilterChange(ActiveFilter.ClearAll) }
                        ) {
                            Text(
                                text = "Clear",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                // Order by Dropdown
                OptionPicker(
                    label = "Order by: ",
                    selectedItem = sortOrder,
                    options = SortOrder.entries,
                    itemLabel = { it.uiLabel },
                    onItemSelected = { viewModel.updateSortOrder(it) }
                )

                if (currentRecipes.isEmpty()) {
                    EmptyMessage(
                        text = "No recipes found matching your criteria. Try adjusting your filters.",
                        icon = Icons.Outlined.Book
                    )
                } else {
                    LazyVerticalGrid(
                        state = gridState,
                        columns = GridCells.Fixed(if (isLandscape) 3 else 2),
                        contentPadding = PaddingValues(vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize().weight(1f)
                    ) {
                        items(
                            items = currentRecipes,
                            key = { it.id }
                        ) { recipe ->
                            RecipeCard(
                                recipe = recipe,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .animateItem()
                                    .padding(bottom = 4.dp),
                                compact = true,
                                onClick = { onRecipeClick(recipe) }
                            )
                        }

                        item {
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                    }
                }
            }
        }
    }
}