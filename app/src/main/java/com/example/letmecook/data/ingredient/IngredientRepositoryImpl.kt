package com.example.letmecook.data.ingredient

import com.example.letmecook.domain.IngredientRepository
import io.paperdb.Paper
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class IngredientRepositoryImpl : IngredientRepository {

    private val ingredientBook = Paper.book("ingredients")

    private val _ingredients = MutableStateFlow(loadIngredientsFromDb())
    val ingredients = _ingredients.asStateFlow()


    private fun loadIngredientsFromDb(): List<Ingredient> {
        val keys = ingredientBook.allKeys
        return keys.mapNotNull { key -> ingredientBook.read<Ingredient>(key) }
    }
    override fun getAllIngredients(): Flow<List<Ingredient>> {
        return ingredients
    }
}