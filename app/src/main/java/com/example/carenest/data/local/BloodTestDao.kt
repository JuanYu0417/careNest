package com.example.carenest.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface BloodTestDao {

    /** Emits again automatically whenever the table changes. */
    @Query("SELECT * FROM blood_test_records ORDER BY test_date DESC, id DESC")
    fun observeAll(): Flow<List<BloodTestEntity>>

    @Query("SELECT * FROM blood_test_records WHERE id = :id")
    suspend fun getById(id: Long): BloodTestEntity?

    /** Inserts when id is 0 (auto-generated), otherwise replaces the existing row. */
    @Upsert
    suspend fun upsert(entity: BloodTestEntity)

    @Query("DELETE FROM blood_test_records WHERE id = :id")
    suspend fun deleteById(id: Long)
}
