package com.chemomate.app.domain.repository

import android.net.Uri
import com.chemomate.app.domain.model.MedicalReport
import kotlinx.coroutines.flow.Flow

interface ReportRepository {
    fun getReports(patientUid: String): Flow<List<MedicalReport>>
    suspend fun uploadReportImage(patientUid: String, imageUri: Uri): Result<String>
    suspend fun saveReport(report: MedicalReport): Result<String>
}
