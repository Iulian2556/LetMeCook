package com.example.letmecook.data.review

import com.google.firebase.firestore.DocumentId

data class Reply(
    @DocumentId
    val id: String = "",
    val reviewId: String = "",
    val userId: String = "",
    val userName: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val userAvatar: String = "",
    val comment: String = "",
    val createdAt: Long = 0L
)
