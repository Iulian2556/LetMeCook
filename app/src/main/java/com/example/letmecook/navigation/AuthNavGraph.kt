package com.example.letmecook.navigation

import androidx.compose.ui.Modifier
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import com.example.letmecook.ui.screens.LoginScreen
import com.example.letmecook.ui.screens.ResetPasswordScreen
import com.example.letmecook.ui.screens.SignupScreen

fun NavGraphBuilder.authGraph(
    navActions: AppNavigationActions,
    setGuestMode: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    navigation<AuthGraph>(startDestination = LoginRoute) {
        composable<LoginRoute> {
            LoginScreen(
                onLoginClick = {
                    setGuestMode(false)
                    navActions.goHomeAfterLogin()
                },
                onCreateAccountClick = { navActions.goTo(SignupRoute) },
                onContinueAsGuestClick = {
                    setGuestMode(true)
                    navActions.goHomeAfterLogin()
                },
                onForgotPasswordClick = { navActions.goTo(ResetPasswordRoute) },
                modifier = modifier,
            )
        }

        composable<SignupRoute> {
            SignupScreen(
                onSignupClick = { navActions.goHomeAfterLogin() },
                modifier = modifier
            )
        }

        composable<ResetPasswordRoute> {
            ResetPasswordScreen(
                onSendEmailClick = { /* TODO: */ },
                modifier = modifier
            )
        }
    }
}
