package dev.lewisscoging.nightstand.standby

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.PowerManager
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.lifecycleScope
import dev.lewisscoging.nightstand.dream.NightstandFace
import dev.lewisscoging.nightstand.dream.nightstandController
import kotlinx.coroutines.launch

/** The full-screen clock shown over the lock screen after the power button is pressed. */
class StandbyActivity : ComponentActivity() {
    private val closeClock: () -> Unit = ::close

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setShowWhenLocked(true)
        setTurnScreenOn(true)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        enableEdgeToEdge()
        WindowCompat.getInsetsController(window, window.decorView).apply {
            systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            hide(WindowInsetsCompat.Type.systemBars())
        }
        NightstandSession.closeClock = closeClock
        val controller = nightstandController(this, lifecycleScope)
        controller.showWhenAllowed() // the power button asked for the time, so no tap is needed
        lifecycleScope.launch { controller.withinHours.collect { keepScreenOn(it) } }
        setContent { NightstandFace(controller, onExit = ::close) }
    }

    override fun onStop() {
        super.onStop()
        // Stopping with the screen still on means the user has gone somewhere else.
        if (getSystemService(PowerManager::class.java).isInteractive) close()
    }

    override fun onDestroy() {
        forget()
        super.onDestroy()
    }

    /** Outside the hours the screen is left to time out as usual. */
    private fun keepScreenOn(keepOn: Boolean) = if (keepOn) {
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    } else {
        window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    }

    private fun close() {
        forget()
        finish()
    }

    private fun forget() {
        if (NightstandSession.closeClock === closeClock) NightstandSession.closeClock = null
    }

    companion object {
        fun intent(context: Context): Intent = Intent(context, StandbyActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_NO_ANIMATION)
    }
}
