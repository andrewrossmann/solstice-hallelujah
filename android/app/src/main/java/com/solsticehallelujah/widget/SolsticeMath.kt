package com.solsticehallelujah.widget

import java.util.Calendar
import java.util.TimeZone
import kotlin.math.PI
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

object SolsticeMath {
    /** Northern-hemisphere winter solstice calendar day (Dec 21). */
    fun winterSolstice(year: Number): Calendar =
        Calendar.getInstance().apply {
            clear()
            set(Calendar.YEAR, year.toInt())
            set(Calendar.MONTH, Calendar.DECEMBER)
            set(Calendar.DAY_OF_MONTH, 21)
        }

    fun nextWinterSolstice(from: Calendar = Calendar.getInstance()): Calendar {
        val today = startOfDay(from)
        val thisYear = winterSolstice(from.get(Calendar.YEAR))
        return if (today.timeInMillis <= thisYear.timeInMillis) {
            thisYear
        } else {
            winterSolstice(from.get(Calendar.YEAR) + 1)
        }
    }

    fun daysUntilSolstice(from: Calendar = Calendar.getInstance()): Int {
        val today = startOfDay(from)
        val solstice = startOfDay(nextWinterSolstice(from))
        val ms = solstice.timeInMillis - today.timeInMillis
        return ((ms + 12 * 60 * 60 * 1000L) / (24 * 60 * 60 * 1000L)).toInt()
    }

    fun startOfDay(cal: Calendar): Calendar =
        (cal.clone() as Calendar).apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
}

/** Approximate sunrise / sunset for a lat/lng using a NOAA-style solar calculation. */
object PescaderoSun {
    val LAT = 37.2552
    val LNG = -122.3839
    val ZONE: TimeZone = TimeZone.getTimeZone("America/Los_Angeles")

    data class Times(val sunriseMs: Long?, val sunsetMs: Long?)

    fun timesFor(day: Calendar = Calendar.getInstance()): Times {
        val local = (day.clone() as Calendar).apply { timeZone = ZONE }
        val year = local.get(Calendar.YEAR)
        val month = local.get(Calendar.MONTH) + 1
        val dayOfMonth = local.get(Calendar.DAY_OF_MONTH)

        val sunrise = solarEvent(year, month, dayOfMonth, rising = true) ?: return Times(null, null)
        val sunset = solarEvent(year, month, dayOfMonth, rising = false)
        return Times(sunrise, sunset)
    }

    fun formatTime(ms: Long): String {
        val cal = Calendar.getInstance(ZONE).apply { timeInMillis = ms }
        val hour24 = cal.get(Calendar.HOUR_OF_DAY)
        val minute = cal.get(Calendar.MINUTE)
        val amPm = if (hour24 < 12) "AM" else "PM"
        val hour12 = when (val h = hour24 % 12) {
            0 -> 12
            else -> h
        }
        return "%d:%02d %s".format(hour12, minute, amPm)
    }

    private fun solarEvent(year: Int, month: Int, day: Int, rising: Boolean): Long? {
        // Day of year
        val n1 = floor(275.0 * month / 9.0)
        val n2 = floor((month + 9.0) / 12.0)
        val n3 = 1 + floor((year - 4.0 * floor(year / 4.0) + 2.0) / 3.0)
        val n = n1 - (n2 * n3) + day - 30.0

        val lngHour = LNG / 15.0
        val t = if (rising) n + ((6.0 - lngHour) / 24.0) else n + ((18.0 - lngHour) / 24.0)

        val m = (0.9856 * t) - 3.289
        var l = m + (1.916 * sin(rad(m))) + (0.020 * sin(rad(2 * m))) + 282.634
        l = normalizeDegrees(l)

        var ra = deg(kotlin.math.atan(0.91764 * tan(rad(l))))
        ra = normalizeDegrees(ra)
        val lQuadrant = floor(l / 90.0) * 90.0
        val raQuadrant = floor(ra / 90.0) * 90.0
        ra = (ra + (lQuadrant - raQuadrant)) / 15.0

        val sinDec = 0.39782 * sin(rad(l))
        val cosDec = cos(asin(sinDec))

        val zenith = 90.833
        val cosH = (cos(rad(zenith)) - (sinDec * sin(rad(LAT)))) / (cosDec * cos(rad(LAT)))
        if (cosH > 1 || cosH < -1) return null

        var h = if (rising) {
            360.0 - deg(acos(cosH))
        } else {
            deg(acos(cosH))
        }
        h /= 15.0

        val localT = h + ra - (0.06571 * t) - 6.605
        var ut = localT - lngHour
        ut = ((ut % 24) + 24) % 24

        val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month - 1)
            set(Calendar.DAY_OF_MONTH, day)
            val hour = floor(ut).toInt()
            val minute = floor((ut - hour) * 60.0).toInt()
            val second = floor((((ut - hour) * 60.0) - minute) * 60.0).toInt()
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, second)
        }
        return cal.timeInMillis
    }

    private fun rad(d: Double) = d * PI / 180.0
    private fun deg(r: Double) = r * 180.0 / PI
    private fun normalizeDegrees(d: Double): Double {
        var x = d % 360.0
        if (x < 0) x += 360.0
        return x
    }
}
