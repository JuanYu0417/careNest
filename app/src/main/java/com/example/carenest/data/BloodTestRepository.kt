package com.example.carenest.data

import com.example.carenest.domain.model.BloodTestRecord
import kotlinx.coroutines.flow.Flow

/**
 * Source of truth for blood test records.
 *
 * The API intentionally mirrors a Room DAO (Flow for observation, suspend
 * functions for writes), so a `RoomBloodTestRepository` can replace
 * [InMemoryBloodTestRepository] without changing the ViewModel.
 */
interface BloodTestRepository {
    /** All records, newest test date first. */
    fun observeRecords(): Flow<List<BloodTestRecord>>

    suspend fun getById(id: Long): BloodTestRecord?

    /** Inserts when [BloodTestRecord.id] is 0, otherwise updates the existing record. */
    suspend fun upsert(record: BloodTestRecord)

    suspend fun delete(id: Long)
}
