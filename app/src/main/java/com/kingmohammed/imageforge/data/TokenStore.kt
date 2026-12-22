package com.kingmohammed.imageforge.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "imageforge_prefs")

class TokenStore(private val context: Context) {

    private val tokensKey = stringPreferencesKey("tokens")
    private val galleryKey = stringPreferencesKey("gallery")

    val tokens: Flow<List<String>> = context.dataStore.data.map { prefs ->
        prefs[tokensKey]?.split("|||")?.filter { it.isNotBlank() } ?: emptyList()
    }

    val gallery: Flow<List<String>> = context.dataStore.data.map { prefs ->
        prefs[galleryKey]?.split("|||")?.filter { it.isNotBlank() } ?: emptyList()
    }

    suspend fun saveTokens(list: List<String>) {
        context.dataStore.edit { prefs ->
            prefs[tokensKey] = list.take(5).joinToString("|||")
        }
    }

    suspend fun saveGallery(list: List<String>) {
        context.dataStore.edit { prefs ->
            prefs[galleryKey] = list.joinToString("|||")
        }
    }
}
