package dev.lewisscoging.nightstand.settings

import android.text.format.DateFormat
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import dev.lewisscoging.nightstand.R
import dev.lewisscoging.nightstand.clock.formatClock
import dev.lewisscoging.nightstand.core.minutesOfDayToLocalTime
import dev.lewisscoging.nightstand.settings.components.NoticeAction
import dev.lewisscoging.nightstand.settings.components.NoticeCard
import dev.lewisscoging.nightstand.settings.components.SectionHeader
import dev.lewisscoging.nightstand.settings.components.SliderRow
import dev.lewisscoging.nightstand.settings.components.SwitchRow
import dev.lewisscoging.nightstand.settings.components.TimeRow
import kotlin.math.roundToInt

const val CLOCK_TIMEOUT_STEP_SECONDS = 5

/** Stops between the slider's ends, so every stop is a whole multiple of [CLOCK_TIMEOUT_STEP_SECONDS]. */
const val CLOCK_TIMEOUT_SLIDER_STEPS =
    (MAX_CLOCK_TIMEOUT_SECONDS - MIN_CLOCK_TIMEOUT_SECONDS) / CLOCK_TIMEOUT_STEP_SECONDS - 1

private val clockTimeoutSliderRange =
    MIN_CLOCK_TIMEOUT_SECONDS.toFloat()..MAX_CLOCK_TIMEOUT_SECONDS.toFloat()

fun LazyListScope.behaviourSection(
    settings: NightstandSettings,
    aod: AodState,
    onUpdate: SettingsUpdate
) {
    item { SectionHeader(title = stringResource(R.string.settings_behaviour_header)) }
    if (aod.locksTimes) item { AodNotice(aod) }
    item {
        TimeRow(
            title = stringResource(R.string.settings_start_time_title),
            minutesOfDay = settings.startTime,
            is24Hour = systemIs24Hour(),
            enabled = !aod.locksTimes,
            onTimeChange = { minutes -> onUpdate { it.copy(startTime = minutes) } }
        )
    }
    item {
        TimeRow(
            title = stringResource(R.string.settings_end_time_title),
            minutesOfDay = settings.endTime,
            is24Hour = systemIs24Hour(),
            enabled = !aod.locksTimes,
            onTimeChange = { minutes -> onUpdate { it.copy(endTime = minutes) } }
        )
    }
    item {
        ClockTimeoutRow(
            seconds = settings.clockTimeoutSeconds,
            onSecondsChange = { seconds -> onUpdate { it.copy(clockTimeoutSeconds = seconds) } }
        )
    }
    item {
        SwitchRow(
            title = stringResource(R.string.settings_require_landscape_title),
            summary = stringResource(R.string.settings_require_landscape_summary),
            checked = settings.requireLandscape,
            onCheckedChange = { checked -> onUpdate { it.copy(requireLandscape = checked) } }
        )
    }
}

/** Says what Always On Display allows, as a warning when it leaves Nightstand no hours at all. */
@Composable
private fun AodNotice(aod: AodState, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val is24Hour = systemIs24Hour()
    val scheduled = aod as? AodState.Scheduled
    NoticeCard(
        title = if (scheduled != null) {
            stringResource(
                R.string.settings_aod_scheduled_title,
                formatClock(minutesOfDayToLocalTime(scheduled.endMinutes), is24Hour),
                formatClock(minutesOfDayToLocalTime(scheduled.startMinutes), is24Hour)
            )
        } else {
            stringResource(R.string.settings_aod_on_title)
        },
        text = stringResource(
            if (scheduled != null) {
                R.string.settings_aod_scheduled_summary
            } else {
                R.string.settings_aod_on_summary
            }
        ),
        modifier = modifier,
        warning = scheduled == null,
        action = NoticeAction(stringResource(R.string.notice_open_settings)) {
            openAodSettings(context)
        }
    )
}

@Composable
private fun systemIs24Hour(): Boolean = DateFormat.is24HourFormat(LocalContext.current)

/** Tracks the drag locally and saves once it ends, so DataStore is not written on every frame. */
@Composable
private fun ClockTimeoutRow(
    seconds: Int,
    onSecondsChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var sliderValue by remember(seconds) { mutableFloatStateOf(seconds.toFloat()) }
    val shownSeconds = sliderValue.roundToInt()
    SliderRow(
        title = stringResource(R.string.settings_clock_timeout_title),
        valueLabel = pluralStringResource(
            R.plurals.settings_clock_timeout_value,
            shownSeconds,
            shownSeconds
        ),
        value = sliderValue,
        valueRange = clockTimeoutSliderRange,
        steps = CLOCK_TIMEOUT_SLIDER_STEPS,
        onValueChange = { sliderValue = it },
        onValueChangeFinished = { onSecondsChange(sliderValue.roundToInt()) },
        modifier = modifier
    )
}
