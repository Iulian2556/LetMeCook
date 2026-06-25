package com.example.letmecook.data.tip.utils

data class TipValidation(
    val contentError: String? = null
) {
    val isValid: Boolean
        get() = contentError == null
}