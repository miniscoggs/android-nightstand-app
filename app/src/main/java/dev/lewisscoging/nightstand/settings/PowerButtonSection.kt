package dev.lewisscoging.nightstand.settings

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import dev.lewisscoging.nightstand.R
import dev.lewisscoging.nightstand.settings.components.NoticeAction
import dev.lewisscoging.nightstand.settings.components.NoticeCard
import dev.lewisscoging.nightstand.settings.components.SectionHeader
import dev.lewisscoging.nightstand.settings.components.SwitchRow

/** The power-button switch and, once it is on, a warning for each permission it still needs. */
fun LazyListScope.powerButtonSection(
    settings: NightstandSettings,
    phoneStatus: PhoneStatus,
    onUpdate: SettingsUpdate
) {
    item { SectionHeader(title = stringResource(R.string.settings_power_button_header)) }
    item {
        SwitchRow(
            title = stringResource(R.string.settings_power_button_title),
            summary = stringResource(R.string.settings_power_button_summary),
            checked = settings.powerButton,
            onCheckedChange = { checked -> onUpdate { it.copy(powerButton = checked) } }
        )
    }
    if (settings.powerButton && !phoneStatus.canAppearOnTop) {
        item {
            val context = LocalContext.current
            NoticeCard(
                title = stringResource(R.string.settings_allow_on_top_title),
                text = stringResource(R.string.settings_allow_on_top_summary),
                warning = true,
                action = NoticeAction(stringResource(R.string.notice_allow)) {
                    openOnTopPermission(context)
                }
            )
        }
    }
    if (settings.powerButton && !phoneStatus.canRunInBackground) {
        item {
            val context = LocalContext.current
            NoticeCard(
                title = stringResource(R.string.settings_allow_background_title),
                text = stringResource(R.string.settings_allow_background_summary),
                warning = true,
                action = NoticeAction(stringResource(R.string.notice_allow)) {
                    requestBackgroundPermission(context)
                }
            )
        }
    }
}

private fun openOnTopPermission(context: Context) =
    context.startActivity(packageIntent(context, Settings.ACTION_MANAGE_OVERLAY_PERMISSION))

// The lint rule guards a Play Store policy; starting a service on charge needs the exemption.
@SuppressLint("BatteryLife")
private fun requestBackgroundPermission(context: Context) = context.startActivity(
    packageIntent(context, Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS)
)

private fun packageIntent(context: Context, action: String): Intent =
    Intent(action, Uri.fromParts("package", context.packageName, null))
