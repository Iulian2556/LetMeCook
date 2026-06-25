package com.example.letmecook.data.auth

import android.content.Context
import android.util.Log
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.example.letmecook.data.CustomException
import com.example.letmecook.domain.AuthRepository
import com.example.letmecook.domain.UserRepository
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import com.example.letmecook.data.user.User

sealed interface AuthState {
    val userId: String? get() = null

    data class Authenticated(override val userId: String) : AuthState
    data class AuthAsGuest(override val userId: String) : AuthState
    data class Registering(override val userId: String) : AuthState
    object Loading : AuthState
    object Unauthenticated : AuthState
}


class AuthRepositoryImpl(
    private val auth: FirebaseAuth,
    private val credentialManager: CredentialManager,
    private val userRepository: UserRepository
) : AuthRepository {
    private val _authState = MutableStateFlow<AuthState>(AuthState.Loading)
    override val authState: StateFlow<AuthState> = _authState.asStateFlow()
    private var isPerformingSignIn = false
    private val repositoryScope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    override val currentUserFirebaseData: User?
        get() = auth.currentUser?.let { firebaseUser ->
            val names = firebaseUser.displayName?.split(" ") ?: listOf("", "")
            User(
                id = firebaseUser.uid,
                email = firebaseUser.email ?: "",
                firstName = names.getOrNull(0) ?: "",
                lastName = names.drop(1).joinToString(" "),
                profilePicUrl = firebaseUser.photoUrl?.toString() ?: "",
                nickname = firebaseUser.displayName?.replace(" ", "_")?.lowercase() ?: ""
            )
        }

    override val currentUserId: String?
        get() = when (val state = _authState.value) {
            is AuthState.Authenticated -> state.userId
            is AuthState.AuthAsGuest -> state.userId
            is AuthState.Registering -> state.userId
            else -> null
        }

    init {
        auth.addAuthStateListener { authStateListener ->
            if (isPerformingSignIn) return@addAuthStateListener
            val user = authStateListener.currentUser

            when {
                user == null -> {
                    _authState.value = AuthState.Unauthenticated
                }
                user.isAnonymous -> {
                    _authState.value = AuthState.AuthAsGuest(user.uid)
                }
                else -> {
                    if (_authState.value is AuthState.Registering) return@addAuthStateListener
                    if (_authState.value is AuthState.Authenticated && _authState.value.userId == user.uid) return@addAuthStateListener

                    repositoryScope.launch {
                        val result = userRepository.getUserById(user.uid)
                        if (result.isFailure) {
                            val errorCode = (result.exceptionOrNull() as? CustomException)?.cod
                            if (errorCode == "USER_NOT_FOUND") {
                                cleanupIncompleteUser()
                            } else {
                                _authState.value = AuthState.Authenticated(user.uid)
                            }
                        } else {
                            _authState.value = AuthState.Authenticated(user.uid)
                        }
                    }
                }
            }
        }
    }

    override suspend fun signIn(context: Context): Result<Unit> {
        return try {
            isPerformingSignIn = true // Blocco il listener
            Log.d("AuthRepository", "Starting Google Sign In...")
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId("8951209145-l96gh4umrk4nhoqse7vqjvc2e0rbs4in.apps.googleusercontent.com")
                .build()

            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()

            val result = credentialManager.getCredential(context, request)
            val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(result.credential.data)
            val firebaseCredential =
                GoogleAuthProvider.getCredential(googleIdTokenCredential.idToken, null)

            val authResult = auth.signInWithCredential(firebaseCredential).await()
            val firebaseUser = authResult.user

            if (firebaseUser != null) {
                val existingUser = userRepository.getUserById(firebaseUser.uid)
                if (existingUser.isFailure) {
                    _authState.value = AuthState.Registering(firebaseUser.uid)
                } else {
                    _authState.value = AuthState.Authenticated(firebaseUser.uid)
                }

            }
            Result.success(Unit)
        } catch (e: GetCredentialCancellationException) {
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(CustomException("Something went wrong signing in, please try again"))
        } finally {
            isPerformingSignIn = false
        }
    }

    override suspend fun signInWithEmail(email: String, password: String): Result<Unit> {
        return try {
            isPerformingSignIn = true
            val authResult = auth.signInWithEmailAndPassword(email, password).await()
            val firebaseUser = authResult.user

            if (firebaseUser != null) {
                val existingUser = userRepository.getUserById(firebaseUser.uid)
                if (existingUser.isFailure) {
                    _authState.value = AuthState.Registering(firebaseUser.uid)
                } else {
                    _authState.value = AuthState.Authenticated(firebaseUser.uid)
                }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            val message = when (e) {
                is FirebaseAuthInvalidCredentialsException -> "Seems like your email or password is incorrect, check them and please try again"
                else -> "Something went wrong signing in, please try again"
            }
            Result.failure(CustomException(message))
        } finally {
            isPerformingSignIn = false
        }
    }

    override suspend fun signUpWithEmail(email: String, password: String): Result<Unit> {
        return try {
            isPerformingSignIn = true
            val authResult = auth.createUserWithEmailAndPassword(email, password).await()
            val firebaseUser = authResult.user

            if (firebaseUser != null) {
                _authState.value = AuthState.Registering(firebaseUser.uid)
            }
            Result.success(Unit)
        } catch (e: Exception) {
            val message = when (e) {
                is FirebaseAuthWeakPasswordException -> "The password is too weak, please use a stronger one"
                is FirebaseAuthInvalidCredentialsException -> "The email address is badly formatted"
                is FirebaseAuthUserCollisionException -> "The email address is already in use by another account"
                else -> "Something went wrong signing up, please try again"
            }
            Result.failure(CustomException(message))
        } finally {
            isPerformingSignIn = false
        }
    }

    override suspend fun signInAnonymous(): Result<Unit> {
        return try {
            auth.signInAnonymously().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(CustomException("Something went wrong signing in, please try again"))
        }
    }

    override suspend fun sendPasswordResetEmail(email: String): Result<Unit> {
        return try {
            auth.sendPasswordResetEmail(email).await()
            Result.success(Unit)
        } catch (e: Exception) {
            val message = when (e) {
                is FirebaseAuthInvalidCredentialsException -> "Seems like your email is incorrect, check it and please try again"
                else -> "Impossible to send reset password email at the moment, please try again in a few moments"
            }
            Result.failure(CustomException(message))
        }
    }

    override val isLoggedIn: Boolean
        get() = _authState.value is AuthState.Authenticated

    override val canChangePassword: Boolean
        get() {
            val user = auth.currentUser ?: return false
            return user.providerData.any { it.providerId == EmailAuthProvider.PROVIDER_ID }
        }

    override suspend fun logOut() {
        auth.signOut()
        _authState.value = AuthState.Unauthenticated
    }

    override suspend fun cleanupIncompleteUser() {
        try {
            val user = auth.currentUser
            if (user != null && !user.isAnonymous) {
                user.delete().await()
            }
        } catch (e: Exception) {
            Log.e("AuthRepository", "Failed to delete incomplete user", e)
        } finally {
            logOut()
        }
    }

    override fun completeRegistration(userId: String) {
        _authState.value = AuthState.Authenticated(userId)
    }

    override suspend fun changePassword(oldPassword: String, newPassword: String): Result<Unit> {
        if (!canChangePassword) {
            return Result.failure(CustomException("You are logged with a third part account, password change is not available for your account type."))
        }
        return try {
            val user = auth.currentUser ?: throw CustomException("User not logged in")
            val email = user.email ?: throw CustomException("User email not found")

            val credential = EmailAuthProvider.getCredential(email, oldPassword)
            user.reauthenticate(credential).await()

            user.updatePassword(newPassword).await()

            Result.success(Unit)
        } catch (e: Exception) {
            val message = when (e) {
                is FirebaseAuthWeakPasswordException -> "The new password is too weak, please use a stronger one"
                is FirebaseAuthInvalidCredentialsException -> "The old password you entered is incorrect"
                else -> "Failed to change password: ${e.message}"
            }
            Result.failure(CustomException(message))
        }
    }
}
