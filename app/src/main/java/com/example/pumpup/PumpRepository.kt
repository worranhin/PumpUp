package com.example.pumpup

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private const val STORE_NAME = "pumpup_prefs"
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = STORE_NAME)

class PumpRepository(context: Context) {
    private val appContext = context.applicationContext

    private val lastPumpTimeKey = longPreferencesKey("last_pump_time_millis")

    val lastPumpTimeMillis: Flow<Long?> =
        appContext.dataStore.data.map { prefs -> prefs[lastPumpTimeKey] }

    suspend fun recordCurrentTime(nowMillis: Long) {
        appContext.dataStore.edit { prefs ->
            prefs[lastPumpTimeKey] = nowMillis
        }
    }
}
