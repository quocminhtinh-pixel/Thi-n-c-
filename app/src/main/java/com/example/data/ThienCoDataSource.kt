package com.example.data

import kotlinx.coroutines.flow.Flow

const val GUEST_USER_ID = "guest_local_user"

interface ThienCoDataSource {
    fun observeProfiles(userId: String): Flow<List<BirthProfile>>
    fun observeReadings(userId: String): Flow<List<SavedReading>>

    suspend fun saveProfile(
        userId: String,
        displayName: String,
        birthYear: Int,
        birthMonth: Int,
        birthDay: Int,
        birthHourIndex: Int,
        birthMinute: Int,
        gender: GenderOption,
        birthPlace: String,
        primaryProfile: Boolean,
        existingId: String? = null
    ): Result<Unit>

    suspend fun deleteProfile(userId: String, profileId: String): Result<Unit>

    suspend fun saveReading(
        userId: String,
        category: ReadingCategory,
        title: String,
        question: String,
        summary: String,
        details: String,
        symbols: List<String>
    ): Result<Unit>

    suspend fun deleteReading(userId: String, readingId: String): Result<Unit>
}
