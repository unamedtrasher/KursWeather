package ru.kurs.atmosfera.ui.weather

import android.os.Bundle
import android.view.View
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import androidx.navigation.fragment.findNavController
import ru.kurs.atmosfera.R
import ru.kurs.atmosfera.databinding.DayItemBinding
import ru.kurs.atmosfera.databinding.FragmentWeatherBinding
import ru.kurs.atmosfera.databinding.HourItemBinding
import ru.kurs.atmosfera.domain.model.currentHour
import ru.kurs.atmosfera.domain.model.upcoming
import ru.kurs.atmosfera.ui.Sync
import ru.kurs.atmosfera.ui.WeatherScreen
import ru.kurs.atmosfera.ui.WeatherState
import ru.kurs.atmosfera.ui.art

class WeatherFragment : WeatherScreen(R.layout.fragment_weather) {
    private var expanded = false

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putBoolean("expanded", expanded)
        super.onSaveInstanceState(outState)
    }

    private fun open(date: String, timestamp: String? = null) {
        val nav = findNavController()
        if (nav.currentDestination?.id == R.id.overview) {
            nav.navigate(R.id.show_details, bundleOf("date" to date, "timestamp" to timestamp))
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        expanded = savedInstanceState?.getBoolean("expanded") ?: expanded
        with(FragmentWeatherBinding.bind(view)) {
            refresh.setOnClickListener { model.refresh() }
            expand.setOnClickListener {
                expanded = !expanded
                bindDays(model.state.value)
            }
            observe { state ->
                val data = state.current ?: return@observe
                val unit = state.unit
                day.text = localDate(data.localTime)
                sky.setBackgroundResource(data.conditions.art.sky)
                val dark = resources.configuration.uiMode and android.content.res.Configuration.UI_MODE_NIGHT_MASK == android.content.res.Configuration.UI_MODE_NIGHT_YES
                sky.background.mutate().colorFilter = if (dark) android.graphics.PorterDuffColorFilter(0x940B1833.toInt(), android.graphics.PorterDuff.Mode.SRC_ATOP) else null
                city.text = cityName(data.city)
                temperature.text = unit.format(data.temperature)
                condition.setText(data.conditions.art.title)
                feels.text = getString(R.string.feels, unit.format(data.feelsLike))
                forecast.setOnClickListener { open(data.localTime.substringBefore('T'), data.currentHour) }
                hours.removeAllViews()
                data.upcoming().forEachIndexed { index, sample ->
                    with(HourItemBinding.inflate(layoutInflater, hours, true)) {
                        if (index == 0) root.setBackgroundResource(R.drawable.tint)
                        time.text = if (index == 0 && state.sync == Sync.READY) getString(R.string.now)
                            else getString(R.string.hour, sample.hour)
                        icon.setImageResource(sample.conditions.art.symbol)
                        icon.contentDescription = getString(sample.conditions.art.title)
                        degrees.text = unit.format(sample.temperature)
                        root.setOnClickListener { open(sample.timestamp.substringBefore('T'), sample.timestamp) }
                    }
                }
                bindDays(state)
            }
        }
    }

    private fun FragmentWeatherBinding.bindDays(state: WeatherState) {
        val list = state.current?.days ?: return
        val minimum = list.mapNotNull { it.minimum }.minOrNull() ?: 0
        val maximum = list.mapNotNull { it.maximum }.maxOrNull() ?: 0
        period.text = getString(R.string.period, list.size)
        expand.isVisible = list.size > 5
        expand.setText(if (expanded) R.string.collapse else R.string.all_days)
        days.removeAllViews()
        list.take(if (expanded) list.size else 5).forEachIndexed { i, item ->
            with(DayItemBinding.inflate(layoutInflater, days, true)) {
                date.text = when {
                    state.sync != Sync.READY -> dateLabel(item.date, "d MMM")
                    i == 0 -> getString(R.string.today)
                    i == 1 -> getString(R.string.tomorrow)
                    else -> dateLabel(item.date, "EEE, d")
                }
                icon.isVisible = item.conditions != null
                item.conditions?.art?.let {
                    icon.setImageResource(it.symbol)
                    icon.contentDescription = getString(it.title)
                }
                low.text = item.minimum?.let { state.unit.format(it) } ?: "—"
                high.text = item.maximum?.let { state.unit.format(it) } ?: "—"
                bar.isVisible = item.minimum != null && item.maximum != null
                if (item.minimum != null && item.maximum != null) {
                    bar.setRange(item.minimum, item.maximum, minimum, maximum)
                }
                root.setOnClickListener { open(item.date) }
            }
        }
    }
}
