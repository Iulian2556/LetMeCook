package com.example.letmecook.domain

import com.example.letmecook.data.type.Type
import kotlinx.coroutines.flow.Flow

interface TypeRepository {
    fun getAllTypes(): Flow<List<Type>>
}