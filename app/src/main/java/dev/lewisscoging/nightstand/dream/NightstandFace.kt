package dev.lewisscoging.nightstand.dream

import android.app.AlarmManager
import android.content.Context
import android.hardware.SensorManager
import android.text.format.DateFormat
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.lewisscoging.nightstand.clock.ClockFace
import dev.lewisscoging.nightstand.clock.ClockTexts
import dev.lewisscoging.nightstand.core.quarterTurnsToUpright
import dev.lewisscoging.nightstand.core.systemNowProvider
import dev.lewisscoging.nightstand.settings.activeSettings
import java.util.Locale
import kotlinx.coroutines.CoroutineScope

private const val DATE_SKELETON = "EEEdMMM"

/** Builds the clock logic shared by the screen saver and the power-button clock. */
internal fun nightstandController(context: Context, scope: CoroutineScope) = DreamController(
    scope = scope,
    settings = activeSettings(context),
    nowProvider = systemNowProvider,
    systemIs24Hour = { DateFormat.is24HourFormat(context) },
    datePattern = { DateFormat.getBestDateTimePattern(Locale.getDefault(), DATE_SKELETON) },
    restingEdges = OrientationMonitor(context.getSystemService(SensorManager::class.java))
        .restingEdges(),
    nextAlarmMillis = {
        context.getSystemService(AlarmManager::class.java).nextAlarmClock?.triggerTime
    }
)

/** The whole Nightstand screen: a tap shows or hides the clock, a double tap calls [onExit]. */
@Composable
internal fun NightstandFace(
    controller: DreamController,
    onExit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by controller.uiState.collectAsStateWithLifecycle()
    val displayRotation = rememberDisplayRotation()
    val currentOnExit by rememberUpdatedState(onExit)
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(uiState.style.backgroundArgb))
            .pointerInput(controller) {
                detectTapGestures(
                    onDoubleTap = { currentOnExit() },
                    onTap = { controller.onTap() }
                )
            }
    ) {
        ClockFace(
            visible = uiState.clockVisible,
            texts = ClockTexts(uiState.timeText, uiState.dateText, uiState.alarmText),
            style = uiState.style,
            modifier = Modifier.quarterTurns(
                quarterTurnsToUpright(uiState.restingEdge, displayRotation)
            )
        )
    }
}
