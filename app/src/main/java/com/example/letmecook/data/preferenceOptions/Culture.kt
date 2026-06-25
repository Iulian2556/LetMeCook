package com.example.letmecook.data.preferenceOptions

data class Culture(
    val id: String = "",
    val name: String = "",
    val stickerUrl: String? = ""
) : Comparable<Culture> {
    override fun compareTo(other: Culture): Int {
        return this.id.compareTo(other.id, ignoreCase = true)
    }
}