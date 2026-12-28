package dev.lewisscoging.nightstand.dream

import android.hardware.display.DisplayManager
import android.view.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Constraints

private const val DEGREES_PER_QUARTER_TURN = 90f

/** The display's current `Surface.ROTATION_*`, including flips between the two landscapes. */
@Composable
internal fun rememberDisplayRotation(): Int {
    val view = LocalView.current
    val initialRotation = view.display?.rotation ?: Surface.ROTATION_0
    val rotation by produceState(initialRotation, view) {
        val displayManager = view.context.getSystemService(DisplayManager::class.java)
        val listener = object : DisplayManager.DisplayListener {
            override fun onDisplayAdded(displayId: Int) = Unit

            override fun onDisplayRemoved(displayId: Int) = Unit

            override fun onDisplayChanged(displayId: Int) {
                value = view.display?.rotation ?: value
            }
        }
        displayManager.registerDisplayListener(listener, null)
        awaitDispose { displayManager.unregisterDisplayListener(listener) }
    }
    return rotation
}

/** Turns content clockwise by [turns] quarter turns and lays it out to fit the turned space. */
internal fun Modifier.quarterTurns(turns: Int): Modifier = layout { measurable, constraints ->
    val sideways = turns % 2 != 0
    val turnedConstraints = if (sideways) {
        Constraints(
            minWidth = constraints.minHeight,
            maxWidth = constraints.maxHeight,
            minHeight = constraints.minWidth,
            maxHeight = constraints.maxWidth
        )
    } else {
        constraints
    }
    val placeable = measurable.measure(turnedConstraints)
    val width = if (sideways) placeable.height else placeable.width
    val height = if (sideways) placeable.width else placeable.height
    layout(width, height) {
        placeable.placeWithLayer(
            x = (width - placeable.width) / 2,
            y = (height - placeable.height) / 2
        ) { rotationZ = turns * DEGREES_PER_QUARTER_TURN }
    }
}
