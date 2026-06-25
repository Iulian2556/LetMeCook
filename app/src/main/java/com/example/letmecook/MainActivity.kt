package com.example.letmecook

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.navigation.compose.rememberNavController
import com.example.letmecook.data.auth.AuthState
import com.example.letmecook.domain.AuthRepository
import com.example.letmecook.navigation.AppNavigation
import com.example.letmecook.ui.theme.LetMeCookTheme
import com.example.letmecook.utilities.MediaManager

class MainActivity : ComponentActivity() {
    private lateinit var mediaManager: MediaManager

    private val authRepository: AuthRepository by lazy {
        (application as LetMeCookApplication).container.authRepository
    }

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        mediaManager = MediaManager(this)
        super.onCreate(savedInstanceState)

        // Keep the splash screen on-screen until the AuthState is determined
        splashScreen.setKeepOnScreenCondition {
            authRepository.authState.value is AuthState.Loading
        }

        enableEdgeToEdge()
        setContent {
            LetMeCookTheme {
                val navController = rememberNavController()

                AppNavigation(
                    navController = navController,
                    mediaManager = mediaManager,
                    authRepository = authRepository
                )
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        mediaManager.shutdown()
    }
}
