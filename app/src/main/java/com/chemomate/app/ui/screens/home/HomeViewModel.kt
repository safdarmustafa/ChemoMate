package com.chemomate.app.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chemomate.app.domain.model.PatientProfile
import com.chemomate.app.domain.model.SymptomEntry
import com.chemomate.app.domain.model.TreatmentEvent
import com.chemomate.app.domain.repository.AuthRepository
import com.chemomate.app.domain.repository.PatientRepository
import com.chemomate.app.domain.repository.SymptomRepository
import com.chemomate.app.domain.repository.TreatmentRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val profile: PatientProfile? = null,
    val recentSymptoms: List<SymptomEntry> = emptyList(),
    val upcomingTreatments: List<TreatmentEvent> = emptyList(),
    val isLoading: Boolean = true
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val patientRepository: PatientRepository,
    private val symptomRepository: SymptomRepository,
    private val treatmentRepository: TreatmentRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState = _uiState.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        val uid = authRepository.currentUserId ?: run {
            _uiState.value = _uiState.value.copy(isLoading = false)
            return
        }
        viewModelScope.launch {
            patientRepository.getPatientProfile(uid)
                .catch { _uiState.value = _uiState.value.copy(isLoading = false) }
                .collectLatest { profile ->
                    _uiState.value = _uiState.value.copy(profile = profile, isLoading = false)
                }
        }
        viewModelScope.launch {
            symptomRepository.getSymptoms(uid)
                .catch { /* ignore */ }
                .collectLatest { symptoms ->
                    _uiState.value = _uiState.value.copy(recentSymptoms = symptoms.take(3))
                }
        }
        viewModelScope.launch {
            treatmentRepository.getTreatments(uid)
                .catch { /* ignore */ }
                .collectLatest { treatments ->
                    val upcoming = treatments.filter { !it.isCompleted && it.date >= System.currentTimeMillis() }
                    _uiState.value = _uiState.value.copy(upcomingTreatments = upcoming.take(3))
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
