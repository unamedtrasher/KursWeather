package ru.kurs.atmosfera.domain.model

import kotlin.math.roundToInt

enum class WindUnit(val factor: Double) {
    MS(1.0), KMH(3.6), MPH(2.236936);
    fun convert(speed: Double) = speed * factor
}

enum class PressureUnit {
    MMHG, HPA;
    fun convert(mm: Int) = if (this == HPA) (mm / 0.75006168).roundToInt() else mm
}

enum class UpdateRate(val minutes: Int) {
    MANUAL(0), HALF_HOUR(30), HOURLY(60), THREE_HOURS(180);

    fun nextDelay(savedAt: Long, now: Long): Long? {
        if (savedAt <= 0) return 0
        if (this == MANUAL) return null
        if (now < savedAt) return 0
        return (minutes * 60000L - (now - savedAt)).coerceAtLeast(0)
    }
}
