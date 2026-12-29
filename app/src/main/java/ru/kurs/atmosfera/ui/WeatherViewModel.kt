package ru.kurs.atmosfera.ui

import ru.kurs.atmosfera.R
import ru.kurs.atmosfera.data.CityDirectory
import ru.kurs.atmosfera.domain.model.City
import ru.kurs.atmosfera.domain.model.starterMatches
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import retrofit2.HttpException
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
import ru.kurs.atmosfera.domain.model.WindUnit
import ru.kurs.atmosfera.domain.model.PressureUnit
import ru.kurs.atmosfera.domain.model.UpdateRate
import ru.kurs.atmosfera.domain.repository.WeatherRepository

data class CitySearch(
    val results: List<City> = emptyList(),
    val message: Int? = null,
    val busy: Boolean = false
)

class WeatherViewModel(
    private val repository: WeatherRepository,
    private val preferences: WeatherPreferences,
    private val directory: CityDirectory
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
        WeatherState(cities, id, prefs.unit, sync, snapshot.savedAt, prefs.wind, prefs.pressure, prefs.rate)
    }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            WeatherState(emptyList(), "", TemperatureUnit.CELSIUS, Sync.LOADING)
        )

    private var initialized = false
    private var lastAttempt = 0L

    suspend fun schedule() {
        val firstLaunch = !initialized
        if (firstLaunch) {
            status.value = Sync.LOADING
            try {
                repository.restore()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                errors.trySend(Unit)
            }
            status.value = Sync.CACHED
            initialized = true
        }
        var opening = firstLaunch
        choices.map { it.rate }.distinctUntilChanged().collectLatest { rate ->
            if (opening && rate != UpdateRate.MANUAL) refresh()
            opening = false
            while (true) {
                val saved = repository.snapshot.value.savedAt
                val now = System.currentTimeMillis()
                val remaining = rate.nextDelay(maxOf(saved, lastAttempt), now) ?: break
                if (remaining > 0) {
                    delay(remaining)
                } else {
                    refresh()
                    if (rate == UpdateRate.MANUAL) break
                    delay(1000)
                }
            }
        }
    }

    fun setWind(value: WindUnit) = persist { preferences.setWind(value) }
    fun setPressure(value: PressureUnit) = persist { preferences.setPressure(value) }
    fun setRate(value: UpdateRate) = persist { preferences.setRate(value) }

    fun refresh() {
        if (status.value == Sync.LOADING) return
        lastAttempt = System.currentTimeMillis()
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
    private var apiKey = ""
    val hasKey get() = apiKey.isNotEmpty()
    private var searchJob: Job? = null
    private val searchState = MutableStateFlow(CitySearch())
    val lookup = searchState.asStateFlow()

    fun changeKey(value: String) {
        apiKey = value.trim()
        resetSearch()
    }

    fun resetSearch() {
        searchJob?.cancel()
        if (searchJob != null || !lookup.value.busy) searchState.value = CitySearch()
        searchJob = null
    }

    fun search(query: String) {
        if (lookup.value.busy) return
        val term = query.trim()
        val local = starterMatches(term)
        val saved = state.value.cities
        val available = local.filter { city -> saved.none { it.cityId == city.id } }
        when {
            term.isEmpty() -> searchState.value = CitySearch(message = R.string.query_hint)
            available.isNotEmpty() -> searchState.value = CitySearch(available)
            local.isNotEmpty() || saved.any { it.city.equals(term, true) } ->
                searchState.value = CitySearch(message = R.string.exists)
            !hasKey -> searchState.value = CitySearch(message = R.string.need_key)
            else -> {
                searchState.value = CitySearch(busy = true)
                searchJob = viewModelScope.launch {
                    searchState.value = try {
                        val matches = directory.find(term, apiKey)
                        if (matches.isEmpty()) CitySearch(message = R.string.no_match) else CitySearch(matches)
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: HttpException) {
                        CitySearch(message = when (e.code()) {
                            401, 403 -> R.string.invalid_key
                            429 -> R.string.quota
                            else -> R.string.search_error
                        })
                    } catch (_: Exception) {
                        CitySearch(message = R.string.search_error)
                    }
                }
            }
        }
    }

    fun editCities(city: City? = null, removeId: String? = null) {
        if (lookup.value.busy) return
        searchJob = null
        searchState.value = CitySearch(busy = true)
        viewModelScope.launch {
            val result = try {
                if (city != null) {
                    if (repository.add(city)) {
                        status.value = Sync.READY
                        R.string.city_saved
                    } else R.string.exists
                } else {
                    val id = requireNotNull(removeId)
                    val selected = state.value.selectedId
                    if (repository.remove(id)) {
                        if (selected == id) select(repository.snapshot.value.forecasts.first().cityId)
                        R.string.city_removed
                    } else R.string.last_city
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                if (city != null) R.string.add_error else R.string.remove_error
            }
            searchState.value = CitySearch(message = result)
        }
    }
}
