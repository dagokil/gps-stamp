package app.gpsstamp

import app.gpsstamp.stamp.StampData
import app.gpsstamp.stamp.StampText
import org.junit.Assert.assertEquals
import org.junit.Test

class StampTextTest {
    @Test fun coordinatesUseSixDecimals() =
        assertEquals("-6.200000, 106.816666", StampText.coordinates(-6.2, 106.816666))

    @Test fun missingFixNeverPrintsZeroZero() {
        assertEquals(StampText.NO_LOCATION, StampText.coordinates(null, null))
        assertEquals(StampText.NO_LOCATION, StampText.coordinates(1.0, null))
    }

    @Test fun accuracyRounds() = assertEquals("Accuracy ±8 m", StampText.accuracy(7.6f))

    @Test fun localTimeShowsZone() =
        // 2026-12-20 09:00:00 UTC is 16:00 in Jakarta (+07:00)
        assertEquals(
            "2026-12-20 16:00:00 GMT+07:00",
            StampText.dateTime(1_797_757_200_000L, "Asia/Jakarta"),
        )

    @Test fun classicLinesWithoutFixStillHaveTime() {
        val lines = StampText.classicLines(StampData(1_797_757_200_000L, "UTC", null, null, null))
        assertEquals(listOf(StampText.NO_LOCATION, "2026-12-20 09:00:00 GMT+00:00"), lines)
    }
}
