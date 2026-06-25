package com.example.letmecook.domain

import com.example.letmecook.data.review.Review
import kotlinx.coroutines.flow.Flow

interface ReviewRepository {
    fun getReviewsByRecipeId(recipeId: String): Flow<Result<List<Review>>>

    fun getReviewsByUserId(userId: String): Flow<Result<List<Review>>>
    suspend fun addReview(review: Review): Result<Unit>

    suspend fun uploadReviewImage(reviewId: String, imageUri: String): Result<String>

    suspend fun updateUserInfo(userId: String, nickname: String, firstName: String, lastName: String, profilePicUrl: String): Result<Unit>
}
