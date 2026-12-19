package com.example.carenest.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

/** A DataStore that keeps everything in memory, so tests do not touch real files. */
class FakeDataStore : DataStore<Preferences> {
    override val data = MutableStateFlow(emptyPreferences())

    override suspend fun updateData(transform: suspend (Preferences) -> Preferences): Preferences {
        data.value = transform(data.value)
        return data.value
    }
}

class GlucoseRepositoryTest {

    @Test
    fun savedValues_areReturnedNewestFirst_withTheirTimes() = runTest {
        val repository = GlucoseRepository(FakeDataStore())

        repository.save(5.4, savedAt = 1_000L)
        repository.save(6.8, savedAt = 2_000L)

        assertEquals(
            listOf(GlucoseEntry(6.8, 2_000L), GlucoseEntry(5.4, 1_000L)),
            repository.entries.first(),
        )
    }

    @Test
    fun clear_removesAllSavedValues() = runTest {
        val repository = GlucoseRepository(FakeDataStore())
        repository.save(5.4, savedAt = 1_000L)

        repository.clear()

        assertEquals(emptyList<GlucoseEntry>(), repository.entries.first())
    }

    @Test
    fun nothingSaved_isEmptyList() = runTest {
        val repository = GlucoseRepository(FakeDataStore())

        assertEquals(emptyList<GlucoseEntry>(), repository.entries.first())
    }
}
