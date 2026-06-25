package com.example.letmecook.data.preferenceOptions

data class Type(
    val id: String = "",
    val name: String = "",
) : Comparable<Type> {
    override fun compareTo(other: Type): Int {
        return this.id.compareTo(other.id, ignoreCase = true)
    }
}