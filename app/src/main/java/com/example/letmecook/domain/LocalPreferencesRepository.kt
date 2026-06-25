package com.example.letmecook.domain

interface LocalPreferencesRepository {
    fun getLastNotificationsCheck(): Long
    fun setLastNotificationsCheck(timestamp: Long)
}
