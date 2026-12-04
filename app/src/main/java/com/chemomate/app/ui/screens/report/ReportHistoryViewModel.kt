package com.chemomate.app.ui.screens.report

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chemomate.app.domain.model.MedicalReport
import com.chemomate.app.domain.repository.AuthRepository
import com.chemomate.app.domain.repository.ReportRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ReportHistoryUiState(
    val reports: List<MedicalReport> = emptyList(),
    val isLoading: Boolean = true
)

@HiltViewModel
class ReportHistoryViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val reportRepository: ReportRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ReportHistoryUiState())
    val uiState = _uiState.asStateFlow()

    init { loadReports() }

    private fun loadReports() {
        val uid = authRepository.currentUserId ?: run {
            _uiState.value = _uiState.value.copy(isLoading = false)
            return
        }
        viewModelScope.launch {
            reportRepository.getReports(uid)
                .catch { _uiState.value = _uiState.value.copy(isLoading = false) }
                .collectLatest { reports ->
                    _uiState.value = _uiState.value.copy(reports = reports, isLoading = false)
                }
        }
    }
}
