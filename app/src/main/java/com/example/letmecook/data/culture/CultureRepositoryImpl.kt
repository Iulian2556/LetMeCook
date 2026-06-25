package com.example.letmecook.data.culture

import com.example.letmecook.domain.CultureRepository
import io.paperdb.Paper
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class CultureRepositoryImpl : CultureRepository {

    private val culturesBook = Paper.book("cultures")

    private val _cultures = MutableStateFlow(loadCulturesFromDb())
    val cultures = _cultures.asStateFlow()


    private fun loadCulturesFromDb(): List<Culture> {
        val keys = culturesBook.allKeys
        return keys.mapNotNull { key -> culturesBook.read<Culture>(key) }
    }

    override fun getAllCultures(): Flow<List<Culture>> {
        return cultures
    }
}