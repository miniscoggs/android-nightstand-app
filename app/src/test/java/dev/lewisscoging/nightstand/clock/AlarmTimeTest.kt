package dev.lewisscoging.nightstand.clock

import java.time.Duration
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AlarmTimeTest {
    private val now = ZonedDateTime.of(2026, 12, 29, 23, 0, 0, 0, ZoneId.of("Europe/London"))

    private fun alarmIn(duration: Duration): Long = now.plus(duration).toInstant().toEpochMilli()

    @Test
    fun noAlarmGivesNothing() = assertNull(upcomingAlarmTime(now, null))

    @Test
    fun alarmTomorrowMorningShowsItsLocalTime() =
        assertEquals(LocalTime.of(7, 0), upcomingAlarmTime(now, alarmIn(Duration.ofHours(8))))

    @Test
    fun alarmExactlyAtTheLimitStillShows() = assertEquals(
        LocalTime.MIDNIGHT,
        upcomingAlarmTime(now, alarmIn(Duration.ofHours(ALARM_LOOKAHEAD_HOURS)))
    )

    @Test
    fun alarmPastTheLimitIsLeftOut() = assertNull(
        upcomingAlarmTime(now, alarmIn(Duration.ofHours(ALARM_LOOKAHEAD_HOURS).plusMinutes(1)))
    )

    @Test
    fun alarmAlreadyPassedIsLeftOut() =
        assertNull(upcomingAlarmTime(now, alarmIn(Duration.ofMinutes(-1))))
}
