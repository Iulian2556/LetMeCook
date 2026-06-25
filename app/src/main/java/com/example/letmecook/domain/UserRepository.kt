package com.example.letmecook.domain

import com.example.letmecook.data.user.User
import kotlinx.coroutines.flow.Flow

interface UserRepository {
    fun getUserFlow(userId: String): Flow<Result<User?>>

    suspend fun getUserById(userId: String): Result<User>

    suspend fun updateUser(user: User): Result<Unit>

    suspend fun setUserPic(userId: String, photoUrl: String): Result<String>

    suspend fun isNicknameAvailable(nickname: String): Result<Boolean>

    suspend fun setNickname(userId: String, oldNickname: String?, newNickname: String): Result<Unit>
}
