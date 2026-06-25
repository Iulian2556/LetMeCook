package com.example.letmecook.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.letmecook.LetMeCookApplication
import com.example.letmecook.data.AppState
import com.example.letmecook.data.auth.AuthState
import com.example.letmecook.domain.AuthRepository
import com.example.letmecook.utilities.UiEvent
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class LoadingType { NONE, EMAIL_LOGIN, EMAIL_SIGNUP, GOOGLE, GUEST, RESET, CHANGE_PASSWORD }

class AuthVM(private val authRepository: AuthRepository) : ViewModel() {

    private val _loginEmail = MutableStateFlow("")
    val loginEmail: StateFlow<String> = _loginEmail.asStateFlow()

    private val _loginPassword = MutableStateFlow("")
    val loginPassword: StateFlow<String> = _loginPassword.asStateFlow()

    private val _signupEmail = MutableStateFlow("")
    val signupEmail: StateFlow<String> = _signupEmail.asStateFlow()

    private val _signupPassword = MutableStateFlow("")
    val signupPassword: StateFlow<String> = _signupPassword.asStateFlow()

    private val _signupRepeatPassword = MutableStateFlow("")
    val signupRepeatPassword: StateFlow<String> =
        _signupRepeatPassword.asStateFlow()

    private val _resetPasswordEmail = MutableStateFlow("")
    val resetPasswordEmail: StateFlow<String> =
        _resetPasswordEmail.asStateFlow()

    private val _oldPassword = MutableStateFlow("")
    val oldPassword: StateFlow<String> = _oldPassword.asStateFlow()

    private val _newPassword = MutableStateFlow("")
    val newPassword: StateFlow<String> = _newPassword.asStateFlow()

    private val _repeatNewPassword = MutableStateFlow("")
    val repeatNewPassword: StateFlow<String> =
        _repeatNewPassword.asStateFlow()

    private val _uiState = MutableStateFlow<AppState>(AppState.Success)
    val uiState: StateFlow<AppState> = _uiState.asStateFlow()

    private val _loadingType = MutableStateFlow(LoadingType.NONE)
    val loadingType: StateFlow<LoadingType> = _loadingType.asStateFlow()

    val authState: StateFlow<AuthState> = authRepository.authState

    private val _uiEvents = MutableSharedFlow<UiEvent>()
    val uiEvents: SharedFlow<UiEvent> = _uiEvents.asSharedFlow()

    fun setLoginEmail(value: String) {
        _loginEmail.value = value
    }

    fun setLoginPassword(value: String) {
        _loginPassword.value = value
    }

    fun setSignupEmail(value: String) {
        _signupEmail.value = value
    }

    fun setSignupPassword(value: String) {
        _signupPassword.value = value
    }

    fun setSignupRepeatPassword(value: String) {
        _signupRepeatPassword.value = value
    }

    fun setResetPasswordEmail(value: String) {
        _resetPasswordEmail.value = value
    }

    fun setOldPassword(value: String) {
        _oldPassword.value = value
    }

    fun setNewPassword(value: String) {
        _newPassword.value = value
    }

    fun setRepeatNewPassword(value: String) {
        _repeatNewPassword.value = value
    }

    fun signIn(context: Context) {
        viewModelScope.launch {
            _uiState.value = AppState.Loading
            _loadingType.value = LoadingType.GOOGLE
            val result = authRepository.signIn(context)
            _loadingType.value = LoadingType.NONE
            if (result.isSuccess) {
                _uiState.value = AppState.Success
            } else {
                _uiState.value = AppState.Success
                _uiEvents.emit(UiEvent.ShowSnackbarError(result.exceptionOrNull()?.message ?: "Unknown error"))
            }
        }
    }

    fun signInWithEmail(email: String, password: String) {
        viewModelScope.launch {
            _uiState.value = AppState.Loading
            _loadingType.value = LoadingType.EMAIL_LOGIN
            val result = authRepository.signInWithEmail(email, password)
            _loadingType.value = LoadingType.NONE
            if (result.isSuccess) {
                clearLoginFields()
                _uiState.value = AppState.Success
            } else {
                _uiState.value = AppState.Success
                _uiEvents.emit(UiEvent.ShowSnackbarError(result.exceptionOrNull()?.message ?: "Unknown error"))
            }
        }
    }

    fun signUpWithEmail(email: String, password: String) {
        viewModelScope.launch {
            _uiState.value = AppState.Loading
            _loadingType.value = LoadingType.EMAIL_SIGNUP
            val result = authRepository.signUpWithEmail(email, password)
            _loadingType.value = LoadingType.NONE
            if (result.isSuccess) {
                clearSignupFields()
                _uiState.value = AppState.Success
            } else {
                _uiState.value = AppState.Success
                _uiEvents.emit(UiEvent.ShowSnackbarError(result.exceptionOrNull()?.message ?: "Unknown error"))
            }
        }
    }

    fun signInAnonymous() {
        viewModelScope.launch {
            _uiState.value = AppState.Loading
            _loadingType.value = LoadingType.GUEST
            val result = authRepository.signInAnonymous()
            _loadingType.value = LoadingType.NONE
            if (result.isSuccess) {
                _uiState.value = AppState.Success
            } else {
                _uiState.value = AppState.Success
                _uiEvents.emit(UiEvent.ShowSnackbarError(result.exceptionOrNull()?.message ?: "Unknown error"))
            }
        }
    }

    fun sendPasswordResetEmail(email: String) {
        viewModelScope.launch {
            _uiState.value = AppState.Loading
            _loadingType.value = LoadingType.RESET
            val result = authRepository.sendPasswordResetEmail(email)
            _loadingType.value = LoadingType.NONE
            if (result.isSuccess) {
                clearResetPasswordFields()
                _uiState.value = AppState.Success
                _uiEvents.emit(UiEvent.ShowSnackbarSuccess("Your password reset email has been sent, please check your inbox"))
            } else {
                _uiState.value = AppState.Success
                _uiEvents.emit(UiEvent.ShowSnackbarError(result.exceptionOrNull()?.message ?: "Unknown error"))
            }
        }
    }

    fun changePassword(oldPassword: String, newPassword: String) {
        viewModelScope.launch {
            _uiState.value = AppState.Loading
            _loadingType.value = LoadingType.CHANGE_PASSWORD
            val result = authRepository.changePassword(oldPassword, newPassword)
            _loadingType.value = LoadingType.NONE
            if (result.isSuccess) {
                clearChangePasswordFields()
                _uiState.value = AppState.Success
                _uiEvents.emit(UiEvent.ShowSnackbarSuccess("Password changed successfully"))
            } else {
                _uiState.value = AppState.Success
                _uiEvents.emit(UiEvent.ShowSnackbarError(result.exceptionOrNull()?.message ?: "Unknown error"))
            }
        }
    }

    private fun clearLoginFields() {
        _loginEmail.value = ""
        _loginPassword.value = ""
    }

    private fun clearSignupFields() {
        _signupEmail.value = ""
        _signupPassword.value = ""
        _signupRepeatPassword.value = ""
    }

    private fun clearResetPasswordFields() {
        _resetPasswordEmail.value = ""
    }

    private fun clearChangePasswordFields() {
        _oldPassword.value = ""
        _newPassword.value = ""
        _repeatNewPassword.value = ""
    }

    fun resetState() {
        _uiState.value = AppState.Success
        _loadingType.value = LoadingType.NONE
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = (this[APPLICATION_KEY] as LetMeCookApplication)
                val authRepository = application.container.authRepository
                AuthVM(authRepository = authRepository)
            }
        }
    }
}
