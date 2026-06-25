package com.example.letmecook.domain

import com.example.letmecook.data.ingredient.Ingredient
import kotlinx.coroutines.flow.Flow

interface IngredientRepository {
    fun getAllIngredients(): Flow<List<Ingredient>>
}