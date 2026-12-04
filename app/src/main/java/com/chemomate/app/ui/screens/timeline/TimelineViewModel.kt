package com.chemomate.app.ui.screens.timeline

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chemomate.app.domain.model.TreatmentEvent
import com.chemomate.app.domain.repository.AuthRepository
import com.chemomate.app.domain.repository.TreatmentRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TimelineViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val treatmentRepository: TreatmentRepository
) : ViewModel() {

    private val _treatments = MutableStateFlow<List<TreatmentEvent>>(emptyList())
    val treatments = _treatments.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading = _isLoading.asStateFlow()

    private val _showDialog = MutableStateFlow(false)
    val showDialog = _showDialog.asStateFlow()

    private val _isAdding = MutableStateFlow(false)
    val isAdding = _isAdding.asStateFlow()

    init {
        loadTreatments()
    }

    private fun loadTreatments() {
        val uid = authRepository.currentUserId ?: run {
            _isLoading.value = false
            return
        }
        viewModelScope.launch {
            treatmentRepository.getTreatments(uid)
                .catch {
                    _isLoading.value = false
                }
                .collectLatest { list ->
                    _treatments.value = list
                    _isLoading.value = false
                }
        }
    }

    fun showAddDialog() { _showDialog.value = true }
    fun hideDialog() {
        _showDialog.value = false
        _isAdding.value = false
    }

    fun addTreatment(type: String, title: String, date: Long, time: String?, location: String?, notes: String?) {
        if (_isAdding.value) return
        val uid = authRepository.currentUserId ?: return
        _isAdding.value = true
        _showDialog.value = false
        viewModelScope.launch {
            try {
                val event = TreatmentEvent(
                    patientUid = uid,
                    type = type,
                    title = title,
                    date = date,
                    time = time,
                    location = location,
                    notes = notes
                )
                treatmentRepository.addTreatment(event)
            } catch (_: Exception) { }
            _isAdding.value = false
        }
    }

    fun toggleComplete(event: TreatmentEvent) {
        viewModelScope.launch {
            try {
                treatmentRepository.updateTreatment(
                    event.patientUid,
                    event.copy(isCompleted = !event.isCompleted)
                )
            } catch (_: Exception) { }
        }
    }
}
