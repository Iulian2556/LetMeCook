package com.example.letmecook.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.letmecook.data.recipe.Recipe
import com.example.letmecook.ui.components.common.CustomButton
import com.example.letmecook.ui.components.common.CustomDialog
import com.example.letmecook.ui.components.common.CustomOutlinedButton
import com.example.letmecook.ui.components.common.ImagePickerBottomSheet
import com.example.letmecook.ui.components.editComponents.ChipSelectionGroup
import com.example.letmecook.ui.components.editComponents.IngredientQuantitiesSection
import com.example.letmecook.ui.components.editComponents.LabeledDropDown
import com.example.letmecook.ui.components.editComponents.LabeledTextField
import com.example.letmecook.ui.components.editComponents.SearchableAddGroup
import com.example.letmecook.ui.components.editComponents.StyledTextField
import com.example.letmecook.ui.components.newRecipeProposalComponents.PreparationTimeSlider
import com.example.letmecook.ui.components.newRecipeProposalComponents.SetImageSection
import com.example.letmecook.ui.components.newRecipeProposalComponents.StoringOptionButton
import com.example.letmecook.ui.components.recipeDetailsComponents.RecipeDuplicatedSection
import com.example.letmecook.utilities.UiEvent
import com.example.letmecook.viewmodel.NewRecipeVM


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewRecipeProposalScreen(
    vm: NewRecipeVM,
    onGalleryClick: () -> Unit,
    onCameraClick: () -> Unit,
    onShowSnackbar: (String, String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LaunchedEffect(Unit) {
        vm.uiEvents.collect { event ->
            when (event) {
                is UiEvent.ShowSnackbarInfo -> onShowSnackbar(event.message, "0")
                is UiEvent.ShowSnackbarSuccess -> {
                    onShowSnackbar(event.message, "1")
                    onBack()
                }

                is UiEvent.ShowSnackbarWarning -> onShowSnackbar(event.message, "2")
                is UiEvent.ShowSnackbarError -> onShowSnackbar(event.message, "3")
            }
        }
    }

    val recipe by vm.recipe.collectAsStateWithLifecycle()
    val isSaving by vm.isSaving.collectAsStateWithLifecycle()
    val ingredientSearchText by vm.ingredientSearchText.collectAsStateWithLifecycle()
    val hasUnsavedChanges by vm.hasUnsavedChanges.collectAsStateWithLifecycle()
    val allIngredients by vm.availableIngredients.collectAsStateWithLifecycle()
    val commonIngredients by vm.commonIngredients.collectAsStateWithLifecycle()
    val allStoringOptions by vm.allStoringOptions.collectAsStateWithLifecycle()
    val allDietaryOptions by vm.allDietaryOptions.collectAsStateWithLifecycle()
    val allTypeOptions by vm.allTypeOptions.collectAsStateWithLifecycle()
    val allCultureOptions by vm.allCultureOptions.collectAsStateWithLifecycle()

    var showBottomSheet by remember { mutableStateOf(false) }
    var showBackDialog by remember { mutableStateOf(false) }

    BackHandler(enabled = hasUnsavedChanges) {
        showBackDialog = true
    }

    if (showBackDialog) {
        CustomDialog(
            onDismiss = { showBackDialog = false },
            onDiscard = { showBackDialog = false },
            onConfirm = {
                showBackDialog = false
                showBottomSheet = false
                vm.resetState()
                onBack()
            },
            title = "Unsaved changes",
            text = "If you leave without saving your changes, they will be lost.",
            confirmButtonText = "Discard",
            dismissButtonText = "Cancel"
        )
    }

    if (showBottomSheet) {
        ImagePickerBottomSheet(
            onDismiss = { showBottomSheet = false },
            onTakePhoto = onCameraClick,
            onChooseFromGallery = onGalleryClick,
            onRemovePhoto = if (recipe.image.isNotBlank()) {
                { vm.onImageChange("") }
            } else null,
            title = "Update Recipe Picture"
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SetImageSection(imageUri = recipe.image, onImageClick = { showBottomSheet = true })

        val originalAuthor = recipe.originalAuthor
        if (originalAuthor != null) {
            RecipeDuplicatedSection(
                authorFirstName = originalAuthor.firstName,
                authorLastName = originalAuthor.lastName,
                profilePicUrl = originalAuthor.profilePicUrl.ifEmpty { null },
                onShowOriginal = { /* Optional: handle navigation to original */ }
            )
        }

        LabeledTextField(
            label = "Recipe Name",
            text = recipe.title,
            onTextChange = { vm.onTitleChange(it) },
            maxLength = 30
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            LabeledDropDown(
                label = "Price",
                selectedItem = Recipe.CostLevel.entries
                    .find { it.dbValue == recipe.costRange }
                    ?.uiLabel,
                options = Recipe.CostLevel.entries.map { it.uiLabel },
                onItemSelected = { selected ->
                    val selectedLevel = Recipe.CostLevel.entries
                        .firstOrNull { it.uiLabel == selected }

                    selectedLevel?.let {
                        vm.onPriceChange(it.dbValue)
                    }
                },
                modifier = Modifier.weight(1f),
                placeholderText = "Select",
                itemLabel = { it }
            )

            LabeledDropDown(
                label = "Difficulty",
                selectedItem = Recipe.DifficultyLevel.entries
                    .find { it.dbValue == recipe.difficulty }
                    ?.uiLabel,
                options = Recipe.DifficultyLevel.entries.map { it.uiLabel },
                onItemSelected = { selected ->
                    val selectedLevel = Recipe.DifficultyLevel.entries
                        .firstOrNull { it.uiLabel == selected }

                    selectedLevel?.let {
                        vm.onDifficultyChange(it.dbValue)
                    }
                },
                modifier = Modifier.weight(1f),
                placeholderText = "Select",
                itemLabel = { it }
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                "Time",
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.labelSmall
            )
            PreparationTimeSlider(
                totalMinutes = recipe.prepMinTime,
                onValueChange = vm::onPrepTimeChange,
            )
        }
        LabeledTextField(
            label = "Brief Description",
            text = recipe.description,
            onTextChange = { vm.onDescriptionChange(it) },
            maxLength = 50,
            placeholderText = "E.g. Easy recipe to make spaghetti bolognese"
        )
        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Storing options",
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.labelSmall
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                allStoringOptions.forEach { option ->
                    StoringOptionButton(
                        text = option.name,
                        isSelected = recipe.storingOptions.any { it.id == option.id },
                        onClick = { vm.toggleStoringOption(option) }
                    )
                }
            }
        }
        SearchableAddGroup(
            title = "Ingredients",
            currentSearchText = ingredientSearchText,
            items = allIngredients.toSet(),
            suggestedItems = commonIngredients,
            selectedItems = recipe.ingredients.toSet(),
            onSearchTextChange = { vm.onIngredientSearchChange(it) },
            onItemToggle = { vm.toggleIngredient(it.name) },
            placeholderText = "P.es. Butter",
        )

        IngredientQuantitiesSection(
            servings = recipe.servings,
            onServingsChange = vm::onServingsChange,
            ingredients = recipe.ingredients,
            onQuantityChange = vm::onIngredientQuantityChange
        )
        ChipSelectionGroup(
            title = "Dietary Restrictions",
            items = allDietaryOptions,
            selectedItems = recipe.dietaryRestrictions.toSet(),
            onItemToggle = { vm.toggleDietaryRestriction(it) },
            itemContent = {
                Text(
                    text = it.name,
                    style = MaterialTheme.typography.labelMedium,
                )
            },
        )
        ChipSelectionGroup(
            title = "Type",
            items = allTypeOptions,
            selectedItems = if (recipe.type.name.isBlank()) emptySet() else setOf(recipe.type),
            onItemToggle = { vm.onTypeChange(it) },
            itemContent = {
                Text(
                    text = it.name,
                    style = MaterialTheme.typography.labelMedium,
                )
            },
        )
        ChipSelectionGroup(
            title = "Culture",
            items = allCultureOptions,
            selectedItems = if (recipe.culture.name.isBlank()) emptySet() else setOf(recipe.culture),
            onItemToggle = { vm.onCultureChange(it) },
            itemContent = {
                Text(
                    text = it.name,
                    style = MaterialTheme.typography.labelMedium,
                )
            },
        )
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                "Steps",
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.labelSmall
            )
            recipe.steps.forEachIndexed { index, step ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "${index + 1}.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(top = 16.dp)
                    )
                    StyledTextField(
                        text = step,
                        onTextChange = { vm.onStepChange(index, it) },
                        modifier = Modifier.weight(1f),
                        singleLine = false,
                        maxLength = 150,
                        placeholderText = "Describe this step..."
                    )
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .padding(top = 8.dp)
                            .clickable { vm.removeStep(index) }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete step",
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Delete",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
            CustomOutlinedButton(
                text = "Add Step",
                onClick = { vm.addStep() },
                widthFraction = 1f
            )
        }
        CustomButton(
            text = if (isSaving) "Saving..." else "Post Recipe",
            onClick = { vm.onSave() },
            enabled = !isSaving,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp)
        )
    }
}
