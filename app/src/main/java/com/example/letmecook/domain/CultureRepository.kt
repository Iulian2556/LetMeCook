package com.example.letmecook.domain

import com.example.letmecook.data.culture.Culture
import kotlinx.coroutines.flow.Flow

interface CultureRepository {
    fun getAllCultures(): Flow<List<Culture>>
}