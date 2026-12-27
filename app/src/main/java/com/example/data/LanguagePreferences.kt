package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.i18n.AppLanguage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.sarkariPrefs by preferencesDataStore(name = "sarkari_kaam_prefs")

class LanguagePreferences(private val context: Context) {
    private val langKey = stringPreferencesKey("app_language")

    val languageFlow: Flow<AppLanguage> = context.sarkariPrefs.data.map { prefs ->
        when (prefs[langKey]) {
            AppLanguage.HI.code -> AppLanguage.HI
            else -> AppLanguage.EN
        }
    }

    suspend fun setLanguage(lang: AppLanguage) {
        context.sarkariPrefs.edit { prefs ->
            prefs[langKey] = lang.code
        }
    }
}
