package com.mrvisiontech.banglacalendar

import java.time.*

/** Countdown based solely on saved India/IST timings, never estimated prayer times. */
object PrayerCountdown {
    val zone: ZoneId = ZoneId.of("Asia/Kolkata")
    val prayers = listOf("ফজর", "যোহর", "আসর", "মাগরিব", "ইশা")
    data class Target(val name: String, val at: ZonedDateTime)
    private val clock = Regex("^([0-9]{1,2}):([0-9]{2})(?:\\s*\\([^)]*\\))?$")
    fun key(city: String, date: LocalDate, method: Int, school: Int): String =
        if (method == 1 && school == 1) "prayer_${date}_${city}" else "prayer_${date}_${city}_${method}_${school}"
    fun parse(raw: String?): Map<String, LocalTime> = buildMap {
        raw?.lineSequence()?.forEach { line ->
            val name = line.substringBefore(':').trim()
            if (name !in prayers) return@forEach
            val match = clock.matchEntire(line.substringAfter(':').trim()) ?: return@forEach
            runCatching { LocalTime.of(match.groupValues[1].toInt(), match.groupValues[2].toInt()) }.getOrNull()?.let { put(name, it) }
        }
    }
    fun next(now: ZonedDateTime, names: List<String> = prayers, cached: (LocalDate) -> String?): Target? {
        val local = now.withZoneSameInstant(zone)
        for (offset in 0L..1L) {
            val date = local.toLocalDate().plusDays(offset)
            val times = parse(cached(date))
            if (names.any { it !in times }) return null
            val future = names.map { Target(it, date.atTime(times.getValue(it)).atZone(zone)) }
                .filter { it.at.isAfter(local) }.minByOrNull { it.at }
            if (future != null) return future
        }
        return null
    }
    fun remaining(now: ZonedDateTime, target: Target): String {
        val sec = (Duration.between(now, target.at).toMillis().coerceAtLeast(0) + 999) / 1000
        return String.format(java.util.Locale.ROOT, "%02d:%02d:%02d", sec / 3600, sec / 60 % 60, sec % 60)
            .map { if (it in '0'..'9') "০১২৩৪৫৬৭৮৯"[it-'0'] else it }.joinToString("")
    }
}
