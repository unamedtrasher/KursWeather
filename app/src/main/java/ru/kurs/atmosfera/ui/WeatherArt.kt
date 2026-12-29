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
    SNOW(R.string.snow, R.drawable.sky_3, R.drawable.city_3, R.drawable.snow),
    STORM(R.string.storm, R.drawable.sky_1, R.drawable.city_1, R.drawable.storm),
    FOG(R.string.fog, R.drawable.sky_3, R.drawable.city_3, R.drawable.wx_cloud),
    UNKNOWN(R.string.unknown, R.drawable.sky_3, R.drawable.city_3, R.drawable.wx_cloud),
    CLOUDS(R.string.cloudy, R.drawable.sky_3, R.drawable.city_3, R.drawable.wx_cloud)
}

val Conditions.art: WeatherArt
    get() = when (this) {
        Conditions.PARTLY_CLOUDY -> WeatherArt.PARTLY
        Conditions.RAIN -> WeatherArt.RAIN
        Conditions.CLEAR -> WeatherArt.CLEAR
        Conditions.SNOW -> WeatherArt.SNOW
        Conditions.STORM -> WeatherArt.STORM
        Conditions.FOG -> WeatherArt.FOG
        Conditions.UNKNOWN -> WeatherArt.UNKNOWN
        Conditions.CLOUDY -> WeatherArt.CLOUDS
    }
