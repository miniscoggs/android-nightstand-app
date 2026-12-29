package dev.lewisscoging.nightstand.settings

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.util.Log

// Exists on Android but is not part of the public SDK, hence the fallback.
private const val ACTION_LOCK_SCREEN_SETTINGS = "android.settings.LOCK_SCREEN_SETTINGS"

private const val LOG_TAG = "ScreenSaverSettings"

/** Opens the system screen saver page, or the display page on builds that hide it. */
fun openScreenSaverSettings(context: Context) {
    try {
        context.startActivity(Intent(Settings.ACTION_DREAM_SETTINGS))
    } catch (dreamSettingsMissing: ActivityNotFoundException) {
        Log.w(
            LOG_TAG,
            "No screen saver settings page, opening display settings",
            dreamSettingsMissing
        )
        context.startActivity(Intent(Settings.ACTION_DISPLAY_SETTINGS))
    }
}

/** Opens the lock screen page, where Samsung keeps Always On Display, or the main settings page. */
fun openAodSettings(context: Context) {
    try {
        context.startActivity(Intent(ACTION_LOCK_SCREEN_SETTINGS))
    } catch (lockScreenSettingsMissing: ActivityNotFoundException) {
        openMainSettings(context, lockScreenSettingsMissing)
    } catch (lockScreenSettingsPrivate: SecurityException) {
        openMainSettings(context, lockScreenSettingsPrivate)
    }
}

private fun openMainSettings(context: Context, cause: Exception) {
    Log.w(LOG_TAG, "No lock screen settings page, opening main settings", cause)
    context.startActivity(Intent(Settings.ACTION_SETTINGS))
}
