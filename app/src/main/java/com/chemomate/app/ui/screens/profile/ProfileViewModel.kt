package com.chemomate.app.ui.screens.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chemomate.app.domain.model.PatientProfile
import com.chemomate.app.domain.repository.AuthRepository
import com.chemomate.app.domain.repository.PatientRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProfileUiState(
    val profile: PatientProfile? = null,
    val email: String = "",
    val isLoading: Boolean = true
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val patientRepository: PatientRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState = _uiState.asStateFlow()

    init {
        loadProfile()
    }

    private fun loadProfile() {
        val uid = authRepository.currentUserId ?: return
        _uiState.value = _uiState.value.copy(
            email = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.email ?: ""
        )
        viewModelScope.launch {
            patientRepository.getPatientProfile(uid)
                .catch { _uiState.value = _uiState.value.copy(isLoading = false) }
                .collectLatest { profile ->
                    _uiState.value = _uiState.value.copy(profile = profile, isLoading = false)
                }
        }
    }

    fun signOut(onSignedOut: () -> Unit) {
        viewModelScope.launch {
            authRepository.signOut()
            onSignedOut()
        }
    }
}
