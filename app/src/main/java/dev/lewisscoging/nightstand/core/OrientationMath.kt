package dev.lewisscoging.nightstand.core

import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

private const val QUARTER_TURNS_PER_CIRCLE = 4
private const val LEFT_EDGE_DOWN_ROTATION = 1
private const val RIGHT_EDGE_DOWN_ROTATION = 3

const val LONG_EDGE_MAX_TILT_DEG = 25.0
const val MIN_SCREEN_TILT_FROM_FLAT_DEG = 30.0

/** Weight kept from the previous reading when low-pass filtering the accelerometer into gravity. */
const val LOW_PASS_ALPHA = 0.8f

/** Below this magnitude (m/s^2) the reading carries no usable direction, for example in free fall. */
const val MIN_GRAVITY_MAGNITUDE = 1.0f

private val maxLongAxisRatio = sin(Math.toRadians(LONG_EDGE_MAX_TILT_DEG))
private val maxScreenNormalRatio = cos(Math.toRadians(MIN_SCREEN_TILT_FROM_FLAT_DEG))

/**
 * True when the phone rests on its long edge: the long axis (y) is within [LONG_EDGE_MAX_TILT_DEG]
 * of horizontal and the screen (z) is tilted at least [MIN_SCREEN_TILT_FROM_FLAT_DEG] away from flat.
 * Takes a gravity vector in device sensor coordinates.
 */
fun isRestingOnLongEdge(x: Float, y: Float, z: Float): Boolean {
    val magnitude = sqrt(x * x + y * y + z * z)
    if (magnitude < MIN_GRAVITY_MAGNITUDE) return false
    val longAxisNearHorizontal = abs(y) / magnitude <= maxLongAxisRatio
    val screenOffFlat = abs(z) / magnitude <= maxScreenNormalRatio
    return longAxisNearHorizontal && screenOffFlat
}

/** The long edge the phone rests on, named as seen with the phone held upright in portrait. */
enum class RestingEdge {
    NONE,
    LEFT,
    RIGHT,

    /** Counts as resting without a known side, for example with no usable sensor. */
    UNKNOWN
}

/**
 * Which long edge is down for a gravity vector in device sensor coordinates. The axis pointing up
 * reads positive, so a positive x means the right edge is up and the left edge is down.
 */
fun restingEdge(x: Float, y: Float, z: Float): RestingEdge = when {
    !isRestingOnLongEdge(x, y, z) -> RestingEdge.NONE
    x > 0f -> RestingEdge.LEFT
    else -> RestingEdge.RIGHT
}

/**
 * Clockwise quarter turns (0..3) that make content read upright on [edge]. [displayRotation] is the
 * system's own `Surface.ROTATION_*`, so nothing is turned twice when auto-rotate is on.
 */
fun quarterTurnsToUpright(edge: RestingEdge, displayRotation: Int): Int = when (edge) {
    RestingEdge.LEFT -> (LEFT_EDGE_DOWN_ROTATION - displayRotation).mod(QUARTER_TURNS_PER_CIRCLE)
    RestingEdge.RIGHT -> (RIGHT_EDGE_DOWN_ROTATION - displayRotation).mod(QUARTER_TURNS_PER_CIRCLE)
    RestingEdge.NONE, RestingEdge.UNKNOWN -> 0
}

/** Keeps [alpha] of [previous] and blends in the rest from [current]. */
fun lowPass(previous: Float, current: Float, alpha: Float): Float =
    alpha * previous + (1f - alpha) * current
