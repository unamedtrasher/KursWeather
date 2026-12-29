package ru.kurs.atmosfera.domain.model

import kotlin.math.roundToInt

enum class PressureUnit {
    MMHG, HPA;
    fun convert(mm: Int) = if (this == HPA) (mm / 0.75006168).roundToInt() else mm
}
