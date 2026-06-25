package com.example.letmecook.navigation

import android.net.Uri
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import com.example.letmecook.data.AppState
import com.example.letmecook.data.auth.AuthState
import com.example.letmecook.ui.components.common.AppStateWrapper
import com.example.letmecook.ui.screens.EditProfileScreen
import com.example.letmecook.ui.screens.LoginScreen
import com.example.letmecook.ui.screens.ResetPasswordScreen
import com.example.letmecook.ui.screens.SignupScreen
import com.example.letmecook.viewmodel.AuthVM
import com.example.letmecook.viewmodel.EditUserProfileVM

fun NavGraphBuilder.authGraph(
    navActions: AppNavigationActions,
    onSetShowBackIcon: (Boolean) -> Unit,
    openGallery: ((Uri) -> Unit) -> Unit,
    onShowSnackbar: (String, String) -> Unit,
    authState: AuthState,
    modifier: Modifier = Modifier,
) {
    navigation<AuthGraph>(startDestination = LoginRoute) {
        composable<LoginRoute> { backStackEntry ->
            val parentEntry = remember(backStackEntry) {
                navActions.navController.getBackStackEntry<AuthGraph>()
            }
            val authVM: AuthVM = viewModel(
                viewModelStoreOwner = parentEntry,
                factory = AuthVM.Factory
            )
            val uiState by authVM.uiState.collectAsState()
            val context = LocalContext.current

            LaunchedEffect(uiState) {
                onSetShowBackIcon(uiState is AppState.Error)
            }

            Box(modifier = Modifier.fillMaxSize()) {
                AppStateWrapper(
                    state = if (uiState is AppState.Error) uiState else AppState.Success,
                    onBack = { authVM.resetState() }
                ) {
                    LoginScreen(
                        onLoginClick = { email, password ->
                            authVM.signInWithEmail(email, password)
                        },
                        onGoogleLoginClick = {
                            authVM.signIn(context)
                        },
                        onCreateAccountClick = { navActions.goTo(EmailSignupRoute) },
                        onContinueAsGuestClick = {
                            authVM.signInAnonymous()
                        },
                        onForgotPasswordClick = { navActions.goTo(ResetPasswordRoute) },
                        onShowSnackbar = onShowSnackbar,
                        vm = authVM,
                        modifier = modifier,
                    )
                }
            }
        }

        composable<EmailSignupRoute> { backStackEntry ->
            val parentEntry = remember(backStackEntry) {
                navActions.navController.getBackStackEntry<AuthGraph>()
            }
            val authVM: AuthVM = viewModel(
                viewModelStoreOwner = parentEntry,
                factory = AuthVM.Factory
            )
            val uiState by authVM.uiState.collectAsState()

            AppStateWrapper(
                state = if (uiState is AppState.Error) uiState else AppState.Success,
                onBack = { authVM.resetState() }
            ) {
                SignupScreen(
                    vm = authVM,
                    onSignupClick = { email, password ->
                        authVM.signUpWithEmail(email, password)
                    },
                    onLoginClick = { navActions.goBack() },
                    onShowSnackbar = onShowSnackbar,
                    modifier = modifier
                )
            }
        }

        composable<SignupRoute> { backStackEntry ->
            val editProfileVM: EditUserProfileVM = viewModel(factory = EditUserProfileVM.Factory)
            val cameraPhotoUri = backStackEntry.savedStateHandle.get<String>("photoUri")
            LaunchedEffect(cameraPhotoUri) {
                cameraPhotoUri?.let {
                    editProfileVM.updatePhoto(it)
                    backStackEntry.savedStateHandle.remove<String>("photoUri")
                }
            }

            val uiState by editProfileVM.state.collectAsState()

            AppStateWrapper(
                state = uiState,
                onBack = { navActions.goBack() }
            ) {
                EditProfileScreen(
                    editProfileVM,
                    onGalleryClick = {
                        openGallery { uri ->
                            editProfileVM.updatePhoto(uri.toString())
                        }
                    },
                    onCameraClick = { navActions.goTo(CameraRoute) },
                    onBack = { navActions.goBack() },
                    onShowSnackbar = onShowSnackbar,
                    modifier = modifier
                )
            }
        }

        composable<ResetPasswordRoute> { backStackEntry ->
            val parentEntry = remember(backStackEntry) {
                navActions.navController.getBackStackEntry<AuthGraph>()
            }
            val authVM: AuthVM = viewModel(
                viewModelStoreOwner = parentEntry,
                factory = AuthVM.Factory
            )
            val uiState by authVM.uiState.collectAsState()

            AppStateWrapper(
                state = if (uiState is AppState.Error) uiState else AppState.Success,
                onBack = { authVM.resetState() }
            ) {
                ResetPasswordScreen(
                    onSendEmailClick = { email ->
                        authVM.sendPasswordResetEmail(email)
                    },
                    onBack = { navActions.goBack() },
                    onShowSnackbar = onShowSnackbar,
                    vm = authVM,
                    modifier = modifier
                )
            }
        }
    }
}
