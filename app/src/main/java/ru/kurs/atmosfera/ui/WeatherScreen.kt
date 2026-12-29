package ru.kurs.atmosfera.ui

import androidx.annotation.LayoutRes
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.launch
import ru.kurs.atmosfera.MainActivity
import ru.kurs.atmosfera.R
import ru.kurs.atmosfera.domain.model.TemperatureUnit

abstract class WeatherScreen(@LayoutRes layout: Int) : Fragment(layout) {
    protected val host get() = requireActivity() as MainActivity
    protected val model get() = host.weather
    protected fun cityName(name: String): String {
        if (resources.configuration.locales[0].language != "en") return name
        val starter = ru.kurs.atmosfera.domain.model.starterCities.find { it.name == name }
        return starter?.id?.replaceFirstChar { it.uppercase() } ?: name
    }

    protected fun dateLabel(date: String, pattern: String = "EEEE, d MMMM"): String {
        val locale = resources.configuration.locales[0]
        val parsed = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.ROOT).parse(date) ?: return date
        return java.text.SimpleDateFormat(pattern, locale).format(parsed).replaceFirstChar { it.uppercase() }
    }


    protected fun observe(render: (WeatherState) -> Unit) {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                model.state.collect { render(it) }
            }
        }
    }

    protected fun savedTime(timestamp: Long): String =
        java.text.SimpleDateFormat("dd.MM.yyyy, HH:mm", java.util.Locale.ROOT).format(java.util.Date(timestamp))

    protected fun localDate(time: String): String {
        val date = java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm", java.util.Locale.ROOT).apply {
            timeZone = java.util.TimeZone.getTimeZone("UTC")
        }.parse(time) ?: return time
        return java.text.SimpleDateFormat("d MMMM, HH:mm", resources.configuration.locales[0]).apply {
            timeZone = java.util.TimeZone.getTimeZone("UTC")
        }.format(date)
    }

    protected fun TemperatureUnit.format(degrees: Int): String {
        val value = convert(degrees)
        return if (value == 0) getString(R.string.zero) else getString(R.string.temp, value)
    }
}
