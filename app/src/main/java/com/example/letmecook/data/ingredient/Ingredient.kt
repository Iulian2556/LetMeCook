package com.example.letmecook.data.ingredient

import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
data class Ingredient(
    val id: String = Uuid.Companion.random().toString(),
    val name: String = "",
    val quantityPerPersonUnit: Double = 0.0,
    val liquid: Boolean = false,
    val unit: String = ""
)