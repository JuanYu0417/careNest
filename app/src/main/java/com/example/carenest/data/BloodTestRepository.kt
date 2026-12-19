package com.example.carenest.data

import com.example.carenest.domain.model.BloodTestRecord
import kotlinx.coroutines.flow.Flow

/**
 * Source of truth for blood test records. The app uses [RoomBloodTestRepository];
 * unit tests use a simple in-memory fake.
 */
interface BloodTestRepository {
    /** All records, newest test date first. */
    fun observeRecords(): Flow<List<BloodTestRecord>>

    suspend fun getById(id: Long): BloodTestRecord?

    /** Inserts when [BloodTestRecord.id] is 0, otherwise updates the existing record. */
    suspend fun upsert(record: BloodTestRecord)

    suspend fun delete(id: Long)
}
