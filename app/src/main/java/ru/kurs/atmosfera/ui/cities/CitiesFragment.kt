package ru.kurs.atmosfera.ui.cities

import android.os.Bundle
import android.view.View
import androidx.core.view.isVisible
import ru.kurs.atmosfera.R
import ru.kurs.atmosfera.databinding.CityItemBinding
import ru.kurs.atmosfera.databinding.FragmentCitiesBinding
import ru.kurs.atmosfera.ui.WeatherScreen
import ru.kurs.atmosfera.ui.art

class CitiesFragment : WeatherScreen(R.layout.fragment_cities) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val entries = FragmentCitiesBinding.bind(view).entries
        observe { state ->
            entries.removeAllViews()
            state.cities.forEach { city ->
                with(CityItemBinding.inflate(layoutInflater, entries, true)) {
                    name.text = city.city
                    check.isVisible = city.cityId == state.selectedId
                    banner.setImageResource(city.conditions.art.banner)
                    temperature.text = state.unit.format(city.temperature)
                    condition.setText(city.conditions.art.title)
                    range.text = getString(R.string.span, state.unit.format(city.maximum), state.unit.format(city.minimum))
                    root.setOnClickListener {
                        model.select(city.cityId)
                        host.showWeather()
                    }
                }
            }
        }
    }
}
