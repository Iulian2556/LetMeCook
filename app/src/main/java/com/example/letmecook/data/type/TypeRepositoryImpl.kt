package com.example.letmecook.data.type

import com.example.letmecook.data.type.Type
import com.example.letmecook.domain.TypeRepository
import io.paperdb.Paper
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class TypeRepositoryImpl : TypeRepository {

    private val typeBook = Paper.book("types")

    private val _types = MutableStateFlow(loadTypesFromDb())
    val types = _types.asStateFlow()


    private fun loadTypesFromDb(): List<Type> {
        val keys = typeBook.allKeys
        return keys.mapNotNull { key -> typeBook.read<Type>(key) }
    }
    override fun getAllTypes(): Flow<List<Type>> {
        return types
    }
}