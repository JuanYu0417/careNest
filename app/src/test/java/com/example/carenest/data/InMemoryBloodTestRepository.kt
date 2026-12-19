package com.example.carenest.data

import com.example.carenest.domain.model.BloodTestRecord
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

/** Fake repository for unit tests: keeps records in a list instead of a database. */
class InMemoryBloodTestRepository : BloodTestRepository {

    private val records = MutableStateFlow<List<BloodTestRecord>>(emptyList())
    private var nextId = 1L

    override fun observeRecords(): Flow<List<BloodTestRecord>> = records

    override suspend fun getById(id: Long): BloodTestRecord? =
        records.value.find { it.id == id }

    override suspend fun upsert(record: BloodTestRecord) {
        if (record.id == 0L) {
            records.value = records.value + record.copy(id = nextId++)
        } else {
            records.value = records.value.map { if (it.id == record.id) record else it }
        }
    }

    override suspend fun delete(id: Long) {
        records.value = records.value.filter { it.id != id }
    }
}
