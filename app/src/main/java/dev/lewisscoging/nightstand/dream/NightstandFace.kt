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
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.lewisscoging.nightstand.R
import dev.lewisscoging.nightstand.clock.ClockFace
import dev.lewisscoging.nightstand.core.quarterTurnsToUpright
import dev.lewisscoging.nightstand.core.systemNowProvider
import dev.lewisscoging.nightstand.settings.activeSettings
import java.util.Locale
import kotlinx.coroutines.CoroutineScope

private const val DATE_SKELETON = "EEEdMMM"
private const val DETAIL_SEPARATOR = "  \u00B7  " // a middle dot between the date and the alarm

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
    val alarmLabel = uiState.alarmText?.let { stringResource(R.string.clock_alarm, it) }
    val detailText = listOfNotNull(uiState.dateText, alarmLabel)
        .joinToString(DETAIL_SEPARATOR)
        .ifEmpty { null }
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
            timeText = uiState.timeText,
            detailText = detailText,
            style = uiState.style,
            modifier = Modifier.quarterTurns(
                quarterTurnsToUpright(uiState.restingEdge, displayRotation)
            )
        )
    }
}
