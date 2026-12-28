package ru.kurs.atmosfera.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.map
import ru.kurs.atmosfera.domain.model.TemperatureUnit
import ru.kurs.atmosfera.domain.repository.Choices
import ru.kurs.atmosfera.domain.repository.WeatherPreferences

val Context.weatherSettings by preferencesDataStore(
    name = "weather",
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() }
)

class LocalPreferences(private val store: DataStore<Preferences>) : WeatherPreferences {
    private val city = stringPreferencesKey("city_id")
    private val scale = stringPreferencesKey("temperature_unit")

    override val choices = store.data.map { values ->
        val unit = TemperatureUnit.entries.find { it.name == values[scale] }
        Choices(values[city] ?: Choices().cityId, unit ?: TemperatureUnit.CELSIUS)
    }

    override suspend fun select(cityId: String) {
        store.edit { it[city] = cityId }
    }

    override suspend fun setUnit(unit: TemperatureUnit) {
        store.edit { it[scale] = unit.name }
    }
}
