package dev.lewisscoging.nightstand.dream

import android.content.Context
import androidx.core.content.edit

private const val FILE_NAME = "dream_log"
private const val KEY_LAST_STARTED = "last_started"
private const val KEY_LAST_STOPPED = "last_stopped"
private const val NEVER = 0L

/** Remembers when the screen saver last ran, so the app can show whether the phone starts it. */
class DreamLog(context: Context) {
    private val preferences = context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)

    val lastStartedMillis: Long? get() = read(KEY_LAST_STARTED)

    val lastStoppedMillis: Long? get() = read(KEY_LAST_STOPPED)

    /** Clears the stop time: a missing one means the dream is still running or was killed. */
    fun recordStarted(nowMillis: Long) = preferences.edit {
        putLong(KEY_LAST_STARTED, nowMillis)
        remove(KEY_LAST_STOPPED)
    }

    fun recordStopped(nowMillis: Long) = preferences.edit { putLong(KEY_LAST_STOPPED, nowMillis) }

    private fun read(key: String): Long? = preferences.getLong(key, NEVER).takeIf { it != NEVER }
}
