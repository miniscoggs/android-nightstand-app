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
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import dev.lewisscoging.nightstand.R

const val CLOCK_FADE_DURATION_MILLIS = 300
private const val ALARM_ICON_ID = "alarm"
private const val DETAIL_SEPARATOR = "  \u00B7  " // a middle dot between the date and the alarm
private val CLOCK_MAX_TEXT_SIZE = 400.sp // more than a phone can fit, so the screen sets the size
private val CLOCK_MIN_TEXT_SIZE = 32.sp
private val DETAIL_TEXT_SIZE = 32.sp
private val DETAIL_MIN_TEXT_SIZE = 12.sp
private val CLOCK_MARGIN = 16.dp // also keeps the burn-in shift on the screen
private val DETAIL_GAP = 12.dp
private val centredLineHeight =
    LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None)

/**
 * The time as large as the screen allows, readable without glasses, with an optional smaller
 * line under it for the date and next alarm. Fades in and out and leaves composition when
 * hidden. The line under the time always uses the system font.
 */
@Composable
fun ClockFace(
    visible: Boolean,
    texts: ClockTexts,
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
            verticalArrangement = Arrangement.spacedBy(DETAIL_GAP, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Weighted so the detail line is measured first and the time takes all that is left.
            Box(modifier = Modifier.weight(1f, fill = false), contentAlignment = Alignment.Center) {
                Text(
                    text = texts.time,
                    color = textColor,
                    fontFamily = style.font.toFontFamily(),
                    fontWeight = style.font.toFontWeight(),
                    maxLines = 1,
                    softWrap = false,
                    autoSize = TextAutoSize.StepBased(
                        minFontSize = CLOCK_MIN_TEXT_SIZE,
                        maxFontSize = CLOCK_MAX_TEXT_SIZE
                    ),
                    style = TextStyle(
                        lineHeight = style.font.lineHeightEm().em,
                        lineHeightStyle = centredLineHeight
                    )
                )
            }
            if (texts.date != null || texts.alarm != null) {
                DetailLine(date = texts.date, alarm = texts.alarm, color = textColor)
            }
        }
    }
}

/** The date, then an alarm clock icon and the alarm's time; either part may be missing. */
@Composable
private fun DetailLine(date: String?, alarm: String?, color: Color) {
    val alarmLabel = stringResource(R.string.clock_alarm)
    val text = buildAnnotatedString {
        if (date != null) append(date)
        if (date != null && alarm != null) append(DETAIL_SEPARATOR)
        if (alarm != null) {
            appendInlineContent(ALARM_ICON_ID, alarmLabel) // the label is what a screen reader says
            append(" ")
            append(alarm)
        }
    }
    val alarmIcon = InlineTextContent(
        Placeholder(
            width = 1.em,
            height = 1.em,
            placeholderVerticalAlign = PlaceholderVerticalAlign.TextCenter
        )
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_alarm),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            tint = color
        )
    }
    Text(
        text = text,
        color = color,
        maxLines = 1,
        softWrap = false,
        inlineContent = mapOf(ALARM_ICON_ID to alarmIcon),
        autoSize = TextAutoSize.StepBased(
            minFontSize = DETAIL_MIN_TEXT_SIZE,
            maxFontSize = DETAIL_TEXT_SIZE
        )
    )
}
