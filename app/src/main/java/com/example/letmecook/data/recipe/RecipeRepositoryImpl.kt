package com.example.letmecook.data.recipe

import android.util.Log
import com.example.letmecook.data.CustomException
import com.example.letmecook.data.review.Review
import com.example.letmecook.data.tip.Tip
import com.example.letmecook.domain.Collections
import com.example.letmecook.domain.RecipeRepository
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import com.google.firebase.firestore.toObject
import com.google.firebase.storage.FirebaseStorage
import androidx.core.net.toUri

class RecipeRepositoryImpl(
    private val firestore: FirebaseFirestore,
    private val firebaseStorage: FirebaseStorage
) : RecipeRepository {

    private val recipeCollection = firestore.collection(Collections.RECIPES)

    override fun getRecipeFlow(recipeId: String): Flow<Result<Recipe?>> {
        return recipeCollection.document(recipeId)
            .snapshots()
            .map { snapshot ->
                if (snapshot.exists()) {
                    Result.success(snapshot.toObject(Recipe::class.java))
                } else {
                    Result.failure(CustomException("The recipe you are looking for seems not to exist, we are sorry"))
                }
            }
            .catch { e ->
                emit(Result.failure(CustomException("At the moment is not possible to load the recipe, please try again later", e)))
            }
    }

    override fun getAllRecipes(): Flow<Result<List<Recipe>>> {
        return recipeCollection.snapshots()
            .map { snapshot ->
                Result.success(snapshot.toObjects(Recipe::class.java))
            }
            .catch { e ->
                emit(Result.failure(CustomException("At the moment is not possible to load the recipes, please try again later")))
        }
    }

    override suspend fun getRecipeById(recipeId: String): Result<Recipe> {
        return try {
            val recipe = recipeCollection.document(recipeId).get().await().toObject(Recipe::class.java)

            if (recipe != null) {
                Result.success(recipe)
            } else {
                Result.failure(CustomException("The recipe you are looking for seems not to exist, we are sorry"))
            }
        } catch (e: Exception) {
            Result.failure(CustomException("At the moment is not possible to load the recipe, please try again later"))
        }
    }

    override fun getRecipesByOwner(ownerId: String?): Flow<Result<List<Recipe>>> {
        if (ownerId == null) return flowOf(Result.success(emptyList()))
        return recipeCollection.whereEqualTo("author.userId", ownerId)
            .snapshots()
            .map { Result.success(it.toObjects(Recipe::class.java))}
            .catch{ emit(Result.failure(CustomException("Failed to load owner's recipes"))) }
    }

    override suspend fun addRecipe(recipe: Recipe): Result<String> {
        try {
            val docRef = if (recipe.id.isEmpty()) recipeCollection.document() else recipeCollection.document(recipe.id)
            val finalRecipe = if (recipe.id.isEmpty()) recipe.copy(id = docRef.id) else recipe
            docRef.set(finalRecipe).await()
            return Result.success(finalRecipe.id)
        } catch (e: Exception) {
            return Result.failure(CustomException("Something went wrong adding the recipe, please try again"))
        }
    }

    override suspend fun updateRecipe(recipe: Recipe): Result<Unit> {
        try {
            recipeCollection.document(recipe.id).set(recipe).await()
            return Result.success(Unit)
        } catch (e: Exception) {
            return Result.failure(CustomException("Something went wrong updating the recipe, please try again"))
        }
    }

    override suspend fun deleteRecipe(recipeId: String): Result<Unit> {
        return try {
            val recipe = recipeCollection.document(recipeId).get().await().toObject(Recipe::class.java)

            val reviewsSnapshot = firestore.collection(Collections.REVIEWS)
                .whereEqualTo("recipeId", recipeId)
                .get()
                .await()
            val reviews = reviewsSnapshot.toObjects(Review::class.java)

            val tipsSnapshot = firestore.collection(Collections.TIPS)
                .whereEqualTo("recipeId", recipeId)
                .get()
                .await()

            recipe?.image?.let { imageUrl ->
                if (imageUrl.isNotBlank() && imageUrl.contains("firebasestorage.googleapis.com")) {
                    try {
                        firebaseStorage.getReferenceFromUrl(imageUrl).delete().await()
                    } catch (e: Exception) {
                        Log.e("RecipeRepository", "Failed to delete recipe image: $imageUrl", e)
                    }
                }
            }

            reviews.forEach { review ->
                if (review.imageUrl.isNotBlank() && review.imageUrl.contains("firebasestorage.googleapis.com")) {
                    try {
                        firebaseStorage.getReferenceFromUrl(review.imageUrl).delete().await()
                    } catch (e: Exception) {
                        Log.e("RecipeRepository", "Failed to delete review image: ${review.imageUrl}", e)
                    }
                }
            }

            val batch = firestore.batch()

            tipsSnapshot.documents.forEach { batch.delete(it.reference) }

            reviewsSnapshot.documents.forEach { batch.delete(it.reference) }

            batch.delete(recipeCollection.document(recipeId))

            batch.commit().await()

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(CustomException("Something went wrong deleting the recipe and its associated data", e))
        }
    }

    override suspend fun uploadRecipeImage(recipeId: String, imageUri: String): Result<String> {
        return try {
            if (imageUri.isBlank()) return Result.success("")
            if (imageUri.startsWith("http")) return Result.success(imageUri)

            val timestamp = System.currentTimeMillis()
            val storageRef = firebaseStorage.reference.child("recipes/${recipeId}/image_${timestamp}.jpg")
            val uri = imageUri.toUri()
            storageRef.putFile(uri).await()

            val downloadUrl = storageRef.downloadUrl.await().toString()
            Result.success(downloadUrl)
        } catch (e: Exception) {
            Result.failure(CustomException("Something went wrong uploading the recipe image", e))
        }
    }

    override suspend fun updateAuthorInfo(
        userId: String,
        firstName: String,
        lastName: String,
        profilePicUrl: String
    ): Result<Unit> {
        return try {
            val batch = firestore.batch()
            var hasUpdates = false

            val authoredRecipes = recipeCollection
                .whereEqualTo("author.userId", userId)
                .get()
                .await()

            for (doc in authoredRecipes) {
                batch.update(
                    doc.reference,
                    mapOf(
                        "author.firstName" to firstName,
                        "author.lastName" to lastName,
                        "author.profilePicUrl" to profilePicUrl
                    )
                )
                hasUpdates = true
            }

            val duplicatedRecipes = recipeCollection
                .whereEqualTo("originalAuthor.userId", userId)
                .get()
                .await()

            for (doc in duplicatedRecipes) {
                batch.update(
                    doc.reference,
                    mapOf(
                        "originalAuthor.firstName" to firstName,
                        "originalAuthor.lastName" to lastName,
                        "originalAuthor.profilePicUrl" to profilePicUrl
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
                CustomException("Failed to propagate author info to recipes", e)
            )
        }
    }

    override suspend fun updateEmbeddedUserInfo(userId: String, nickname: String, firstName: String, lastName: String, profilePicUrl: String): Result<Unit> {
        return try {
            val batch = firestore.batch()

            val userTips = firestore.collection(Collections.TIPS).whereEqualTo("userId", userId).get().await()
            val recipeIdsFromTips = userTips.mapNotNull { it.getString("recipeId") }

            val userReviews = firestore.collection(Collections.REVIEWS).whereEqualTo("userId", userId).get().await()
            val recipeIdsFromReviews = userReviews.mapNotNull { it.getString("recipeId") }

            val allAffectedRecipeIds = (recipeIdsFromTips + recipeIdsFromReviews).toSet()

            if (allAffectedRecipeIds.isEmpty()) return Result.success(Unit)

            var modified = false
            for (recipeId in allAffectedRecipeIds) {
                val recipeDoc = recipeCollection.document(recipeId).get().await()
                if (!recipeDoc.exists()) continue

                val recipe = recipeDoc.toObject(Recipe::class.java) ?: continue
                var recipeChanged = false

                val updatedTips = recipe.lastTips.map { tip ->
                    if (tip.userId == userId) {
                        recipeChanged = true
                        tip.copy(userName = nickname, firstName = firstName, lastName = lastName, userAvatar = profilePicUrl)
                    } else tip
                }

                val updatedReviews = recipe.lastReviews.map { review ->
                    if (review.userId == userId) {
                        recipeChanged = true
                        review.copy(userName = nickname, firstName = firstName, lastName = lastName, userAvatar = profilePicUrl)
                    } else review
                }

                if (recipeChanged) {
                    batch.update(recipeDoc.reference, "lastTips", updatedTips)
                    batch.update(recipeDoc.reference, "lastReviews", updatedReviews)
                    modified = true
                }
            }

            if (modified) batch.commit().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(CustomException("Failed to update embedded user info in recipes", e))
        }
    }

    override suspend fun updateRecipeTips(recipeId: String, tips: List<Tip>): Result<Unit> {
        return try {
            recipeCollection.document(recipeId).update("lastTips", tips).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(CustomException("Something went wrong updating the recipe tips", e))
        }
    }

    override suspend fun updateRecipeReviews(
        recipeId: String,
        reviews: List<Review>,
        numStars: Double,
        numReviews: Int
    ): Result<Unit> {
        return try {
            recipeCollection.document(recipeId).update(
                mapOf(
                    "lastReviews" to reviews,
                    "numStars" to numStars,
                    "numReviews" to numReviews
                )
            ).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(CustomException("Something went wrong updating the recipe reviews", e))
        }
    }
}
