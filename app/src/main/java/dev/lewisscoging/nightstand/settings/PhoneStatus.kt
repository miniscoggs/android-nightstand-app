package dev.lewisscoging.nightstand.settings

import android.content.ComponentName
import android.content.ContentResolver
import android.content.Context
import android.os.PowerManager
import android.provider.Settings
import android.util.Log
import dev.lewisscoging.nightstand.dream.DreamLog
import dev.lewisscoging.nightstand.dream.NightstandDreamService
import dev.lewisscoging.nightstand.standby.isPluggedIn

private const val TAG = "PhoneStatus"

// Undocumented setting names: the first four are Samsung's, the rest are Android's own.
private const val AOD_MODE = "aod_mode"
private const val AOD_TAP_TO_SHOW_MODE = "aod_tap_to_show_mode"
private const val AOD_START_TIME = "aod_mode_start_time"
private const val AOD_END_TIME = "aod_mode_end_time"
private const val SCREENSAVER_ENABLED = "screensaver_enabled"
private const val SCREENSAVER_COMPONENTS = "screensaver_components"
private const val SCREENSAVER_ON_CHARGE = "screensaver_activate_on_sleep"

private const val SETTING_ON = "1"

/** The phone settings that decide whether the screen saver can start; null means unreadable. */
data class PhoneStatus(
    val aod: AodState,
    val aodRawValues: String,
    val screenSaverOn: Boolean?,
    val nightstandSelected: Boolean?,
    val startsOnCharge: Boolean?,
    val charging: Boolean,
    val canAppearOnTop: Boolean,
    val canRunInBackground: Boolean,
    val lastStartedMillis: Long?,
    val lastStoppedMillis: Long?
)

fun readPhoneStatus(context: Context): PhoneStatus {
    val resolver = context.contentResolver
    val nightstand = ComponentName(context, NightstandDreamService::class.java)
    val dreamLog = DreamLog(context)
    return PhoneStatus(
        aod = readAodState(context),
        aodRawValues = listOf(AOD_MODE, AOD_TAP_TO_SHOW_MODE, AOD_START_TIME, AOD_END_TIME)
            .joinToString { resolver.systemSetting(it) ?: "?" },
        screenSaverOn = resolver.secureSetting(SCREENSAVER_ENABLED)?.let { it == SETTING_ON },
        nightstandSelected = resolver.secureSetting(SCREENSAVER_COMPONENTS)?.let { components ->
            components.split(',').any { ComponentName.unflattenFromString(it) == nightstand }
        },
        startsOnCharge = resolver.secureSetting(SCREENSAVER_ON_CHARGE)?.let { it == SETTING_ON },
        charging = isPluggedIn(context),
        canAppearOnTop = Settings.canDrawOverlays(context),
        canRunInBackground = context.getSystemService(PowerManager::class.java)
            .isIgnoringBatteryOptimizations(context.packageName),
        lastStartedMillis = dreamLog.lastStartedMillis,
        lastStoppedMillis = dreamLog.lastStoppedMillis
    )
}

fun readAodState(context: Context): AodState {
    val resolver = context.contentResolver
    return aodStateOf(
        mode = resolver.systemSetting(AOD_MODE)?.toIntOrNull(),
        tapToShow = resolver.systemSetting(AOD_TAP_TO_SHOW_MODE)?.toIntOrNull(),
        startMinutes = resolver.systemSetting(AOD_START_TIME)?.toIntOrNull(),
        endMinutes = resolver.systemSetting(AOD_END_TIME)?.toIntOrNull()
    )
}

private fun ContentResolver.systemSetting(name: String): String? =
    readable(name) { Settings.System.getString(this, name) }

private fun ContentResolver.secureSetting(name: String): String? =
    readable(name) { Settings.Secure.getString(this, name) }

/** Android may refuse to share a setting it does not document; that counts as not known. */
private fun readable(name: String, read: () -> String?): String? = try {
    read()
} catch (refused: SecurityException) {
    Log.w(TAG, "Cannot read $name", refused)
    null
}
