package com.example.letmecook.domain

import com.example.letmecook.data.user.User
import kotlinx.coroutines.flow.Flow

interface UserRepository {
    fun getUserFlow(userId: String?): Flow<User?>

    fun getUserById(userId: String?): User?

    fun updateUser(user: User)
}