package com.chemomate.app.di

import com.chemomate.app.data.repository.AuthRepositoryImpl
import com.chemomate.app.data.repository.ChatRepositoryImpl
import com.chemomate.app.data.repository.ExpenseRepositoryImpl
import com.chemomate.app.data.repository.JournalRepositoryImpl
import com.chemomate.app.data.repository.PatientRepositoryImpl
import com.chemomate.app.data.repository.ReportRepositoryImpl
import com.chemomate.app.data.repository.SymptomRepositoryImpl
import com.chemomate.app.data.repository.TreatmentRepositoryImpl
import com.chemomate.app.domain.repository.AuthRepository
import com.chemomate.app.domain.repository.ChatRepository
import com.chemomate.app.domain.repository.ExpenseRepository
import com.chemomate.app.domain.repository.JournalRepository
import com.chemomate.app.domain.repository.PatientRepository
import com.chemomate.app.domain.repository.ReportRepository
import com.chemomate.app.domain.repository.SymptomRepository
import com.chemomate.app.domain.repository.TreatmentRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds @Singleton
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository

    @Binds @Singleton
    abstract fun bindPatientRepository(impl: PatientRepositoryImpl): PatientRepository

    @Binds @Singleton
    abstract fun bindSymptomRepository(impl: SymptomRepositoryImpl): SymptomRepository

    @Binds @Singleton
    abstract fun bindTreatmentRepository(impl: TreatmentRepositoryImpl): TreatmentRepository

    @Binds @Singleton
    abstract fun bindReportRepository(impl: ReportRepositoryImpl): ReportRepository

    @Binds @Singleton
    abstract fun bindChatRepository(impl: ChatRepositoryImpl): ChatRepository

    @Binds @Singleton
    abstract fun bindExpenseRepository(impl: ExpenseRepositoryImpl): ExpenseRepository

    @Binds @Singleton
    abstract fun bindJournalRepository(impl: JournalRepositoryImpl): JournalRepository
}
