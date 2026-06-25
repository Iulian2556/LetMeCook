package com.example.letmecook.navigation

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.toRoute
import com.example.letmecook.SessionManager
import com.example.letmecook.domain.CultureRepository
import com.example.letmecook.domain.DietaryRestrictionRepository
import com.example.letmecook.domain.IngredientRepository
import com.example.letmecook.domain.RecipeRepository
import com.example.letmecook.domain.ReviewRepository
import com.example.letmecook.domain.TipsRepository
import com.example.letmecook.domain.TypeRepository
import com.example.letmecook.domain.UserRepository
import com.example.letmecook.ui.components.common.AppBottomBar
import com.example.letmecook.ui.components.common.AppTopBar
import com.example.letmecook.ui.components.common.CustomSnackbarHost
import com.example.letmecook.ui.components.common.ProfileDrawerContent
import com.example.letmecook.ui.homePage.HomePageRoute
import com.example.letmecook.ui.screens.CameraScreen
import com.example.letmecook.ui.screens.NewRecipeProposalScreen
import com.example.letmecook.ui.screens.RecipeListScreen
import com.example.letmecook.viewmodel.HomePageVM
import com.example.letmecook.viewmodel.NewRecipeVM
import com.example.letmecook.viewmodel.RecipeListVM
import kotlinx.coroutines.launch

enum class AppDestination(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val contentDescription: String
) {
    HOME(
        label = "Home",
        selectedIcon = Icons.Filled.Home,
        unselectedIcon = Icons.Outlined.Home,
        contentDescription = "Home"
    ),
    RECIPES(
        label = "Recipes",
        selectedIcon = Icons.Filled.Book,
        unselectedIcon = Icons.Outlined.Book,
        contentDescription = "Recipes"
    ),
    PROFILE(
        label = "Profile",
        selectedIcon = Icons.Filled.AccountCircle,
        unselectedIcon = Icons.Outlined.AccountCircle,
        contentDescription = "Profile"
    );

    fun getRoute(userId: String?): Any {
        return when (this) {
            HOME -> HomeRoute
            RECIPES -> RecipeListRoute()
            PROFILE -> ProfileGraph(userId)
        }
    }
}

@Composable
fun AppNavigation(
    navController: NavHostController,
    userRepository: UserRepository,
    recipeRepository: RecipeRepository,
    ingredientRepository: IngredientRepository,
    tipsRepository: TipsRepository,
    reviewsRepository: ReviewRepository,
    cultureRepository: CultureRepository,
    typeRepository: TypeRepository,
    dietaryRestrictionRepository: DietaryRestrictionRepository,
    onOpenGallery: ((Uri) -> Unit) -> Unit,
    onStartCamera: (PreviewView) -> Unit,
    onTakePhoto: ((Uri) -> Unit) -> Unit
) {
    val navActions = remember(navController) {
        AppNavigationActions(navController)
    }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val isGuest by SessionManager.isGuestFlow.collectAsState(initial = SessionManager.isGuest)
    val currentUserId by SessionManager.currentUserIdFlow.collectAsState(initial = SessionManager.currentUserId)
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)

    val onShowSnackbar: (String, String?) -> Unit = { message, action ->
        scope.launch {
            snackbarHostState.showSnackbar(
                message = message,
                actionLabel = action, // Error type in CustomSnackBar
                duration = SnackbarDuration.Short
            )
        }
    }

    val currentBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = currentBackStackEntry?.destination

    val selectedDestination = AppDestination.entries.find { dest ->
        currentDestination?.hierarchy?.any { it.hasRoute(dest.getRoute(currentUserId)::class) } == true
    }

    val showMenuIcon = remember(currentBackStackEntry, isGuest) {
        if (isGuest) return@remember false
        val isOnMainProfile = currentDestination?.hasRoute<ProfileRoute>() == true

        if (isOnMainProfile) {
            try {
                val profileScope = navController.getBackStackEntry<ProfileGraph>()
                val profileGraph = profileScope.toRoute<ProfileGraph>()
                profileGraph.userId == SessionManager.currentUserId
            } catch (_: Exception) {
                false
            }
        } else false
    }
    val showBottomBar = remember(currentBackStackEntry) {
        currentDestination?.hierarchy?.any {
            it.hasRoute<AuthGraph>() ||
                    it.hasRoute<EditRecipeRoute>() ||
                    it.hasRoute<CreateRecipeRoute>() ||
                    it.hasRoute<EditProfileRoute>() ||
                    it.hasRoute<CameraRoute>()
        } == false
    }
    val showBackIcon = remember(currentBackStackEntry) {
        navController.previousBackStackEntry != null &&
                currentDestination?.hierarchy?.any {
                    it.hasRoute<LoginRoute>() || it.hasRoute<HomeRoute>()
                } == false
    }
    val backDispatcher = LocalOnBackPressedDispatcherOwner.current?.onBackPressedDispatcher

    BackHandler(enabled = drawerState.isOpen) {
        scope.launch { drawerState.close() }
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        ModalNavigationDrawer(
            drawerState = drawerState,
            gesturesEnabled = drawerState.isOpen,
            drawerContent = {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    ProfileDrawerContent(
                        onMenuClick = { scope.launch { drawerState.close() } },
                        onManageProfile = {
                            navActions.goTo(EditProfileRoute)
                            scope.launch { drawerState.close() }
                        },
                        onReviews = {
                            navActions.goTo(MyReviewsRoute)
                            scope.launch { drawerState.close() }
                        },
                        onChangePassword = {
                            navActions.goTo(ChangePasswordRoute)
                            scope.launch { drawerState.close() }
                        },
                        onLogout = {
                            scope.launch { drawerState.close() }
                            SessionManager.setGuestMode(true)
                            navActions.logout()
                        }
                    )
                }
            }
        ) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = MaterialTheme.colorScheme.background,
                    topBar = {
                        AppTopBar(
                            showMenuIcon = showMenuIcon,
                            onMenuClick = { scope.launch { drawerState.open() } },
                            showBackIcon = showBackIcon,
                            onBackClick = {
                                backDispatcher?.onBackPressed()
                            }
                        )
                    },
                    bottomBar = {
                        if (showBottomBar) {
                            AppBottomBar(
                                destinations = AppDestination.entries,
                                selectedDestination = selectedDestination,
                                onNavigate = { dest ->
                                    navActions.navigateFromBottomBar(dest.getRoute(currentUserId), currentDestination)
                                },
                            )
                        }
                    },
                    snackbarHost = {
                        SnackbarHost(hostState = snackbarHostState) { data ->
                            CustomSnackbarHost(
                                snackbarData = data
                            )
                        }
                    }
                ) { innerPadding ->
                    AppNavHost(
                        navController = navController,
                        navActions = navActions,
                        userRepository = userRepository,
                        recipeRepository = recipeRepository,
                        ingredientRepository = ingredientRepository,
                        tipsRepository = tipsRepository,
                        reviewsRepository = reviewsRepository,
                        cultureRepository = cultureRepository,
                        typeRepository = typeRepository,
                        dietaryRestrictionRepository = dietaryRestrictionRepository,
                        onShowSnackbar = onShowSnackbar,
                        onStartCamera = onStartCamera,
                        onTakePhoto = onTakePhoto,
                        onOpenGallery = onOpenGallery,
                        currentDestination = currentDestination,
                        modifier = Modifier.padding(innerPadding),
                    )
                }
            }
        }
    }
}

