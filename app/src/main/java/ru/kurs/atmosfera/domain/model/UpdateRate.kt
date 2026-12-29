package ru.kurs.atmosfera.domain.model

enum class UpdateRate(val minutes: Int) {
    MANUAL(0), HALF_HOUR(30), HOURLY(60), THREE_HOURS(180);

    fun nextDelay(savedAt: Long, now: Long): Long? {
        if (savedAt <= 0) return 0
        if (this == MANUAL) return null
        if (now < savedAt) return 0
        return (minutes * 60000L - (now - savedAt)).coerceAtLeast(0)
    }
}
