package com.example.letmecook.data.user

import com.example.letmecook.SessionManager
import com.example.letmecook.domain.UserRepository
import io.paperdb.Paper
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.update

class UserRepositoryImpl : UserRepository {
    private val userBook = Paper.book("users")

    private val currentUser = MutableStateFlow<User?>(null)

    fun loadCurrentUser(userId: String?) {
        if (userId != null && userId == SessionManager.currentUserId) {
            currentUser.update { getUserById(userId) }
        }
    }

    override fun getUserFlow(userId: String?): Flow<User?> {
        return if (userId != null && userId == SessionManager.currentUserId) {
            if (currentUser.value == null) {
                loadCurrentUser(userId)
            }
            currentUser.asStateFlow()
        } else {
            flow { emit(getUserById(userId)) }
        }
    }

    override fun getUserById(userId: String?): User? {
        return if (userId != null) {
            userBook.read(userId)
        } else {
            null
        }
    }

    override fun updateUser(user: User) {
        userBook.write(user.id, user)

        if (user.id == SessionManager.currentUserId) {
            currentUser.update { user }
        }
    }
}
