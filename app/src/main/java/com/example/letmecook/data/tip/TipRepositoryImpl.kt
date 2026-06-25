package com.example.letmecook.data.tip

import com.example.letmecook.data.CustomException
import com.example.letmecook.domain.Collections
import com.example.letmecook.domain.TipsRepository
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class TipRepositoryImpl(
    private val firestore: FirebaseFirestore
) : TipsRepository {

    private val tipCollection = firestore.collection(Collections.TIPS)

    override fun getTipsByRecipeId(recipeId: String): Flow<Result<List<Tip>>> {
        return tipCollection
            .whereEqualTo("recipeId", recipeId)
            .snapshots()
            .map { snapshot ->
                Result.success(snapshot.toObjects(Tip::class.java))
            }
            .catch { e ->
                emit(Result.failure(CustomException("At the moment is not possible to load the tips")))
            }
    }

    override suspend fun addTip(tip: Tip): Result<Unit> {
        return try {
            val document = if (tip.id.isEmpty()) {
                tipCollection.document()
            } else {
                tipCollection.document(tip.id)
            }
            val tipWithId = tip.copy(id = document.id)
            document.set(tipWithId).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(CustomException("Something went wrong adding the tip, please try again"))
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
            val userTips = tipCollection
                .whereEqualTo("userId", userId)
                .get()
                .await()

            val batch = firestore.batch()
            var hasUpdates = false

            for (doc in userTips) {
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
                CustomException("Failed to propagate user info to tips", e)
            )
        }
    }
}
