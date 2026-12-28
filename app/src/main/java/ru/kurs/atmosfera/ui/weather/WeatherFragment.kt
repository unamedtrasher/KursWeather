package ru.kurs.atmosfera.ui.weather

import android.os.Bundle
import android.view.View
import androidx.navigation.fragment.findNavController
import ru.kurs.atmosfera.R
import ru.kurs.atmosfera.databinding.FragmentWeatherBinding
import ru.kurs.atmosfera.databinding.HourItemBinding
import ru.kurs.atmosfera.ui.WeatherScreen
import ru.kurs.atmosfera.ui.art
import ru.kurs.atmosfera.ui.Sync

class WeatherFragment : WeatherScreen(R.layout.fragment_weather) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        with(FragmentWeatherBinding.bind(view)) {
            refresh.setOnClickListener { model.refresh() }
            forecast.setOnClickListener {
                val nav = findNavController()
                if (nav.currentDestination?.id == R.id.overview) nav.navigate(R.id.show_details)
            }
            observe { state ->
                val data = state.current ?: return@observe
                val unit = state.unit
                val cached = state.sync != Sync.READY
                day.text = localDate(data.localTime)
                rangeLabel.text = if (cached) getString(R.string.cached_day, day.text.toString().substringBefore(","))
                    else getString(R.string.today)
                sky.setBackgroundResource(data.conditions.art.sky)
                city.text = data.city
                temperature.text = unit.format(data.temperature)
                condition.setText(data.conditions.art.title)
                feels.text = getString(R.string.feels, unit.format(data.feelsLike))
                range.text = getString(R.string.span, unit.format(data.maximum), unit.format(data.minimum))
                hours.removeAllViews()
                data.hours.take(24).forEachIndexed { index, sample ->
                    with(HourItemBinding.inflate(layoutInflater, hours, true)) {
                        if (index == 0) root.setBackgroundResource(R.drawable.tint)
                        time.text = if (index == 0 && !cached) getString(R.string.now) else getString(R.string.hour, sample.hour)
                        icon.setImageResource(sample.conditions.art.symbol)
                        icon.contentDescription = getString(sample.conditions.art.title)
                        degrees.text = unit.format(sample.temperature)
                    }
                }
            }
        }
    }
}
