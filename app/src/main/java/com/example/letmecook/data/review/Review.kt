package com.example.letmecook.data.review

import com.google.firebase.firestore.DocumentId

data class Review(
    @DocumentId
    val id: String = "",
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