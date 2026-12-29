package dev.lewisscoging.nightstand.clock

import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import dev.lewisscoging.nightstand.R
import dev.lewisscoging.nightstand.settings.ClockFont

/** Digits sit well inside this share of the font size, so the blank space around them is cut. */
private const val TRIMMED_LINE_HEIGHT_EM = 0.8f

/** The Digital segments fill their whole line, so it gets room added to match the other fonts. */
private const val DIGITAL_LINE_HEIGHT_EM = 1.16f

private val digitalFontFamily = FontFamily(Font(R.font.clock_digital))
private val bubbleFontFamily = FontFamily(Font(R.font.clock_bubble))

/** The bundled family for a clock font choice; SYSTEM uses the platform default. */
fun ClockFont.toFontFamily(): FontFamily = when (this) {
    ClockFont.SYSTEM -> FontFamily.Default
    ClockFont.DIGITAL -> digitalFontFamily
    ClockFont.BUBBLE -> bubbleFontFamily
}

/** The system font is drawn at its heaviest; each bundled font has the one weight in its file. */
fun ClockFont.toFontWeight(): FontWeight = when (this) {
    ClockFont.SYSTEM -> FontWeight.Black
    ClockFont.DIGITAL, ClockFont.BUBBLE -> FontWeight.Normal
}

/** The time's line height as a share of its font size, so every font leaves the same gap. */
fun ClockFont.lineHeightEm(): Float = when (this) {
    ClockFont.SYSTEM, ClockFont.BUBBLE -> TRIMMED_LINE_HEIGHT_EM
    ClockFont.DIGITAL -> DIGITAL_LINE_HEIGHT_EM
}
