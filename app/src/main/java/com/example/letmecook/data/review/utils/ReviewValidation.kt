package com.example.letmecook.data.review.utils

data class ReviewValidation(
    val ratingError: String? = null,
    val commentError: String? = null
) {
    val isValid: Boolean
        get() = ratingError == null && commentError == null
}