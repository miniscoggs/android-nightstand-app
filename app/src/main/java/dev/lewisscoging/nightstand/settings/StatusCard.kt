package dev.lewisscoging.nightstand.settings

import android.content.Context
import android.text.format.DateUtils
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import dev.lewisscoging.nightstand.R

/** Shows whether the phone is set up to start Nightstand, and when it last did. */
@Composable
fun StatusCard(status: PhoneStatus, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val lines = listOf(
        stringResource(R.string.status_screen_saver_on, yesNo(status.screenSaverOn)),
        stringResource(R.string.status_nightstand_selected, yesNo(status.nightstandSelected)),
        stringResource(R.string.status_starts_on_charge, yesNo(status.startsOnCharge)),
        stringResource(R.string.status_charging, yesNo(status.charging)),
        stringResource(R.string.status_on_top, yesNo(status.canAppearOnTop)),
        stringResource(R.string.status_background, yesNo(status.canRunInBackground)),
        stringResource(R.string.status_aod, aodLabel(status.aod), status.aodRawValues),
        stringResource(R.string.status_last_started, timeLabel(context, status.lastStartedMillis)),
        stringResource(R.string.status_last_stopped, timeLabel(context, status.lastStoppedMillis))
    )
    Card(modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = stringResource(R.string.status_title),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.semantics { heading() }
            )
            lines.forEach { line ->
                Text(text = line, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
private fun yesNo(value: Boolean?): String = stringResource(
    when (value) {
        true -> R.string.status_yes
        false -> R.string.status_no
        null -> R.string.status_unknown
    }
)

@Composable
private fun aodLabel(aod: AodState): String = stringResource(
    when (aod) {
        AodState.Unknown -> R.string.status_unknown
        AodState.Off -> R.string.status_aod_off
        AodState.On -> R.string.status_aod_on
        is AodState.Scheduled -> R.string.status_aod_scheduled
    }
)

@Composable
private fun timeLabel(context: Context, millis: Long?): String = if (millis == null) {
    stringResource(R.string.status_none)
} else {
    val flags = DateUtils.FORMAT_SHOW_DATE or DateUtils.FORMAT_SHOW_TIME or
        DateUtils.FORMAT_ABBREV_ALL
    DateUtils.formatDateTime(context, millis, flags)
}
