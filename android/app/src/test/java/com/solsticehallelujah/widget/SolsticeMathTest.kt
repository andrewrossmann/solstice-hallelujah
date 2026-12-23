package com.solsticehallelujah.widget

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.util.Calendar
import java.util.TimeZone

class SolsticeMathTest {
    private val utc = TimeZone.getTimeZone("UTC")
    private val pacific = TimeZone.getTimeZone("America/Los_Angeles")

    private fun calendarAt(zone: TimeZone, year: Int, month: Int, day: Int): Calendar =
        Calendar.getInstance(zone).apply {
            clear()
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month - 1)
            set(Calendar.DAY_OF_MONTH, day)
        }

    private fun localDayOf(zone: TimeZone, iso: String): Calendar {
        val instant = Instant.parse(iso)
        return Calendar.getInstance(zone).apply {
            timeInMillis = instant.toEpochMilli()
        }.let(SolsticeMath::startOfDay)
    }

    private fun ymd(cal: Calendar): String =
        "%04d-%02d-%02d".format(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH),
        )

    private fun addDays(cal: Calendar, days: Int): Calendar =
        (cal.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, days) }

    private fun assertAround(
        zone: TimeZone,
        kind: SolsticeKind,
        iso: String,
        afterKind: SolsticeKind,
        afterIso: String,
    ) {
        val day = localDayOf(zone, iso)
        val before = addDays(day, -1)
        val after = addDays(day, 1)
        val afterTarget = localDayOf(zone, afterIso)

        val beforeNext = SolsticeMath.nextSolstice(before)
        assertEquals("$iso day-before kind", kind, beforeNext.kind)
        assertEquals("$iso day-before date", ymd(day), ymd(beforeNext.date))
        assertEquals("$iso day-before count", 1, SolsticeMath.daysUntilSolstice(before))

        val onNext = SolsticeMath.nextSolstice(day)
        assertEquals("$iso on-day kind", kind, onNext.kind)
        assertEquals("$iso on-day count", 0, SolsticeMath.daysUntilSolstice(day))

        val afterNext = SolsticeMath.nextSolstice(after)
        assertEquals("$iso day-after kind", afterKind, afterNext.kind)
        assertEquals("$iso day-after date", ymd(afterTarget), ymd(afterNext.date))
        assertTrue("$iso day-after count", SolsticeMath.daysUntilSolstice(after) > 0)
    }

    @Test
    fun matchesUsnoCalendarDaysInUtcAndPacific() {
        for (zone in listOf(utc, pacific)) {
            assertEquals(
                ymd(localDayOf(zone, "2024-06-20T20:51:00Z")),
                ymd(SolsticeMath.summerSolstice(2024, zone)),
            )
            assertEquals(
                ymd(localDayOf(zone, "2026-12-21T20:50:00Z")),
                ymd(SolsticeMath.winterSolstice(2026, zone)),
            )
            assertEquals(
                ymd(localDayOf(zone, "2027-06-21T14:11:00Z")),
                ymd(SolsticeMath.summerSolstice(2027, zone)),
            )
            assertEquals(
                ymd(localDayOf(zone, "2027-12-22T02:42:00Z")),
                ymd(SolsticeMath.winterSolstice(2027, zone)),
            )
            assertEquals(
                ymd(localDayOf(zone, "2028-06-20T20:02:00Z")),
                ymd(SolsticeMath.summerSolstice(2028, zone)),
            )
        }
        // 2024 June solstice is June 20, not a hardcoded June 21.
        assertEquals(2024, SolsticeMath.summerSolstice(2024, utc).get(Calendar.YEAR))
        assertEquals(Calendar.JUNE, SolsticeMath.summerSolstice(2024, utc).get(Calendar.MONTH))
        assertEquals(20, SolsticeMath.summerSolstice(2024, utc).get(Calendar.DAY_OF_MONTH))
        // 2027 December solstice is Dec 22 UTC and Dec 21 in Pacific.
        assertEquals(22, SolsticeMath.winterSolstice(2027, utc).get(Calendar.DAY_OF_MONTH))
        assertEquals(21, SolsticeMath.winterSolstice(2027, pacific).get(Calendar.DAY_OF_MONTH))
    }

    @Test
    fun countsAroundBothSolstices() {
        for (zone in listOf(utc, pacific)) {
            assertAround(zone, SolsticeKind.SUMMER, "2026-06-21T08:24:00Z", SolsticeKind.WINTER, "2026-12-21T20:50:00Z")
            assertAround(zone, SolsticeKind.WINTER, "2026-12-21T20:50:00Z", SolsticeKind.SUMMER, "2027-06-21T14:11:00Z")
            assertAround(zone, SolsticeKind.SUMMER, "2027-06-21T14:11:00Z", SolsticeKind.WINTER, "2027-12-22T02:42:00Z")
            assertAround(zone, SolsticeKind.SUMMER, "2024-06-20T20:51:00Z", SolsticeKind.WINTER, "2024-12-21T09:20:00Z")
        }
    }

    @Test
    fun lateDecember2026CountsTowardSummer2027() {
        for (zone in listOf(utc, pacific)) {
            val today = calendarAt(zone, 2026, 12, 23)
            val next = SolsticeMath.nextSolstice(today)
            assertEquals(SolsticeKind.SUMMER, next.kind)
            assertEquals(ymd(localDayOf(zone, "2027-06-21T14:11:00Z")), ymd(next.date))
            val days = SolsticeMath.daysUntilSolstice(today)
            assertTrue("late December should not roll to next winter, got $days", days in 170..190)
            assertEquals(18, SolsticeMath.daysUntilSolstice(calendarAt(zone, 2026, 12, 3)))
        }
    }
}
