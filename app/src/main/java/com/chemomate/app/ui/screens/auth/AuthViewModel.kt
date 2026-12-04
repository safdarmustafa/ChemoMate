package com.chemomate.app.ui.screens.auth

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chemomate.app.BuildConfig
import com.chemomate.app.domain.repository.AuthRepository
import com.chemomate.app.domain.repository.PatientRepository
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AuthUiState(
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val patientRepository: PatientRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState = _uiState.asStateFlow()

    companion object {
        private val WEB_CLIENT_ID = BuildConfig.GOOGLE_WEB_CLIENT_ID
    }

    fun signIn(email: String, password: String, onSuccess: (Boolean) -> Unit) {
        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)
            try {
                authRepository.signIn(email, password)
                    .onSuccess { user ->
                        val isNewUser = checkIsNewUser(user.uid)
                        _uiState.value = AuthUiState()
                        onSuccess(isNewUser)
                    }
                    .onFailure { e ->
                        _uiState.value = AuthUiState(error = e.message ?: "Sign in failed")
                    }
            } catch (e: Exception) {
                _uiState.value = AuthUiState(error = e.message ?: "Something went wrong")
            }
        }
    }

    fun signUp(name: String, email: String, password: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)
            try {
                authRepository.signUp(name, email, password)
                    .onSuccess {
                        _uiState.value = AuthUiState()
                        onSuccess()
                    }
                    .onFailure { e ->
                        _uiState.value = AuthUiState(error = e.message ?: "Sign up failed")
                    }
            } catch (e: Exception) {
                _uiState.value = AuthUiState(error = e.message ?: "Something went wrong")
            }
        }
    }

    fun signInWithGoogle(context: Context, onSuccess: (Boolean) -> Unit) {
        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)
            try {
                val googleIdOption = GetGoogleIdOption.Builder()
                    .setFilterByAuthorizedAccounts(false)
                    .setServerClientId(WEB_CLIENT_ID)
                    .build()

                val request = GetCredentialRequest.Builder()
                    .addCredentialOption(googleIdOption)
                    .build()

                val credentialManager = CredentialManager.create(context)
                val result = credentialManager.getCredential(context, request)
                val googleIdToken = GoogleIdTokenCredential.createFrom(result.credential.data)

                authRepository.signInWithGoogle(googleIdToken.idToken)
                    .onSuccess { user ->
                        val isNewUser = checkIsNewUser(user.uid)
                        _uiState.value = AuthUiState()
                        onSuccess(isNewUser)
                    }
                    .onFailure { e ->
                        _uiState.value = AuthUiState(error = e.message ?: "Google sign in failed")
                    }
            } catch (e: Exception) {
                _uiState.value = AuthUiState(error = e.message ?: "Google sign in failed")
            }
        }
    }

    fun resetPassword(email: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)
            authRepository.resetPassword(email)
                .onSuccess {
                    _uiState.value = AuthUiState(error = "Password reset email sent")
                }
                .onFailure { e ->
                    _uiState.value = AuthUiState(error = e.message ?: "Reset failed")
                }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }

    private suspend fun checkIsNewUser(uid: String): Boolean {
        return try {
            val profile = patientRepository.getPatientProfile(uid).firstOrNull()
            profile == null
        } catch (_: Exception) {
            true
        }
    }
}
