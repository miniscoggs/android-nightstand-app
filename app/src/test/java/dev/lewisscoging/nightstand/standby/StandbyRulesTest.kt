package dev.lewisscoging.nightstand.standby

import dev.lewisscoging.nightstand.settings.NightstandSettings
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StandbyRulesTest {
    private val settings = NightstandSettings(powerButton = true)
    private val elevenPm = 23 * 60
    private val midday = 12 * 60

    @Test
    fun startsInsideTheHours() = assertTrue(settings.powerButtonStartsClock(elevenPm))

    @Test
    fun staysOffOutsideTheHours() = assertFalse(settings.powerButtonStartsClock(midday))

    @Test
    fun staysOffUnlessTurnedOn() {
        assertFalse(settings.copy(powerButton = false).powerButtonStartsClock(elevenPm))
        assertFalse(settings.copy(enabled = false).powerButtonStartsClock(elevenPm))
    }

    @Test
    fun screenOffDuringOrJustAfterADreamEndedIt() {
        assertTrue(screenOffEndedDream(dreaming = true, millisSinceDreamEnded = null))
        assertTrue(screenOffEndedDream(dreaming = false, millisSinceDreamEnded = 100))
    }

    @Test
    fun screenOffWithNoRecentDreamDidNot() {
        assertFalse(screenOffEndedDream(dreaming = false, millisSinceDreamEnded = null))
        assertFalse(screenOffEndedDream(dreaming = false, DREAM_JUST_ENDED_MS))
    }
}
