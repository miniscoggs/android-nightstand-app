package dev.lewisscoging.nightstand.dream

import android.service.dreams.DreamService
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import dev.lewisscoging.nightstand.standby.NightstandSession
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel

class NightstandDreamService : DreamService() {
    private val dreamLifecycleOwner = DreamLifecycleOwner()
    private var dreamScope: CoroutineScope? = null

    override fun onCreate() {
        super.onCreate()
        dreamLifecycleOwner.onCreate()
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        isInteractive = true
        isFullscreen = true
        // Holds the screen on; without it the phone may end the screen saver outside a preview.
        isScreenBright = true
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
        dreamScope = scope
        val controller = nightstandController(this, scope)
        val composeView = ComposeView(this).apply {
            setContent { NightstandFace(controller, onExit = { wakeUp() }) }
        }
        listOf(composeView, window.decorView).forEach { view ->
            view.setViewTreeLifecycleOwner(dreamLifecycleOwner)
            view.setViewTreeSavedStateRegistryOwner(dreamLifecycleOwner)
        }
        setContentView(composeView)
    }

    override fun onDreamingStarted() {
        super.onDreamingStarted()
        dreamLifecycleOwner.onDreamingStarted()
        DreamLog(this).recordStarted(System.currentTimeMillis())
        NightstandSession.onDreamStarted()
    }

    override fun onDreamingStopped() {
        NightstandSession.onDreamStopped()
        DreamLog(this).recordStopped(System.currentTimeMillis())
        dreamLifecycleOwner.onDreamingStopped()
        super.onDreamingStopped()
    }

    override fun onDetachedFromWindow() {
        dreamScope?.cancel()
        dreamScope = null
        super.onDetachedFromWindow()
    }

    override fun onDestroy() {
        dreamLifecycleOwner.onDestroy()
        super.onDestroy()
    }
}
