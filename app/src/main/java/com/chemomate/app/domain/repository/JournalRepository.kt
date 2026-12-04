package com.chemomate.app.domain.repository

import com.chemomate.app.domain.model.JournalEntry
import kotlinx.coroutines.flow.Flow

interface JournalRepository {
    fun getEntries(patientUid: String): Flow<List<JournalEntry>>
    suspend fun addEntry(entry: JournalEntry): Result<Unit>
    suspend fun deleteEntry(patientUid: String, entryId: String): Result<Unit>
}
