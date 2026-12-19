package com.example.carenest.data.local

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.carenest.domain.model.BloodTestRecord
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
class BloodTestDaoTest {

    private lateinit var db: CareNestDatabase
    private lateinit var dao: BloodTestDao

    @Before
    fun setUp() {
        db = Room.inMemoryDatabaseBuilder(
            InstrumentationRegistry.getInstrumentation().targetContext,
            CareNestDatabase::class.java,
        ).build()
        dao = db.bloodTestDao()
    }

    @After
    fun tearDown() = db.close()

    @Test
    fun insertUpdateDelete_roundTrip() = runBlocking {
        val older = BloodTestRecord(testDate = LocalDate.of(2026, 1, 10), totalCholesterol = 5.1, hba1c = 5.9)
        val newer = BloodTestRecord(testDate = LocalDate.of(2026, 6, 1), fastingGlucose = 5.4)
        dao.upsert(older.toEntity())
        dao.upsert(newer.toEntity())

        var records = dao.observeAll().first().map { it.toDomain() }
        assertEquals(2, records.size)
        // Newest first, and values survive the round trip (including nulls).
        assertEquals(LocalDate.of(2026, 6, 1), records[0].testDate)
        assertEquals(5.9, records[1].hba1c!!, 0.0)
        assertNull(records[1].ldlCholesterol)

        // Update keeps the same id.
        val updated = records[1].copy(totalCholesterol = 4.8)
        dao.upsert(updated.toEntity())
        records = dao.observeAll().first().map { it.toDomain() }
        assertEquals(2, records.size)
        assertEquals(4.8, records.first { it.id == updated.id }.totalCholesterol!!, 0.0)

        dao.deleteById(updated.id)
        records = dao.observeAll().first().map { it.toDomain() }
        assertTrue(records.none { it.id == updated.id })
        assertEquals(1, records.size)
    }
}
