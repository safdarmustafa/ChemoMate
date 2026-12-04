package com.chemomate.app.domain.repository

import com.chemomate.app.domain.model.ExpenseEntry
import kotlinx.coroutines.flow.Flow

interface ExpenseRepository {
    fun getExpenses(patientUid: String): Flow<List<ExpenseEntry>>
    suspend fun addExpense(entry: ExpenseEntry): Result<Unit>
    suspend fun deleteExpense(patientUid: String, expenseId: String): Result<Unit>
}
