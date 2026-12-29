package dev.lewisscoging.nightstand.settings

private const val AOD_MODE_OFF = 0
private const val AOD_TAP_TO_SHOW = 1

/** What the phone's Always On Display (AOD) is set to do. */
sealed interface AodState {
    /** Not a Samsung phone, or the settings could not be read. */
    data object Unknown : AodState

    data object Off : AodState

    /** On with no fixed hours: always, on tap, or for notifications. */
    data object On : AodState

    /** On only between these times, as minutes since midnight. */
    data class Scheduled(val startMinutes: Int, val endMinutes: Int) : AodState
}

/** Interprets the raw Samsung settings; null means missing or unreadable. */
fun aodStateOf(mode: Int?, tapToShow: Int?, startMinutes: Int?, endMinutes: Int?): AodState = when {
    mode == null -> AodState.Unknown

    mode == AOD_MODE_OFF -> AodState.Off

    tapToShow == AOD_TAP_TO_SHOW -> AodState.On

    startMinutes == null || endMinutes == null || startMinutes == endMinutes -> AodState.On

    startMinutes !in MINUTE_OF_DAY_RANGE || endMinutes !in MINUTE_OF_DAY_RANGE -> AodState.On

    else -> AodState.Scheduled(startMinutes, endMinutes)
}

/** While AOD is on, its own hours decide when Nightstand runs, so the times cannot be edited. */
val AodState.locksTimes: Boolean
    get() = this is AodState.On || this is AodState.Scheduled

/** With AOD on a schedule, Nightstand runs in the hours AOD is off; otherwise nothing changes. */
fun NightstandSettings.withAodHours(aod: AodState): NightstandSettings =
    if (aod is AodState.Scheduled) {
        copy(startTime = aod.endMinutes, endTime = aod.startMinutes)
    } else {
        this
    }
