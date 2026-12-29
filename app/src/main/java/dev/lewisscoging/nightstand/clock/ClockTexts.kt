package dev.lewisscoging.nightstand.clock

/** What the clock shows: the time, and the optional date and next alarm for the line under it. */
data class ClockTexts(val time: String, val date: String?, val alarm: String?)
