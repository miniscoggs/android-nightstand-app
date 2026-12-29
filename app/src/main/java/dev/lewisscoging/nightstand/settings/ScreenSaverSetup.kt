package dev.lewisscoging.nightstand.settings

/** How far the phone's own screen saver settings are from starting Nightstand. */
enum class ScreenSaverSetup {
    READY,
    NOT_SELECTED,
    TURNED_OFF,
    NOT_ON_CHARGE,

    /** The phone would not say, so nothing can be claimed either way. */
    UNKNOWN
}

/** Reads the three phone settings in the order a user would fix them; null means unreadable. */
fun screenSaverSetup(selected: Boolean?, on: Boolean?, startsOnCharge: Boolean?): ScreenSaverSetup =
    when {
        selected == false -> ScreenSaverSetup.NOT_SELECTED
        on == false -> ScreenSaverSetup.TURNED_OFF
        startsOnCharge == false -> ScreenSaverSetup.NOT_ON_CHARGE
        selected == null || on == null || startsOnCharge == null -> ScreenSaverSetup.UNKNOWN
        else -> ScreenSaverSetup.READY
    }

val PhoneStatus.screenSaverSetup: ScreenSaverSetup
    get() = screenSaverSetup(nightstandSelected, screenSaverOn, startsOnCharge)
