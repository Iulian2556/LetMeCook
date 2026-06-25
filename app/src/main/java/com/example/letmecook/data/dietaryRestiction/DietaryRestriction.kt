package com.example.letmecook.data.dietaryRestiction

import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
data class DietaryRestriction(
    val id: String = Uuid.random().toString(),
    val name: String = "",
)
