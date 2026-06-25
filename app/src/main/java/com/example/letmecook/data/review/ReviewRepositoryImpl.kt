package com.example.letmecook.data.review

import com.example.letmecook.data.CustomException
import com.example.letmecook.domain.Collections
import com.example.letmecook.domain.ReviewRepository
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class ReviewRepositoryImpl(
    private val firestore: FirebaseFirestore,
    private val firebaseStorage: FirebaseStorage
) : ReviewRepository {

    private val reviewCollection = firestore.collection(Collections.REVIEWS)

    override fun getReviewsByRecipeId(recipeId: String): Flow<Result<List<Review>>> {
        return reviewCollection
            .whereEqualTo("recipeId", recipeId)
            .snapshots()
            .map { snapshot ->
                Result.success(snapshot.toObjects(Review::class.java))
            }
            .catch { e ->
                emit(Result.failure(CustomException("At the moment is not possible to load the reviews")))
            }
    }

    override suspend fun addReview(review: Review): Result<Unit> {
        return try {
            reviewCollection.document(review.id).set(review).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(CustomException("Something went wrong adding the review, please try again"))
        }
    }

    override suspend fun addReply(parentReviewId: String, reply: Reply): Result<Unit> {
        return try {
            reviewCollection.document(parentReviewId)
                .collection("replies")
                .document(reply.id)
                .set(reply)
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(CustomException("Failed to add reply", e))
        }
    }

    override fun getRepliesByReviewId(reviewId: String): Flow<Result<List<Reply>>> {
        return reviewCollection.document(reviewId)
            .collection("replies")
            .snapshots()
            .map { snapshot ->
                Result.success(snapshot.toObjects(Reply::class.java))
            }
            .catch { e ->
                emit(Result.failure(CustomException("Failed to load replies")))
            }
    }

    override fun getReviewsByUserId(userId: String): Flow<Result<List<Review>>> {
        return reviewCollection
            .whereEqualTo("userId", userId)
            .snapshots()
            .map { snapshot ->
                Result.success(snapshot.toObjects(Review::class.java))
            }
            .catch { e ->
                emit(Result.failure(CustomException("At the moment is not possible to load your reviews, please try again later")))
            }
    }

    override suspend fun uploadReviewImage(reviewId: String, imageUri: String): Result<String> {
        return try {
            if (imageUri.isBlank()) return Result.success("")
            if (imageUri.startsWith("http")) return Result.success(imageUri)

            val timestamp = System.currentTimeMillis()
            val storageRef = firebaseStorage.reference.child("reviews/${reviewId}/image_${timestamp}.jpg")
            val uri = android.net.Uri.parse(imageUri)
            storageRef.putFile(uri).await()

            val downloadUrl = storageRef.downloadUrl.await().toString()
            Result.success(downloadUrl)
        } catch (e: Exception) {
            Result.failure(CustomException("Something went wrong uploading the review image", e))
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
            val userReviews = reviewCollection
                .whereEqualTo("userId", userId)
                .get()
                .await()

            val batch = firestore.batch()
            var hasUpdates = false

            for (doc in userReviews) {
                batch.update(
                    doc.reference,
                    mapOf(
                        "userName" to nickname,
                        "firstName" to firstName,
                        "lastName" to lastName,
                        "userAvatar" to profilePicUrl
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
                CustomException("Failed to propagate user info to reviews", e)
            )
        }
    }
}
