package com.example.letmecook.data.review.utils

import com.example.letmecook.data.review.Review

fun validateReview(review: Review): ReviewValidation {
    var validation = ReviewValidation()

    val rating = review.rating
    val comment = review.comment

    if (rating !in 1..5) {
        validation = validation.copy(ratingError = "You should enter a rating between 1 and 5")
    }
    if (comment.length > 150) {
        validation = validation.copy(commentError = "Comment cannot be longer than 150 characters")
    }

    return validation
}
