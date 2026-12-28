package ru.kurs.atmosfera.ui.settings

import android.os.Bundle
import android.view.View
import ru.kurs.atmosfera.R
import ru.kurs.atmosfera.databinding.FragmentSettingsBinding
import ru.kurs.atmosfera.domain.model.TemperatureUnit
import ru.kurs.atmosfera.ui.WeatherScreen

class SettingsFragment : WeatherScreen(R.layout.fragment_settings) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val units = FragmentSettingsBinding.bind(view).units
        observe { state ->
            units.check(if (state.unit == TemperatureUnit.CELSIUS) R.id.celsius else R.id.fahrenheit)
        }
        units.addOnButtonCheckedListener { _, id, checked ->
            if (checked) {
                model.setUnit(if (id == R.id.celsius) TemperatureUnit.CELSIUS else TemperatureUnit.FAHRENHEIT)
            }
        }
    }
}
