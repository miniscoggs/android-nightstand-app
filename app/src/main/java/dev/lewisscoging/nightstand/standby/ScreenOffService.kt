package dev.lewisscoging.nightstand.standby

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.SensorManager
import android.os.IBinder
import android.os.PowerManager
import androidx.core.content.ContextCompat
import dev.lewisscoging.nightstand.MainActivity
import dev.lewisscoging.nightstand.R
import dev.lewisscoging.nightstand.core.RestingEdge
import dev.lewisscoging.nightstand.core.toMinutesOfDay
import dev.lewisscoging.nightstand.dream.OrientationMonitor
import dev.lewisscoging.nightstand.settings.activeSettings
import java.time.LocalTime
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

private const val CHANNEL_ID = "charging"
private const val NOTIFICATION_ID = 1
private const val WAKE_LOCK_TAG = "nightstand:placing"

/** Time to press the power button and then put the phone on its stand. */
private const val PLACING_TIMEOUT_MS = 60_000L
private const val WAKE_LOCK_MARGIN_MS = 5_000L

/** Rides out the brief drops that wireless chargers make. */
private const val UNPLUG_GRACE_MS = 3_000L

/** Runs while charging; brings up the clock when the power button turns the screen off. */
class ScreenOffService : Service() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var startJob: Job? = null
    private var unplugJob: Job? = null

    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            when (intent.action) {
                Intent.ACTION_SCREEN_OFF -> onScreenOff()
                Intent.ACTION_SCREEN_ON -> startJob?.cancel()
                Intent.ACTION_USER_PRESENT -> NightstandSession.closeClock?.invoke()
                Intent.ACTION_POWER_DISCONNECTED -> onUnplugged()
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        startForeground(NOTIFICATION_ID, buildNotification())
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_OFF)
            addAction(Intent.ACTION_SCREEN_ON)
            addAction(Intent.ACTION_USER_PRESENT)
            addAction(Intent.ACTION_POWER_DISCONNECTED)
        }
        ContextCompat.registerReceiver(this, receiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (!isPluggedIn(this)) onUnplugged()
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        unregisterReceiver(receiver)
        scope.cancel()
        NightstandSession.closeClock?.invoke()
        super.onDestroy()
    }

    private fun onScreenOff() {
        val closeClock = NightstandSession.closeClock
        if (closeClock != null) {
            closeClock() // the press was made on the clock, so leave the screen off
            return
        }
        if (NightstandSession.dreamWasShowing()) return
        startJob?.cancel()
        startJob = scope.launch { startClockOnceResting() }
    }

    private suspend fun startClockOnceResting() {
        val wakeLock = getSystemService(PowerManager::class.java)
            .newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, WAKE_LOCK_TAG)
        wakeLock.acquire(PLACING_TIMEOUT_MS + WAKE_LOCK_MARGIN_MS)
        try {
            val settings = activeSettings(this).first()
            if (!settings.powerButtonStartsClock(LocalTime.now().toMinutesOfDay())) return
            if (settings.requireLandscape && !waitForLongEdge()) return
            startActivity(StandbyActivity.intent(this))
        } finally {
            if (wakeLock.isHeld) wakeLock.release()
        }
    }

    private suspend fun waitForLongEdge(): Boolean = withTimeoutOrNull(PLACING_TIMEOUT_MS) {
        OrientationMonitor(getSystemService(SensorManager::class.java))
            .restingEdges()
            .first { edge -> edge != RestingEdge.NONE }
    } != null

    private fun onUnplugged() {
        unplugJob?.cancel()
        unplugJob = scope.launch {
            delay(UNPLUG_GRACE_MS)
            if (isPluggedIn(this@ScreenOffService)) return@launch
            ChargingWatch.waitForCharger(this@ScreenOffService)
            stopSelf()
        }
    }

    private fun buildNotification(): Notification {
        val channel = NotificationChannel(
            CHANNEL_ID,
            getString(R.string.standby_channel_name),
            NotificationManager.IMPORTANCE_MIN
        )
        getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        val openSettings = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE
        )
        return Notification.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_monochrome)
            .setContentTitle(getString(R.string.standby_notification_title))
            .setContentIntent(openSettings)
            .setOngoing(true)
            .build()
    }
}
