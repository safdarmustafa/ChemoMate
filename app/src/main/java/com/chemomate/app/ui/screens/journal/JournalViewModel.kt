package com.chemomate.app.ui.screens.journal

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chemomate.app.domain.model.JournalEntry
import com.chemomate.app.domain.repository.AuthRepository
import com.chemomate.app.domain.repository.JournalRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

data class JournalUiState(
    val entries: List<JournalEntry> = emptyList(),
    val isLoading: Boolean = true,
    val showEditor: Boolean = false,
    val isSaving: Boolean = false
)

@HiltViewModel
class JournalViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val journalRepository: JournalRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(JournalUiState())
    val uiState = _uiState.asStateFlow()

    init { loadEntries() }

    private fun loadEntries() {
        val uid = authRepository.currentUserId ?: run {
            _uiState.value = _uiState.value.copy(isLoading = false)
            return
        }
        viewModelScope.launch {
            journalRepository.getEntries(uid)
                .catch { _uiState.value = _uiState.value.copy(isLoading = false) }
                .collectLatest { entries ->
                    _uiState.value = _uiState.value.copy(entries = entries, isLoading = false)
                }
        }
    }

    fun showEditor() { _uiState.value = _uiState.value.copy(showEditor = true) }
    fun hideEditor() { _uiState.value = _uiState.value.copy(showEditor = false, isSaving = false) }

    fun saveEntry(title: String, content: String, mood: String) {
        if (_uiState.value.isSaving) return
        val uid = authRepository.currentUserId ?: return
        _uiState.value = _uiState.value.copy(isSaving = true, showEditor = false)
        viewModelScope.launch {
            try {
                journalRepository.addEntry(
                    JournalEntry(patientUid = uid, title = title, content = content, mood = mood)
                )
            } catch (_: Exception) { }
            _uiState.value = _uiState.value.copy(isSaving = false)
        }
    }

    fun deleteEntry(entryId: String) {
        val uid = authRepository.currentUserId ?: return
        viewModelScope.launch {
            try { journalRepository.deleteEntry(uid, entryId) } catch (_: Exception) { }
        }
    }
}
