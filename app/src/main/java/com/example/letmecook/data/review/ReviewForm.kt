package com.example.letmecook.data.review

import android.net.Uri

data class ReviewForm(
    val rating: Int = 0,
    val comment: String = "",
    val imageUrl: Uri? = null,
    val isVisible: Boolean = false,
    val isSubmitting: Boolean = false,
    val ratingError: String? = null,
    val commentError: String? = null
) {

}