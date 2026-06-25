package com.example.letmecook.data.notification

import com.example.letmecook.data.CustomException
import com.example.letmecook.data.recipe.Recipe
import com.example.letmecook.data.review.Reply
import com.example.letmecook.data.review.Review
import com.example.letmecook.data.tip.Tip
import com.example.letmecook.data.user.User
import com.example.letmecook.domain.Collections
import com.example.letmecook.domain.NotificationRepository
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class NotificationRepositoryImpl(
    private val firestore: FirebaseFirestore
) : NotificationRepository {

    private val notificationCollection = firestore.collection(Collections.NOTIFICATIONS)

    override fun getNotifications(userId: String): Flow<Result<List<Notification>>> {
        return notificationCollection.whereEqualTo("userId", userId)
            .snapshots()
            .map { snapshot ->
                Result.success(snapshot.toObjects(Notification::class.java))
            }
            .catch { e ->
                emit(Result.failure(CustomException("Failed to load notifications", e)))
            }
    }

    override suspend fun addNotification(notification: Notification): Result<Unit> {
        return try {
            val docRef = notificationCollection.document()
            val finalNotification = notification.copy(id = docRef.id)
            docRef.set(finalNotification).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(CustomException("Failed to add notification", e))
        }
    }

    override suspend fun addDuplicateNotification(recipe: Recipe): Result<Unit> {
        if (recipe.author.userId == recipe.originalAuthor?.userId) {
            return Result.failure(CustomException("User is the same"))
        }
        return try {
            val docRef = notificationCollection.document()
            val notification = Notification(
                id = docRef.id,
                author = NotificationAuthor(
                    userId = recipe.author.userId,
                    firstName = recipe.author.firstName,
                    lastName = recipe.author.lastName,
                    profilePictureUrl = recipe.author.profilePicUrl
                ),
                recipeId = recipe.id,
                userId = recipe.originalAuthor?.userId ?: "",
                type = 0,
                timestamp = System.currentTimeMillis()
            )
            docRef.set(notification).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(CustomException("Something went wrong adding the notification", e))
        }
    }

    override suspend fun addReviewNotification(review: Review, toUserId: String): Result<Unit> {
        if (review.userId == toUserId) {
            return Result.failure(CustomException("User is the same"))
        }

        return try {
            val docRef = notificationCollection.document()
            val notification = Notification(
                id = docRef.id,
                author = NotificationAuthor(
                    userId = review.userId,
                    firstName = review.firstName,
                    lastName = review.lastName,
                    profilePictureUrl = review.userAvatar
                ),
                recipeId = review.recipeId,
                userId = toUserId,
                type = 1,
                timestamp = System.currentTimeMillis()
            )
            docRef.set(notification).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(CustomException("Something went wrong adding the notification", e))
        }
    }

    override suspend fun addReplyNotification(reply: Reply, recipeId: String, toUserId: String): Result<Unit> {
        if (reply.userId == toUserId) {
            return Result.failure(CustomException("User is the same"))
        }

        return try {
            val docRef = notificationCollection.document()
            val notification = Notification(
                id = docRef.id,
                author = NotificationAuthor(
                    userId = reply.userId,
                    firstName = reply.firstName,
                    lastName = reply.lastName,
                    profilePictureUrl = reply.userAvatar
                ),
                recipeId = recipeId,
                userId = toUserId,
                type = 5,
                timestamp = System.currentTimeMillis()
            )
            docRef.set(notification).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(CustomException("Something went wrong adding the notification", e))
        }
    }

    override suspend fun addTipNotification(tip: Tip, toUserId: String): Result<Unit> {
        if (tip.userId == toUserId) {
            return Result.failure(CustomException("User is the same"))
        }

        return try {
            val docRef = notificationCollection.document()
            val notification = Notification(
                id = docRef.id,
                author = NotificationAuthor(
                    userId = tip.userId,
                    firstName = tip.firstName,
                    lastName = tip.lastName,
                    profilePictureUrl = tip.userAvatar
                ),
                recipeId = tip.recipeId,
                userId = toUserId,
                type = 2,
                timestamp = System.currentTimeMillis()
            )
            docRef.set(notification).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(CustomException("Something went wrong adding the notification", e))
        }
    }

    override suspend fun addRecipeToFavoritesNotification(
        recipe: Recipe,
        notificationAuthor: NotificationAuthor
    ): Result<Unit> {
        if (notificationAuthor.userId == recipe.author.userId) {
            return Result.failure(CustomException("User is the same"))
        }

        return try {
            val docRef = notificationCollection.document()
            val notification = Notification(
                id = docRef.id,
                author = notificationAuthor,
                recipeId = recipe.id,
                userId = recipe.author.userId,
                type = 3,
                timestamp = System.currentTimeMillis()
            )
            docRef.set(notification).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(CustomException("Something went wrong adding the notification", e))
        }
    }

    override suspend fun notifyMatchingPreferences(recipe: Recipe): Result<Unit> {
        return try {
            val usersSnapshot = firestore.collection(Collections.USERS).get().await()
            val users = usersSnapshot.toObjects(User::class.java)

            for (user in users) {
                if (user.id == recipe.author.userId) continue

                val matchesType = user.types.any { it.id == recipe.type.id }
                val matchesCuisine = user.favoriteCuisine?.id == recipe.culture.id
                val matchesIngredients =
                    recipe.ingredients.any { ri -> user.favoriteIngredients.any { ui -> ui.id == ri.id } }

                val hasAllergy =
                    recipe.ingredients.any { ri -> user.allergies.any { ua -> ua.id == ri.id } }

                if (!hasAllergy && (matchesType || matchesCuisine || matchesIngredients)) {
                    val docRef = notificationCollection.document()
                    val notification = Notification(
                        id = docRef.id,
                        author = NotificationAuthor(
                            userId = recipe.author.userId,
                            firstName = recipe.author.firstName,
                            lastName = recipe.author.lastName,
                            profilePictureUrl = recipe.author.profilePicUrl
                        ),
                        recipeId = recipe.id,
                        userId = user.id,
                        type = 4,
                        timestamp = System.currentTimeMillis()
                    )
                    docRef.set(notification).await()
                }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(CustomException("Failed to notify users about matching recipe", e))
        }
    }

    override suspend fun updateUserInfo(
        userId: String,
        nickname: String,
        firstName: String,
        lastName: String,
        profilePicUrl: String
    ): Result<Unit> {
        return try {
            val userNotifications = notificationCollection
                .whereEqualTo("author.userId", userId)
                .get()
                .await()

            val batch = firestore.batch()
            var hasUpdates = false

            for (doc in userNotifications) {
                batch.update(
                    doc.reference,
                    mapOf(
                        "author.firstName" to firstName,
                        "author.lastName" to lastName,
                        "author.profilePictureUrl" to profilePicUrl
                    )
                )
                hasUpdates = true
            }

            if (hasUpdates) {
                batch.commit().await()
            }

            Result.success(Unit)

        } catch (e: Exception) {
            Result.failure(
                CustomException("Failed to propagate user info to notifications", e)
            )
        }
    }
}
