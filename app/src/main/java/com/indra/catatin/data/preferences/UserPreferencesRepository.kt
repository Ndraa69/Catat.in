package com.indra.catatin.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "catatin_prefs")

data class UserPreferences(val saldoAwal: Long = 0L, val sudahOnboarding: Boolean = false, val darkMode: Boolean = false)

class UserPreferencesRepository(private val context: Context) {

    companion object {
        private val SALDO_AWAL_KEY = longPreferencesKey("saldo_awal")
        private val SUDAH_ONBOARDING_KEY = booleanPreferencesKey("sudah_onboarding")
        private val DARK_MODE_KEY = booleanPreferencesKey("dark_mode")
    }

    val preferencesFlow: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        UserPreferences(prefs[SALDO_AWAL_KEY] ?: 0L, prefs[SUDAH_ONBOARDING_KEY] ?: false, prefs[DARK_MODE_KEY] ?: false)
    }

    val saldoAwalFlow: Flow<Long> = context.dataStore.data.map { prefs ->
        prefs[SALDO_AWAL_KEY] ?: 0L
    }

    val sudahOnboardingFlow: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[SUDAH_ONBOARDING_KEY] ?: false
    }

    suspend fun simpanOnboarding(saldoAwal: Long) {
        context.dataStore.edit { prefs ->
            prefs[SALDO_AWAL_KEY] = saldoAwal
            prefs[SUDAH_ONBOARDING_KEY] = true
        }
    }

    suspend fun updateDarkMode(enabled: Boolean) {
        context.dataStore.edit { prefs -> prefs[DARK_MODE_KEY] = enabled }
    }

    suspend fun updateSaldoAwal(saldoBaru: Long) {
        context.dataStore.edit { prefs ->
            prefs[SALDO_AWAL_KEY] = saldoBaru
        }
    }
}