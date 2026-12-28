package ru.kurs.atmosfera.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import java.io.IOException
import ru.kurs.atmosfera.domain.repository.Choices
import ru.kurs.atmosfera.domain.repository.WeatherPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import ru.kurs.atmosfera.domain.model.TemperatureUnit
import ru.kurs.atmosfera.domain.repository.WeatherRepository

class WeatherViewModel(
    private val repository: WeatherRepository,
    private val preferences: WeatherPreferences
) : ViewModel() {
    private val errors = Channel<Unit>(Channel.CONFLATED)
    val storageErrors = errors.receiveAsFlow()
    private val choices = preferences.choices.catch {
        if (it !is IOException) throw it
        errors.trySend(Unit)
        emit(Choices())
    }
    private val status = MutableStateFlow(Sync.READY)
    val state = combine(repository.snapshot, choices, status) { snapshot, prefs, sync ->
        val cities = snapshot.forecasts
        val id = cities.find { it.cityId == prefs.cityId }?.cityId ?: cities.firstOrNull()?.cityId.orEmpty()
        WeatherState(cities, id, prefs.unit, sync, snapshot.savedAt)
    }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            WeatherState(emptyList(), "", TemperatureUnit.CELSIUS, Sync.LOADING)
        )

    init {
        refresh()
    }

    fun refresh() {
        if (status.value == Sync.LOADING) return
        status.value = Sync.LOADING
        viewModelScope.launch {
            status.value = try {
                repository.refresh()
                Sync.READY
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                Sync.FAILED
            }
        }
    }

    private fun persist(write: suspend () -> Unit) {
        viewModelScope.launch {
            try {
                write()
            } catch (_: IOException) {
                errors.trySend(Unit)
            }
        }
    }

    fun select(cityId: String) {
        if (state.value.cities.any { it.cityId == cityId }) persist { preferences.select(cityId) }
    }

    fun setUnit(value: TemperatureUnit) {
        persist { preferences.setUnit(value) }
    }
}
