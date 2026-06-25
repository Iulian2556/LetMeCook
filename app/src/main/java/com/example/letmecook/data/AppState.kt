package com.example.letmecook.data

sealed class AppState {
    data class Error(val message: String) : AppState()
    object Success : AppState()
    object Loading : AppState()
}
