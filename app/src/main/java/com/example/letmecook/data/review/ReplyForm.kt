package com.example.letmecook.data.review

data class ReplyForm(
    val comment: String = "",
    val isVisible: Boolean = false,
    val isSubmitting: Boolean = false,
    val commentError: String? = null,
    val reviewId: String? = null
)
