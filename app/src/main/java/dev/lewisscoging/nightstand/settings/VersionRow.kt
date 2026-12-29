package dev.lewisscoging.nightstand.settings

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import dev.lewisscoging.nightstand.R
import dev.lewisscoging.nightstand.settings.components.ClickableRow

/** Shows which build is installed; tapping it shows or hides the setup check. */
@Composable
fun VersionRow(onClick: () -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    ClickableRow(
        title = stringResource(R.string.settings_version_title),
        summary = appVersionName(context),
        onClickLabel = stringResource(R.string.settings_version_action),
        onClick = onClick,
        modifier = modifier
    )
}

private fun appVersionName(context: Context): String =
    context.packageManager.getPackageInfo(context.packageName, 0).versionName.orEmpty()
