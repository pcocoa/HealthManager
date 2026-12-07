package com.example.healthmanager.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.MapSerializer
import kotlinx.serialization.builtins.serializer

private val Context.dataStore by preferencesDataStore(name = "health_manager_store")

/**
 * 本地持久化仓库：病历记录 + 指标数据，使用 DataStore(Preferences) 存 JSON 字符串。
 * 首次启动时会写入示例种子数据，之后所有增删改都落地在这里。
 */
class HealthRepository(private val context: Context) {

    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    private object Keys {
        val RECORDS = stringPreferencesKey("records_json")
        val INDICATORS = stringPreferencesKey("indicators_json")
        val INITIALIZED = stringPreferencesKey("initialized_flag")
    }

    val recordsFlow: Flow<List<MedicalRecord>> = context.dataStore.data.map { prefs ->
        val raw = prefs[Keys.RECORDS] ?: return@map emptyList()
        runCatching {
            json.decodeFromString(ListSerializer(MedicalRecord.serializer()), raw)
        }.getOrDefault(emptyList())
    }

    val indicatorsFlow: Flow<Map<String, IndicatorSeries>> = context.dataStore.data.map { prefs ->
        val raw = prefs[Keys.INDICATORS] ?: return@map emptyMap()
        runCatching {
            json.decodeFromString(
                MapSerializer(String.serializer(), IndicatorSeries.serializer()),
                raw
            )
        }.getOrDefault(emptyMap())
    }

    suspend fun ensureSeeded() {
        context.dataStore.edit { prefs ->
            if (prefs[Keys.INITIALIZED] == null) {
                prefs[Keys.RECORDS] = json.encodeToString(
                    ListSerializer(MedicalRecord.serializer()),
                    SampleData.seedRecords()
                )
                prefs[Keys.INDICATORS] = json.encodeToString(
                    MapSerializer(String.serializer(), IndicatorSeries.serializer()),
                    SampleData.seedIndicatorSeries()
                )
                prefs[Keys.INITIALIZED] = "true"
            }
        }
    }

    suspend fun addRecord(record: MedicalRecord) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.RECORDS]?.let {
                runCatching { json.decodeFromString(ListSerializer(MedicalRecord.serializer()), it) }
                    .getOrDefault(emptyList())
            } ?: emptyList()
            val updated = (listOf(record) + current)
            prefs[Keys.RECORDS] = json.encodeToString(ListSerializer(MedicalRecord.serializer()), updated)
        }
    }

    suspend fun deleteRecord(id: Long) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.RECORDS]?.let {
                runCatching { json.decodeFromString(ListSerializer(MedicalRecord.serializer()), it) }
                    .getOrDefault(emptyList())
            } ?: emptyList()
            val updated = current.filterNot { it.id == id }
            prefs[Keys.RECORDS] = json.encodeToString(ListSerializer(MedicalRecord.serializer()), updated)
        }
    }

    suspend fun addIndicatorPoint(indicatorName: String, unit: String, refMin: Double, refMax: Double, point: IndicatorPoint) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.INDICATORS]?.let {
                runCatching {
                    json.decodeFromString(MapSerializer(String.serializer(), IndicatorSeries.serializer()), it)
                }.getOrDefault(emptyMap())
            } ?: emptyMap()

            val existing = current[indicatorName]
            val updatedSeries = if (existing != null) {
                existing.copy(points = existing.points + point)
            } else {
                IndicatorSeries(
                    name = indicatorName,
                    unit = unit,
                    refMin = refMin,
                    refMax = refMax,
                    points = listOf(point)
                )
            }
            val updatedMap = current + (indicatorName to updatedSeries)
            prefs[Keys.INDICATORS] = json.encodeToString(
                MapSerializer(String.serializer(), IndicatorSeries.serializer()),
                updatedMap
            )
        }
    }
}
