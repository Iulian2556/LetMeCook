package com.example.letmecook

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.letmecook.data.ingredient.IngredientRepositoryImpl
import com.example.letmecook.data.recipe.RecipeRepositoryImpl
import com.example.letmecook.data.review.ReviewRepositoryImpl
import com.example.letmecook.data.tip.TipRepositoryImpl
import com.example.letmecook.data.user.UserRepositoryImpl
import com.example.letmecook.ui.common.CustomButton
import com.example.letmecook.ui.common.CustomDialog
import com.example.letmecook.ui.common.CustomSnackbarHost
import com.example.letmecook.ui.profile.UserProfileViewModel
import com.example.letmecook.ui.profile.UserProfileViewModelFactory
import com.example.letmecook.ui.screens.AllReviewsScreen
import com.example.letmecook.ui.screens.AllTipsScreen
import com.example.letmecook.ui.screens.NewRecipeProposalScreen
import com.example.letmecook.ui.screens.RecipeDetailsScreen
import com.example.letmecook.ui.screens.RecipeListScreen
import com.example.letmecook.ui.screens.UserProfileScreen
import com.example.letmecook.ui.theme.LetMeCookTheme
import com.example.letmecook.viewmodel.AllReviewsVM
import com.example.letmecook.viewmodel.AllTipsVM
import com.example.letmecook.viewmodel.NewRecipeVM
import com.example.letmecook.viewmodel.RecipeDetailsVM
import com.example.letmecook.viewmodel.RecipeListVM
import kotlinx.coroutines.launch

enum class AppScreen {
    HOME,
    RECIPES_LIST,
    MY_RECIPE_PROPOSAL_LIST,
    CREATE_RECIPE_PROPOSAL,
    EDIT_RECIPE_PROPOSAL,
    SHOW_RECIPE_PROPOSAL,
    SHOW_TIPS_RECIPE,
    SHOW_REVIEWS_RECIPE,
}

class MainActivity : ComponentActivity() {
    private val recipeRepository by lazy { RecipeRepositoryImpl() }
    private val ingredientRepository by lazy { IngredientRepositoryImpl() }
    private val userRepository by lazy { UserRepositoryImpl() }
    private val tipsRepository by lazy { TipRepositoryImpl() }
    private val reviewsRepository by lazy { ReviewRepositoryImpl() }
    private val recipeListVM: RecipeListVM by viewModels {
        RecipeListVM.provideFactory(recipeRepository, ingredientRepository)
    }
    private val newRecipeVM: NewRecipeVM by viewModels {
        NewRecipeVM.provideFactory(recipeRepository, ingredientRepository, userRepository)
    }

