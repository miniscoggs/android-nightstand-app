package dev.lewisscoging.nightstand.clock

import java.time.Duration
import java.time.Instant
import java.time.LocalTime
import java.time.ZonedDateTime

const val ALARM_LOOKAHEAD_HOURS = 25L

/**
 * The time of day the alarm rings, if it is due within [ALARM_LOOKAHEAD_HOURS] of [now];
 * otherwise null. [alarmEpochMillis] is null when no alarm is set.
 */
fun upcomingAlarmTime(now: ZonedDateTime, alarmEpochMillis: Long?): LocalTime? {
    if (alarmEpochMillis == null) return null
    val alarm = Instant.ofEpochMilli(alarmEpochMillis)
    val untilAlarm = Duration.between(now.toInstant(), alarm)
    val due = !untilAlarm.isNegative && untilAlarm <= Duration.ofHours(ALARM_LOOKAHEAD_HOURS)
    return if (due) alarm.atZone(now.zone).toLocalTime() else null
}
