package ru.kurs.atmosfera.ui

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import ru.kurs.atmosfera.R
import ru.kurs.atmosfera.domain.model.Conditions

enum class WeatherArt(
    @param:StringRes val title: Int,
    @param:DrawableRes val sky: Int,
    @param:DrawableRes val banner: Int,
    @param:DrawableRes val symbol: Int
) {
    PARTLY(R.string.partly, R.drawable.sky_0, R.drawable.city_0, R.drawable.wx_part),
    RAIN(R.string.rain, R.drawable.sky_1, R.drawable.city_1, R.drawable.wx_rain),
    CLEAR(R.string.clear, R.drawable.sky_2, R.drawable.city_2, R.drawable.wx_sun),
    CLOUDS(R.string.cloudy, R.drawable.sky_3, R.drawable.city_3, R.drawable.wx_cloud)
}

val Conditions.art: WeatherArt
    get() = when (this) {
        Conditions.PARTLY_CLOUDY -> WeatherArt.PARTLY
        Conditions.RAIN -> WeatherArt.RAIN
        Conditions.CLEAR -> WeatherArt.CLEAR
        Conditions.CLOUDY -> WeatherArt.CLOUDS
    }
