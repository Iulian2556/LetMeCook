package com.example.letmecook.domain

import com.example.letmecook.data.review.Review
import kotlinx.coroutines.flow.Flow

interface ReviewRepository {
    fun getReviewsByRecipeId(recipeId: String): Flow<List<Review>>

    fun getReviewsByUserId(userId: String?): Flow<List<Review>>
    suspend fun addReview(review: Review)
}
