package com.example.letmecook.data.dietaryRestiction

import com.example.letmecook.domain.DietaryRestrictionRepository
import io.paperdb.Paper
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class DietaryRestrictionRepositoryImpl : DietaryRestrictionRepository {

    private val dietaryRestrictionBook = Paper.book("dietaryRestrictions")

    private val _dietaryRestrictions = MutableStateFlow(loadDietaryRestrictionsFromDb())
    val dietaryRestrictions = _dietaryRestrictions.asStateFlow()


    private fun loadDietaryRestrictionsFromDb(): List<DietaryRestriction> {
        val keys = dietaryRestrictionBook.allKeys
        return keys.mapNotNull { key -> dietaryRestrictionBook.read<DietaryRestriction>(key) }
    }
    override fun getAllDietaryRestrictions(): Flow<List<DietaryRestriction>> {
        return dietaryRestrictions
    }
}