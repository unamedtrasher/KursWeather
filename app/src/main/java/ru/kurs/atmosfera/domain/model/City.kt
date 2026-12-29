package ru.kurs.atmosfera.domain.model

data class City(
    val id: String,
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val country: String = "RU"
)

val starterCities = listOf(
    City("izhevsk", "Ижевск", 56.85, 53.21),
    City("moscow", "Москва", 55.75, 37.62),
    City("sochi", "Сочи", 43.59, 39.72),
    City("kazan", "Казань", 55.79, 49.12)
)

fun City.samePlace(other: City): Boolean =
    id == other.id || (country == other.country &&
        kotlin.math.abs(latitude - other.latitude) < 0.06 &&
        kotlin.math.abs(longitude - other.longitude) < 0.06 &&
        (name.equals(other.name, true) || id.equals(other.name, true) || other.id.equals(name, true)))

fun starterMatches(query: String): List<City> {
    val term = query.trim()
    if (term.isEmpty()) return emptyList()
    return starterCities.filter { it.name.contains(term, true) || it.id.contains(term, true) }
}
