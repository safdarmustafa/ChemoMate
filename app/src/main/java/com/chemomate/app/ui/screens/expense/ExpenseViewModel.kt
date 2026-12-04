package com.chemomate.app.ui.screens.expense

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chemomate.app.domain.model.ExpenseEntry
import com.chemomate.app.domain.repository.AuthRepository
import com.chemomate.app.domain.repository.ExpenseRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ExpenseUiState(
    val expenses: List<ExpenseEntry> = emptyList(),
    val totalAmount: Double = 0.0,
    val isLoading: Boolean = true,
    val showDialog: Boolean = false,
    val isAdding: Boolean = false
)

@HiltViewModel
class ExpenseViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val expenseRepository: ExpenseRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ExpenseUiState())
    val uiState = _uiState.asStateFlow()

    init { loadExpenses() }

    private fun loadExpenses() {
        val uid = authRepository.currentUserId ?: run {
            _uiState.value = _uiState.value.copy(isLoading = false)
            return
        }
        viewModelScope.launch {
            expenseRepository.getExpenses(uid)
                .catch { _uiState.value = _uiState.value.copy(isLoading = false) }
                .collectLatest { expenses ->
                    _uiState.value = _uiState.value.copy(
                        expenses = expenses,
                        totalAmount = expenses.sumOf { it.amount },
                        isLoading = false
                    )
                }
        }
    }

    fun showDialog() { _uiState.value = _uiState.value.copy(showDialog = true) }
    fun hideDialog() { _uiState.value = _uiState.value.copy(showDialog = false, isAdding = false) }

    fun addExpense(category: String, amount: Double, description: String) {
        if (_uiState.value.isAdding) return
        val uid = authRepository.currentUserId ?: return
        _uiState.value = _uiState.value.copy(isAdding = true, showDialog = false)
        viewModelScope.launch {
            try {
                expenseRepository.addExpense(
                    ExpenseEntry(patientUid = uid, category = category, amount = amount, description = description)
                )
            } catch (_: Exception) { }
            _uiState.value = _uiState.value.copy(isAdding = false)
        }
    }

    fun deleteExpense(expenseId: String) {
        val uid = authRepository.currentUserId ?: return
        viewModelScope.launch {
            try { expenseRepository.deleteExpense(uid, expenseId) } catch (_: Exception) { }
        }
    }
}
