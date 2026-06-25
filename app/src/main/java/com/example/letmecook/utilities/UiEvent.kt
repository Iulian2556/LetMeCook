package com.example.letmecook.utilities

sealed class UiEvent {
    data class ShowSnackbarInfo(val message: String) : UiEvent()
    data class ShowSnackbarSuccess(val message: String) : UiEvent()
    data class ShowSnackbarWarning(val message: String) : UiEvent()
    data class ShowSnackbarError(val message: String) : UiEvent()
}