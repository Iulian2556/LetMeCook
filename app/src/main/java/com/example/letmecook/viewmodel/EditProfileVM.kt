package com.example.letmecook.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.letmecook.LetMeCookApplication
import com.example.letmecook.data.AppState
import com.example.letmecook.data.auth.AuthState
import com.example.letmecook.data.preferenceOptions.Culture
import com.example.letmecook.data.preferenceOptions.DietaryRestriction
import com.example.letmecook.data.preferenceOptions.Ingredient
import com.example.letmecook.data.preferenceOptions.PreferenceOptions
import com.example.letmecook.data.preferenceOptions.Type
import com.example.letmecook.data.user.CookingRole
import com.example.letmecook.data.user.User
import com.example.letmecook.data.user.utils.validateUser
import com.example.letmecook.domain.AuthRepository
import com.example.letmecook.domain.NotificationRepository
import com.example.letmecook.domain.PreferenceOptionsRepository
import com.example.letmecook.domain.RecipeRepository
import com.example.letmecook.domain.ReviewRepository
import com.example.letmecook.domain.TipsRepository
import com.example.letmecook.domain.UserRepository
import com.example.letmecook.utilities.UiEvent
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class EditUserProfileVM(
    private val userRepository: UserRepository,
    private val authRepository: AuthRepository,
    private val preferenceOptionsRepository: PreferenceOptionsRepository,
    private val recipeRepository: RecipeRepository,
    private val tipsRepository: TipsRepository,
    private val reviewRepository: ReviewRepository,
    private val notificationRepository: NotificationRepository
) : ViewModel() {

    private val _uiEvents = MutableSharedFlow<UiEvent>()
    val uiEvents: SharedFlow<UiEvent> = _uiEvents.asSharedFlow()

    private val _userProfile: MutableStateFlow<User?> = MutableStateFlow(null)
    private var _initialUserProfile: MutableStateFlow<User?> = MutableStateFlow(null)
    val userProfile = _userProfile.asStateFlow()

    private val _isSaving = MutableStateFlow(false)
    val isSaving = _isSaving.asStateFlow()


    val isRegistering: StateFlow<Boolean> = authRepository.authState
        .map { it is AuthState.Registering }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    @OptIn(ExperimentalCoroutinesApi::class)
    private val _userResult: StateFlow<Result<User?>> = authRepository.authState
        .flatMapLatest { authState ->
            val userId = authState.userId
            if (userId != null && authState is AuthState.Authenticated) {
                userRepository.getUserFlow(userId)
            } else {
                flowOf(Result.success(null))
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = Result.success(null)
        )

    val state: StateFlow<AppState> =
        combine(_userResult, authRepository.authState, _userProfile) { result, auth, profile ->
            when {
                auth is AuthState.Registering -> AppState.Success
                result.isFailure -> AppState.Error("Error loading profile")
                profile != null -> AppState.Success
                result.getOrNull() == null -> AppState.Loading
                else -> AppState.Success
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppState.Loading)


    init {
        viewModelScope.launch {
            _userResult.collect { result ->
                val currentState = authRepository.authState.value

                when (currentState) {
                    is AuthState.Authenticated -> {
                        result.getOrNull()?.let { user ->
                            _userProfile.value = user
                            _initialUserProfile.value = user.copy()
                        }
                    }

                    is AuthState.Registering -> {
                        if (_userProfile.value == null) {
                            authRepository.currentUserFirebaseData?.let { googleData ->
                                _userProfile.value = googleData
                                _initialUserProfile.value = googleData.copy()
                            }
                        }
                    }

                    else -> {}
                }
            }
        }
    }

    private val _searchFavorite = MutableStateFlow("")
    val searchFavorite = _searchFavorite.asStateFlow()

    @OptIn(FlowPreview::class)
    val debounceFavorite = _searchFavorite.debounce(DEBOUNCE_TIME).distinctUntilChanged()

    private val _searchAllergies = MutableStateFlow("")
    val searchAllergies = _searchAllergies.asStateFlow()

    @OptIn(FlowPreview::class)
    val debounceAllergies = _searchAllergies.debounce(DEBOUNCE_TIME).distinctUntilChanged()

    val basePreferenceOptions = preferenceOptionsRepository.options
        .map { result ->
            val options = result?.getOrNull() ?: return@map PreferenceOptions()
            PreferenceOptions(
                dietaryRestrictions = options.dietaryRestrictions,
                types = options.types,
                cultures = options.cultures,
                ingredients = options.ingredients,
                allergies = options.allergies,
                storingOptions = options.storingOptions
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PreferenceOptions())

    val preferenceOptions: StateFlow<PreferenceOptions> = combine(
        basePreferenceOptions,
        debounceFavorite,
        debounceAllergies
    ) { baseOptions, favQuery, allergyQuery ->
        val filteredIngredients = if (favQuery.isBlank()) {
            baseOptions.ingredients
        } else {
            baseOptions.ingredients
                .filter { it.name.contains(favQuery, ignoreCase = true) }
                .toSet()
        }

        val filteredAllergies = if (allergyQuery.isBlank()) {
            baseOptions.allergies
        } else {
            baseOptions.allergies
                .filter { it.name.contains(allergyQuery, ignoreCase = true) }
                .toSet()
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
        _userProfile,
        _initialUserProfile
    ) { profile, initialProfile ->
        initialProfile != null && profile != initialProfile
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = false
    )

    fun cancelEditing() {
        _initialUserProfile.value?.let {
            _userProfile.value = it
        }
        _initialUserProfile.value = null
    }

    fun updatePhoto(newUri: String) {
        _userProfile.update { it?.copy(profilePicUrl = newUri) }
    }

    fun removePhoto() {
        _userProfile.update { it?.copy(profilePicUrl = "") }
    }

    fun setFirstName(newFirstName: String) {
        _userProfile.update { it?.copy(firstName = newFirstName) }
    }

    fun setLastName(newLastName: String) {
        _userProfile.update { it?.copy(lastName = newLastName) }
    }

    fun setNickname(newNickname: String) {
        val normalized = newNickname.lowercase().replace(" ", "")
        _userProfile.update { it?.copy(nickname = normalized) }
    }

    fun setCookingRole(cookingRole: CookingRole) {
        _userProfile.update { it?.copy(cookingRole = cookingRole.displayName) }
    }

    fun setBio(newBio: String) {
        _userProfile.update { it?.copy(bio = newBio) }
    }

    fun updateSearchFavorite(query: String) {
        _searchFavorite.value = query
    }

    fun updateSearchAllergies(query: String) {
        _searchAllergies.value = query
    }

    fun toggleDietary(item: DietaryRestriction) {
        _userProfile.update { state ->
            state?.let { s ->
                val updated = if (s.dietaryRestrictions.contains(item)) {
                    s.dietaryRestrictions.filter { it != item }
                } else if (s.dietaryRestrictions.size < 2) {
                    s.dietaryRestrictions + item
                } else {
                    s.dietaryRestrictions
                }
                s.copy(dietaryRestrictions = updated)
            }
        }
    }

    fun toggleType(item: Type) {
        _userProfile.update { state ->
            state?.let { s ->
                val updated = if (s.types.contains(item)) {
                    s.types.filter { it != item }
                } else if (s.types.size < 2) {
                    s.types + item
                } else {
                    s.types
                }
                s.copy(types = updated)
            }
        }
    }

    fun toggleCulture(item: Culture) {
        _userProfile.update { state ->
            state?.let { s ->
                val updated = if (s.favoriteCuisine == item) {
                    s.copy(favoriteCuisine = Culture())
                } else {
                    s.copy(favoriteCuisine = item)
                }
                updated
            }
        }
    }

    fun toggleFavoriteIngredient(item: Ingredient) {
        _userProfile.update { state ->
            state?.let { s ->
                val updated = if (s.favoriteIngredients.contains(item)) {
                    s.favoriteIngredients.filter { it != item }
                } else {
                    s.favoriteIngredients + item
                }
                s.copy(favoriteIngredients = updated)
            }
        }
    }

    fun toggleAllergy(item: Ingredient) {
        _userProfile.update { state ->
            state?.let { s ->
                val updated = if (s.allergies.contains(item)) {
                    s.allergies.filter { it != item }
                } else {
                    s.allergies + item
                }
                s.copy(allergies = updated)
            }
        }
    }

    fun saveChanges() {
        val currentProfile = _userProfile.value ?: return

        val validationResult = validateUser(currentProfile)

        if (!validationResult.isValid) {
            val firstError = listOfNotNull(
                validationResult.nameError,
                validationResult.surnameError,
                validationResult.nicknameError,
                validationResult.cookingRoleError,
                validationResult.bioError
            ).firstOrNull() ?: "Please check the entered data"

            viewModelScope.launch {
                _uiEvents.emit(UiEvent.ShowSnackbarError(firstError))
            }
            return
        }

        viewModelScope.launch {
            _isSaving.value = true

            try {
                var updatedProfile = currentProfile
                val wasRegistering = authRepository.authState.value is AuthState.Registering

                val oldNickname = if (wasRegistering) null else _initialUserProfile.value?.nickname
                if (currentProfile.nickname != oldNickname) {
                    val isAvailableResult = userRepository.isNicknameAvailable(currentProfile.nickname)

                    if (isAvailableResult.isFailure) {
                        val errorMsg = isAvailableResult.exceptionOrNull()?.message ?: "Error checking nickname"
                        _uiEvents.emit(UiEvent.ShowSnackbarError(errorMsg))
                        return@launch
                    }

                    val isAvailable = isAvailableResult.getOrNull() ?: false
                    if (!isAvailable) {
                        _uiEvents.emit(UiEvent.ShowSnackbarError("Nickname already taken, please choose another one"))
                        return@launch
                    }
                }

                if (currentProfile.profilePicUrl != _initialUserProfile.value?.profilePicUrl) {
                    val photoUrl = currentProfile.profilePicUrl

                    val uploadResult = userRepository.setUserPic(
                        currentProfile.id,
                        photoUrl
                    )

                    if (uploadResult.isFailure) {
                        _uiEvents.emit(
                            UiEvent.ShowSnackbarError(
                                "Failed to upload image, please try again"
                            )
                        )
                        return@launch
                    }

                    val downloadUrl = uploadResult.getOrNull() ?: ""

                    updatedProfile = updatedProfile.copy(
                        profilePicUrl = downloadUrl
                    )
                }

                val updateUserResult = userRepository.updateUser(updatedProfile)

                if (updateUserResult.isFailure) {
                    _uiEvents.emit(
                        UiEvent.ShowSnackbarError(
                            "Unexpected error during profile update, please try again later"
                        )
                    )
                    return@launch
                }

                userRepository.setNickname(updatedProfile.id, oldNickname, updatedProfile.nickname)

                _initialUserProfile.value = updatedProfile.copy()

                if (!wasRegistering) {
                    val propagationResult = propagateUserInfo(updatedProfile)

                    if (propagationResult.isFailure) {
                        _uiEvents.emit(
                            UiEvent.ShowSnackbarError(
                                "Profile saved, but some linked content could not be updated"
                            )
                        )
                        return@launch
                    }
                }

                _uiEvents.emit(
                    UiEvent.ShowSnackbarSuccess(
                        if (wasRegistering) {
                            "Profile completed successfully"
                        } else {
                            "Profile updated successfully"
                        }
                    )
                )

                if (wasRegistering) {
                    authRepository.completeRegistration(updatedProfile.id)
                }

            } finally {
                _isSaving.value = false
            }
        }
    }

    private suspend fun propagateUserInfo(updatedProfile: User): Result<Unit> {
        val userId = updatedProfile.id
        val nickname = updatedProfile.nickname
        val firstName = updatedProfile.firstName
        val lastName = updatedProfile.lastName
        val profilePicUrl = updatedProfile.profilePicUrl

        val results = listOf(
            recipeRepository.updateAuthorInfo(
                userId = userId,
                firstName = firstName,
                lastName = lastName,
                profilePicUrl = profilePicUrl
            ),
            tipsRepository.updateUserInfo(
                userId = userId,
                nickname = nickname,
                firstName = firstName,
                lastName = lastName,
                profilePicUrl = profilePicUrl
            ),
            reviewRepository.updateUserInfo(
                userId = userId,
                nickname = nickname,
                firstName = firstName,
                lastName = lastName,
                profilePicUrl = profilePicUrl
            ),
            recipeRepository.updateEmbeddedUserInfo(
                userId = userId,
                nickname = nickname,
                firstName = firstName,
                lastName = lastName,
                profilePicUrl = profilePicUrl
            ),
            notificationRepository.updateUserInfo(
                userId = userId,
                nickname = nickname,
                firstName = firstName,
                lastName = lastName,
                profilePicUrl = profilePicUrl
            )
        )

        return results.firstOrNull { it.isFailure } ?: Result.success(Unit)
    }

    companion object {
        private const val DEBOUNCE_TIME = 300L

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = (this[APPLICATION_KEY] as LetMeCookApplication)
                val userRepository = application.container.userRepository
                val authRepository = application.container.authRepository
                val preferenceOptionsRepository = application.container.preferenceOptionsRepository
                val recipeRepository = application.container.recipeRepository
                val tipsRepository = application.container.tipsRepository
                val reviewRepository = application.container.reviewRepository
                val notificationRepository = application.container.notificationRepository

                EditUserProfileVM(
                    authRepository = authRepository,
                    userRepository = userRepository,
                    preferenceOptionsRepository = preferenceOptionsRepository,
                    recipeRepository = recipeRepository,
                    tipsRepository = tipsRepository,
                    reviewRepository = reviewRepository,
                    notificationRepository = notificationRepository
                )
            }
        }
    }
}
