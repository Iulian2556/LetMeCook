package com.example.letmecook.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.toRoute
import com.example.letmecook.LetMeCookApplication
import com.example.letmecook.data.AppState
import com.example.letmecook.data.preferenceOptions.Culture
import com.example.letmecook.data.preferenceOptions.DietaryRestriction
import com.example.letmecook.data.preferenceOptions.Ingredient
import com.example.letmecook.data.preferenceOptions.PreferenceOptions
import com.example.letmecook.data.preferenceOptions.StoringOption
import com.example.letmecook.data.preferenceOptions.Type
import com.example.letmecook.data.recipe.Recipe
import com.example.letmecook.data.recipe.RecipeAuthor
import com.example.letmecook.data.recipe.utils.validateRecipe
import com.example.letmecook.data.user.User
import com.example.letmecook.domain.AuthRepository
import com.example.letmecook.domain.NotificationRepository
import com.example.letmecook.domain.PreferenceOptionsRepository
import com.example.letmecook.domain.RecipeRepository
import com.example.letmecook.domain.UserRepository
import com.example.letmecook.navigation.CreateRecipeRoute
import com.example.letmecook.navigation.DuplicateRecipeRoute
import com.example.letmecook.navigation.EditRecipeRoute
import com.example.letmecook.utilities.UiEvent
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class NewRecipeVM(
    private val recipeRepository: RecipeRepository,
    private val userRepository: UserRepository,
    private val preferenceOptionsRepository: PreferenceOptionsRepository,
    private val authRepository: AuthRepository,
    private val notificationRepository: NotificationRepository,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {
    private var mode: RecipeFormMode = RecipeFormMode.Create

    private val _uiEvents = MutableSharedFlow<UiEvent>()
    val uiEvents: SharedFlow<UiEvent> = _uiEvents.asSharedFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    private val _userResult: StateFlow<Result<User?>> = authRepository.authState
        .flatMapLatest { authState ->
            val userId = authState.userId
            if (userId != null) {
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

    private val _optionsResult: StateFlow<Result<PreferenceOptions>?> =
        preferenceOptionsRepository.options
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val _editRecipeResult = MutableStateFlow<Result<Recipe?>>(Result.success(null))

    val state: StateFlow<AppState> =
        combine(_userResult, _optionsResult, _editRecipeResult) { userRes, optRes, editRes ->
            when {
                userRes.isFailure || optRes?.isFailure == true || editRes.isFailure ->
                    AppState.Error("Error loading required data")

                else -> AppState.Success
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppState.Loading)

    private val _recipe = MutableStateFlow(Recipe())
    val recipe = _recipe.asStateFlow()

    private var _initialRecipe = MutableStateFlow<Recipe?>(null)

    private val _isSaving = MutableStateFlow(false)
    val isSaving = _isSaving.asStateFlow()

    private val _ingredientSearchText = MutableStateFlow("")
    val ingredientSearchText = _ingredientSearchText.asStateFlow()

    val hasUnsavedChanges: StateFlow<Boolean> = combine(
        _recipe,
        _initialRecipe
    ) { currentRecipe, initialRecipe ->
        initialRecipe != null && currentRecipe != initialRecipe
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = false
    )

    init {
        val editRoute = try { savedStateHandle.toRoute<EditRecipeRoute>() } catch (e: Exception) { null }
        val duplicateRoute = try { savedStateHandle.toRoute<DuplicateRecipeRoute>() } catch (e: Exception) { null }
        val createRoute = try { savedStateHandle.toRoute<CreateRecipeRoute>() } catch (e: Exception) { null }

        when {
            editRoute != null -> startEdit(editRoute.recipeId)
            duplicateRoute != null -> startDuplicate(duplicateRoute.duplicateRecipeId)
            createRoute != null -> startCreate()
        }

        viewModelScope.launch {
            _userResult.collect { result ->
                result.getOrNull()?.let { u ->
                    if (mode == RecipeFormMode.Create) {
                        _recipe.update { current ->
                            current.copy(
                                author = RecipeAuthor(
                                    userId = u.id,
                                    firstName = u.firstName,
                                    lastName = u.lastName,
                                    profilePicUrl = u.profilePicUrl
                                )
                            )
                        }
                    }
                }
            }
        }
    }

    fun resetState() {
        _recipe.value = Recipe()
        _initialRecipe.value = null
        _ingredientSearchText.value = ""

        _userResult.value.getOrNull()?.let { u ->
            _recipe.update { current ->
                current.copy(
                    author = RecipeAuthor(
                        userId = u.id,
                        firstName = u.firstName,
                        lastName = u.lastName,
                        profilePicUrl = u.profilePicUrl
                    )
                )
            }
        }
    }

    val availableIngredients: StateFlow<List<Ingredient>> = _optionsResult
        .map { it?.getOrNull()?.ingredients?.toList() ?: emptyList() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val commonIngredients: StateFlow<Set<Ingredient>> = availableIngredients
        .map { list -> list.shuffled().take(3).map { it }.toSet() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptySet()
        )

    fun onIngredientSearchChange(newText: String) {
        _ingredientSearchText.value = newText
    }

    val allDietaryOptions: StateFlow<Set<DietaryRestriction>> = _optionsResult
        .map { it?.getOrNull()?.dietaryRestrictions ?: emptySet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val allTypeOptions: StateFlow<Set<Type>> = _optionsResult
        .map { it?.getOrNull()?.types ?: emptySet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val allCultureOptions: StateFlow<Set<Culture>> = _optionsResult
        .map { it?.getOrNull()?.cultures ?: emptySet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val allStoringOptions: StateFlow<Set<StoringOption>> = _optionsResult
        .map { it?.getOrNull()?.storingOptions ?: emptySet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())


    fun onTitleChange(newTitle: String) {
        _recipe.update { it.copy(title = newTitle) }
    }

    fun onDescriptionChange(newDescription: String) {
        _recipe.update { it.copy(description = newDescription) }
    }

    fun onDifficultyChange(newDifficulty: Int) {
        _recipe.update { it.copy(difficulty = newDifficulty) }
    }

    fun onPrepTimeChange(newPrepTime: Int) {
        _recipe.update { it.copy(prepMinTime = newPrepTime) }
    }

    fun onServingsChange(newServings: String) {
        val s = (newServings.toIntOrNull() ?: 0).coerceAtMost(30)
        _recipe.update { it.copy(servings = s) }
    }

    fun onIngredientQuantityChange(ingredient: Ingredient, newQuantity: String) {
        val totalQuantity = newQuantity.toDoubleOrNull() ?: 0.0
        val currentServings = _recipe.value.servings

        val perPerson = if (currentServings > 0) totalQuantity / currentServings else totalQuantity

        _recipe.update { current ->
            current.copy(ingredients = current.ingredients.map {
                if (it.id == ingredient.id) it.copy(quantityPerPersonUnit = perPerson) else it
            })
        }
    }

    fun onCultureChange(newCulture: Culture) {
        _recipe.update { it.copy(culture = newCulture) }
    }

    fun onTypeChange(newType: Type) {
        _recipe.update { it.copy(type = newType) }
    }

    fun onImageChange(newUri: String) {
        _recipe.update { it.copy(image = newUri) }
    }

    fun onPriceChange(costLevel: Int) {
        _recipe.update { it.copy(costRange = costLevel) }
    }

    fun toggleIngredient(name: String) {
        _recipe.update { current ->
            val exists = current.ingredients.any { it.name == name }
            if (exists) {
                current.copy(ingredients = current.ingredients.filter { it.name != name })
            } else {
                val fullIngredient = availableIngredients.value.find { it.name == name }
                if (fullIngredient != null) {
                    current.copy(ingredients = current.ingredients + fullIngredient)
                } else {
                    current
                }
            }
        }
    }

    fun toggleDietaryRestriction(restriction: DietaryRestriction) {
        _recipe.update { state ->
            state.let { s ->
                val updated = if (s.dietaryRestrictions.contains(restriction)) {
                    s.dietaryRestrictions.filter { it != restriction }
                } else {
                    s.dietaryRestrictions + restriction
                }
                s.copy(dietaryRestrictions = updated)
            }
        }
    }

    fun toggleStoringOption(option: StoringOption) {
        _recipe.update { state ->
            state.let { s ->
                val updated = if (s.storingOptions.contains(option)) {
                    s.storingOptions.filter { it != option }
                } else {
                    s.storingOptions + option
                }
                s.copy(storingOptions = updated)
            }
        }
    }

    fun removeStep(index: Int) {
        _recipe.update { current ->
            val newList = current.steps.toMutableList().apply { removeAt(index) }
            current.copy(steps = newList)
        }
    }

    fun addStep() {
        val currentSteps = _recipe.value.steps

        if (currentSteps.size >= 10) {
            viewModelScope.launch {
                _uiEvents.emit(UiEvent.ShowSnackbarWarning("You cannot add more than 10 steps"))
            }
            return
        }

        val hasEmptyStep = currentSteps.any { it.isBlank() }

        if (hasEmptyStep) {
            viewModelScope.launch {
                _uiEvents.emit(UiEvent.ShowSnackbarWarning("Please fill the empty step before adding a new one"))
            }
        } else {
            _recipe.update { current ->
                current.copy(steps = current.steps + "")
            }
        }
    }

    fun onStepChange(index: Int, newText: String) {
        _recipe.update { current ->
            val newList = current.steps.toMutableList()
            if (index in newList.indices) {
                newList[index] = newText
            }
            current.copy(steps = newList)
        }
    }

    fun onSave() {
        val validationResult = validateRecipe(_recipe.value)

        if (!validationResult.isValid) {
            val firstError = listOfNotNull(
                validationResult.titleError,
                validationResult.priceError,
                validationResult.difficultyLevelError,
                validationResult.cookingTimeError,
                validationResult.descriptionError,
                validationResult.ingredientsError,
                validationResult.stepsError,
                validationResult.servingsError,
                validationResult.typeError,
            ).firstOrNull() ?: "Please check the entered data"
            viewModelScope.launch {
                _uiEvents.emit(UiEvent.ShowSnackbarError(firstError))
            }
            return
        }

        viewModelScope.launch {
            _isSaving.value = true
            try {
                val currentRecipe = _recipe.value.copy(
                    steps = _recipe.value.steps.filter { it.isNotBlank() }
                )

                val saveResult = when (mode) {
                    RecipeFormMode.Create, is RecipeFormMode.Duplicate -> recipeRepository.addRecipe(currentRecipe)
                    is RecipeFormMode.Edit -> recipeRepository.updateRecipe(currentRecipe).map { currentRecipe.id }
                }

                saveResult.onSuccess { recipeId ->
                    var finalRecipe = currentRecipe.copy(id = recipeId)
                    val imageChanged = finalRecipe.image != _initialRecipe.value?.image
                    val isLocalUri = finalRecipe.image.isNotBlank() && !finalRecipe.image.startsWith("http")

                    if (imageChanged && isLocalUri) {
                        recipeRepository.uploadRecipeImage(recipeId, finalRecipe.image).onSuccess { downloadUrl ->
                            finalRecipe = finalRecipe.copy(image = downloadUrl)
                            recipeRepository.updateRecipe(finalRecipe)
                        }.onFailure {
                            _uiEvents.emit(UiEvent.ShowSnackbarWarning("Image upload failed, recipe saved with local reference"))
                        }
                    }

                    if (mode is RecipeFormMode.Duplicate) {
                        notificationRepository.addDuplicateNotification(finalRecipe)
                    } else if (mode == RecipeFormMode.Create) {
                        notificationRepository.notifyMatchingPreferences(finalRecipe)
                    }

                    _initialRecipe.value = null
                    _uiEvents.emit(UiEvent.ShowSnackbarSuccess("Recipe saved successfully"))
                }.onFailure { error ->
                    val errorMsg = error.message ?: "An error occurred during save"
                    _uiEvents.emit(UiEvent.ShowSnackbarError(errorMsg))
                }
            } finally {
                _isSaving.value = false
            }
        }
    }

    fun startCreate() {
        if (_initialRecipe.value != null && mode == RecipeFormMode.Create) return

        mode = RecipeFormMode.Create
        _ingredientSearchText.value = ""
        _editRecipeResult.value = Result.success(null)

        val user = _userResult.value.getOrNull()

        _recipe.value = Recipe(
            author = user?.let { u ->
                RecipeAuthor(
                    userId = u.id,
                    firstName = u.firstName,
                    lastName = u.lastName,
                    profilePicUrl = u.profilePicUrl
                )
            } ?: RecipeAuthor()
        )
        _initialRecipe.value = _recipe.value.copy()
    }

    fun startEdit(recipeId: String) {
        if (_initialRecipe.value != null && mode is RecipeFormMode.Edit && (mode as RecipeFormMode.Edit).recipeId == recipeId) return

        mode = RecipeFormMode.Edit(recipeId)
        _ingredientSearchText.value = ""

        viewModelScope.launch {
            loadRecipeForEditing(recipeId)
        }
    }

    fun startDuplicate(originalRecipeId: String) {
        if (_initialRecipe.value != null && mode == RecipeFormMode.Create && _recipe.value.originalAuthor != null) return

        mode = RecipeFormMode.Duplicate
        _ingredientSearchText.value = ""

        viewModelScope.launch {
            val user = _userResult.value.getOrNull() ?: userRepository.getUserById(authRepository.currentUserId ?: return@launch).getOrNull()
            
            recipeRepository.getRecipeById(originalRecipeId)
                .onSuccess { originalRecipe ->
                    val newRecipe = originalRecipe.copy(
                        id = "", // Lasciamo che Firestore generi l'ID al salvataggio
                        author = user?.let { u ->
                            RecipeAuthor(
                                userId = u.id,
                                firstName = u.firstName,
                                lastName = u.lastName,
                                profilePicUrl = u.profilePicUrl
                            )
                        } ?: RecipeAuthor(),
                        originalAuthor = originalRecipe.author,
                        lastTips = emptyList(),
                        lastReviews = emptyList(),
                        numStars = 0.0,
                        numReviews = 0
                    )
                    _recipe.value = newRecipe
                    _initialRecipe.value = newRecipe.copy()
                    _editRecipeResult.value = Result.success(newRecipe)
                }
                .onFailure { error ->
                    _editRecipeResult.value = Result.failure(error)
                }
        }
    }

    private suspend fun loadRecipeForEditing(recipeId: String) {
        recipeRepository.getRecipeById(recipeId)
            .onSuccess { existingRecipe ->
                _recipe.value = existingRecipe
                _initialRecipe.value = existingRecipe.copy()
                _editRecipeResult.value = Result.success(existingRecipe)
            }
            .onFailure { error ->
                _editRecipeResult.value = Result.failure(error)
            }
    }


    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = (this[APPLICATION_KEY] as LetMeCookApplication)
                val recipeRepository = application.container.recipeRepository
                val userRepository = application.container.userRepository
                val authRepository = application.container.authRepository
                val preferenceOptionsRepository = application.container.preferenceOptionsRepository
                val notificationRepository = application.container.notificationRepository
                val savedStateHandle = createSavedStateHandle()

                NewRecipeVM(
                    recipeRepository = recipeRepository,
                    authRepository = authRepository,
                    userRepository = userRepository,
                    preferenceOptionsRepository = preferenceOptionsRepository,
                    notificationRepository = notificationRepository,
                    savedStateHandle = savedStateHandle
                )
            }
        }
    }
}
