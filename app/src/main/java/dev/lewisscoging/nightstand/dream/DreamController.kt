package dev.lewisscoging.nightstand.dream

import dev.lewisscoging.nightstand.clock.formatClock
import dev.lewisscoging.nightstand.clock.formatDate
import dev.lewisscoging.nightstand.clock.resolveUse24Hour
import dev.lewisscoging.nightstand.clock.toClockStyle
import dev.lewisscoging.nightstand.clock.upcomingAlarmTime
import dev.lewisscoging.nightstand.core.BurnInOffset
import dev.lewisscoging.nightstand.core.NowProvider
import dev.lewisscoging.nightstand.core.RestingEdge
import dev.lewisscoging.nightstand.core.burnInOffset
import dev.lewisscoging.nightstand.core.isWithinWindow
import dev.lewisscoging.nightstand.core.toMinutesOfDay
import dev.lewisscoging.nightstand.settings.NightstandSettings
import java.time.ZonedDateTime
import java.time.temporal.ChronoField
import java.util.Locale
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val MILLIS_PER_SECOND = 1_000L
private const val MILLIS_PER_MINUTE = 60_000L
private const val SECONDS_PER_MINUTE = 60L

/** Delay from [now] to the next whole second: always in 1..1000 ms. */
internal fun millisUntilNextSecond(now: ZonedDateTime): Long =
    MILLIS_PER_SECOND - now.get(ChronoField.MILLI_OF_SECOND)

/** Delay from [now] to the next whole minute: always in 1..60000 ms. */
internal fun millisUntilNextMinute(now: ZonedDateTime): Long =
    MILLIS_PER_MINUTE - now.second * MILLIS_PER_SECOND - now.get(ChronoField.MILLI_OF_SECOND)

/**
 * Framework-free clock logic: a tap shows the clock while every gate is open and another hides it.
 * It ticks each second while visible and also hides after the timeout or as soon as a gate closes.
 */
// Each parameter is a separate thing the logic reads, and the tests fake them one at a time.
@Suppress("LongParameterList")
@OptIn(ExperimentalCoroutinesApi::class)
class DreamController(
    private val scope: CoroutineScope,
    settings: Flow<NightstandSettings>,
    private val nowProvider: NowProvider,
    private val systemIs24Hour: () -> Boolean,
    private val datePattern: () -> String,
    restingEdges: Flow<RestingEdge>,
    private val nextAlarmMillis: () -> Long? = { null }
) {
    private val latestSettings: StateFlow<NightstandSettings?> =
        settings.stateIn(scope, SharingStarted.Eagerly, null)
    private val loadedSettings: Flow<NightstandSettings> = latestSettings.filterNotNull()
    private val mutableUiState = MutableStateFlow(DreamUiState())
    private var hideJob: Job? = null
    private var tickJob: Job? = null

    val uiState: StateFlow<DreamUiState> = mutableUiState.asStateFlow()

    private val minuteTicks: Flow<ZonedDateTime> = flow {
        while (true) {
            val now = nowProvider.now()
            emit(now)
            delay(millisUntilNextMinute(now))
        }
    }

    /** The settings and window state the gate depends on; unrelated settings are left out. */
    private data class GateInputs(
        val enabled: Boolean,
        val inWindow: Boolean,
        val requireLandscape: Boolean
    )

    private val gateInputs: Flow<GateInputs> =
        combine(loadedSettings, minuteTicks) { currentSettings, now ->
            GateInputs(
                enabled = currentSettings.enabled,
                inWindow = isWithinWindow(
                    now.toLocalTime().toMinutesOfDay(),
                    currentSettings.startTime,
                    currentSettings.endTime
                ),
                requireLandscape = currentSettings.requireLandscape
            )
        }.distinctUntilChanged()

    /** Whether Nightstand is on and inside its hours, whatever way the phone is resting. */
    val withinHours: Flow<Boolean> = gateInputs
        .map { inputs -> inputs.enabled && inputs.inWindow }
        .distinctUntilChanged()

    // Orientation is collected only while it can open the gate, so the sensor stays off while
    // disabled or outside the window. Each subscription starts closed until the first reading.
    private val gateEdge: StateFlow<RestingEdge> = gateInputs
        .flatMapLatest { inputs ->
            when {
                !inputs.enabled || !inputs.inWindow -> flowOf(RestingEdge.NONE)
                !inputs.requireLandscape -> flowOf(RestingEdge.UNKNOWN)
                else -> restingEdges.onStart { emit(RestingEdge.NONE) }
            }
        }.stateIn(scope, SharingStarted.Eagerly, RestingEdge.NONE)

    val tapsAllowed: StateFlow<Boolean> = gateEdge
        .map { edge -> edge != RestingEdge.NONE }
        .stateIn(scope, SharingStarted.Eagerly, false)

    init {
        scope.launch {
            gateEdge.collect { edge ->
                if (edge == RestingEdge.NONE) {
                    hideClock() // keeps the last edge so the clock does not turn while fading out
                } else {
                    mutableUiState.update { state -> state.copy(restingEdge = edge) }
                }
            }
        }
        scope.launch {
            loadedSettings.collect { currentSettings ->
                mutableUiState.update { state ->
                    state.copy(style = currentSettings.toClockStyle(state.style.offset))
                }
            }
        }
    }

    fun onTap() {
        if (!tapsAllowed.value) return
        if (mutableUiState.value.clockVisible) {
            hideClock()
            return
        }
        val now = nowProvider.now()
        showTime(now)
        tickJob?.cancel()
        tickJob = scope.launch {
            var lastTick = now
            while (true) {
                delay(millisUntilNextSecond(lastTick))
                lastTick = nowProvider.now()
                showTime(lastTick)
            }
        }
        hideJob?.cancel()
        hideJob = scope.launch {
            delay(currentSettings().clockTimeoutSeconds.seconds)
            hideClock()
        }
    }

    /** Shows the clock without a tap, once every gate is open; for a screen opened on purpose. */
    fun showWhenAllowed() {
        scope.launch {
            tapsAllowed.first { allowed -> allowed }
            if (!mutableUiState.value.clockVisible) onTap()
        }
    }

    private fun burnInOffsetAt(now: ZonedDateTime): BurnInOffset =
        burnInOffset(Math.floorDiv(now.toEpochSecond(), SECONDS_PER_MINUTE))

    private fun currentSettings(): NightstandSettings = latestSettings.value ?: NightstandSettings()

    private fun hideClock() {
        hideJob?.cancel()
        hideJob = null
        tickJob?.cancel()
        tickJob = null
        mutableUiState.update { state -> state.copy(clockVisible = false) }
    }

    private fun showTime(now: ZonedDateTime) {
        val currentSettings = currentSettings()
        val use24Hour = resolveUse24Hour(currentSettings.hourFormat, systemIs24Hour())
        val timeText = formatClock(now.toLocalTime(), use24Hour)
        val dateText = if (currentSettings.showDate) {
            formatDate(now.toLocalDate(), datePattern(), Locale.getDefault())
        } else {
            null
        }
        val alarmText = if (currentSettings.showAlarm) {
            upcomingAlarmTime(now, nextAlarmMillis())?.let { formatClock(it, use24Hour) }
        } else {
            null
        }
        mutableUiState.update { state ->
            state.copy(
                clockVisible = true,
                timeText = timeText,
                dateText = dateText,
                alarmText = alarmText,
                style = currentSettings.toClockStyle(burnInOffsetAt(now))
            )
        }
    }
}
