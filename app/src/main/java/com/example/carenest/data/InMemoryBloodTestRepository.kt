package com.example.carenest.data

import com.example.carenest.domain.model.BloodTestRecord
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import java.util.concurrent.atomic.AtomicLong

/**
 * Non-persistent implementation for unit tests and previews. The app itself
 * uses [RoomBloodTestRepository].
 */
class InMemoryBloodTestRepository(
    initialRecords: List<BloodTestRecord> = emptyList(),
) : BloodTestRepository {

    private val records = MutableStateFlow(initialRecords)
    private val nextId = AtomicLong((initialRecords.maxOfOrNull { it.id } ?: 0L) + 1)

    override fun observeRecords(): Flow<List<BloodTestRecord>> =
        records.map { list ->
            list.sortedWith(
                compareByDescending<BloodTestRecord> { it.testDate }.thenByDescending { it.id }
            )
        }

    override suspend fun getById(id: Long): BloodTestRecord? =
        records.value.firstOrNull { it.id == id }

    override suspend fun upsert(record: BloodTestRecord) {
        val toStore = if (record.id == 0L) record.copy(id = nextId.getAndIncrement()) else record
        records.update { list ->
            if (list.any { it.id == toStore.id }) {
                list.map { if (it.id == toStore.id) toStore else it }
            } else {
                list + toStore
            }
        }
    }

    override suspend fun delete(id: Long) {
        records.update { list -> list.filterNot { it.id == id } }
    }
}
