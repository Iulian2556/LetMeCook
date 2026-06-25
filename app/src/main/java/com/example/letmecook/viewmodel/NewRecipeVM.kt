package com.example.letmecook.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.letmecook.SessionManager
import com.example.letmecook.data.ingredient.Ingredient
import com.example.letmecook.data.recipe.Recipe
import com.example.letmecook.data.recipe.RecipeAuthor
import com.example.letmecook.data.user.User
import com.example.letmecook.domain.CultureRepository
import com.example.letmecook.domain.DietaryRestrictionRepository
import com.example.letmecook.domain.IngredientRepository
import com.example.letmecook.domain.RecipeRepository
import com.example.letmecook.domain.TypeRepository
import com.example.letmecook.domain.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class NewRecipeVM(
    private val recipeRepository: RecipeRepository,
    private val ingredientRepository: IngredientRepository,
    private val userRepository: UserRepository,
    private val cultureRepository: CultureRepository,
    private val typeRepository: TypeRepository,
    private val dietaryRestrictionRepository: DietaryRestrictionRepository
) : ViewModel() {
    private var mode: RecipeFormMode = RecipeFormMode.Create

    private val _currentUser = MutableStateFlow<User?>(null)

    private val _recipe = MutableStateFlow(Recipe())
    val recipe = _recipe.asStateFlow()

    private var _initialRecipe = MutableStateFlow<Recipe?>(null)

    private val _errors = MutableStateFlow(RecipeErrors())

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
        observeCurrentUser()
    }

    private fun observeCurrentUser() {
        viewModelScope.launch {
            SessionManager.currentUserIdFlow.collect { userId ->
                val user = userRepository.getUserById(userId)
                _currentUser.value = user
                user?.let { u ->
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
        _errors.value = RecipeErrors()
        _ingredientSearchText.value = ""
        // Re-apply current user to a fresh recipe if in Create mode
        _currentUser.value?.let { u ->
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
    
    // stream per gli ingredienti dal db
    val availableIngredients: StateFlow<List<Ingredient>> = ingredientRepository.getAllIngredients()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val allIngredientsNames: StateFlow<Set<String>> = availableIngredients
        .map { list -> list.map { it.name }.toSet() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptySet()
        )
    val commonIngredients = setOf("Onion", "Garlic", "Eggs")

    fun onIngredientSearchChange(newText: String) {
        _ingredientSearchText.value = newText
    }

    val allDietaryOptions: StateFlow<Set<String>> = dietaryRestrictionRepository.getAllDietaryRestrictions()
        .map { list -> list.map { it.name }.toSortedSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val allTypeOptions: StateFlow<Set<String>> = typeRepository.getAllTypes()
        .map { list -> list.map { it.name }.toSortedSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val allCultureOptions: StateFlow<Set<String>> = cultureRepository.getAllCultures()
        .map { list -> list.map { it.name }.toSortedSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val isEditMode: Boolean
        get() = mode is RecipeFormMode.Edit

    fun onTitleChange(newTitle: String) {
        _recipe.update { it.copy(title = newTitle) }
        if (newTitle.isNotBlank()) {
            _errors.update { it.copy(titleError = null) }
        }
    }

    fun onDescriptionChange(newDescription: String) {
        _recipe.update { it.copy(description = newDescription) }
        if (newDescription.isNotBlank()) {
            _errors.update { it.copy(descriptionError = null) }
        }
    }

    fun onDifficultyChange(newDifficulty: Int) {
        _recipe.update { it.copy(difficulty = newDifficulty) }
        if (newDifficulty >= 0) {
            _errors.update { it.copy(difficultyError = null) }
        }
    }

    fun onPrepTimeChange(newPrepTime: Int) {
        _recipe.update { it.copy(prepMinTime = newPrepTime) }
        if (newPrepTime > 0) {
            _errors.update { it.copy(prepTimeError = null) }
        }
    }

    fun onServingsChange(newServings: String) {
        val s = (newServings.toIntOrNull() ?: 0).coerceAtMost(30)
        _recipe.update { it.copy(servings = s) }
        if (s > 0) {
            _errors.update { it.copy(servingsError = null) }
        }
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

    fun onCultureChange(newCulture: String) {
        _recipe.update { it.copy(culture = newCulture) }
    }

    fun onTypeChange(newType: String) {
        _recipe.update { it.copy(type = newType) }
        if (newType.isNotBlank()) {
            _errors.update { it.copy(typeError = null) }
        }
    }

    fun addIngredient(ingredient: Ingredient) {
        _recipe.update { current ->
            current.copy(ingredients = current.ingredients + ingredient)
        }
    }

    fun removeIngredient(ingredient: Ingredient) {
        _recipe.update { current ->
            current.copy(ingredients = current.ingredients - ingredient)
        }
    }


    fun onImageChange(newUri: String) {
        _recipe.update { it.copy(image = newUri) }
        if (newUri.isNotBlank()) {
            _errors.update { it.copy(imageError = null) }
        }
    }

    fun onPriceChange(costLevel: Int) {
        _recipe.update { it.copy(costRange = costLevel) }

        if (costLevel in Recipe.CostLevel.entries.map { it.dbValue }) {
            _errors.update { it.copy(priceError = null) }
        }
    }

    fun toggleIngredient(name: String) {
        _recipe.update { current ->
            val exists = current.ingredients.any { it.name == name }
            if (exists) {
                current.copy(ingredients = current.ingredients.filter { it.name != name })
            } else {
                val fullIngredient = availableIngredients.value.find { it.name == name }
                if (fullIngredient != null) {
                    _errors.update { it.copy(ingredientsError = null) }
                    current.copy(ingredients = current.ingredients + fullIngredient)
                } else {
                    current
                }
            }
        }
    }

    fun toggleDietaryRestriction(restriction: String) {
        _recipe.update { current ->
            var newList = emptyList<String>()
            if (current.dietaryRestrictions.contains(restriction)) {
                newList = current.dietaryRestrictions - restriction
            } else {
                newList = current.dietaryRestrictions + restriction
            }
            current.copy(dietaryRestrictions = newList)
        }
    }

    fun toggleStoringOption(option: Int) {
        _recipe.update { current ->
            var newList = emptyList<Int>()
            if (current.storingOptions.contains(option)) {
                newList = current.storingOptions - option
            } else {
                newList = current.storingOptions + option
            }
            current.copy(storingOptions = newList)
        }
    }

    fun removeStep(index: Int) {
        _recipe.update { current ->
            val newList = current.steps.toMutableList().apply { removeAt(index) }
            if (newList.none { it.isBlank() }) {
                _errors.update { it.copy(stepsError = null) }
            }
            current.copy(steps = newList)
        }
    }

    fun addStep() {
        val currentSteps = _recipe.value.steps

        if (currentSteps.size >= 10) {
            _errors.update { it.copy(stepsError = "You cannot add more than 10 steps") }
            return
        }

        // Controlliamo se esiste almeno uno step vuoto o composto solo da spazi
        val hasEmptyStep = currentSteps.any { it.isBlank() }

        if (hasEmptyStep) {
            _errors.update { it.copy(stepsError = "Steps can't be empty, fill the text field before creating another step") }
        } else {
            _errors.update { it.copy(stepsError = null) }
            _recipe.update { current ->
                current.copy(steps = current.steps + "")
            }
        }
    }

    fun onStepChange(index: Int, newText: String) {
        if (newText.isNotBlank()) {
            _errors.update { it.copy(stepsError = null) }
        }

        _recipe.update { current ->
            val newList = current.steps.toMutableList()
            if (index in newList.indices) {
                newList[index] = newText
            }
            current.copy(steps = newList)
        }
    }

    private fun isValid(): Boolean {
        val current = _recipe.value
        var newErrors = RecipeErrors()
        if (current.image.isBlank()) {
            newErrors = newErrors.copy(imageError = "Image is required")
        }
        if (current.title.isBlank()) {
            newErrors = newErrors.copy(titleError = "Title is required")
        }
        if (current.costRange == -1) {
            newErrors = newErrors.copy(priceError = "Insert a cost range")
        }
        if (current.difficulty == -1) {
            newErrors = newErrors.copy(difficultyError = "Insert a difficulty")
        }
        if (current.prepMinTime == 0) {
            newErrors = newErrors.copy(prepTimeError = "Insert the preparation time")
        }
        if (current.description.isBlank()) {
            newErrors = newErrors.copy(descriptionError = "Description is required")
        }
        if (current.ingredients.isEmpty()) {
            newErrors = newErrors.copy(ingredientsError = "At least one ingredient is required")
        }
        if (current.servings == 0) {
            newErrors = newErrors.copy(servingsError = "Insert the number of servings")
        } else if (current.servings > 30) {
            newErrors = newErrors.copy(servingsError = "Maximum 30 servings allowed")
        }

        if (current.steps.isEmpty() || current.steps.all { it.isBlank() }) {
            newErrors = newErrors.copy(stepsError = "At least one non-empty step is required")
        } else if (current.steps.size > 10) {
            newErrors = newErrors.copy(stepsError = "Maximum 10 steps allowed")
        }

        if (current.type.isBlank()) {
            newErrors = newErrors.copy(typeError = "Type is required")
        }
        _errors.value = newErrors

        return !newErrors.hasErrors()
    }

    fun onSave(onSuccess: () -> Unit, onError: (String) -> Unit) {
        if (isValid()) {
            viewModelScope.launch {
                val finalRecipe = _recipe.value.copy(
                    steps = _recipe.value.steps.filter { it.isNotBlank() }
                )

                when (mode) {
                    RecipeFormMode.Create -> {
                        recipeRepository.addRecipe(finalRecipe)
                    }

                    is RecipeFormMode.Edit -> {
                        recipeRepository.updateRecipe(finalRecipe)
                    }
                }
                _initialRecipe.value = null
                onSuccess()
            }
        } else {
            val firstErrorMessage = _errors.value.getFirstErrorMessage() ?: "Validation failed"
            onError(firstErrorMessage)
        }
    }

    fun startCreate() {
        mode = RecipeFormMode.Create
        _errors.value = RecipeErrors()
        _ingredientSearchText.value = ""

        val user = _currentUser.value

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
        mode = RecipeFormMode.Edit(recipeId)
        _errors.value = RecipeErrors()
        _ingredientSearchText.value = ""

        loadRecipeForEditing(recipeId)
    }

    private fun loadRecipeForEditing(recipeId: String) {
        val existingRecipe = recipeRepository.getRecipeById(recipeId)

        if (existingRecipe != null) {
            _recipe.value = existingRecipe
            _initialRecipe.value = existingRecipe.copy()
        } else {
            throw NullPointerException()
        }
    }

    companion object {
        fun provideFactory(
            recipeRepository: RecipeRepository,
            ingredientRepository: IngredientRepository,
            userRepository: UserRepository,
            cultureRepository: CultureRepository,
            typeRepository: TypeRepository,
            dietaryRestrictionRepository: DietaryRestrictionRepository
        ) = viewModelFactory {
            initializer {
                NewRecipeVM(
                    recipeRepository,
                    ingredientRepository,
                    userRepository,
                    cultureRepository,
                    typeRepository,
                    dietaryRestrictionRepository
                )
            }
        }
    }
}
