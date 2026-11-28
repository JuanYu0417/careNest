package com.example.carenest.data

import com.example.carenest.data.local.BloodTestDao
import com.example.carenest.data.local.toDomain
import com.example.carenest.data.local.toEntity
import com.example.carenest.domain.model.BloodTestRecord
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Persistent repository backed by Room; records survive app restarts. */
class RoomBloodTestRepository(
    private val dao: BloodTestDao,
) : BloodTestRepository {

    override fun observeRecords(): Flow<List<BloodTestRecord>> =
        dao.observeAll().map { entities -> entities.map { it.toDomain() } }

    override suspend fun getById(id: Long): BloodTestRecord? = dao.getById(id)?.toDomain()

    override suspend fun upsert(record: BloodTestRecord) = dao.upsert(record.toEntity())

    override suspend fun delete(id: Long) = dao.deleteById(id)
}
