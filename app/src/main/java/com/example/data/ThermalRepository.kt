package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.ContainerOption
import com.example.model.HeatingInput
import com.example.model.InsulationLevel
import com.example.model.RecipeSource
import com.example.model.SaltMixtureType
import com.example.model.SavedCalculation
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.teploSilDataStore by preferencesDataStore(name = "teplosil_prefs")

class ThermalRepository(private val context: Context) {

    private object Keys {
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val HAS_THEME_OVERRIDE = booleanPreferencesKey("has_theme_override")
        val SAVED_PRESETS_JSON = stringPreferencesKey("saved_presets_json")
        val GUIDE_CHECKED = stringSetPreferencesKey("guide_checked_ids")
        val SAFETY_CHECKED = stringSetPreferencesKey("safety_checked_ids")
        val APP_LANGUAGE = stringPreferencesKey("app_language")
    }

    val appLanguageCode: Flow<String?> = context.teploSilDataStore.data.map { prefs ->
        prefs[Keys.APP_LANGUAGE]
    }

    val darkModeOverride: Flow<Boolean?> = context.teploSilDataStore.data.map { prefs ->
        if (prefs[Keys.HAS_THEME_OVERRIDE] == true) prefs[Keys.DARK_MODE] else null
    }

    val savedPresets: Flow<List<SavedCalculation>> = context.teploSilDataStore.data.map { prefs ->
        parsePresets(prefs[Keys.SAVED_PRESETS_JSON].orEmpty())
    }

    val guideCheckedIds: Flow<Set<String>> = context.teploSilDataStore.data.map { prefs ->
        prefs[Keys.GUIDE_CHECKED] ?: emptySet()
    }

    val safetyCheckedIds: Flow<Set<String>> = context.teploSilDataStore.data.map { prefs ->
        prefs[Keys.SAFETY_CHECKED] ?: emptySet()
    }

    suspend fun setDarkMode(isDark: Boolean) {
        context.teploSilDataStore.edit { prefs ->
            prefs[Keys.HAS_THEME_OVERRIDE] = true
            prefs[Keys.DARK_MODE] = isDark
        }
    }

    suspend fun setLanguageCode(code: String) {
        context.teploSilDataStore.edit { prefs ->
            prefs[Keys.APP_LANGUAGE] = code
        }
    }

    suspend fun savePreset(preset: SavedCalculation) {
        context.teploSilDataStore.edit { prefs ->
            val current = parsePresets(prefs[Keys.SAVED_PRESETS_JSON].orEmpty()).toMutableList()
            current.removeAll { it.id == preset.id }
            current.add(0, preset)
            prefs[Keys.SAVED_PRESETS_JSON] = encodePresets(current.take(20))
        }
    }

    suspend fun deletePreset(id: String) {
        context.teploSilDataStore.edit { prefs ->
            val current = parsePresets(prefs[Keys.SAVED_PRESETS_JSON].orEmpty())
                .filterNot { it.id == id }
            prefs[Keys.SAVED_PRESETS_JSON] = encodePresets(current)
        }
    }

    suspend fun toggleGuideCheck(itemId: String) {
        context.teploSilDataStore.edit { prefs ->
            val current = (prefs[Keys.GUIDE_CHECKED] ?: emptySet()).toMutableSet()
            if (!current.add(itemId)) current.remove(itemId)
            prefs[Keys.GUIDE_CHECKED] = current
        }
    }

    suspend fun toggleSafetyCheck(itemId: String) {
        context.teploSilDataStore.edit { prefs ->
            val current = (prefs[Keys.SAFETY_CHECKED] ?: emptySet()).toMutableSet()
            if (!current.add(itemId)) current.remove(itemId)
            prefs[Keys.SAFETY_CHECKED] = current
        }
    }

    suspend fun resetSafetyChecks() {
        context.teploSilDataStore.edit { prefs ->
            prefs[Keys.SAFETY_CHECKED] = emptySet()
        }
    }

    private fun encodePresets(items: List<SavedCalculation>): String {
        val array = JSONArray()
        items.forEach { item ->
            val inp = item.input
            val obj = JSONObject().apply {
                put("id", item.id)
                put("name", item.name)
                put("timestampMillis", item.timestampMillis)
                put("requiredSaltKg", item.requiredSaltKg)
                put("totalEnergyKWh", item.totalEnergyKWh)
                put("containerCount", item.containerCount)
                put("roomAreaM2", inp.roomAreaM2)
                put("ceilingHeightM", inp.ceilingHeightM)
                put("insulation", inp.insulation.name)
                put("outdoorTempC", inp.outdoorTempC)
                put("indoorTargetTempC", inp.indoorTargetTempC)
                put("durationHours", inp.durationHours)
                put("saltShareFraction", inp.saltShareFraction)
                put("saltMinTempC", inp.saltMinTempC)
                put("saltMaxTempC", inp.saltMaxTempC)
                put("mixtureType", inp.mixtureType.name)
                put("containerOption", inp.containerOption.name)
                put("recipeSource", inp.recipeSource.name)
                put("headspaceFraction", inp.headspaceFraction)
                put("stoveEfficiency", inp.stoveEfficiency)
            }
            array.put(obj)
        }
        return array.toString()
    }

    private fun parsePresets(json: String): List<SavedCalculation> {
        if (json.isBlank()) return emptyList()
        return runCatching {
            val array = JSONArray(json)
            buildList {
                for (i in 0 until array.length()) {
                    val o = array.getJSONObject(i)
                    val insulation = runCatching {
                        InsulationLevel.valueOf(o.getString("insulation"))
                    }.getOrDefault(InsulationLevel.MODERATE)
                    val mixture = runCatching {
                        SaltMixtureType.valueOf(o.getString("mixtureType"))
                    }.getOrDefault(SaltMixtureType.TECHNICAL_STABILIZED)
                    val container = runCatching {
                        ContainerOption.valueOf(o.getString("containerOption"))
                    }.getOrDefault(ContainerOption.HDPE_5L)
                    val source = runCatching {
                        RecipeSource.valueOf(o.optString("recipeSource", RecipeSource.DECAHYDRATE.name))
                    }.getOrDefault(RecipeSource.DECAHYDRATE)

                    add(
                        SavedCalculation(
                            id = o.getString("id"),
                            name = o.getString("name"),
                            timestampMillis = o.optLong("timestampMillis", 0L),
                            requiredSaltKg = o.optDouble("requiredSaltKg", 0.0),
                            totalEnergyKWh = o.optDouble("totalEnergyKWh", 0.0),
                            containerCount = o.optInt("containerCount", 0),
                            input = HeatingInput(
                                presetName = o.getString("name"),
                                roomAreaM2 = o.optDouble("roomAreaM2", 24.0),
                                ceilingHeightM = o.optDouble("ceilingHeightM", 2.6),
                                insulation = insulation,
                                outdoorTempC = o.optDouble("outdoorTempC", -8.0),
                                indoorTargetTempC = o.optDouble("indoorTargetTempC", 20.0),
                                durationHours = o.optDouble("durationHours", 6.0),
                                saltShareFraction = o.optDouble("saltShareFraction", 0.40),
                                saltMinTempC = o.optDouble("saltMinTempC", 20.0),
                                saltMaxTempC = o.optDouble("saltMaxTempC", 45.0),
                                mixtureType = mixture,
                                containerOption = container,
                                recipeSource = source,
                                headspaceFraction = o.optDouble("headspaceFraction", 0.20),
                                stoveEfficiency = o.optDouble("stoveEfficiency", 0.60)
                            )
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }
}
