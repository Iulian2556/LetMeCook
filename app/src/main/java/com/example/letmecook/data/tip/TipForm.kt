package com.example.letmecook.data.tip

data class TipForm(
    val content: String = "",
    val isVisible: Boolean = false,
    val isSubmitting: Boolean = false,
    val contentError: String? = null
){

}