package com.example.letmecook.navigation

import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.navigation
import androidx.navigation.toRoute
import com.example.letmecook.data.auth.AuthState
import com.example.letmecook.domain.AuthRepository
import com.example.letmecook.ui.components.common.AppBottomBar
import com.example.letmecook.ui.components.common.AppTopBar
import com.example.letmecook.ui.components.common.CustomDialog
import com.example.letmecook.ui.components.common.CustomSnackbarHost
import com.example.letmecook.ui.components.common.ProfileDrawerContent
import com.example.letmecook.ui.components.notificationComponents.InAppNotificationPopup
import com.example.letmecook.ui.screens.CameraScreen
import com.example.letmecook.ui.screens.HomePageScreen
import com.example.letmecook.ui.screens.NewRecipeProposalScreen
import com.example.letmecook.ui.screens.NotificationsScreen
import com.example.letmecook.ui.screens.RecipeListScreen
import com.example.letmecook.utilities.MediaManager
import com.example.letmecook.viewmodel.HomePageVM
import com.example.letmecook.viewmodel.NewRecipeVM
import com.example.letmecook.viewmodel.NotificationsVM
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
    NOTIFICATIONS(
        label = "Alerts",
        selectedIcon = Icons.Filled.Notifications,
        unselectedIcon = Icons.Outlined.Notifications,
        contentDescription = "Notifications"
    ),
    PROFILE(
        label = "Profile",
        selectedIcon = Icons.Filled.AccountCircle,
        unselectedIcon = Icons.Outlined.AccountCircle,
        contentDescription = "Profile"
    );

    fun getRoute(userId: String?): Any {
        return when (this) {
            HOME -> HomeGraph
            RECIPES -> RecipesGraph
            NOTIFICATIONS -> NotificationsGraph
            PROFILE -> ProfileTabGraph(userId)
        }
    }
}

