package com.chemomate.app.data.repository

import com.chemomate.app.data.remote.FirestoreDataSource
import com.chemomate.app.domain.model.PatientProfile
import com.chemomate.app.domain.repository.PatientRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PatientRepositoryImpl @Inject constructor(
    private val firestoreDataSource: FirestoreDataSource
) : PatientRepository {

    override fun getPatientProfile(uid: String): Flow<PatientProfile?> {
        return firestoreDataSource.observeDocument("patients", uid).map { snapshot ->
            snapshot?.toObject(PatientProfile::class.java)
        }
    }

    override suspend fun savePatientProfile(profile: PatientProfile): Result<Unit> = runCatching {
        firestoreDataSource.patientsCollection()
            .document(profile.uid)
            .set(profile)
            .await()
    }

    override suspend fun updatePatientProfile(uid: String, fields: Map<String, Any>): Result<Unit> = runCatching {
        firestoreDataSource.patientsCollection()
            .document(uid)
            .update(fields)
            .await()
    }
}
