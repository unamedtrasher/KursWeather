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

    protected fun observe(render: (WeatherState) -> Unit) {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                model.state.collect { render(it) }
            }
        }
    }

    protected fun TemperatureUnit.format(degrees: Int): String {
        val value = convert(degrees)
        return if (value == 0) getString(R.string.zero) else getString(R.string.temp, value)
    }
}