@Composable
fun AppNavHost(
    navController: NavHostController,
    navActions: AppNavigationActions,
    userRepository: UserRepository,
    recipeRepository: RecipeRepository,
    ingredientRepository: IngredientRepository,
    tipsRepository: TipsRepository,
    reviewsRepository: ReviewRepository,
    cultureRepository: CultureRepository,
    typeRepository: TypeRepository,
    dietaryRestrictionRepository: DietaryRestrictionRepository,
    onShowSnackbar: (String, String) -> Unit,
    onStartCamera: (PreviewView) -> Unit,
    onTakePhoto: ((Uri) -> Unit) -> Unit,
    onOpenGallery: ((Uri) -> Unit) -> Unit,
    currentDestination: NavDestination?,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = AuthGraph,
        enterTransition = {
            if (isMainDestination(initialState.destination) && isMainDestination(targetState.destination)) {
                fadeIn(animationSpec = tween(400))
            } else {
                slideIntoContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Start,
                    animationSpec = tween(400)
                )
            }
        },
        exitTransition = {
            if (isMainDestination(initialState.destination) && isMainDestination(targetState.destination)) {
                fadeOut(animationSpec = tween(400))
            } else {
                slideOutOfContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Start,
                    animationSpec = tween(400)
                )
            }
        },
        popEnterTransition = {
            if (isMainDestination(initialState.destination) && isMainDestination(targetState.destination)) {
                fadeIn(animationSpec = tween(400))
            } else {
                slideIntoContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.End,
                    animationSpec = tween(400)
                )
            }
        },
        popExitTransition = {
            if (isMainDestination(initialState.destination) && isMainDestination(targetState.destination)) {
                fadeOut(animationSpec = tween(400))
            } else {
                slideOutOfContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.End,
                    animationSpec = tween(400)
                )
            }
        }
    ) {
        authGraph(
            navActions,
            setGuestMode = SessionManager::setGuestMode,
            modifier = modifier
        )

        composable<HomeRoute> {
            val homePageVM: HomePageVM = viewModel(
                factory = HomePageVM.provideFactory(
                    recipeRepository,
                    userRepository
                )
            )

            HomePageRoute(
                vm = homePageVM,
                onRecipeClick = { recipe ->
                    navActions.goViewRecipe(recipe.id)
                },
                onCultureClick = { culture ->
                    navActions.navigateFromBottomBar(RecipeListRoute(culture.name), currentDestination)
                },
                modifier = modifier
            )
        }

        profileGraph(
            navActions = navActions,
            userRepository = userRepository,
            recipeRepository = recipeRepository,
            ingredientRepository = ingredientRepository,
            reviewRepository = reviewsRepository,
            cultureRepository = cultureRepository,
            typeRepository = typeRepository,
            dietaryRestrictionRepository = dietaryRestrictionRepository,
            openGallery = onOpenGallery,
            onTakePhoto = onTakePhoto,
            modifier = modifier
        )

        recipeGraph(
            navActions,
            recipeRepository = recipeRepository,
            reviewsRepository = reviewsRepository,
            tipsRepository = tipsRepository,
            userRepository = userRepository,
            onShowSnackbar = onShowSnackbar,
            onOpenGallery = onOpenGallery,
            modifier = modifier
        )

        composable<RecipeListRoute> { backStackEntry ->
            val parentEntry = remember(backStackEntry) {
                navActions.navController.getBackStackEntry<RecipeListRoute>()
            }
            val filterData = parentEntry.toRoute<RecipeListRoute>()

            val recipeListVM: RecipeListVM = viewModel(
                factory = RecipeListVM.provideFactory(
                    recipeRepository,
                    ingredientRepository,
                    userRepository,
                    cultureRepository,
                    typeRepository,
                    dietaryRestrictionRepository
                )
            )

            LaunchedEffect(filterData) {
                recipeListVM.reset()
                recipeListVM.applyFilters(
                    culture = filterData.culture
                )
            }

            RecipeListScreen(
                viewModel = recipeListVM,
                onRecipeClick = { recipe -> navActions.goViewRecipe(recipe.id) },
                modifier = modifier
            )
        }

        composable<CreateRecipeRoute> { backStackEntry ->
            val newRecipeVM: NewRecipeVM = viewModel(
                factory = NewRecipeVM.provideFactory(
                    recipeRepository,
                    ingredientRepository,
                    userRepository,
                    cultureRepository,
                    typeRepository,
                    dietaryRestrictionRepository
                )
            )

            val cameraPhotoUri = backStackEntry.savedStateHandle.get<String>("photoUri")
            LaunchedEffect(cameraPhotoUri) {
                cameraPhotoUri?.let {
                    newRecipeVM.onImageChange(it)
                    backStackEntry.savedStateHandle.remove<String>("photoUri")
                }
            }

            LaunchedEffect(Unit) {
                newRecipeVM.startCreate()
            }

            NewRecipeProposalScreen(
                vm = newRecipeVM,
                onGalleryClick = {
                    onOpenGallery { uri ->
                        newRecipeVM.onImageChange(uri.toString())
                    }
                },
                onCameraClick = { navActions.goTo(CameraRoute) },
                onSuccess = {
                    newRecipeVM.resetState()
                    navActions.goBack()
                    onShowSnackbar("Recipe successfully created!", "1")
                },
                onError = { message -> onShowSnackbar(message, "3") },
                onBack = { navActions.goBack() },
                modifier = modifier
            )
        }

        composable<EditRecipeRoute> { backStackEntry ->
            val editRoute: EditRecipeRoute = backStackEntry.toRoute()
            val newRecipeVM: NewRecipeVM = viewModel(
                factory = NewRecipeVM.provideFactory(
                    recipeRepository,
                    ingredientRepository,
                    userRepository,
                    cultureRepository,
                    typeRepository,
                    dietaryRestrictionRepository
                )
            )

            val cameraPhotoUri = backStackEntry.savedStateHandle.get<String>("photoUri")
            LaunchedEffect(cameraPhotoUri) {
                cameraPhotoUri?.let {
                    newRecipeVM.onImageChange(it)
                    backStackEntry.savedStateHandle.remove<String>("photoUri")
                }
            }

            LaunchedEffect(editRoute.recipeId) {
                newRecipeVM.startEdit(editRoute.recipeId)
            }

            NewRecipeProposalScreen(
                vm = newRecipeVM,
                onGalleryClick = {
                    onOpenGallery { uri ->
                        newRecipeVM.onImageChange(uri.toString())
                    }
                },
                onCameraClick = { navActions.goTo(CameraRoute) },
                onSuccess = {
                    newRecipeVM.resetState()
                    navActions.goBack()
                    onShowSnackbar("Recipe successfully updated!", "1")
                },
                onError = { message -> onShowSnackbar(message, "3") },
                onBack = { navActions.goBack() },
                modifier = modifier
            )
        }

        composable<CameraRoute> {
            CameraScreen(
                onStartCamera = onStartCamera,
                onTakePhoto = {
                    onTakePhoto { uri ->
                        navController.previousBackStackEntry
                            ?.savedStateHandle
                            ?.set("photoUri", uri.toString())
                        navActions.goBack()
                    }
                },
                modifier = modifier
            )
        }
    }
}

private fun isMainDestination(destination: NavDestination?): Boolean {
    return destination?.hierarchy?.any {
        it.hasRoute<HomeRoute>() || it.hasRoute<RecipeListRoute>() || it.hasRoute<ProfileRoute>()
    } == true
}
