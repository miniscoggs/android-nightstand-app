package dev.lewisscoging.nightstand.settings

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import dev.lewisscoging.nightstand.R
import dev.lewisscoging.nightstand.settings.components.NoticeAction
import dev.lewisscoging.nightstand.settings.components.NoticeCard

/**
 * Says whether the phone's screen saver is set to Nightstand and, only when something is left
 * to do, offers the button to its settings. With [powerButton] on the screen saver is optional.
 */
@Composable
fun SetupCard(setup: ScreenSaverSetup, powerButton: Boolean, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val title = stringResource(setup.titleRes())
    val text = setupText(setup)
    val ready = setup == ScreenSaverSetup.READY
    val powerButtonNote = stringResource(R.string.settings_setup_power_button_note)
    NoticeCard(
        title = title,
        text = if (powerButton && !ready) "$text\n\n$powerButtonNote" else text,
        modifier = modifier,
        // Red only when the phone has said no and the power button is not there as another way in.
        warning = !powerButton &&
            (setup == ScreenSaverSetup.NOT_SELECTED || setup == ScreenSaverSetup.TURNED_OFF),
        action = if (ready) {
            null
        } else {
            NoticeAction(stringResource(R.string.settings_setup_open_button)) {
                openScreenSaverSettings(context)
            }
        }
    )
}

@StringRes
private fun ScreenSaverSetup.titleRes(): Int = when (this) {
    ScreenSaverSetup.READY -> R.string.settings_setup_ready_title
    ScreenSaverSetup.NOT_SELECTED -> R.string.settings_setup_not_selected_title
    ScreenSaverSetup.TURNED_OFF -> R.string.settings_setup_off_title
    ScreenSaverSetup.NOT_ON_CHARGE -> R.string.settings_setup_not_on_charge_title
    ScreenSaverSetup.UNKNOWN -> R.string.settings_setup_title
}

@Composable
private fun setupText(setup: ScreenSaverSetup): String {
    val whileCharging = stringResource(R.string.setup_while_charging_label)
    return when (setup) {
        ScreenSaverSetup.READY -> stringResource(R.string.settings_setup_timing_note)

        ScreenSaverSetup.NOT_SELECTED ->
            stringResource(R.string.settings_setup_not_selected_text, whileCharging)

        ScreenSaverSetup.TURNED_OFF -> stringResource(R.string.settings_setup_off_text)

        ScreenSaverSetup.NOT_ON_CHARGE ->
            stringResource(R.string.settings_setup_not_on_charge_text, whileCharging)

        ScreenSaverSetup.UNKNOWN -> stringResource(
            R.string.settings_setup_steps,
            stringResource(R.string.setup_screen_saver_menu_path),
            whileCharging
        ) + "\n\n" + stringResource(R.string.settings_setup_timing_note)
    }
}
