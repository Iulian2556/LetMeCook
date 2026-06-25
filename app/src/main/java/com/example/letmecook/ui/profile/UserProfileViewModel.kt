package com.example.letmecook.ui.profile

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.letmecook.SessionManager
import com.example.letmecook.data.PreferenceOptions
import com.example.letmecook.data.culture.Culture
import com.example.letmecook.data.dietaryRestiction.DietaryRestriction
import com.example.letmecook.data.ingredient.Ingredient
import com.example.letmecook.data.recipe.CompactRecipe
import com.example.letmecook.data.recipe.Recipe
import com.example.letmecook.data.review.MyReviewEntry
import com.example.letmecook.data.toggle
import com.example.letmecook.data.type.Type
import com.example.letmecook.data.user.CookingRole
import com.example.letmecook.data.user.UserValidation
import com.example.letmecook.domain.CultureRepository
import com.example.letmecook.domain.DietaryRestrictionRepository
import com.example.letmecook.domain.IngredientRepository
import com.example.letmecook.domain.RecipeRepository
import com.example.letmecook.domain.ReviewRepository
import com.example.letmecook.domain.TypeRepository
import com.example.letmecook.domain.UserRepository
import com.example.letmecook.viewmodel.DEBOUNCE_TIME
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class UserProfileVM(
    val profileId: String?,
    private val userRepository: UserRepository,
    private val recipeRepository: RecipeRepository
) : ViewModel() {
    val isOwner = profileId == SessionManager.currentUserId && SessionManager.currentUserId != null

    val profileUiState: StateFlow<UserProfileUiState?> = userRepository.getUserFlow(profileId)
        .map { it?.toUiState() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    val allOwnedRecipes: StateFlow<List<Recipe>> = recipeRepository.getRecipesByOwner(profileId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    var visibleCount by mutableIntStateOf(PAGE_SIZE)

    val canLoadMore: Boolean
        get() = allOwnedRecipes.value.size > visibleCount


    fun loadMoreRecipes() {
        if (canLoadMore) visibleCount += PAGE_SIZE
    }

    fun deleteRecipe(recipeId: String) {
        if (!isOwner) return
        viewModelScope.launch { recipeRepository.deleteRecipe(recipeId) }
    }

    companion object {
        private const val PAGE_SIZE = 10

        fun provideFactory(
            profileId: String?,
            userRepository: UserRepository,
            recipeRepository: RecipeRepository
        ) = viewModelFactory {
            initializer {
                UserProfileVM(
                    profileId = profileId,
                    userRepository = userRepository,
                    recipeRepository = recipeRepository
                )
            }
        }
    }
}

class EditUserProfileVM(
    private val userRepository: UserRepository,
    private val ingredientRepository: IngredientRepository,
    private val cultureRepository: CultureRepository,
    private val typeRepository: TypeRepository,
    private val dietaryRestrictionRepository: DietaryRestrictionRepository
) : ViewModel() {
    private val _profileUiState = MutableStateFlow(UserProfileUiState())
    val profileUiState = _profileUiState.asStateFlow()
    private var initialProfileUiState = MutableStateFlow<UserProfileUiState?>(null)


    /**
     * Contains the user's data
     */
    var validation by mutableStateOf(UserValidation())
        private set

    private val _searchFavorite = MutableStateFlow("")
    val searchFavorite = _searchFavorite.asStateFlow()
    
    @OptIn(FlowPreview::class)
    val debounceFavorite = _searchFavorite.debounce(DEBOUNCE_TIME).distinctUntilChanged()

    private val _searchAllergies = MutableStateFlow("")
    val searchAllergies = _searchAllergies.asStateFlow()
    
    @OptIn(FlowPreview::class)
    val debounceAllergies = _searchAllergies.debounce(DEBOUNCE_TIME).distinctUntilChanged()

    private val basePreferenceOptions: StateFlow<PreferenceOptions> = combine(
        ingredientRepository.getAllIngredients(),
        cultureRepository.getAllCultures(),
        typeRepository.getAllTypes(),
        dietaryRestrictionRepository.getAllDietaryRestrictions()
    ) { ingredients, cultures, types, dietaries ->
        val namesSet = ingredients.map { it.name }.filter { it.isNotBlank() }.toSortedSet()
        PreferenceOptions(
            ingredients = namesSet,
            allergies = namesSet,
            cultures = cultures.map { it.name }.toSortedSet(),
            types = types.map { it.name }.toSortedSet(),
            dietaryRestrictions = dietaries.map { it.name }.toSortedSet()
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = PreferenceOptions()
    )

    val preferenceOptions: StateFlow<PreferenceOptions> = combine(
        basePreferenceOptions,
        debounceFavorite,
        debounceAllergies
    ) { baseOptions, favQuery, allergyQuery ->
        val filteredIngredients = if (favQuery.isBlank()) {
            baseOptions.ingredients
        } else {
            baseOptions.ingredients
                .filter { it.contains(favQuery, ignoreCase = true) }
                .toSortedSet()
        }

        val filteredAllergies = if (allergyQuery.isBlank()) {
            baseOptions.allergies
        } else {
            baseOptions.allergies
                .filter { it.contains(allergyQuery, ignoreCase = true) }
                .toSortedSet()
        }

        baseOptions.copy(
            ingredients = filteredIngredients,
            allergies = filteredAllergies
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = PreferenceOptions()
    )

    val hasUnsavedChanges: StateFlow<Boolean> = combine(
        _profileUiState,
        initialProfileUiState
    ) { profile, initialProfile ->
        initialProfile != null && profile != initialProfile
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = false
    )

    init {
        userRepository.getUserById(SessionManager.currentUserId)?.let { user ->
            val uiState = user.toUiState()
            _profileUiState.value = uiState
            initialProfileUiState.value = uiState.copy()
        }
    }

    fun cancelEditing() {
        initialProfileUiState.value?.let {
            _profileUiState.value = it
        }
        initialProfileUiState.value = null
    }

    fun updatePhoto(newUri: String) {
        _profileUiState.update { it.copy(profilePicUrl = newUri) }
    }

    fun removePhoto() {
        _profileUiState.update { it.copy(profilePicUrl = "") }
    }

    fun setFirstName(newFirstName: String) {
        _profileUiState.update { it.copy(firstName = newFirstName) }
    }

    fun setLastName(newLastName: String) {
        _profileUiState.update { it.copy(lastName = newLastName) }
    }

    fun setNickname(newNickname: String) {
        _profileUiState.update { it.copy(nickname = newNickname) }
    }

    fun setCookingRole(cookingRole: CookingRole) {
        _profileUiState.update { it.copy(cookingRole = cookingRole.displayName) }
    }

    fun setBio(newBio: String) {
        _profileUiState.update { it.copy(bio = newBio) }
    }

    fun updateSearchFavorite(query: String) {
        _searchFavorite.value = query
    }

    fun updateSearchAllergies(query: String) {
        _searchAllergies.value = query
    }

    fun toggleDietary(item: String) {
        if (item.isBlank()) return
        _profileUiState.update { state ->
            val current = state.preferences.dietaryRestrictions
            if (current.contains(item) || current.size < 2) {
                state.copy(
                    preferences = state.preferences.copy(
                        dietaryRestrictions = current.toggle(item)
                    )
                )
            } else state
        }
    }

    fun toggleType(item: String) {
        if (item.isBlank()) return
        _profileUiState.update { state ->
            val current = state.preferences.types
            if (current.contains(item) || current.size < 2) {
                state.copy(
                    preferences = state.preferences.copy(
                        types = current.toggle(item)
                    )
                )
            } else state
        }
    }

    fun toggleCulture(item: String) {
        if (item.isBlank()) return
        _profileUiState.update { state ->
            val current = state.preferences.cultures
            val updated = if (current.contains(item)) emptySet() else setOf(item)
            state.copy(
                preferences = state.preferences.copy(cultures = updated)
            )
        }
    }

    fun toggleFavoriteIngredient(item: String) {
        if (item.isBlank()) return
        _profileUiState.update { state ->
            state.copy(
                preferences = state.preferences.copy(
                    ingredients = state.preferences.ingredients.toggle(item)
                )
            )
        }
    }

    fun toggleAllergy(item: String) {
        if (item.isBlank()) return
        _profileUiState.update { state ->
            state.copy(
                preferences = state.preferences.copy(
                    allergies = state.preferences.allergies.toggle(item)
                )
            )
        }
    }

    fun isValid(): Boolean {
        var isValid = true
        var newValidation = UserValidation()
        val currentProfile = _profileUiState.value

        if (currentProfile.firstName.isBlank()) {
            newValidation = newValidation.copy(nameError = "Name cannot be empty")
            isValid = false
        }
        if (currentProfile.lastName.isBlank()) {
            newValidation = newValidation.copy(surnameError = "Surname cannot be empty")
            isValid = false
        }
        if (currentProfile.nickname.isBlank()) {
            newValidation = newValidation.copy(nicknameError = "Nickname cannot be empty")
            isValid = false
        }
        if (currentProfile.email.isBlank()) {
            newValidation = newValidation.copy(emailError = "Email cannot be empty")
            isValid = false
        } else if (!currentProfile.email.isValidEmail()) {
            newValidation = newValidation.copy(emailError = "Invalid email format")
            isValid = false
        }

        validation = newValidation
        return isValid
    }

    fun saveChanges() {
        if (!isValid()) return
        val currentUserId = SessionManager.currentUserId ?: return
        val currentUser = userRepository.getUserById(currentUserId) ?: return
        val currentProfile = _profileUiState.value

        val updatedUser = currentUser.copy(
            firstName = currentProfile.firstName,
            lastName = currentProfile.lastName,
            nickname = currentProfile.nickname,
            email = currentProfile.email,
            cookingRole = currentProfile.cookingRole,
            bio = currentProfile.bio,
            dietaryRestrictions = currentProfile.preferences.dietaryRestrictions
                .filter { it.isNotBlank() }
                .map { DietaryRestriction(name = it) },
            types = currentProfile.preferences.types
                .filter { it.isNotBlank() }
                .map { Type(name = it) },
            favoriteCuisine = Culture(
                name = currentProfile.preferences.cultures.firstOrNull() ?: ""
            ),
            favoriteIngredients = currentProfile.preferences.ingredients
                .filter { it.isNotBlank() }
                .map { Ingredient(name = it) },
            allergies = currentProfile.preferences.allergies
                .filter { it.isNotBlank() }
                .map { Ingredient(name = it) },
            profilePicUrl = currentProfile.profilePicUrl
        )
        userRepository.updateUser(updatedUser)
        initialProfileUiState.value = _profileUiState.value.copy()
    }

    companion object {
        fun provideFactory(
            userRepository: UserRepository,
            ingredientRepository: IngredientRepository,
            cultureRepository: CultureRepository,
            typeRepository: TypeRepository,
            dietaryRestrictionRepository: DietaryRestrictionRepository
        ) = viewModelFactory {
            initializer {
                EditUserProfileVM(
                    userRepository,
                    ingredientRepository,
                    cultureRepository,
                    typeRepository,
                    dietaryRestrictionRepository,
                )
            }
        }
    }
}

class UserFavouritesVM(
    val profileId: String?,
    private val userRepository: UserRepository,
) : ViewModel() {
    /**
     * Favorite recipes of the current user
     */
    val favoriteRecipes: StateFlow<List<CompactRecipe>> = userRepository.getUserFlow(profileId)
        .map { it?.favoriteRecipes ?: emptyList() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    companion object {
        fun provideFactory(
            profileId: String?,
            userRepository: UserRepository,
        ) = viewModelFactory {
            initializer {
                UserFavouritesVM(
                    profileId = profileId,
                    userRepository,
                )
            }
        }
    }
}

class UserCompletedVM(
    val profileId: String?,
    private val userRepository: UserRepository,
) : ViewModel() {
    /**
     * Completed recipes of the current user
     */
    val completedRecipes: StateFlow<List<CompactRecipe>> = userRepository.getUserFlow(profileId)
        .map { it?.completedRecipes ?: emptyList() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    companion object {
        fun provideFactory(
            profileId: String?,
            userRepository: UserRepository,
        ) = viewModelFactory {
            initializer {
                UserCompletedVM(
                    profileId = profileId,
                    userRepository = userRepository,
                )
            }
        }
    }
}

class UserReviewVM(
    private val recipeRepository: RecipeRepository,
    private val reviewRepository: ReviewRepository,
) : ViewModel() {
    val myReviews: StateFlow<List<MyReviewEntry>> = reviewRepository
        .getReviewsByUserId(SessionManager.currentUserId)
        .map { reviews ->
            reviews.map { review ->
                val recipe = recipeRepository.getRecipeById(review.recipeId)
                MyReviewEntry(
                    review = review,
                    recipeTitle = recipe?.title ?: "Unknown Recipe",
                    recipeAuthorName = recipe?.author?.firstName ?: "Unknown"
                )
            }
        }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000), emptyList()
        )

    companion object {
        fun provideFactory(
            recipeRepository: RecipeRepository,
            reviewRepository: ReviewRepository
        ) = viewModelFactory {
            initializer {
                UserReviewVM(
                    recipeRepository = recipeRepository,
                    reviewRepository = reviewRepository,
                )
            }
        }
    }
}

private val emailRegex =
    Regex("^[a-zA-Z0-9.!#$%&'*+/=?^_`{|}~-]+@[a-zA-Z0-9](?:[a-zA-Z0-9-]{0,61}[a-zA-Z0-9])?(?:\\.[a-zA-Z0-9](?:[a-zA-Z0-9-]{0,61}[a-zA-Z0-9])?)*$")

internal fun String?.isValidEmail(): Boolean {
    if (this.isNullOrBlank())
        return false

    if (!this.contains('@') || !this.contains('.'))
        return false

    return emailRegex.matches(this)
}
