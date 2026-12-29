package ru.kurs.atmosfera.ui.settings

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatDelegate
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import ru.kurs.atmosfera.R
import ru.kurs.atmosfera.databinding.FragmentSettingsBinding
import ru.kurs.atmosfera.domain.model.PressureUnit
import ru.kurs.atmosfera.domain.model.TemperatureUnit
import ru.kurs.atmosfera.domain.model.UpdateRate
import ru.kurs.atmosfera.domain.model.WindUnit
import ru.kurs.atmosfera.ui.Appearance
import ru.kurs.atmosfera.ui.WeatherScreen

class SettingsFragment : WeatherScreen(R.layout.fragment_settings) {
    private fun choose(title: Int, options: Int, selected: Int, save: (Int) -> Unit) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(title)
            .setSingleChoiceItems(options, selected) { dialog, index ->
                dialog.dismiss()
                if (index != selected) save(index)
            }
            .setNegativeButton(R.string.cancel_city, null)
            .show()
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val appearance = Appearance(requireContext())
        with(FragmentSettingsBinding.bind(view)) {
            val modes = mapOf(
                light to AppCompatDelegate.MODE_NIGHT_NO,
                dark to AppCompatDelegate.MODE_NIGHT_YES,
                system to AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
            )
            modes.forEach { (button, mode) ->
                button.isSelected = appearance.mode == mode
                button.setOnClickListener {
                    modes.keys.forEach { it.isSelected = it == button }
                    appearance.applyMode(mode)
                }
            }
            val tags = listOf("ru", "en")
            val current = tags.indexOf(appearance.language)
            languageValue.text = resources.getStringArray(R.array.languages)[current]
            language.setOnClickListener {
                choose(R.string.language, R.array.languages, current) {
                    appearance.setLanguage(tags[it])
                    requireActivity().recreate()
                }
            }
            celsius.setOnClickListener { model.setUnit(TemperatureUnit.CELSIUS) }
            fahrenheit.setOnClickListener { model.setUnit(TemperatureUnit.FAHRENHEIT) }
            wind.setOnClickListener {
                choose(R.string.wind_speed, R.array.wind_units, model.state.value.wind.ordinal) {
                    model.setWind(WindUnit.entries[it])
                }
            }
            pressure.setOnClickListener {
                choose(R.string.pressure, R.array.pressure_units, model.state.value.pressure.ordinal) {
                    model.setPressure(PressureUnit.entries[it])
                }
            }
            interval.setOnClickListener {
                choose(R.string.update_rate, R.array.rates, model.state.value.rate.ordinal) {
                    model.setRate(UpdateRate.entries[it])
                }
            }
            about.setOnClickListener {
                MaterialAlertDialogBuilder(requireContext())
                    .setTitle(R.string.version)
                    .setMessage(R.string.about_body)
                    .setPositiveButton(R.string.close, null)
                    .show()
            }
            observe { state ->
                celsius.isSelected = state.unit == TemperatureUnit.CELSIUS
                fahrenheit.isSelected = state.unit == TemperatureUnit.FAHRENHEIT
                windValue.text = resources.getStringArray(R.array.wind_units)[state.wind.ordinal]
                pressureValue.text = resources.getStringArray(R.array.pressure_units)[state.pressure.ordinal]
                intervalValue.text = resources.getStringArray(R.array.rates)[state.rate.ordinal]
                saved.text = getString(R.string.saved, savedTime(state.savedAt))
            }
        }
    }
}
