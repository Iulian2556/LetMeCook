package com.example.letmecook.ui.screens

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
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.letmecook.data.recipe.Recipe
import com.example.letmecook.ui.common.CustomButton
import com.example.letmecook.ui.common.CustomOutlinedButton
import com.example.letmecook.ui.editComponents.ChipSelectionGroup
import com.example.letmecook.ui.editComponents.IngredientQuantitiesSection
import com.example.letmecook.ui.editComponents.LabeledDropDown
import com.example.letmecook.ui.editComponents.LabeledTextField
import com.example.letmecook.ui.editComponents.SearchableAddGroup
import com.example.letmecook.ui.editComponents.StyledTextField
import com.example.letmecook.ui.newRecipeProposal.ImageSelectionDialog
import com.example.letmecook.ui.newRecipeProposal.PreparationTimeSlider
import com.example.letmecook.ui.newRecipeProposal.SetImageSection
import com.example.letmecook.ui.newRecipeProposal.StoringOptionButton
import com.example.letmecook.ui.recipedetails.RecipeDuplicatedSection
import com.example.letmecook.viewmodel.NewRecipeVM

// onSuccess viene eseguita quando passa la validazione dei vari campi
@Composable
fun NewRecipeProposalScreen(
    vm: NewRecipeVM,
    onSuccess: () -> Unit,
    onError: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val recipe by vm.recipe.collectAsState()
    val ingredientSearchText by vm.ingredientSearchText.collectAsState()
    val allIngredientsNames by vm.allIngredientsNames.collectAsState()

    val showImageDialog by vm.showImageDialog.collectAsState()
    val scope = rememberCoroutineScope()

    if (showImageDialog) {
        ImageSelectionDialog(
            images = vm.availableImages,
            onDismiss = { vm.onCloseImageDialog() },
            onImageSelected = { uri -> vm.onImageChange(uri) }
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
        // immagine della ricetta
        SetImageSection(imageUri = recipe.image, onImageClick = { vm.onOpenImageDialog() })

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
            items = vm.allDietaryOptions,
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
            items = vm.allTypeOptions,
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
            items = vm.allCultureOptions,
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
                            imageVector = Icons.Outlined.Delete,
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
