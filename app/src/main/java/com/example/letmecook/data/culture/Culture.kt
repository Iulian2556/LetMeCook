package com.example.letmecook.data.culture

import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
data class Culture(
    val id: String = Uuid.random().toString(),
    val name: String = "",
)
