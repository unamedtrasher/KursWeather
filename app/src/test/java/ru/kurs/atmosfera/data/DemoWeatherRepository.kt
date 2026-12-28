package ru.kurs.atmosfera.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import ru.kurs.atmosfera.domain.model.Conditions
import ru.kurs.atmosfera.domain.model.Forecast
import ru.kurs.atmosfera.domain.model.Hour
import ru.kurs.atmosfera.domain.repository.WeatherRepository

class DemoWeatherRepository : WeatherRepository {
    private val samples = listOf(
        Forecast("izhevsk", "Ижевск", 23, 22, Conditions.PARTLY_CLOUDY, 14, 25,
            3.2, 54, 748, 4, "03:38", "21:15", hours(Conditions.PARTLY_CLOUDY, 23, 24, 25, 24, 22, 21)),
        Forecast("moscow", "Москва", 17, 16, Conditions.RAIN, 12, 19,
            4.1, 81, 742, 2, "03:44", "21:17", hours(Conditions.RAIN, 17, 17, 18, 19, 17, 16)),
        Forecast("sochi", "Сочи", 28, 30, Conditions.CLEAR, 21, 29,
            2.4, 67, 757, 8, "04:36", "20:08", hours(Conditions.CLEAR, 28, 29, 29, 28, 27, 26)),
        Forecast("kazan", "Казань", 21, 20, Conditions.CLOUDY, 13, 23,
            3.8, 63, 752, 3, "03:03", "20:31", hours(Conditions.CLOUDY, 21, 22, 23, 23, 21, 20))
    )
    private val selection = MutableStateFlow(samples.first().cityId)
    override val forecasts = MutableStateFlow(samples).asStateFlow()
    override val selectedId = selection.asStateFlow()

    override suspend fun refresh() = Unit

    override fun select(cityId: String) {
        if (samples.any { it.cityId == cityId }) selection.value = cityId
    }

    private fun hours(weather: Conditions, vararg temperatures: Int) =
        temperatures.mapIndexed { index, degrees ->
            val condition = when {
                weather == Conditions.PARTLY_CLOUDY && index in 2..3 -> Conditions.CLEAR
                weather == Conditions.PARTLY_CLOUDY && index == 5 -> Conditions.CLOUDY
                else -> weather
            }
            Hour(14 + index, degrees, condition)
        }
}
