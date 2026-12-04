package com.chemomate.app.ui.screens.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chemomate.app.domain.model.PatientProfile
import com.chemomate.app.domain.repository.AuthRepository
import com.chemomate.app.domain.repository.PatientRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import javax.inject.Inject

data class OnboardingState(
    val currentStep: Int = 0,
    val role: String = "patient",
    val cancerType: String = "",
    val cancerStage: String = "",
    val hospital: String = "",
    val oncologistName: String = "",
    val treatmentProtocol: String = "",
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val patientRepository: PatientRepository
) : ViewModel() {

    private val _state = MutableStateFlow(OnboardingState())
    val state = _state.asStateFlow()

    fun updateRole(role: String) { _state.value = _state.value.copy(role = role) }
    fun updateCancerType(type: String) { _state.value = _state.value.copy(cancerType = type) }
    fun updateCancerStage(stage: String) { _state.value = _state.value.copy(cancerStage = stage) }
    fun updateHospital(hospital: String) { _state.value = _state.value.copy(hospital = hospital) }
    fun updateOncologistName(name: String) { _state.value = _state.value.copy(oncologistName = name) }
    fun updateTreatmentProtocol(protocol: String) { _state.value = _state.value.copy(treatmentProtocol = protocol) }

    fun nextStep() {
        _state.value = _state.value.copy(currentStep = _state.value.currentStep + 1)
    }

    fun previousStep() {
        _state.value = _state.value.copy(currentStep = (_state.value.currentStep - 1).coerceAtLeast(0))
    }

    fun saveProfile(onComplete: () -> Unit) {
        val uid = authRepository.currentUserId
        if (uid == null) {
            _state.value = _state.value.copy(error = "Not signed in. Please restart the app.")
            return
        }
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            try {
                val s = _state.value
                val profile = PatientProfile(
                    uid = uid,
                    cancerType = s.cancerType,
                    cancerStage = s.cancerStage,
                    hospital = s.hospital,
                    oncologistName = s.oncologistName,
                    treatmentProtocol = s.treatmentProtocol,
                    role = s.role,
                    diagnosisDate = System.currentTimeMillis()
                )
                withTimeout(15_000L) {
                    patientRepository.savePatientProfile(profile)
                        .onSuccess {
                            _state.value = _state.value.copy(isLoading = false)
                            onComplete()
                        }
                        .onFailure { e ->
                            _state.value = _state.value.copy(
                                isLoading = false,
                                error = e.message ?: "Failed to save profile"
                            )
                        }
                }
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = if (e is kotlinx.coroutines.TimeoutCancellationException)
                        "Save timed out. Check your internet connection and try again."
                    else e.message ?: "Something went wrong"
                )
            }
        }
    }
}
