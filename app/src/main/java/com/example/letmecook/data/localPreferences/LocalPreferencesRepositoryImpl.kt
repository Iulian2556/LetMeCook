package com.example.letmecook.data.localPreferences

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import com.example.letmecook.domain.LocalPreferencesRepository

class LocalPreferencesRepositoryImpl(context: Context) : LocalPreferencesRepository {
    private val sharedPreferences: SharedPreferences =
        context.getSharedPreferences("letmecook_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val LAST_NOTIFICATIONS_CHECK = "last_notifications_check"
    }

    override fun getLastNotificationsCheck(): Long {
        return sharedPreferences.getLong(LAST_NOTIFICATIONS_CHECK, 0L)
    }

    override fun setLastNotificationsCheck(timestamp: Long) {
        sharedPreferences.edit { putLong(LAST_NOTIFICATIONS_CHECK, timestamp) }
    }
}