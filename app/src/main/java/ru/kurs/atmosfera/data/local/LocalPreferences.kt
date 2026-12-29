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
import ru.kurs.atmosfera.domain.model.WindUnit
import ru.kurs.atmosfera.domain.model.PressureUnit
import ru.kurs.atmosfera.domain.model.UpdateRate
import ru.kurs.atmosfera.domain.repository.Choices
import ru.kurs.atmosfera.domain.repository.WeatherPreferences

val Context.weatherSettings by preferencesDataStore(
    name = "weather",
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() }
)

class LocalPreferences(private val store: DataStore<Preferences>) : WeatherPreferences {
    private val city = stringPreferencesKey("city_id")
    private val wind = stringPreferencesKey("wind_unit")
    private val pressure = stringPreferencesKey("pressure_unit")
    private val rate = stringPreferencesKey("refresh_interval")
    private val scale = stringPreferencesKey("temperature_unit")

    override val choices = store.data.map { values ->
        val unit = TemperatureUnit.entries.find { it.name == values[scale] }
        Choices(
            values[city] ?: Choices().cityId, unit ?: TemperatureUnit.CELSIUS,
            WindUnit.entries.find { it.name == values[wind] } ?: WindUnit.MS,
            PressureUnit.entries.find { it.name == values[pressure] } ?: PressureUnit.MMHG,
            UpdateRate.entries.find { it.name == values[rate] } ?: UpdateRate.HOURLY
        )
    }

    override suspend fun setWind(value: WindUnit) {
        store.edit { it[wind] = value.name }
    }

    override suspend fun setPressure(value: PressureUnit) {
        store.edit { it[pressure] = value.name }
    }

    override suspend fun setRate(value: UpdateRate) {
        store.edit { it[rate] = value.name }
    }

    override suspend fun select(cityId: String) {
        store.edit { it[city] = cityId }
    }

    override suspend fun setUnit(unit: TemperatureUnit) {
        store.edit { it[scale] = unit.name }
    }
}
