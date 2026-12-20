package app.gpsstamp.stamp

import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Everything the stamp needs. lat and lng are null when there was no GPS fix. */
data class StampData(
    val takenAtUtcMillis: Long,
    val zoneId: String,
    val lat: Double?,
    val lng: Double?,
    val accuracyMeters: Float?,
)

/** Pure text formatting, no Android classes, so it can be unit tested on the JVM. */
object StampText {
    const val NO_LOCATION = "Location unavailable"

    fun coordinates(lat: Double?, lng: Double?): String =
        if (lat == null || lng == null) NO_LOCATION
        else String.format(Locale.US, "%.6f, %.6f", lat, lng)

    fun accuracy(meters: Float?): String? =
        meters?.let { String.format(Locale.US, "Accuracy ±%d m", Math.round(it)) }

    fun dateTime(utcMillis: Long, zoneId: String, clock24h: Boolean = true): String {
        val zdt: ZonedDateTime = Instant.ofEpochMilli(utcMillis).atZone(ZoneId.of(zoneId))
        val pattern = if (clock24h) "yyyy-MM-dd HH:mm:ss 'GMT'xxx" else "yyyy-MM-dd hh:mm:ss a 'GMT'xxx"
        return zdt.format(DateTimeFormatter.ofPattern(pattern, Locale.US))
    }

    /** The lines of the classic template, top to bottom. */
    fun classicLines(d: StampData): List<String> = buildList {
        add(coordinates(d.lat, d.lng))
        accuracy(d.accuracyMeters)?.let { add(it) }
        add(dateTime(d.takenAtUtcMillis, d.zoneId))
    }
}
