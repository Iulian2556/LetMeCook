package com.example.letmecook.data.notification

import com.google.firebase.firestore.DocumentId

data class Notification(
    @DocumentId
    val id: String = "",
    val author: NotificationAuthor? = null,
    val recipeId: String = "",
    val userId: String = "",
    val type: Int = -1,
    val timestamp: Long = 0L,
) {
    val message: String
        get() {
            return when (type) {
                0 -> "${author?.firstName} ${author?.lastName} created a new recipe starting from one of yours"
                1 -> "${author?.firstName} ${author?.lastName} left a review on your recipe"
                2 -> "${author?.firstName} ${author?.lastName} left a tip on your recipe"
                3 -> "${author?.firstName} ${author?.lastName} added your recipe to their favorites"
                4 -> "${author?.firstName} ${author?.lastName} posted a new recipe that you could like"
                5 -> "${author?.firstName} ${author?.lastName} replied to your review"
                else -> ""
            }
        }
}
