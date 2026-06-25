package com.example.letmecook.domain

import android.content.Context
import com.example.letmecook.data.auth.AuthState
import com.example.letmecook.data.user.User
import kotlinx.coroutines.flow.StateFlow

interface AuthRepository {
    val currentUserId: String?
    val currentUserFirebaseData: User?
    val authState: StateFlow<AuthState>
    suspend fun signIn(context: Context): Result<Unit>
    suspend fun signInWithEmail(email: String, password: String): Result<Unit>
    suspend fun signUpWithEmail(email: String, password: String): Result<Unit>
    suspend fun signInAnonymous(): Result<Unit>
    suspend fun sendPasswordResetEmail(email: String): Result<Unit>
    val isLoggedIn: Boolean
    val canChangePassword: Boolean
    suspend fun logOut()

    suspend fun cleanupIncompleteUser()

    fun completeRegistration(userId: String)
    suspend fun changePassword(oldPassword: String, newPassword: String): Result<Unit>
}