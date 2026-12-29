package dev.lewisscoging.nightstand.standby

import android.os.SystemClock

/**
 * What Nightstand is showing right now, shared by the parts of this process. Main thread only.
 * It lets a power press while Nightstand is showing turn the screen off for good.
 */
internal object NightstandSession {
    /** Closes the power-button clock; null while it is not showing. */
    var closeClock: (() -> Unit)? = null

    private var dreaming = false
    private var dreamEndedAtMillis: Long? = null

    fun onDreamStarted() {
        dreaming = true
    }

    fun onDreamStopped() {
        dreaming = false
        dreamEndedAtMillis = SystemClock.elapsedRealtime()
    }

    fun dreamWasShowing(): Boolean = screenOffEndedDream(
        dreaming = dreaming,
        millisSinceDreamEnded = dreamEndedAtMillis?.let { SystemClock.elapsedRealtime() - it }
    )
}
