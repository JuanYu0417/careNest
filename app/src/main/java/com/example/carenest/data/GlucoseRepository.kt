package com.example.carenest.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/** One saved glucose value and when it was saved (milliseconds since 1970). */
@Serializable
data class GlucoseEntry(val value: Double, val savedAt: Long)

/** The app's DataStore file. Created once, the first time it is used. */
val Context.glucoseDataStore: DataStore<Preferences> by preferencesDataStore(name = "glucose")

/**
 * Saves glucose results on the phone. The whole history is stored as one JSON text
 * under a single key. The DataStore is passed in, so tests can use a temporary file.
 */
class GlucoseRepository(private val dataStore: DataStore<Preferences>) {

    private val historyKey = stringPreferencesKey("history")

    /** All saved results, newest first. Updates automatically after every save. */
    val entries: Flow<List<GlucoseEntry>> = dataStore.data.map { prefs -> decode(prefs[historyKey]) }

    suspend fun save(value: Double, savedAt: Long = System.currentTimeMillis()) {
        dataStore.edit { prefs ->
            val newList = listOf(GlucoseEntry(value, savedAt)) + decode(prefs[historyKey])
            prefs[historyKey] = Json.encodeToString(newList)
        }
    }


    suspend fun clear() {
        dataStore.edit { prefs -> prefs.remove(historyKey) }
    }

    private fun decode(json: String?): List<GlucoseEntry> =
        if (json == null) emptyList() else Json.decodeFromString(json)
}