    private val userProfileVM: UserProfileViewModel by viewModels {
        UserProfileViewModelFactory(recipeRepository, userRepository)
    }



    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LetMeCookTheme {
                var currentScreen by rememberSaveable { mutableStateOf(AppScreen.HOME) }
                var originScreen by rememberSaveable { mutableStateOf(AppScreen.RECIPES_LIST) }
                val selectedRecipe by recipeListVM.selectedRecipe.collectAsState()
                val snackbarHostState = remember { SnackbarHostState() }
                val scope = rememberCoroutineScope()
                var showUnsavedChangesDialog by remember { mutableStateOf(false) }

                if (showUnsavedChangesDialog) {
                    CustomDialog(
                        onDismiss = { showUnsavedChangesDialog = false },
                        onDiscard = { showUnsavedChangesDialog = false },
                        onConfirm = {
                            newRecipeVM.resetState()
                            currentScreen = AppScreen.HOME
                            showUnsavedChangesDialog = false
                        },
                        title = "Unsaved changes",
                        text = "If you leave without saving your changes, they will be lost.",
                        confirmButtonText = "Discard",
                        dismissButtonText = "Cancel"
                    )
                }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = MaterialTheme.colorScheme.background,
                    topBar = {
                        AppTopBar(
                            showEditIcon = false,
                            showBackIcon = currentScreen != AppScreen.HOME,
                            onBackClick = {
                                when (currentScreen) {
                                    AppScreen.SHOW_TIPS_RECIPE, AppScreen.SHOW_REVIEWS_RECIPE -> {
                                        currentScreen = AppScreen.SHOW_RECIPE_PROPOSAL
                                    }
                                    AppScreen.SHOW_RECIPE_PROPOSAL -> {
                                        recipeListVM.onRecipeClicked(null)
                                        currentScreen = originScreen
                                    }
                                    AppScreen.CREATE_RECIPE_PROPOSAL, AppScreen.EDIT_RECIPE_PROPOSAL -> {
                                        showUnsavedChangesDialog = true
                                    }
                                    else -> {
                                        currentScreen = AppScreen.HOME
                                    }
                                }
                            }
                        )
                    },
                    snackbarHost = {
                        SnackbarHost(hostState = snackbarHostState) { data ->
                            CustomSnackbarHost(snackbarData = data)
                        }
                    }
                ) { innerPadding ->
                    when (currentScreen) {
                        AppScreen.HOME -> {
                            NavBar(
                                modifier = Modifier.padding(innerPadding),
                                onGoToRecipesList = { currentScreen = AppScreen.RECIPES_LIST },
                                onGoToMyRecipeProposalList = {
                                    currentScreen = AppScreen.MY_RECIPE_PROPOSAL_LIST
                                },
                                onGoToCreateNewRecipeProposal = {
                                    newRecipeVM.startCreate()
                                    currentScreen = AppScreen.CREATE_RECIPE_PROPOSAL
                                }
                            )
                        }

                        AppScreen.RECIPES_LIST -> {
                            RecipeListScreen(
                                viewModel = recipeListVM,
                                onRecipeClick = { recipe ->
                                    originScreen = AppScreen.RECIPES_LIST
                                    recipeListVM.onRecipeClicked(recipe)
                                    currentScreen = AppScreen.SHOW_RECIPE_PROPOSAL
                                },
                                modifier = Modifier.padding(innerPadding)
                            )
                        }

                        AppScreen.MY_RECIPE_PROPOSAL_LIST -> {
                            UserProfileScreen(
                                userViewModel = userProfileVM,
                                onEditRecipeClick = { recipeId ->
                                    newRecipeVM.startEdit(recipeId)
                                    currentScreen = AppScreen.EDIT_RECIPE_PROPOSAL
                                },
                                onRecipeClick = { recipe ->
                                    originScreen = AppScreen.MY_RECIPE_PROPOSAL_LIST
                                    recipeListVM.onRecipeClicked(recipe)
                                    currentScreen = AppScreen.SHOW_RECIPE_PROPOSAL
                                },
                                modifier = Modifier.padding(innerPadding)
                            )
                        }

                        AppScreen.SHOW_RECIPE_PROPOSAL -> {
                            if (selectedRecipe == null) {
                                currentScreen = originScreen
                            } else {
                                val detailsVm: RecipeDetailsVM = viewModel(
                                    factory = RecipeDetailsVM.provideFactory(
                                        recipeRepository,
                                        userRepository,
                                        recipe = selectedRecipe!!,
                                    ),
                                    key = selectedRecipe!!.id
                                )

                                val duplicatedRecipe by detailsVm.duplicatedRecipe.collectAsState()

                                if (duplicatedRecipe != null) {
                                    newRecipeVM.startEdit(duplicatedRecipe!!.id)
                                    recipeListVM.onRecipeClicked(null)
                                    currentScreen = AppScreen.EDIT_RECIPE_PROPOSAL
                                }

                                RecipeDetailsScreen(
                                    recipe = selectedRecipe!!,
                                    onCompletedClick = { /* TODO */ },
                                    onImportDuplicateClick = { detailsVm.onImportDuplicateClicked() },
                                    onShowOriginalAuthor = { /* TODO */ },
                                    onViewAllTipsClick = { currentScreen = AppScreen.SHOW_TIPS_RECIPE},
                                    onViewAllReviewsClick = {currentScreen = AppScreen.SHOW_REVIEWS_RECIPE},
                                    isOwner = detailsVm.isOwner,
                                    modifier = Modifier.padding(innerPadding)
                                )
                            }
                        }
                        AppScreen.SHOW_TIPS_RECIPE -> {
                            if (selectedRecipe != null) {
                                val allTipsVM: AllTipsVM = viewModel(
                                    factory = AllTipsVM.provideFactory(tipsRepository, selectedRecipe!!.id),
                                    key = "tips_${selectedRecipe!!.id}"
                                )
                                AllTipsScreen(
                                    modifier = Modifier.padding(innerPadding),
                                    viewModel = allTipsVM,
                                    onBackClick = { currentScreen = AppScreen.SHOW_RECIPE_PROPOSAL },
                                )
                            }
                        }
                        AppScreen.SHOW_REVIEWS_RECIPE -> {
                            if (selectedRecipe != null) {
                                val allReviewsVM: AllReviewsVM = viewModel(
                                    factory = AllReviewsVM.provideFactory(reviewsRepository, selectedRecipe!!.id),
                                    key = "reviews_${selectedRecipe!!.id}"
                                )
                                AllReviewsScreen(
                                    modifier = Modifier.padding(innerPadding),
                                    viewModel = allReviewsVM,
                                    onBackClick = { currentScreen = AppScreen.SHOW_RECIPE_PROPOSAL },
                                )
                            }
                        }
                        AppScreen.CREATE_RECIPE_PROPOSAL -> {
                            NewRecipeProposalScreen(
                                vm = newRecipeVM,
                                onSuccess = {
                                    newRecipeVM.resetState()
                                    currentScreen = AppScreen.HOME
                                    scope.launch {
                                        snackbarHostState.showSnackbar(
                                            message = "Recipe successfully created!",
                                            actionLabel = "1", // Error type in CustomSnackBar
                                            duration = SnackbarDuration.Short
                                        )
                                    }
                                },
                                onError = { message ->
                                    scope.launch {
                                        snackbarHostState.showSnackbar(
                                            message = message,
                                            actionLabel = "3", // Error type in CustomSnackBar
                                            duration = SnackbarDuration.Short
                                        )
                                    }
                                },
                                modifier = Modifier.padding(innerPadding)
                            )
                        }

                        AppScreen.EDIT_RECIPE_PROPOSAL -> {
                            NewRecipeProposalScreen(
                                vm = newRecipeVM,
                                onSuccess = {
                                    newRecipeVM.resetState()
                                    currentScreen = AppScreen.MY_RECIPE_PROPOSAL_LIST
                                    scope.launch {
                                        snackbarHostState.showSnackbar(
                                            message = "Recipe successfully updated!",
                                            actionLabel = "1", // Error type in CustomSnackBar
                                            duration = SnackbarDuration.Short
                                        )
                                    }
                                },
                                onError = { message ->
                                    scope.launch {
                                        snackbarHostState.showSnackbar(
                                            message = message,
                                            actionLabel = "3", // Error type in CustomSnackBar
                                            duration = SnackbarDuration.Short
                                        )
                                    }
                                },
                                modifier = Modifier.padding(innerPadding)
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppTopBar(
    showEditIcon: Boolean = false,
    onEditClick: () -> Unit = {},
    showBackIcon: Boolean = false,
    onBackClick: () -> Unit = {}
) {
    CenterAlignedTopAppBar(
        title = {
            Text(
                text = "LetMeCook",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.secondary
            )
        },
        navigationIcon = {
            if (showBackIcon) {
                IconButton(onClick = onBackClick) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.secondary
                    )
                }
            }
        },
        actions = {
            if (showEditIcon) {
                IconButton(onClick = onEditClick) {
                    Icon(
                        Icons.Default.Edit,
                        contentDescription = "Edit",
                        tint = MaterialTheme.colorScheme.secondary
                    )
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background,
            scrolledContainerColor = Color.Unspecified,
            navigationIconContentColor = Color.Unspecified,
            titleContentColor = Color.Unspecified,
            actionIconContentColor = Color.Unspecified
        )
    )
}

@Composable
fun NavBar(
    modifier: Modifier = Modifier,
    onGoToRecipesList: () -> Unit,
    onGoToMyRecipeProposalList: () -> Unit,
    onGoToCreateNewRecipeProposal: () -> Unit
) {
    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically)
    ) {
        CustomButton("GoToRecipesList", onClick = onGoToRecipesList)
        CustomButton("GoToMyRecipeProposalList", onClick = onGoToMyRecipeProposalList)
        CustomButton("GoToCreateRecipeProposal", onClick = onGoToCreateNewRecipeProposal)
    }
}
