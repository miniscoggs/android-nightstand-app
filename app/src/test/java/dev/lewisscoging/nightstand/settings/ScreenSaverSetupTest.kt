package dev.lewisscoging.nightstand.settings

import org.junit.Assert.assertEquals
import org.junit.Test

class ScreenSaverSetupTest {
    @Test
    fun allThreeSetIsReady() = assertEquals(
        ScreenSaverSetup.READY,
        screenSaverSetup(true, on = true, startsOnCharge = true)
    )

    @Test
    fun anotherScreenSaverChosenComesFirst() = assertEquals(
        ScreenSaverSetup.NOT_SELECTED,
        screenSaverSetup(false, on = false, startsOnCharge = false)
    )

    @Test
    fun turnedOffComesBeforeTheChargingOption() = assertEquals(
        ScreenSaverSetup.TURNED_OFF,
        screenSaverSetup(true, on = false, startsOnCharge = false)
    )

    @Test
    fun notStartingOnChargeIsReported() = assertEquals(
        ScreenSaverSetup.NOT_ON_CHARGE,
        screenSaverSetup(true, on = true, startsOnCharge = false)
    )

    @Test
    fun anUnreadableSettingIsUnknownNotReady() {
        val unknown = ScreenSaverSetup.UNKNOWN
        assertEquals(unknown, screenSaverSetup(null, on = true, startsOnCharge = true))
        assertEquals(unknown, screenSaverSetup(true, on = null, startsOnCharge = true))
        assertEquals(unknown, screenSaverSetup(true, on = true, startsOnCharge = null))
    }

    @Test
    fun aKnownProblemWinsOverAnUnreadableSetting() = assertEquals(
        ScreenSaverSetup.TURNED_OFF,
        screenSaverSetup(null, on = false, startsOnCharge = null)
    )
}
