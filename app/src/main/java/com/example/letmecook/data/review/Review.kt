package com.example.letmecook.data.review

import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.Exclude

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
    
    @get:Exclude
    val replies: List<Reply> = emptyList()
)