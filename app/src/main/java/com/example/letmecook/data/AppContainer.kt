package com.example.letmecook.data

import android.content.Context
import androidx.credentials.CredentialManager
import com.example.letmecook.data.auth.AuthRepositoryImpl
import com.example.letmecook.data.localPreferences.LocalPreferencesRepositoryImpl
import com.example.letmecook.data.notification.NotificationRepositoryImpl
import com.example.letmecook.data.preferenceOptions.PreferenceOptionsRepositoryImpl
import com.example.letmecook.data.recipe.RecipeRepositoryImpl
import com.example.letmecook.data.review.ReviewRepositoryImpl
import com.example.letmecook.data.tip.TipRepositoryImpl
import com.example.letmecook.data.user.UserRepositoryImpl
import com.example.letmecook.domain.AuthRepository
import com.example.letmecook.domain.LocalPreferencesRepository
import com.example.letmecook.domain.NotificationRepository
import com.example.letmecook.domain.PreferenceOptionsRepository
import com.example.letmecook.domain.RecipeRepository
import com.example.letmecook.domain.ReviewRepository
import com.example.letmecook.domain.TipsRepository
import com.example.letmecook.domain.UserRepository
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage

/**
 * Dependency injection container at the application level.
 */
interface AppContainer {
    val authRepository: AuthRepository
    val recipeRepository: RecipeRepository
    val userRepository: UserRepository
    val preferenceOptionsRepository: PreferenceOptionsRepository
    val tipsRepository: TipsRepository
    val reviewRepository: ReviewRepository
    val notificationRepository: NotificationRepository
    val localPreferencesRepository: LocalPreferencesRepository
}


class DefaultAppContainer(private val context: Context) : AppContainer {
    private val firestore: FirebaseFirestore by lazy {
        FirebaseFirestore.getInstance()
    }
    private val firebaseStorage: FirebaseStorage by lazy {
        FirebaseStorage.getInstance()
    }
    private val credentialManager: CredentialManager by lazy {
        CredentialManager.create(context)
    }

    override val authRepository: AuthRepository by lazy {
        AuthRepositoryImpl(Firebase.auth, credentialManager, userRepository)
    }

    override val recipeRepository: RecipeRepository by lazy {
        RecipeRepositoryImpl(firestore, firebaseStorage)
    }

    override val userRepository: UserRepository by lazy {
        UserRepositoryImpl(firestore, firebaseStorage)
    }

    override val preferenceOptionsRepository: PreferenceOptionsRepository by lazy {
        PreferenceOptionsRepositoryImpl(firestore, firebaseStorage)
    }

    override val tipsRepository: TipsRepository by lazy {
        TipRepositoryImpl(firestore)
    }

    override val reviewRepository: ReviewRepository by lazy {
        ReviewRepositoryImpl(firestore, firebaseStorage)
    }

    override val notificationRepository: NotificationRepository by lazy {
        NotificationRepositoryImpl(firestore)
    }

    override val localPreferencesRepository: LocalPreferencesRepository by lazy {
        LocalPreferencesRepositoryImpl(context)
    }
}
