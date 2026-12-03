package com.solsticehallelujah.widget

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class PescaderoSunTest {
    private val zone = TimeZone.getTimeZone("America/Los_Angeles")

    private fun calendarAt(year: Int, month: Int, day: Int, hour: Int, minute: Int): Calendar =
        Calendar.getInstance(zone).apply {
            clear()
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month - 1)
            set(Calendar.DAY_OF_MONTH, day)
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
        }

    @Test
    fun matchesWebSunCalcForMarchMidday() {
        // Golden values from suncalc@2.1.4 getTimes(..., utcOffset) for 2026-03-03 noon PT.
        val times = PescaderoSun.timesFor(calendarAt(2026, 3, 3, 12, 0))
        assertEquals(1_772_548_655_893L, times.sunriseMs)
        assertEquals(1_772_589_942_896L, times.sunsetMs)
        assertEquals("6:37 AM", PescaderoSun.formatTime(times.sunriseMs!!))
        assertEquals("6:05 PM", PescaderoSun.formatTime(times.sunsetMs!!))
    }

    @Test
    fun usesNewCivilDayJustAfterLosAngelesMidnight() {
        val times = PescaderoSun.timesFor(calendarAt(2026, 3, 4, 0, 0).apply {
            set(Calendar.SECOND, 30)
        })
        assertNotNull(times.sunriseMs)
        assertNotNull(times.sunsetMs)
        // Golden from web for 2026-03-04T00:00:30-08:00
        assertEquals(1_772_634_971_890L, times.sunriseMs)
        assertEquals(1_772_676_400_961L, times.sunsetMs)
        assertEquals("6:36 AM", PescaderoSun.formatTime(times.sunriseMs!!))
        assertEquals("6:06 PM", PescaderoSun.formatTime(times.sunsetMs!!))
    }

    @Test
    fun matchesWebSunCalcForSolstices() {
        val june = PescaderoSun.timesFor(calendarAt(2026, 6, 21, 12, 0))
        assertEquals(1_782_046_171_447L, june.sunriseMs)
        assertEquals(1_782_099_202_048L, june.sunsetMs)

        val december = PescaderoSun.timesFor(calendarAt(2026, 12, 21, 12, 0))
        assertEquals(1_797_866_392_599L, december.sunriseMs)
        assertEquals(1_797_900_941_579L, december.sunsetMs)
    }
}
