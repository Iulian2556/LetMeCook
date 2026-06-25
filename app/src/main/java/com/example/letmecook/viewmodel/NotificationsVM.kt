package com.example.letmecook.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.letmecook.LetMeCookApplication
import com.example.letmecook.data.notification.Notification
import com.example.letmecook.data.notification.NotificationAuthor
import com.example.letmecook.domain.AuthRepository
import com.example.letmecook.domain.LocalPreferencesRepository
import com.example.letmecook.domain.NotificationRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class NotificationsVM(
    private val notificationRepository: NotificationRepository,
    private val authRepository: AuthRepository,
    private val localPreferencesRepository: LocalPreferencesRepository
) : ViewModel() {

    private val _lastCheckTimestamp = MutableStateFlow(localPreferencesRepository.getLastNotificationsCheck())
    private val _readNotificationIds = MutableStateFlow<Set<String>>(emptySet())

    private val _newNotificationPopup = MutableStateFlow<Notification?>(null)
    val newNotificationPopup: StateFlow<Notification?> = _newNotificationPopup

    @OptIn(ExperimentalCoroutinesApi::class)
    val notifications: StateFlow<List<Notification>> = authRepository.authState
        .flatMapLatest { authState ->
            val userId = authState.userId
            if (userId != null) {
                notificationRepository.getNotifications(userId)
                    .map { result -> 
                        val list = result.getOrDefault(emptyList())
                            .sortedByDescending { it.timestamp }

                        val latest = list.firstOrNull()
                        if (latest != null && latest.timestamp > _lastCheckTimestamp.value && latest.id !in _readNotificationIds.value) {
                             _newNotificationPopup.value = latest
                        }
                        
                        list
                    }
            } else {
                flowOf(emptyList())
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val unreadCount: StateFlow<Int> = combine(notifications, _lastCheckTimestamp, _readNotificationIds) { notificationsList, lastCheck, readIds ->
        notificationsList.count { it.timestamp > lastCheck && it.id !in readIds }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0
    )

    fun dismissPopup() {
        _newNotificationPopup.value = null
    }

    fun markNotificationAsRead(notification: Notification) {
        _readNotificationIds.value += notification.id
        _newNotificationPopup.value = null
    }

    fun updateLastCheck() {
        val now = System.currentTimeMillis()
        localPreferencesRepository.setLastNotificationsCheck(now)
        _lastCheckTimestamp.value = now
        _readNotificationIds.value = emptySet()
        _newNotificationPopup.value = null
    }

    fun sendTestNotification() {
        viewModelScope.launch {
            val userId = authRepository.currentUserId ?: return@launch
            val testNotification = Notification(
                author = NotificationAuthor(
                    userId = "D3hy3EY4GLML3TlDSI2kSIbrBKx2",
                    firstName = "Ivan",
                    lastName = "Guariento"
                ),
                recipeId = "lLaFfABa1HoGXAG8y91r",
                userId = userId,
                type = 0,
                timestamp = System.currentTimeMillis(),
            )
            notificationRepository.addNotification(testNotification)
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = (this[APPLICATION_KEY] as LetMeCookApplication)
                NotificationsVM(
                    notificationRepository = application.container.notificationRepository,
                    authRepository = application.container.authRepository,
                    localPreferencesRepository = application.container.localPreferencesRepository
                )
            }
        }
    }
}
