package com.example.letmecook

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map

object SessionManager {
    // Iniziamo sempre come null (Guest)
    private val _currentUserId = MutableStateFlow<String?>(null)
    
    var currentUserId: String?
        get() = _currentUserId.value
        set(value) { 
            _currentUserId.value = value 
        }

    val currentUserIdFlow = _currentUserId.asStateFlow()
    val isGuestFlow = _currentUserId.map { it == null }

    fun setGuestMode(isGuest: Boolean) {
        if (isGuest) {
            currentUserId = null
        } else {
            // Se non siamo in guest mode, impostiamo l'utente di test "101"
            // In una app reale, questo verrebbe dal risultato del login
            if (currentUserId == null) {
                currentUserId = "101"
            }
        }
    }

    val isGuest: Boolean
        get() = currentUserId == null
}
