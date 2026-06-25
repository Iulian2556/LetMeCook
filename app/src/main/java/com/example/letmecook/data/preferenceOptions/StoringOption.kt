package com.example.letmecook.data.preferenceOptions

data class StoringOption (
    val id: String = "",
    val name: String = "",
) : Comparable<StoringOption> {
    override fun compareTo(other: StoringOption): Int {
        return this.id.compareTo(other.id, ignoreCase = true)
    }
}
