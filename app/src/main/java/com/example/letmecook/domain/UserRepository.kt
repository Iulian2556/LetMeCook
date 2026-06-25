package com.example.letmecook.domain

import com.example.letmecook.data.User

interface UserRepository {
    fun getUserById(userId: String): User?
}