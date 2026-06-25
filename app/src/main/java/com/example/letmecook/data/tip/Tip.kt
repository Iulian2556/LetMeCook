package com.example.letmecook.data.tip

import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
data class Tip(
    val id: String = Uuid.random().toString(),
    val recipeId: String = "",
    val userId: String = "",
    val userName: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val userAvatar: String = "",
    val content: String = "",
    val createdAt: Long = 0L
)