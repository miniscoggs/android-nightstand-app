package dev.lewisscoging.nightstand.standby

import dev.lewisscoging.nightstand.core.isWithinWindow
import dev.lewisscoging.nightstand.settings.NightstandSettings

/** A dream ending this shortly before the screen went off means the power button ended it. */
const val DREAM_JUST_ENDED_MS = 3_000L

/** Whether the power button should bring up the clock at [nowMinutes], as minutes since midnight. */
fun NightstandSettings.powerButtonStartsClock(nowMinutes: Int): Boolean =
    enabled && powerButton && isWithinWindow(nowMinutes, startTime, endTime)

/** True when the screen going off closed a running dream; [millisSinceDreamEnded] is null if none. */
fun screenOffEndedDream(dreaming: Boolean, millisSinceDreamEnded: Long?): Boolean =
    dreaming || (millisSinceDreamEnded != null && millisSinceDreamEnded < DREAM_JUST_ENDED_MS)
