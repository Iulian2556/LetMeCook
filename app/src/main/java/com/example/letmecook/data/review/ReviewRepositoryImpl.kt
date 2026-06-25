package com.example.letmecook.data.review

import com.example.letmecook.domain.ReviewRepository
import io.paperdb.Paper
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map

class ReviewRepositoryImpl : ReviewRepository {

    private val reviewBook = Paper.book("reviews")

    private val _reviews = MutableStateFlow(loadReviewsFromDb())
    val reviews = _reviews.asStateFlow()

    private fun loadReviewsFromDb(): List<Review> {
        val keys = reviewBook.allKeys
        return keys.mapNotNull { key -> reviewBook.read<Review>(key) }
    }

    override fun getReviewsByRecipeId(recipeId: String): Flow<List<Review>> {
        return reviews.map { list ->
            list.filter { it.recipeId == recipeId }
        }
    }

    override suspend fun addReview(review: Review) {
        TODO("Not yet implemented")
    }
}