package com.example.letmecook.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.example.letmecook.ui.components.editComponents.ChipSelectionGroup
import com.example.letmecook.ui.components.editComponents.IngredientQuantitiesSection
import com.example.letmecook.ui.components.editComponents.LabeledDropDown
import com.example.letmecook.ui.components.editComponents.LabeledTextField
import com.example.letmecook.ui.components.editComponents.SearchableAddGroup
import com.example.letmecook.ui.components.editComponents.StyledTextField
import com.example.letmecook.ui.components.newRecipeProposalComponents.PreparationTimeSlider
import com.example.letmecook.ui.components.newRecipeProposalComponents.SetImageSection
import com.example.letmecook.ui.components.newRecipeProposalComponents.StoringOptionButton
import com.example.letmecook.ui.components.recipedetails.RecipeDuplicatedSection
import com.example.letmecook.viewmodel.NewRecipeVM
import androidx.compose.runtime.collectAsState

// onSuccess viene eseguita quando passa la validazione dei vari campi
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewRecipeProposalScreen(
    vm: NewRecipeVM,
    onGalleryClick: () -> Unit,
    onCameraClick: () -> Unit,
    onSuccess: () -> Unit,
    onError: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val recipe by vm.recipe.collectAsStateWithLifecycle()
    val ingredientSearchText by vm.ingredientSearchText.collectAsStateWithLifecycle()
    val allIngredientsNames by vm.allIngredientsNames.collectAsStateWithLifecycle()
    val hasUnsavedChanges by vm.hasUnsavedChanges.collectAsStateWithLifecycle()
    val allDietaryOptions by vm.allDietaryOptions.collectAsState()
    val allTypeOptions by vm.allTypeOptions.collectAsState()
    val allCultureOptions by vm.allCultureOptions.collectAsState()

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
                    text = "Update Recipe Picture",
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

                if (recipe.image.isNotBlank()) {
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
                            vm.onImageChange("")
                        }
                    )
                }
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // immagine della ricetta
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

        // nome ricetta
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
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StoringOptionButton(
                    text = "Freezer",
                    isSelected = recipe.storingOptions.contains(0),
                    onClick = { vm.toggleStoringOption(0) }
                )
                StoringOptionButton(
                    text = "Fridge",
                    isSelected = recipe.storingOptions.contains(1),
                    onClick = { vm.toggleStoringOption(1) }
                )
            }
        }
        SearchableAddGroup(
            title = "Ingredients",
            currentSearchText = ingredientSearchText,
            items = allIngredientsNames,
            suggestedItems = vm.commonIngredients,
            selectedItems = recipe.ingredients.map { it.name }.toSet(),
            onSearchTextChange = { vm.onIngredientSearchChange(it) },
            onItemToggle = { vm.toggleIngredient(it) },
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
            itemContent = { name ->
                Text(
                    text = name,
                    style = MaterialTheme.typography.labelMedium,
                )
            },
        )
        ChipSelectionGroup(
            title = "Type",
            items = allTypeOptions,
            selectedItems = if (recipe.type.isBlank()) emptySet() else setOf(recipe.type),
            onItemToggle = { vm.onTypeChange(it) },
            itemContent = { name ->
                Text(
                    text = name,
                    style = MaterialTheme.typography.labelMedium,
                )
            },
        )
        ChipSelectionGroup(
            title = "Culture",
            items = allCultureOptions,
            selectedItems = if (recipe.culture.isBlank()) emptySet() else setOf(recipe.culture),
            onItemToggle = { vm.onCultureChange(it) },
            itemContent = { name ->
                Text(
                    text = name,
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
            text = "Post Recipe",
            onClick = {
                vm.onSave(
                    onSuccess = onSuccess,
                    onError = onError
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp)
        )
    }
}
