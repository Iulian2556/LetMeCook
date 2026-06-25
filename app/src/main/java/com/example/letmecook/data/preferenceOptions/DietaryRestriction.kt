package com.example.letmecook.data.preferenceOptions

data class DietaryRestriction(
    val id: String = "",
    val name: String = "",
) : Comparable<DietaryRestriction> {
    override fun compareTo(other: DietaryRestriction): Int {
        return this.id.compareTo(other.id, ignoreCase = true)
    }
}