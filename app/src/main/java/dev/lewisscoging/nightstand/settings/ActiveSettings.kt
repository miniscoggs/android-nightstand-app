package dev.lewisscoging.nightstand.settings

import android.content.Context
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** The stored settings with the hours that Always On Display allows, read afresh on each change. */
fun activeSettings(context: Context): Flow<NightstandSettings> =
    SettingsRepository(context.applicationContext.settingsDataStore).settings
        .map { settings -> settings.withAodHours(readAodState(context)) }
