package com.example.letmecook.domain

import com.example.letmecook.data.tip.Tip
import kotlinx.coroutines.flow.Flow

interface TipsRepository {
    fun getTipsByRecipeId(recipeId: String): Flow<List<Tip>>
    suspend fun addTip(tip: Tip)
}
