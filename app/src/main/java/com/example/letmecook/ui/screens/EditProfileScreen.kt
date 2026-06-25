package com.example.letmecook.ui.screens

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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.letmecook.ui.theme.CustomButton
import com.example.letmecook.ui.theme.LetMeCookTheme
import com.example.letmecook.ui.widgets.ChipSelectionGroup
import com.example.letmecook.ui.widgets.LabeledDropDown
import com.example.letmecook.ui.widgets.LabeledTextField
import com.example.letmecook.ui.widgets.ProfileImageEditor
import com.example.letmecook.ui.widgets.SearchableAddGroup
import com.example.letmecook.viewmodel.UserProfileViewModel

@Composable
fun EditProfileScreen(
    vm: UserProfileViewModel,
    modifier: Modifier = Modifier,
    onGalleryClick: () -> Unit,
    onCameraClick: () -> Unit,
    onSaveChanges: () -> Unit,
) {
    val personalInformations: @Composable () -> Unit = { PresonalInformations(vm) }
    val preferencesSection: @Composable () -> Unit = { Preferences(vm) }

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
                imageUri = vm.user.photoURL,
                firstName = vm.user.firstName,
                lastName = vm.user.lastName,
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
                    text = "Your Profile",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Something new? Update your profile here",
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

            CustomButton(text = "Save", onClick = onSaveChanges)
        }
    }
}

@Composable
fun PresonalInformations(
    vm: UserProfileViewModel,
    maxLengthName: Int = 30,
    maxLengthSurname: Int = 30,
    maxLengthNickname: Int = 30,
    maxLengthBio: Int = 150
) {
    Column {
        LabeledTextField(
            label = "Name",
            text = vm.user.firstName,
            onTextChange = vm::setFirstName,
            errorMessage = vm.validation.nameError,
            maxLength = maxLengthName
        )
        LabeledTextField(
            label = "Surname",
            text = vm.user.lastName,
            onTextChange = vm::setLastName,
            errorMessage = vm.validation.surnameError,
            maxLength = maxLengthSurname
        )
        LabeledTextField(
            label = "Nickname",
            text = vm.user.nickname,
            onTextChange = vm::setNickname,
            errorMessage = vm.validation.nicknameError,
            maxLength = maxLengthNickname,
        )
    }

    LabeledDropDown(
        label = "Cooking Role",
        text = vm.user.cookingRole.displayName,
        onTextChange = vm::setCookingRole
    )

    LabeledTextField(
        label = "Bio",
        text = vm.user.bio,
        onTextChange = vm::setBio,
        errorMessage = vm.validation.bioError,
        singleLine = false,
        maxLength = maxLengthBio,
        placeholderText = "E.g. I'm private cook, love your job and you'll never work a day"
    )
}

@Composable
fun Preferences(vm: UserProfileViewModel) {
    ChipSelectionGroup(
        title = "Dietary Restrictions (max 2)",
        items = vm.allDietaryOptions,
        selectedItems = vm.user.dietaryRestrictions,
        onItemToggle = vm::toggleDietary
    )
    ChipSelectionGroup(
        title = "Type (max 2)",
        items = vm.allTypeOptions,
        selectedItems = vm.user.preferences,
        onItemToggle = vm::toggleType
    )
    ChipSelectionGroup(
        title = "Favourite Cuisine (max 1)",
        items = vm.allCultureOptions,
        selectedItems = vm.user.favoriteCuisine,
        onItemToggle = vm::toggleCulture
    )
    SearchableAddGroup(
        title = "Favorite Ingredients",
        currentSearchText = vm.searchFavorite,
        items = vm.allIngredients,
        suggestedItems = emptySet(),
        selectedItems = vm.user.favoriteIngredients,
        onSearchTextChange = vm::updateSearchFavorite,
        onItemToggle = vm::toggleFavoriteIngredient,
        placeholderText = "P.es. Butter",
    )
    SearchableAddGroup(
        title = "Allergies",
        currentSearchText = vm.searchAllergies,
        items = vm.allAllergies,
        suggestedItems = vm.currentSuggestedAllergies,
        selectedItems = vm.user.allergies,
        onSearchTextChange = vm::updateSearchAllergies,
        onItemToggle = vm::toggleAllergy,
        placeholderText = "P.es. Butter",
    )
}


@Preview(showBackground = true)
@Preview(name = "360x750", widthDp = 360, heightDp = 750, showBackground = true)
@Preview(name = "750x360", widthDp = 750, heightDp = 360, showBackground = true)
@Composable
fun EditProfilePreview() {
    val vm = UserProfileViewModel()
    LetMeCookTheme {
        EditProfileScreen(vm, onGalleryClick = {}, onCameraClick = {}, onSaveChanges = {})
    }
}
