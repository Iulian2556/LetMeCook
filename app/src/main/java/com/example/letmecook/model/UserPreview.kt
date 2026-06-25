package com.example.letmecook.model

import androidx.annotation.DrawableRes

data class UserPreview (
    val id: Int,
    val fullname: String,
    @DrawableRes val imageRes: Int
)