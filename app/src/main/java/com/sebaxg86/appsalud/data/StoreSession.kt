package com.sebaxg86.appsalud.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.sessionDataStore by preferencesDataStore("salud_session")

@Singleton
class StoreSession @Inject constructor(@ApplicationContext context: Context) {
    private val dataStore = context.sessionDataStore
    private val activeAccount = longPreferencesKey("active_account")

    val accountId = dataStore.data.map { preferences -> preferences[activeAccount] }

    suspend fun save(accountId: Long) {
        dataStore.edit { preferences -> preferences[activeAccount] = accountId }
    }

    suspend fun clear() {
        dataStore.edit { preferences -> preferences.remove(activeAccount) }
    }
}
