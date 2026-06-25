package com.example.letmecook.data.preferenceOptions

data class Ingredient(
    val id: String = "",
    val name: String = "",
    val quantityPerPersonUnit: Double = 0.0,
    val liquid: Boolean = false,
    val unit: String = ""
) : Comparable<Ingredient> {
    override fun compareTo(other: Ingredient): Int {
        return this.id.compareTo(other.id, ignoreCase = true)
    }
}
