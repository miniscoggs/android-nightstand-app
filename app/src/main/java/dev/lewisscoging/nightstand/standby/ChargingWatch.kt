package dev.lewisscoging.nightstand.standby

import android.app.ForegroundServiceStartNotAllowedException
import android.app.job.JobInfo
import android.app.job.JobParameters
import android.app.job.JobScheduler
import android.app.job.JobService
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.util.Log
import dev.lewisscoging.nightstand.settings.NightstandSettings

private const val TAG = "ChargingWatch"
private const val CHARGING_JOB_ID = 1
private const val NOT_PLUGGED_IN = 0

/** True on any charger, including when the battery is full or held at a limit. */
fun isPluggedIn(context: Context): Boolean {
    val battery = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
    val plugged = battery?.getIntExtra(BatteryManager.EXTRA_PLUGGED, NOT_PLUGGED_IN)
    return plugged != null && plugged != NOT_PLUGGED_IN
}

/**
 * Keeps [ScreenOffService] running only while the phone charges. Off the charger nothing of
 * Nightstand runs: Android itself holds the job and starts it when power is connected.
 */
object ChargingWatch {
    /** Matches the watch to [settings]. Call with the app on screen, where services may start. */
    fun sync(context: Context, settings: NightstandSettings) {
        if (!settings.enabled || !settings.powerButton) {
            context.getSystemService(JobScheduler::class.java).cancel(CHARGING_JOB_ID)
            context.stopService(Intent(context, ScreenOffService::class.java))
        } else if (isPluggedIn(context)) {
            start(context)
        } else {
            waitForCharger(context)
        }
    }

    fun waitForCharger(context: Context) {
        val job = JobInfo.Builder(
            CHARGING_JOB_ID,
            ComponentName(context, ChargingJobService::class.java)
        ).setRequiresCharging(true).setPersisted(true).build()
        context.getSystemService(JobScheduler::class.java).schedule(job)
    }

    /** Returns false when Android refuses, which means battery optimisation is still on. */
    internal fun start(context: Context): Boolean = try {
        context.startForegroundService(Intent(context, ScreenOffService::class.java))
        true
    } catch (refused: ForegroundServiceStartNotAllowedException) {
        Log.w(TAG, "Not allowed to start from the background", refused)
        false
    }
}

/** Run by Android once the phone is charging. */
class ChargingJobService : JobService() {
    override fun onStartJob(params: JobParameters): Boolean {
        val started = ChargingWatch.start(this)
        if (!started) jobFinished(params, true) // tries again later, while still charging
        return !started
    }

    override fun onStopJob(params: JobParameters): Boolean = true
}
