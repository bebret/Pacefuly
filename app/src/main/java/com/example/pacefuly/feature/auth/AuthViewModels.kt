package com.example.pacefuly.feature.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pacefuly.feature.auth.data.AuthOutcome
import com.example.pacefuly.feature.auth.data.AuthRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val isSubmitting: Boolean = false,
    val error: String? = null,
    val info: String? = null,
    val signedInAs: String? = null,
    val showResetDialog: Boolean = false,
    val resetEmail: String = "",
    val resetPassword: String = "",
    val resetError: String? = null,
) {
    val canSubmit: Boolean
        get() = email.contains("@") && password.length >= 8 && !isSubmitting

    val canSubmitReset: Boolean
        get() = resetEmail.contains("@") && resetPassword.length >= 8 && !isSubmitting
}

sealed interface LoginEvent {
    data class EmailChanged(val value: String) : LoginEvent
    data class PasswordChanged(val value: String) : LoginEvent
    data object Submit : LoginEvent
    data object ForgotPassword : LoginEvent
    data class ResetEmailChanged(val value: String) : LoginEvent
    data class ResetPasswordChanged(val value: String) : LoginEvent
    data object SubmitReset : LoginEvent
    data object DismissReset : LoginEvent
}

class LoginViewModel(
    private val repository: AuthRepository = AuthRepository(),
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onEvent(event: LoginEvent) {
        when (event) {
            is LoginEvent.EmailChanged ->
                _uiState.update { it.copy(email = event.value.trim(), error = null) }

            is LoginEvent.PasswordChanged ->
                _uiState.update { it.copy(password = event.value, error = null) }

            LoginEvent.Submit -> submit()

            LoginEvent.ForgotPassword -> _uiState.update {
                it.copy(
                    showResetDialog = true,
                    resetEmail = it.email,
                    resetPassword = "",
                    resetError = null,
                )
            }

            is LoginEvent.ResetEmailChanged ->
                _uiState.update { it.copy(resetEmail = event.value.trim(), resetError = null) }

            is LoginEvent.ResetPasswordChanged ->
                _uiState.update { it.copy(resetPassword = event.value, resetError = null) }

            LoginEvent.SubmitReset -> submitReset()

            LoginEvent.DismissReset -> _uiState.update {
                it.copy(showResetDialog = false, resetPassword = "", resetError = null)
            }
        }
    }

    private fun submit() {
        val state = _uiState.value
        if (!state.canSubmit) return

        _uiState.update { it.copy(isSubmitting = true, error = null, info = null) }
        viewModelScope.launch {
            val outcome = withContext(Dispatchers.Default) {
                repository.login(state.email, state.password)
            }
            when (outcome) {
                is AuthOutcome.Success -> _uiState.update {
                    it.copy(isSubmitting = false, signedInAs = outcome.displayName)
                }

                is AuthOutcome.Failure -> _uiState.update {
                    it.copy(isSubmitting = false, error = outcome.message)
                }
            }
        }
    }

    private fun submitReset() {
        val state = _uiState.value
        if (!state.canSubmitReset) return

        _uiState.update { it.copy(isSubmitting = true, resetError = null) }
        viewModelScope.launch {
            val outcome = withContext(Dispatchers.Default) {
                repository.resetPassword(state.resetEmail, state.resetPassword)
            }
            when (outcome) {
                is AuthOutcome.Success -> _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        showResetDialog = false,
                        resetPassword = "",
                        resetError = null,
                        email = state.resetEmail,
                        password = "",
                        error = null,
                        info = "Password berhasil diganti. Silakan masuk dengan password baru.",
                    )
                }

                is AuthOutcome.Failure -> _uiState.update {
                    it.copy(isSubmitting = false, resetError = outcome.message)
                }
            }
        }
    }
}

data class RegisterUiState(
    val displayName: String = "",
    val email: String = "",
    val password: String = "",
    val sensoryFriendly: Boolean = true,
    val isSubmitting: Boolean = false,
    val error: String? = null,
    val registeredName: String? = null,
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

class RegisterViewModel(
    private val repository: AuthRepository = AuthRepository(),
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    fun onEvent(event: RegisterEvent) {
        when (event) {
            is RegisterEvent.DisplayNameChanged ->
                _uiState.update { it.copy(displayName = event.value, error = null) }

            is RegisterEvent.EmailChanged ->
                _uiState.update { it.copy(email = event.value.trim(), error = null) }

            is RegisterEvent.PasswordChanged ->
                _uiState.update { it.copy(password = event.value, error = null) }

            is RegisterEvent.SensoryFriendlyChanged ->
                _uiState.update { it.copy(sensoryFriendly = event.value) }

            RegisterEvent.Submit -> submit()
        }
    }

    private fun submit() {
        val state = _uiState.value
        if (!state.canSubmit) return

        _uiState.update { it.copy(isSubmitting = true, error = null) }
        viewModelScope.launch {
            val outcome = withContext(Dispatchers.Default) {
                repository.register(state.displayName, state.email, state.password)
            }
            when (outcome) {
                is AuthOutcome.Success -> _uiState.update {
                    it.copy(isSubmitting = false, registeredName = outcome.displayName)
                }

                is AuthOutcome.Failure -> _uiState.update {
                    it.copy(isSubmitting = false, error = outcome.message)
                }
            }
        }
    }
}
