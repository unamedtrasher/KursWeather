package ru.kurs.atmosfera

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import ru.kurs.atmosfera.data.local.LocalPreferences
import ru.kurs.atmosfera.domain.model.TemperatureUnit
import ru.kurs.atmosfera.domain.model.PressureUnit
import ru.kurs.atmosfera.domain.model.WindUnit
import ru.kurs.atmosfera.domain.model.UpdateRate
import ru.kurs.atmosfera.domain.repository.Choices

class PreferencesTest {
    @get:Rule val folder = TemporaryFolder()

    @Test
    fun settingsSurviveClosingAndReopeningFile() = runBlocking {
        val file = folder.root.resolve("weather.preferences_pb")
        suspend fun open(block: suspend (LocalPreferences) -> Unit) {
            val job = Job()
            try {
                val store = PreferenceDataStoreFactory.create(scope = CoroutineScope(job + Dispatchers.IO)) { file }
                block(LocalPreferences(store))
            } finally {
                job.cancelAndJoin()
            }
        }
        open {
            assertEquals(Choices(), it.choices.first())
            it.select("sochi")
            it.setUnit(TemperatureUnit.FAHRENHEIT)
            it.setWind(WindUnit.KMH)
            it.setPressure(PressureUnit.HPA)
            it.setRate(UpdateRate.MANUAL)
        }
        open {
            assertEquals(Choices("sochi", TemperatureUnit.FAHRENHEIT, WindUnit.KMH, PressureUnit.HPA, UpdateRate.MANUAL), it.choices.first())
        }
    }
}
