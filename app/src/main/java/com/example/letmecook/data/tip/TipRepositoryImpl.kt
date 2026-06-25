package com.example.letmecook.data.tip

import com.example.letmecook.domain.TipsRepository
import io.paperdb.Paper
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
class TipRepositoryImpl : TipsRepository {

    private val tipBook = Paper.book("tips")

    private val _tip = MutableStateFlow(loadTipsFromDb())
    val tips = _tip.asStateFlow()

    private fun loadTipsFromDb(): List<Tip> {
        val keys = tipBook.allKeys
        return keys.mapNotNull { key -> tipBook.read<Tip>(key) }
    }

    override fun getTipsByRecipeId(recipeId: String): Flow<List<Tip>> {
        return tips.map { list ->
            list.filter { it.recipeId == recipeId }
        }
    }

    override suspend fun addTip(tip: Tip) {
        tipBook.write(tip.id, tip)
        _tip.update { currentList ->
            currentList + tip
        }
    }

}