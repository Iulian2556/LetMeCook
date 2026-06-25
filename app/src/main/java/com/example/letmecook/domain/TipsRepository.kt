package com.example.letmecook.domain

import com.example.letmecook.data.tip.Tip
import kotlinx.coroutines.flow.Flow

interface TipsRepository {
    fun getTipsByRecipeId(recipeId: String): Flow<Result<List<Tip>>>
    suspend fun addTip(tip: Tip): Result<Unit>
    suspend fun updateUserInfo(userId: String, nickname: String, firstName: String, lastName: String, profilePicUrl: String): Result<Unit>
}
