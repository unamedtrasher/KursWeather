package ru.kurs.atmosfera.ui.details

import android.os.Bundle
import android.view.View
import androidx.navigation.fragment.findNavController
import ru.kurs.atmosfera.R
import ru.kurs.atmosfera.databinding.FragmentDetailsBinding
import ru.kurs.atmosfera.ui.WeatherScreen

class DetailsFragment : WeatherScreen(R.layout.fragment_details) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        with(FragmentDetailsBinding.bind(view)) {
            back.setOnClickListener { findNavController().navigateUp() }
            observe { state ->
                val data = state.current ?: return@observe
                day.text = localDate(data.localTime)
                city.text = data.city
                wind.text = getString(R.string.wind_value, data.wind)
                humidity.text = getString(R.string.humidity_value, data.humidity)
                pressure.text = getString(R.string.pressure_value, data.pressure)
                uv.text = data.uv?.toString() ?: "—"
                sunrise.text = data.sunrise
                sunset.text = data.sunset
            }
        }
    }
}
