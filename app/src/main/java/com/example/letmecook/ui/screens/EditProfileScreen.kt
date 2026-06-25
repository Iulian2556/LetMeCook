package com.example.letmecook.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.letmecook.data.user.CookingRole
import com.example.letmecook.ui.components.common.CustomButton
import com.example.letmecook.ui.components.common.CustomDialog
import com.example.letmecook.ui.components.editComponents.ChipSelectionGroup
import com.example.letmecook.ui.components.editComponents.LabeledDropDown
import com.example.letmecook.ui.components.editComponents.LabeledTextField
import com.example.letmecook.ui.components.editComponents.ProfileImageEditor
import com.example.letmecook.ui.components.editComponents.SearchableAddGroup
import com.example.letmecook.utilities.UiEvent
import com.example.letmecook.viewmodel.EditUserProfileVM

@Composable
fun EditProfileScreen(
    vm: EditUserProfileVM,
    modifier: Modifier = Modifier,
    onGalleryClick: () -> Unit,
    onCameraClick: () -> Unit,
    onShowSnackbar: (String, String) -> Unit,
    onBack: () -> Unit
) {
    LaunchedEffect(Unit) {
        vm.uiEvents.collect { event ->
            when (event) {
                is UiEvent.ShowSnackbarInfo -> {
                    onShowSnackbar(event.message, "0")
                }
                is UiEvent.ShowSnackbarSuccess -> {
                    onShowSnackbar(event.message, "1")
                    onBack()
                }
                is UiEvent.ShowSnackbarWarning -> {
                    onShowSnackbar(event.message, "2")
                }
                is UiEvent.ShowSnackbarError -> {
                    onShowSnackbar(event.message, "3")
                }
            }
        }
    }


    val userProfile by vm.userProfile.collectAsStateWithLifecycle()
    val user = userProfile ?: return
    val isRegistering by vm.isRegistering.collectAsStateWithLifecycle()
    val isSaving by vm.isSaving.collectAsStateWithLifecycle()
    val personalInformations: @Composable () -> Unit = { PresonalInformations(vm) }
    val preferencesSection: @Composable () -> Unit = { Preferences(vm) }

    val hasUnsavedChanges by vm.hasUnsavedChanges.collectAsStateWithLifecycle()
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
                vm.cancelEditing()
                onBack()
            },
            title = "Unsaved changes",
            text = "If you leave without saving your changes, they will be lost.",
            confirmButtonText = "Discard",
            dismissButtonText = "Cancel"
        )
    }

    BoxWithConstraints {
        val isPortrait = this.maxHeight > this.maxWidth
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp),
            modifier = modifier
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            ProfileImageEditor(
                imageUri = user.profilePicUrl,
                firstName = user.firstName,
                lastName = user.lastName,
                onGalleryClick = onGalleryClick,
                onCameraClick = onCameraClick,
                onRemoveClick = { vm.removePhoto() }
            )

            Column(
                horizontalAlignment = if (isPortrait) Alignment.Start else Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (isRegistering) "Welcome to LetMeCook!" else "Your Profile",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = if (isRegistering) "Let's set up your profile to get started" else "Something new? Update your profile here",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.secondary
                )
            }


            if (isPortrait) {
                Column(
                    horizontalAlignment = Alignment.Start,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    personalInformations()
                    preferencesSection()
                }
            } else {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        personalInformations()
                    }

                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        preferencesSection()
                    }
                }
            }

            CustomButton(
                text = if (isSaving) "Saving..." else (if (isRegistering) "Complete Setup" else "Save"),
                onClick = { vm.saveChanges() },
                enabled = !isSaving
            )
        }
    }
}

@Composable
fun PresonalInformations(
    vm: EditUserProfileVM,
    maxLengthName: Int = 30,
    maxLengthSurname: Int = 30,
    maxLengthNickname: Int = 30,
    maxLengthBio: Int = 150
) {
    val userProfile by vm.userProfile.collectAsStateWithLifecycle()

    val profile = userProfile ?: return

    Column {
        LabeledTextField(
            label = "Name",
            text = profile.firstName,
            onTextChange = vm::setFirstName,
            maxLength = maxLengthName
        )
        LabeledTextField(
            label = "Surname",
            text = profile.lastName,
            onTextChange = vm::setLastName,
            maxLength = maxLengthSurname
        )
        LabeledTextField(
            label = "Nickname",
            text = profile.nickname,
            onTextChange = vm::setNickname,
            maxLength = maxLengthNickname,
        )
    }

    LabeledDropDown(
        label = "Cooking Role",
        selectedItem = profile.cookingRole,
        options = CookingRole.entries.map { it.displayName },
        itemLabel = { it },
        onItemSelected = { selected ->
            val selectedRole = CookingRole.entries.firstOrNull { it.displayName == selected }
            selectedRole?.let { vm.setCookingRole(it) }
        },
    )

    LabeledTextField(
        label = "Bio",
        text = profile.bio,
        onTextChange = vm::setBio,
        singleLine = false,
        maxLength = maxLengthBio,
        placeholderText = "E.g. I'm private cook, love your job and you'll never work a day"
    )
}

@Composable
fun Preferences(vm: EditUserProfileVM) {
    val userProfile by vm.userProfile.collectAsStateWithLifecycle()
    val options by vm.preferenceOptions.collectAsStateWithLifecycle()

    val searchFavoriteText by vm.searchFavorite.collectAsStateWithLifecycle()
    val searchAllergyText by vm.searchAllergies.collectAsStateWithLifecycle()

    val profile = userProfile ?: return

    ChipSelectionGroup(
        title = "Dietary Restrictions (max 2)",
        items = options.dietaryRestrictions,
        selectedItems = profile.dietaryRestrictions.toSet(),
        onItemToggle = { item -> vm.toggleDietary(item) },
        itemContent = { item ->
            Text(
                text = item.name,
                style = MaterialTheme.typography.labelMedium
            )
        }
    )
    ChipSelectionGroup(
        title = "Type (max 2)",
        items = options.types,
        selectedItems = profile.types.toSet(),
        onItemToggle = { item -> vm.toggleType(item) },
        itemContent = { item ->
            Text(
                text = item.name,
                style = MaterialTheme.typography.labelMedium
            )
        }
    )
    ChipSelectionGroup(
        title = "Favourite Cuisine (max 1)",
        items = options.cultures,
        selectedItems = if (profile.favoriteCuisine?.name?.isNotBlank() == true) setOf(profile.favoriteCuisine) else emptySet(),
        onItemToggle = { item -> vm.toggleCulture(item) },
        itemContent = { item ->
            Text(
                text = item.name,
                style = MaterialTheme.typography.labelMedium
            )
        }
    )
    SearchableAddGroup(
        title = "Favorite Ingredients",
        currentSearchText = searchFavoriteText,
        items = options.ingredients,
        suggestedItems = options.suggestedIngredients,
        selectedItems = profile.favoriteIngredients.toSet(),
        onSearchTextChange = vm::updateSearchFavorite,
        onItemToggle = { item -> vm.toggleFavoriteIngredient(item) },
        placeholderText = "P.es. Butter",
    )
    SearchableAddGroup(
        title = "Allergies",
        currentSearchText = searchAllergyText,
        items = options.allergies,
        suggestedItems = options.suggestedAllergies,
        selectedItems = profile.allergies.toSet(),
        onSearchTextChange = vm::updateSearchAllergies,
        onItemToggle = { item -> vm.toggleAllergy(item) },
        placeholderText = "P.es. Butter",
    )
}
