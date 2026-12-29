package dev.lewisscoging.nightstand.settings

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import dev.lewisscoging.nightstand.R
import dev.lewisscoging.nightstand.settings.components.NoticeAction
import dev.lewisscoging.nightstand.settings.components.NoticeCard

@Composable
fun SetupCard(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val steps = stringResource(
        R.string.settings_setup_steps,
        stringResource(R.string.setup_screen_saver_menu_path),
        stringResource(R.string.setup_while_charging_label)
    )
    NoticeCard(
        title = stringResource(R.string.settings_setup_title),
        text = steps + "\n\n" + stringResource(R.string.settings_setup_timing_note),
        modifier = modifier,
        action = NoticeAction(stringResource(R.string.settings_setup_open_button)) {
            openScreenSaverSettings(context)
        }
    )
}
