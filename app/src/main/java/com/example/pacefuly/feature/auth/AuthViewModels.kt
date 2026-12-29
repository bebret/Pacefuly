package com.example.pacefuly.feature.auth

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val isSubmitting: Boolean = false,
) {
    val canSubmit: Boolean
        get() = email.contains("@") && password.length >= 8 && !isSubmitting
}

sealed interface LoginEvent {
    data class EmailChanged(val value: String) : LoginEvent
    data class PasswordChanged(val value: String) : LoginEvent
    data object Submit : LoginEvent
    data object ForgotPassword : LoginEvent
    data object GoogleSignIn : LoginEvent
    data object AppleSignIn : LoginEvent
}

class LoginViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onEvent(event: LoginEvent) {
        when (event) {
            is LoginEvent.EmailChanged ->
                _uiState.update { it.copy(email = event.value.trim()) }

            is LoginEvent.PasswordChanged ->
                _uiState.update { it.copy(password = event.value) }

            LoginEvent.Submit ->
                _uiState.update { it.copy(isSubmitting = it.canSubmit) }

            LoginEvent.ForgotPassword,
            LoginEvent.GoogleSignIn,
            LoginEvent.AppleSignIn -> Unit
        }
    }
}

data class RegisterUiState(
    val displayName: String = "",
    val email: String = "",
    val password: String = "",
    val sensoryFriendly: Boolean = true,
    val isSubmitting: Boolean = false,
) {
    val canSubmit: Boolean
        get() = displayName.isNotBlank() &&
            email.contains("@") &&
            password.length >= 8 &&
            !isSubmitting
}

sealed interface RegisterEvent {
    data class DisplayNameChanged(val value: String) : RegisterEvent
    data class EmailChanged(val value: String) : RegisterEvent
    data class PasswordChanged(val value: String) : RegisterEvent
    data class SensoryFriendlyChanged(val value: Boolean) : RegisterEvent
    data object Submit : RegisterEvent
}

class RegisterViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    fun onEvent(event: RegisterEvent) {
        when (event) {
            is RegisterEvent.DisplayNameChanged ->
                _uiState.update { it.copy(displayName = event.value) }

            is RegisterEvent.EmailChanged ->
                _uiState.update { it.copy(email = event.value.trim()) }

            is RegisterEvent.PasswordChanged ->
                _uiState.update { it.copy(password = event.value) }

            is RegisterEvent.SensoryFriendlyChanged ->
                _uiState.update { it.copy(sensoryFriendly = event.value) }

            RegisterEvent.Submit ->
                _uiState.update { it.copy(isSubmitting = it.canSubmit) }
        }
    }
}
