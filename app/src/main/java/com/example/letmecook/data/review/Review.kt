package com.example.letmecook.data.review

import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
data class Review(
    val id: String = Uuid.random().toString(),
    val recipeId: String = "",
    val userId: String = "",
    val userName: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val userAvatar: String = "",
    val rating: Int = 0,
    val comment: String = "",
    val imageUrl: String = "",
    val createdAt: Long = 0L,
    val replies: List<Review> = emptyList()
)