@Composable
fun AppNavigation(
    navController: NavHostController,
    mediaManager: MediaManager,
    authRepository: AuthRepository,
) {
    val authState by authRepository.authState.collectAsStateWithLifecycle()

    if (authState is AuthState.Loading) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
        return
    }

    val notificationsVM: NotificationsVM = viewModel(factory = NotificationsVM.Factory)
    val unreadCount by notificationsVM.unreadCount.collectAsStateWithLifecycle()
    val newNotificationPopup by notificationsVM.newNotificationPopup.collectAsStateWithLifecycle()

    val navActions = remember(navController) { AppNavigationActions(navController) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)

    var selectedTab by rememberSaveable {
        mutableStateOf(AppDestination.HOME)
    }

    var showLogoutDialog by rememberSaveable {
        mutableStateOf(false)
    }

    val onShowSnackbar: (String, String) -> Unit = { message, action ->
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

    val destinations = remember(authState) {
        AppDestination.entries.filter {
            if (authState is AuthState.AuthAsGuest) it != AppDestination.NOTIFICATIONS else true
        }
    }

    val showMenuIcon = remember(currentBackStackEntry, !authRepository.isLoggedIn) {
        if (!authRepository.isLoggedIn) return@remember false
        val isOnMainProfile = currentDestination?.hasRoute<ProfileRoute>() == true

        if (isOnMainProfile) {
            try {
                val profileScope = navController.getBackStackEntry<ProfileTabGraph>()
                val profileGraph = profileScope.toRoute<ProfileTabGraph>()
                profileGraph.userId == authRepository.currentUserId
            } catch (_: Exception) {
                false
            }
        } else false
    }

    val showTopBar = remember(currentBackStackEntry) {
        currentDestination?.hasRoute<CameraRoute>() == false
    }

    val showBottomBar = remember(currentBackStackEntry) {
        currentDestination?.hierarchy?.any {
            it.hasRoute<AuthGraph>() ||
                    it.hasRoute<EditRecipeRoute>() ||
                    it.hasRoute<CreateRecipeRoute>() ||
                    it.hasRoute<DuplicateRecipeRoute>() ||
                    it.hasRoute<EditProfileRoute>() ||
                    it.hasRoute<CameraRoute>()
        } == false
    }

    var forceShowBackIcon by remember { mutableStateOf(false) }

    LaunchedEffect(currentDestination) {
        forceShowBackIcon = false

        val tabFromDestination = when {
            currentDestination?.hierarchy?.any { it.hasRoute<HomeGraph>() } == true ->
                AppDestination.HOME

            currentDestination?.hierarchy?.any { it.hasRoute<RecipesGraph>() } == true ->
                AppDestination.RECIPES

            currentDestination?.hierarchy?.any { it.hasRoute<NotificationsGraph>() } == true ->
                AppDestination.NOTIFICATIONS

            currentDestination?.hierarchy?.any { it.hasRoute<ProfileTabGraph>() } == true ->
                AppDestination.PROFILE

            else -> null
        }

        tabFromDestination?.let {
            selectedTab = it
        }
    }

    val showBackIcon = remember(currentBackStackEntry, forceShowBackIcon) {
        val isMain = isMainDestination(currentDestination)

        (navController.previousBackStackEntry != null && !isMain) ||
                (currentDestination?.hasRoute<LoginRoute>() == true && forceShowBackIcon)
    }

    val currentRecipeId = remember(currentBackStackEntry) {
        if (currentDestination?.hierarchy?.any { it.hasRoute<RecipeGraph>() } == true) {
            try {
                navController.getBackStackEntry<RecipeGraph>().toRoute<RecipeGraph>().recipeId
            } catch (e: Exception) {
                null
            }
        } else null
    }
    val currentRecipeAuthorId = remember(currentBackStackEntry) {
        if (currentDestination?.hierarchy?.any { it.hasRoute<RecipeGraph>() } == true) {
            try {
                navController.getBackStackEntry<RecipeGraph>().toRoute<RecipeGraph>().authorId
            } catch (e: Exception) {
                null
            }
        } else null
    }

    val showEditIcon =
        remember(currentRecipeAuthorId, authRepository.currentUserId, currentDestination) {
            currentDestination?.hasRoute<RecipeDetailsRoute>() == true && currentRecipeAuthorId == authRepository.currentUserId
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
                        canChangePassword = authRepository.canChangePassword,
                        onChangePassword = {
                            navActions.goTo(ChangePasswordRoute)
                            scope.launch { drawerState.close() }
                        },
                        onLogout = {
                            scope.launch { drawerState.close() }
                            showLogoutDialog = true
                        }
                    )
                }
            }
        ) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Box {
                    Scaffold(
                        modifier = Modifier.fillMaxSize(),
                        containerColor = MaterialTheme.colorScheme.background,
                        topBar = {
                            if (showTopBar) {
                                AppTopBar(
                                    showMenuIcon = showMenuIcon,
                                    onMenuClick = { scope.launch { drawerState.open() } },
                                    showEdit = showEditIcon,
                                    onEditClick = {
                                        currentRecipeId?.let { navActions.goEditRecipe(it) }
                                    },
                                    showBackIcon = showBackIcon,
                                    onBackClick = {
                                        backDispatcher?.onBackPressed()
                                    }
                                )
                            }
                        },
                        bottomBar = {
                            if (showBottomBar) {
                                AppBottomBar(
                                    destinations = destinations,
                                    selectedDestination = selectedTab,
                                    onNavigate = { dest ->
                                        val isReselection = selectedTab == dest
                                        selectedTab = dest

                                        if (dest == AppDestination.NOTIFICATIONS) {
                                            notificationsVM.updateLastCheck()
                                        }

                                        if (isReselection) {
                                            navActions.resetToRoot(
                                                dest.getRoute(authRepository.currentUserId)
                                            )
                                        } else {
                                            navActions.navigateFromBottomBar(
                                                dest.getRoute(authRepository.currentUserId)
                                            )
                                        }
                                    },
                                    unreadCount = unreadCount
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
                            authState = authState,
                            authRepository = authRepository,
                            notificationsVM = notificationsVM,
                            onShowSnackbar = onShowSnackbar,
                            mediaManager = mediaManager,
                            currentDestination = currentDestination,
                            onSetShowBackIcon = { forceShowBackIcon = it },
                            onSelectTab = { selectedTab = it },
                            modifier = Modifier.padding(innerPadding),
                        )
                    }

                    if (showLogoutDialog) {
                        CustomDialog(
                            onDismiss = { showLogoutDialog = false },
                            onDiscard = { showLogoutDialog = false },
                            onConfirm = {
                                showLogoutDialog = false
                                scope.launch { authRepository.logOut() }
                            },
                            title = "Logout",
                            text = "Are you sure you want to logout? You will need to login again to use the app",
                            confirmButtonText = "Logout",
                            dismissButtonText = "Cancel"
                        )
                    }

                    InAppNotificationPopup(
                        notification = if (currentDestination?.hasRoute<NotificationsRoute>() == true) null else newNotificationPopup,
                        onDismiss = { notificationsVM.dismissPopup() },
                        onNotificationClick = { notification ->
                            notificationsVM.markNotificationAsRead(notification)
                            navActions.goViewRecipe(
                                notification.recipeId,
                                notification.author?.userId ?: ""
                            )
                        },
                        modifier = Modifier.padding(top = 64.dp)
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
    authState: AuthState,
    authRepository: AuthRepository,
    notificationsVM: NotificationsVM,
    onShowSnackbar: (String, String) -> Unit,
    mediaManager: MediaManager,
    currentDestination: NavDestination?,
    onSetShowBackIcon: (Boolean) -> Unit,
    onSelectTab: (AppDestination) -> Unit,
    modifier: Modifier = Modifier,
) {

    val startDestination: Any = remember {
        when (authState) {
            is AuthState.Authenticated, is AuthState.AuthAsGuest -> HomeGraph
            else -> AuthGraph
        }
    }

    LaunchedEffect(authState, currentDestination) {
        if (currentDestination == null) return@LaunchedEffect

        when (authState) {
            is AuthState.Authenticated,
            is AuthState.AuthAsGuest -> {
                if (currentDestination.hierarchy.any { it.hasRoute<AuthGraph>() }) {
                    navActions.goHomeAfterLogin()
                }
            }

            is AuthState.Registering -> {
                if (!currentDestination.hasRoute<SignupRoute>()) {
                    navController.navigate(SignupRoute) {
                        popUpTo(AuthGraph) {
                            inclusive = false
                            saveState = false
                        }
                        launchSingleTop = true
                        restoreState = false
                    }
                }
            }

            is AuthState.Unauthenticated -> {
                if (!currentDestination.hierarchy.any { it.hasRoute<AuthGraph>() }) {
                    navController.navigate(AuthGraph) {
                        popUpTo(navController.graph.id) {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                }
            }

            is AuthState.Loading -> Unit
        }
    }

    NavHost(
        navController = navController,
        startDestination = startDestination,
        enterTransition = {
            if (isMainDestination(initialState.destination) && isMainDestination(targetState.destination)) {
                fadeIn(animationSpec = tween(400))
            } else if (isMainDestination(targetState.destination)) {
                EnterTransition.None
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
            } else if (isMainDestination(targetState.destination)) {
                ExitTransition.None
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
            navActions = navActions,
            onSetShowBackIcon = onSetShowBackIcon,
            openGallery = { mediaManager.openGallery(it) },
            authState = authState,
            onShowSnackbar = onShowSnackbar,
            modifier = modifier,
        )

        navigation<HomeGraph>(startDestination = HomeRoute) {
            composable<HomeRoute> {
                val homePageVM: HomePageVM = viewModel(factory = HomePageVM.Factory)

                HomePageScreen(
                    vm = homePageVM,
                    modifier = modifier,
                    onRecipeClick = { recipe ->
                        navActions.goViewRecipe(recipe.id, recipe.author.userId)
                    },
                    onCultureClick = { culture ->
                        onSelectTab(AppDestination.RECIPES)
                        navActions.navigateToRecipesList(culture.name)
                    },
                )
            }
        }

        navigation<RecipesGraph>(startDestination = RecipeListRoute()) {
            composable<RecipeListRoute> { backStackEntry ->
                val filterData = backStackEntry.toRoute<RecipeListRoute>()
                val recipeListVM: RecipeListVM = viewModel(factory = RecipeListVM.Factory)

                var isInitialized by rememberSaveable(filterData) { mutableStateOf(false) }

                LaunchedEffect(filterData) {
                    if (!isInitialized) {
                        recipeListVM.reset()
                        recipeListVM.applyCultureFilter(culture = filterData.culture)
                        isInitialized = true
                    }
                }

                RecipeListScreen(
                    viewModel = recipeListVM,
                    onRecipeClick = { recipe ->
                        navActions.goViewRecipe(
                            recipe.id,
                            recipe.author.userId
                        )
                    },
                    modifier = modifier
                )
            }
        }

        navigation<NotificationsGraph>(startDestination = NotificationsRoute) {
            composable<NotificationsRoute> {
                NotificationsScreen(
                    vm = notificationsVM,
                    onNotificationClick = { recipeId, authorId ->
                        navActions.goViewRecipe(recipeId, authorId)
                    },
                    modifier = modifier
                )
            }
        }

        profileGraph(
            navActions = navActions,
            authRepository = authRepository,
            onShowSnackbar = onShowSnackbar,
            openGallery = { mediaManager.openGallery(it) },
            modifier = modifier
        )

        userProfileGraph(
            navActions = navActions,
            authRepository = authRepository,
            onShowSnackbar = onShowSnackbar,
            openGallery = { mediaManager.openGallery(it) },
            modifier = modifier
        )

        recipeGraph(
            navActions = navActions,
            onOpenGallery = { mediaManager.openGallery(it) },
            onShowSnackbar = onShowSnackbar,
            modifier = modifier
        )

        composable<CreateRecipeRoute> { backStackEntry ->
            val newRecipeVM: NewRecipeVM = viewModel(factory = NewRecipeVM.Factory)

            val cameraPhotoUri = backStackEntry.savedStateHandle.get<String>("photoUri")
            LaunchedEffect(cameraPhotoUri) {
                cameraPhotoUri?.let {
                    newRecipeVM.onImageChange(it)
                    backStackEntry.savedStateHandle.remove<String>("photoUri")
                }
            }

            NewRecipeProposalScreen(
                vm = newRecipeVM,
                onGalleryClick = { mediaManager.openGallery { uri -> newRecipeVM.onImageChange(uri.toString()) } },
                onCameraClick = { navActions.goTo(CameraRoute) },
                onShowSnackbar = onShowSnackbar,
                onBack = { navActions.goBack() },
                modifier = modifier
            )
        }

        composable<EditRecipeRoute> { backStackEntry ->
            val editRecipeVM: NewRecipeVM = viewModel(factory = NewRecipeVM.Factory)

            val cameraPhotoUri = backStackEntry.savedStateHandle.get<String>("photoUri")
            LaunchedEffect(cameraPhotoUri) {
                cameraPhotoUri?.let {
                    editRecipeVM.onImageChange(it)
                    backStackEntry.savedStateHandle.remove<String>("photoUri")
                }
            }

            NewRecipeProposalScreen(
                vm = editRecipeVM,
                onGalleryClick = { mediaManager.openGallery { uri -> editRecipeVM.onImageChange(uri.toString()) } },
                onCameraClick = { navActions.goTo(CameraRoute) },
                onShowSnackbar = onShowSnackbar,
                onBack = { navActions.goBack() },
                modifier = modifier
            )
        }

        composable<DuplicateRecipeRoute> { backStackEntry ->
            val duplicateRecipeVM: NewRecipeVM = viewModel(factory = NewRecipeVM.Factory)

            val cameraPhotoUri = backStackEntry.savedStateHandle.get<String>("photoUri")
            LaunchedEffect(cameraPhotoUri) {
                cameraPhotoUri?.let {
                    duplicateRecipeVM.onImageChange(it)
                    backStackEntry.savedStateHandle.remove<String>("photoUri")
                }
            }

            NewRecipeProposalScreen(
                vm = duplicateRecipeVM,
                onGalleryClick = {
                    mediaManager.openGallery { uri ->
                        duplicateRecipeVM.onImageChange(
                            uri.toString()
                        )
                    }
                },
                onCameraClick = { navActions.goTo(CameraRoute) },
                onShowSnackbar = onShowSnackbar,
                onBack = { navActions.goBack() },
                modifier = modifier
            )
        }

        composable<CameraRoute> {
            CameraScreen(
                onStartCamera = { mediaManager.startCamera(it) },
                onFlipCamera = { mediaManager.flipCamera(it) },
                onTakePhoto = {
                    mediaManager.takePhoto { uri ->
                        navController.previousBackStackEntry
                            ?.savedStateHandle
                            ?.set("photoUri", uri.toString())
                        navActions.goBack()
                    }
                },
                onBack = { navActions.goBack() },
                modifier = modifier
            )
        }
    }
}

private fun isMainDestination(destination: NavDestination?): Boolean {
    if (destination == null) return false

    val isOwnProfileMain =
        destination.hasRoute<ProfileRoute>() &&
                destination.hierarchy.any { it.hasRoute<ProfileTabGraph>() } &&
                destination.hierarchy.none { it.hasRoute<UserProfileGraph>() }

    return destination.hasRoute<HomeRoute>() ||
            destination.hasRoute<RecipeListRoute>() ||
            destination.hasRoute<NotificationsRoute>() ||
            isOwnProfileMain
}
