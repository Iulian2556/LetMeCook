package com.example.letmecook.data.tip

import com.google.firebase.firestore.DocumentId

data class Tip(
    @DocumentId
    val id: String = "",
    val recipeId: String = "",
    val userId: String = "",
    val userName: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val userAvatar: String = "",
    val content: String = "",
    val createdAt: Long = 0L
)