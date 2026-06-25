package com.example.letmecook.domain

import com.example.letmecook.data.dietaryRestiction.DietaryRestriction
import kotlinx.coroutines.flow.Flow

interface DietaryRestrictionRepository {
    fun getAllDietaryRestrictions(): Flow<List<DietaryRestriction>>
}