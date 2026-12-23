package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AppLanguage
import com.example.model.OracleEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import org.json.JSONObject

private val Context.oracleDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "nocturne_oracle_prefs"
)

class OracleRepository(private val context: Context) {

    private val keyLanguage = stringPreferencesKey("language_code")
    private val keyMuted = booleanPreferencesKey("is_muted")

    val languageFlow: Flow<AppLanguage> = context.oracleDataStore.data.map { prefs ->
        AppLanguage.fromCode(prefs[keyLanguage])
    }

    val isMutedFlow: Flow<Boolean> = context.oracleDataStore.data.map { prefs ->
        prefs[keyMuted] ?: false
    }

    suspend fun saveLanguage(language: AppLanguage) {
        context.oracleDataStore.edit { prefs ->
            prefs[keyLanguage] = language.code
        }
    }

    suspend fun saveMuted(muted: Boolean) {
        context.oracleDataStore.edit { prefs ->
            prefs[keyMuted] = muted
        }
    }

    suspend fun loadEntries(): List<OracleEntry> = withContext(Dispatchers.IO) {
        val raw = context.assets.open("oracle_answers.json").bufferedReader(Charsets.UTF_8).use {
            it.readText()
        }
        val root = JSONObject(raw)
        val array = root.getJSONArray("entries")
        val list = ArrayList<OracleEntry>(array.length())
        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            val en = stripQuotes(obj.getString("en"))
            val fa = stripQuotes(obj.getString("fa"))
            if (en.isNotBlank() && fa.isNotBlank()) {
                list.add(
                    OracleEntry(
                        id = obj.getInt("id"),
                        origin = obj.optString("origin", "classic"),
                        en = en,
                        fa = fa
                    )
                )
            }
        }
        list
    }

    companion object {
        private val QUOTE_REGEX = Regex("[\"'\u201C\u201D\u2018\u2019\u00AB\u00BB]")

        fun stripQuotes(value: String): String =
            value.replace(QUOTE_REGEX, "").replace(Regex("\\s+"), " ").trim()
    }
}
