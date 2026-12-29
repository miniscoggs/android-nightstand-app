package dev.lewisscoging.nightstand.settings

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AodStateTest {
    private val sevenAm = 7 * 60
    private val tenPm = 22 * 60

    @Test
    fun missingModeIsUnknownAndLeavesTheTimesFree() {
        val aod = aodStateOf(mode = null, tapToShow = 1, startMinutes = 0, endMinutes = 0)
        assertEquals(AodState.Unknown, aod)
        assertFalse(aod.locksTimes)
    }

    @Test
    fun offLeavesTheTimesFreeWhateverTheOldSchedule() {
        val aod = aodStateOf(0, tapToShow = 0, startMinutes = sevenAm, endMinutes = tenPm)
        assertEquals(AodState.Off, aod)
        assertFalse(aod.locksTimes)
    }

    @Test
    fun alwaysOnHasEqualTimesAndLocks() {
        val aod = aodStateOf(1, tapToShow = 0, startMinutes = 0, endMinutes = 0)
        assertEquals(AodState.On, aod)
        assertTrue(aod.locksTimes)
    }

    @Test
    fun tapToShowIgnoresAnOldSchedule() =
        assertEquals(AodState.On, aodStateOf(1, 1, startMinutes = sevenAm, endMinutes = tenPm))

    @Test
    fun outOfRangeTimesAreNotASchedule() =
        assertEquals(AodState.On, aodStateOf(1, 0, startMinutes = 700, endMinutes = 2200))

    @Test
    fun nightstandRunsInTheHoursAodIsOff() {
        val aod = aodStateOf(1, tapToShow = 0, startMinutes = sevenAm, endMinutes = tenPm)
        assertTrue(aod.locksTimes)
        val settings = NightstandSettings(startTime = 1, endTime = 2).withAodHours(aod)
        assertEquals(tenPm, settings.startTime)
        assertEquals(sevenAm, settings.endTime)
    }

    @Test
    fun aodOnAllDayTurnsNightstandOff() {
        val settings = NightstandSettings(startTime = 1, endTime = 2).withAodHours(AodState.On)
        assertFalse(settings.enabled)
    }

    @Test
    fun aodOffOrUnknownChangesNothing() {
        val settings = NightstandSettings(startTime = 1, endTime = 2)
        listOf(AodState.Unknown, AodState.Off).forEach { aod ->
            assertEquals(settings, settings.withAodHours(aod))
        }
    }
}
