package dev.lewisscoging.nightstand.clock

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

const val CLOCK_FADE_DURATION_MILLIS = 300
private val CLOCK_MAX_TEXT_SIZE = 400.sp // more than a phone can fit, so the screen sets the size
private val CLOCK_MIN_TEXT_SIZE = 32.sp
private val DETAIL_TEXT_SIZE = 32.sp
private val DETAIL_MIN_TEXT_SIZE = 12.sp
private val CLOCK_MARGIN = 16.dp // also keeps the burn-in shift on the screen

/**
 * The time as large as the screen allows, readable without glasses, with an optional smaller
 * [detailText] line under it. Fades in and out and leaves composition when hidden. The detail
 * line always uses the system font.
 */
@Composable
fun ClockFace(
    visible: Boolean,
    timeText: String,
    detailText: String?,
    style: ClockStyle,
    modifier: Modifier = Modifier
) {
    val textColor = Color(style.textArgb)
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = fadeIn(animationSpec = tween(durationMillis = CLOCK_FADE_DURATION_MILLIS)),
        exit = fadeOut(animationSpec = tween(durationMillis = CLOCK_FADE_DURATION_MILLIS))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(CLOCK_MARGIN)
                .offset { IntOffset(style.offset.x, style.offset.y) },
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Weighted so the detail line is measured first and the time takes all that is left.
            Box(modifier = Modifier.weight(1f, fill = false), contentAlignment = Alignment.Center) {
                Text(
                    text = timeText,
                    color = textColor,
                    fontFamily = style.font.toFontFamily(),
                    maxLines = 1,
                    softWrap = false,
                    autoSize = TextAutoSize.StepBased(
                        minFontSize = CLOCK_MIN_TEXT_SIZE,
                        maxFontSize = CLOCK_MAX_TEXT_SIZE
                    )
                )
            }
            if (detailText != null) {
                Text(
                    text = detailText,
                    color = textColor,
                    maxLines = 1,
                    softWrap = false,
                    autoSize = TextAutoSize.StepBased(
                        minFontSize = DETAIL_MIN_TEXT_SIZE,
                        maxFontSize = DETAIL_TEXT_SIZE
                    )
                )
            }
        }
    }
}
