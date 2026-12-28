package ru.kurs.atmosfera.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import ru.kurs.atmosfera.domain.model.TemperatureUnit
import ru.kurs.atmosfera.domain.repository.WeatherRepository

class WeatherViewModel(private val repository: WeatherRepository) : ViewModel() {
    private val unit = MutableStateFlow(TemperatureUnit.CELSIUS)
    private val status = MutableStateFlow(Sync.READY)
    val state = combine(repository.forecasts, repository.selectedId, unit, status, ::WeatherState)
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            WeatherState(repository.forecasts.value, repository.selectedId.value, unit.value, Sync.LOADING)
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

    fun select(cityId: String) = repository.select(cityId)

    fun setUnit(value: TemperatureUnit) {
        unit.value = value
    }
}
