package com.example.letmecook.data.user

import com.example.letmecook.data.User
import com.example.letmecook.domain.UserRepository
import io.paperdb.Paper

class UserRepositoryImpl : UserRepository{
    private val userBook = Paper.book("users")

    override fun getUserById(userId: String): User? {
        return userBook.read(userId)
    }
}