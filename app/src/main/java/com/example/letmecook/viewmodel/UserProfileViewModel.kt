package com.example.letmecook.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.letmecook.model.CookingRole
import com.example.letmecook.model.UserProfile
import com.example.letmecook.model.UserValidation
import java.util.SortedSet

class UserProfileViewModel : ViewModel() {
    var user by mutableStateOf(
        UserProfile(
            id = 101,
            firstName = "Maria",
            lastName = "Rossi",
            nickname = "mari1961",
            email = "mariarossi@gamil.com",
            cookingRole = CookingRole.FOOD_LOVER,
            bio = "Sono Maria, la mia passione? Cucinare per i miei figli Samuele e Francesco",
            dietaryRestrictions = setOf("Vegan"),
            preferences = setOf("Fish", "Pasta"),
            favoriteCuisine = setOf("Italian"),
            favoriteIngredients = sortedSetOf("Onion", "Garlic", "Eggs", "Potato", "Shrimps"),
            allergies = sortedSetOf("Milk"),
        )
    )
        private set

    var validation by mutableStateOf(UserValidation())
        private set

    var isEditing by mutableStateOf(false)
        private set

    private var backupUser: UserProfile? = null

    val hasUnsavedChanges: Boolean
        get() = backupUser != null && user != backupUser

    fun startEditing() {
        backupUser = user.copy()
        isEditing = true
    }

    fun cancelEditing() {
        backupUser?.let {
            user = it
        }
        isEditing = false
    }

    fun updatePhoto(newUri: String) {
        user = user.copy(photoURL = newUri)
    }

    fun removePhoto() {
        user = user.copy(photoURL = null)
    }

    fun setFirstName(newFirstName: String) {
        user = user.copy(firstName = newFirstName)
    }

    fun setLastName(newLastName: String) {
        user = user.copy(lastName = newLastName)
    }

    fun setNickname(newNickname: String) {
        user = user.copy(nickname = newNickname)
    }

    fun setCookingRole(newDisplayName: String) {
        val matchingRole = CookingRole.entries.find { it.displayName == newDisplayName }

        if (matchingRole != null) {
            user = user.copy(cookingRole = matchingRole)
        }
    }

    fun setBio(newBio: String) {
        user = user.copy(bio = newBio)
    }

    // static options (what the UI draws)
    val allIngredients = sortedSetOf(
        "Onion", "Garlic", "Eggs", "Potato", "Shrimps", "Milk", "Butter",
        "Flour", "Sugar", "Salt", "Pepper", "Oil", "Chicken", "Beef",
        "Pork", "Fish", "Rice", "Pasta", "Tomato", "Cheese", "Bread",
        "Carrots", "Lemon", "Parsley", "Basil", "Oregano", "Cinnamon",
        "Honey", "Vanilla", "Chocolate", "Cream", "Yogurt", "Bacon",
        "Ham", "Mushroom", "Spinach", "Broccoli", "Cucumber", "Zucchini",
        "Bell Pepper", "Avocado", "Ginger", "Soy Sauce", "Vinegar", "Mustard"
    )
    val allDietaryOptions = sortedSetOf("Vegan", "Vegetarian", "Halal")
    val allTypeOptions = sortedSetOf("Appetizer", "Pasta", "Meat", "Fish", "Soup", "Dessert")
    val allCultureOptions =
        sortedSetOf("Indian", "French", "Italian", "Spanish", "British", "Mexican", "Japanese")
    val allAllergies = sortedSetOf(
        "Milk", "Celiac", "Peanuts", "Eggs", "Fish", "Shellfish",
        "Tree Nuts", "Wheat", "Soy", "Sesame", "Mustard", "Celery",
        "Lupin", "Molluscs", "Sulphites", "Butter"
    )
    val allSuggestedAllergies = sortedSetOf("Milk", "Celiac", "Peanuts")
    var currentSuggestedAllergies by mutableStateOf(allSuggestedAllergies - user.allergies)
        private set


    // search queries
    var searchFavorite by mutableStateOf("")
        private set
    var searchAllergies by mutableStateOf("")
        private set

    fun updateSearchFavorite(query: String) {
        searchFavorite = query
    }

    fun updateSearchAllergies(query: String) {
        searchAllergies = query
    }

    // A generic helper function to handle the toggle logic with sets
    private fun Set<String>.toggle(item: String): SortedSet<String> {
        return this.toSortedSet().apply {
            // NOTE: the add returns true if item was added, returns false if the item is already in the set
            if (!add(item)) {
                remove(item)
            }
        }
    }

    fun toggleDietary(item: String) {
        val current = user.dietaryRestrictions
        if (current.contains(item)) {
            user = user.copy(dietaryRestrictions = current - item)
        } else if (current.size < 2) {
            user = user.copy(dietaryRestrictions = current + item)
        }
    }

    fun toggleType(item: String) {
        val current = user.preferences
        if (current.contains(item)) {
            user = user.copy(preferences = current - item)
        } else if (current.size < 2) {
            user = user.copy(preferences = current + item)
        }
    }

    fun toggleCulture(item: String) {
        val current = user.favoriteCuisine
        if (current.contains(item)) {
            user = user.copy(favoriteCuisine = current - item)
        } else {
            user = user.copy(favoriteCuisine = setOf(item))
        }
    }

    fun toggleFavoriteIngredient(item: String) {
        user = user.copy(favoriteIngredients = user.favoriteIngredients.toggle(item))
    }

    fun toggleAllergy(item: String) {
        val isAlreadySelected = user.allergies.contains(item)
        user = user.copy(allergies = user.allergies.toggle(item))

        if (!isAlreadySelected) {
            currentSuggestedAllergies =
                currentSuggestedAllergies.toSortedSet().apply { remove(item) }
            return
        }
        if (allSuggestedAllergies.contains(item)) {
            currentSuggestedAllergies = currentSuggestedAllergies.toSortedSet().apply { add(item) }
        }
    }

    fun isValid(): Boolean {
        var isValid = true
        // Start with a clean slate of null errors
        var newValidation = UserValidation()

        if (user.firstName.isBlank()) {
            newValidation = newValidation.copy(nameError = "Name cannot be empty")
            isValid = false
        }
        if (user.lastName.isBlank()) {
            newValidation = newValidation.copy(surnameError = "Surname cannot be empty")
            isValid = false
        }
        if (user.nickname.isBlank()) {
            newValidation = newValidation.copy(nicknameError = "Nickname cannot be empty")
            isValid = false
        }
        if (user.email.isBlank()) {
            newValidation = newValidation.copy(emailError = "Email cannot be empty")
            isValid = false
        } else if (!user.email.isValidEmail()) {
            newValidation = newValidation.copy(emailError = "Invalid email format")
            isValid = false
        }

        validation = newValidation

        if (isValid) {
            isEditing = false
            backupUser = null
            return true
        }

        return false
    }
}

private val emailRegex =
    Regex("^[a-zA-Z0-9.!#$%&'*+/=?^_`{|}~-]+@[a-zA-Z0-9](?:[a-zA-Z0-9-]{0,61}[a-zA-Z0-9])?(?:\\.[a-zA-Z0-9](?:[a-zA-Z0-9-]{0,61}[a-zA-Z0-9])?)*\$")

internal fun String?.isValidEmail(): Boolean {
    if (this.isNullOrBlank())
        return false

    if (!this.contains('@') || !this.contains('.'))
        return false

    return emailRegex.matches(this)
}
