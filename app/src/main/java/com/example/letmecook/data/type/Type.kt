package com.example.letmecook.data.type

import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
data class Type(
    val id: String = Uuid.random().toString(),
    val name: String = "",
)
