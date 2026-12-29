package ru.kurs.atmosfera.ui.details

import android.os.Bundle
import android.view.View
import androidx.core.view.isVisible
import androidx.navigation.fragment.findNavController
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import ru.kurs.atmosfera.R
import ru.kurs.atmosfera.databinding.FragmentDetailsBinding
import ru.kurs.atmosfera.databinding.HourItemBinding
import ru.kurs.atmosfera.domain.model.Hour
import ru.kurs.atmosfera.domain.model.currentHour
import ru.kurs.atmosfera.domain.model.daylightMinutes
import ru.kurs.atmosfera.domain.model.onDate
import ru.kurs.atmosfera.domain.model.preferred
import ru.kurs.atmosfera.ui.WeatherScreen
import ru.kurs.atmosfera.ui.WeatherState
import ru.kurs.atmosfera.ui.art

class DetailsFragment : WeatherScreen(R.layout.fragment_details) {
    private var selectedDate: String? = null
    private var selectedTime: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val selection = savedInstanceState ?: arguments
        selectedDate = selection?.getString("date")
        selectedTime = selection?.getString("timestamp")
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putString("date", selectedDate)
        outState.putString("timestamp", selectedTime)
        super.onSaveInstanceState(outState)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val binding = FragmentDetailsBinding.bind(view)
        binding.back.setOnClickListener { findNavController().navigateUp() }
        binding.calendar.setOnClickListener {
            val dates = model.state.value.current?.days ?: return@setOnClickListener
            MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.pick_day)
                .setItems(dates.map { dateLabel(it.date) }.toTypedArray()) { _, index ->
                    selectedDate = dates[index].date
                    selectedTime = null
                    binding.showDay(model.state.value)
                }.show()
        }
        observe { binding.showDay(it) }
    }

    private fun FragmentDetailsBinding.showDay(state: WeatherState) {
        val data = state.current ?: return
        val target = data.days.find { it.date == selectedDate } ?: data.days.firstOrNull() ?: return
        selectedDate = target.date
        city.text = cityName(data.city)
        day.text = dateLabel(target.date)
        val samples = data.onDate(target.date)
        val active = samples.preferred(selectedTime, data.currentHour)
        val today = target.date == data.localTime.substringBefore('T')
        sunrise.text = target.sunrise ?: if (today) data.sunrise else "—"
        sunset.text = target.sunset ?: if (today) data.sunset else "—"
        val length = daylightMinutes(sunrise.text.toString(), sunset.text.toString())
        duration.text = length?.let { getString(R.string.duration, it / 60, it % 60) } ?: "—"
        arc.isVisible = length != null
        updated.text = getString(R.string.saved, savedTime(state.savedAt))
        chart.isVisible = samples.isNotEmpty()
        timeline.isVisible = samples.isNotEmpty()
        hours.removeAllViews()
        samples.forEach { sample ->
            val item = HourItemBinding.inflate(layoutInflater, hours, true)
            item.time.text = getString(R.string.hour, sample.hour)
            item.degrees.text = state.unit.format(sample.temperature)
            item.icon.setImageResource(sample.conditions.art.symbol)
            item.icon.contentDescription = getString(sample.conditions.art.title)
            item.root.setOnClickListener { showHour(state, samples, sample) }
        }
        showHour(state, samples, active)
    }

    private fun FragmentDetailsBinding.showHour(state: WeatherState, samples: List<Hour>, sample: Hour?) {
        val data = state.current ?: return
        val unit = state.unit
        selectedTime = sample?.timestamp
        chart.render(samples, unit, sample)
        samples.forEachIndexed { index, point ->
            val item = hours.getChildAt(index)
            item.isSelected = point == sample
            item.setBackgroundResource(if (item.isSelected) R.drawable.tint else 0)
            if (item.isSelected) timeline.post { timeline.scrollTo(item.left - (timeline.width - item.width) / 2, 0) }
        }
        val current = sample?.timestamp == data.currentHour
        summary.text = if (sample == null) getString(R.string.no_hours) else {
            val info = listOfNotNull(
                getString(R.string.hour, sample.hour) + "  ·  " + getString(sample.conditions.art.title),
                sample.feels?.let { getString(R.string.feels, unit.format(it)) },
                sample.precipitation?.let { getString(R.string.rain_probability, it) }
            )
            info.take(2).joinToString("  ·  ") + info.drop(2).joinToString("", prefix = if (info.size > 2) "\n" else "")
        }
        val speed = if (current) data.wind else sample?.wind
        val moisture = if (current) data.humidity else sample?.humidity
        val millimeters = if (current) data.pressure else sample?.pressure
        val index = if (current) data.uv else sample?.uv
        wind.text = speed?.let { getString(R.string.speed_value, state.wind.convert(it), resources.getStringArray(R.array.wind_units)[state.wind.ordinal]) } ?: "—"
        humidity.text = moisture?.let { getString(R.string.humidity_value, it) } ?: "—"
        pressure.text = millimeters?.let { getString(R.string.air_value, state.pressure.convert(it), resources.getStringArray(R.array.pressure_units)[state.pressure.ordinal]) } ?: "—"
        uv.text = index?.toString() ?: "—"
        direction.text = sample?.direction?.let { resources.getStringArray(R.array.compass)[((it + 22) / 45) % 8] } ?: "—"
        dew.text = sample?.dew?.let { getString(R.string.dew, unit.format(it)) } ?: "—"
        val previous = sample?.let { samples.find { point -> point.hour == it.hour - 1 }?.pressure }
        trend.text = when {
            previous == null || millimeters == null -> "—"
            millimeters > previous -> getString(R.string.up)
            millimeters < previous -> getString(R.string.down)
            else -> getString(R.string.stable)
        }
        level.text = index?.let {
            val band = when (it) {
                in 0..2 -> 0
                in 3..5 -> 1
                in 6..7 -> 2
                in 8..10 -> 3
                else -> 4
            }
            resources.getStringArray(R.array.uv_levels)[band]
        } ?: "—"
        val start = sunrise.text.toString()
        val length = daylightMinutes(start, sunset.text.toString())
        arc.fraction = if (length == null || sample == null) null else {
            val minutes = start.substringBefore(':').toInt() * 60 + start.substringAfter(':').toInt()
            (sample.hour * 60 - minutes).toFloat() / length
        }
    }
}
