package com.example.letmecook.domain

import com.example.letmecook.data.notification.Notification
import com.example.letmecook.data.notification.NotificationAuthor
import com.example.letmecook.data.recipe.Recipe
import com.example.letmecook.data.review.Reply
import com.example.letmecook.data.review.Review
import com.example.letmecook.data.tip.Tip
import kotlinx.coroutines.flow.Flow

interface NotificationRepository {
    fun getNotifications(userId: String): Flow<Result<List<Notification>>>
    suspend fun addNotification(notification: Notification): Result<Unit>
    suspend fun addDuplicateNotification(recipe: Recipe): Result<Unit>
    suspend fun addReviewNotification(review: Review, toUserId: String): Result<Unit>
    suspend fun addReplyNotification(reply: Reply, recipeId: String, toUserId: String): Result<Unit>
    suspend fun addTipNotification(tip: Tip, toUserId: String): Result<Unit>
    suspend fun addRecipeToFavoritesNotification(
        recipe: Recipe,
        notificationAuthor: NotificationAuthor
    ): Result<Unit>

    suspend fun notifyMatchingPreferences(recipe: Recipe): Result<Unit>
    suspend fun updateUserInfo(
        userId: String,
        nickname: String,
        firstName: String,
        lastName: String,
        profilePicUrl: String
    ): Result<Unit>
}
