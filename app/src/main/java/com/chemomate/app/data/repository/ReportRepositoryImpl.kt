package com.chemomate.app.data.repository

import android.net.Uri
import com.chemomate.app.data.remote.FirestoreDataSource
import com.chemomate.app.domain.model.MedicalReport
import com.chemomate.app.domain.repository.ReportRepository
import com.google.firebase.firestore.Query
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ReportRepositoryImpl @Inject constructor(
    private val firestoreDataSource: FirestoreDataSource
) : ReportRepository {

    override fun getReports(patientUid: String): Flow<List<MedicalReport>> {
        val query = firestoreDataSource.reportsCollection(patientUid)
            .orderBy("timestamp", Query.Direction.DESCENDING)
        return firestoreDataSource.observeQuery(query).map { snapshot ->
            snapshot.toObjects(MedicalReport::class.java)
        }
    }

    override suspend fun uploadReportImage(patientUid: String, imageUri: Uri): Result<String> {
        // Storage requires Blaze plan — skip for MVP, return empty URL
        return Result.success("")
    }

    override suspend fun saveReport(report: MedicalReport): Result<String> = runCatching {
        val collection = firestoreDataSource.reportsCollection(report.patientUid)
        val docRef = if (report.id.isBlank()) collection.document() else collection.document(report.id)
        val reportWithId = if (report.id.isBlank()) report.copy(id = docRef.id) else report
        docRef.set(reportWithId).await()
        docRef.id
    }
}
