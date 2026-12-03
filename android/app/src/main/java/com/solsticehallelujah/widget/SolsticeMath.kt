package com.solsticehallelujah.widget

import java.util.Calendar
import java.util.TimeZone
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.round
import kotlin.math.sin
import kotlin.math.sqrt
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

/**
 * Pescadero sunrise/sunset using the same SunCalc 2.x civil-day algorithm as the web app
 * (America/Los_Angeles calendar day + suncalc getTimes with utcOffset).
 */
object PescaderoSun {
    val LAT = 37.2552
    val LNG = -122.3839
    val ZONE: TimeZone = TimeZone.getTimeZone("America/Los_Angeles")

    data class Times(val sunriseMs: Long?, val sunsetMs: Long?)

    fun timesFor(day: Calendar = Calendar.getInstance()): Times {
        val ms = day.timeInMillis
        val offsetMinutes = ZONE.getOffset(ms) / 60_000
        val (sunrise, sunset) = SunCalcCompat.getTimes(ms, LAT, LNG, height = 0.0, utcOffsetMinutes = offsetMinutes)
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
}

/**
 * Kotlin port of suncalc@2.1.4 getTimes (sunrise/sunset only), including civil-day utcOffset.
 * Keep in lockstep with the web `suncalc` dependency so widget and page show the same clock times.
 */
internal object SunCalcCompat {
    private const val RAD = PI / 180.0
    private const val DAY_MS = 86_400_000.0
    private const val J1970 = 2_440_588.0
    private const val J2000 = 2_451_545.0
    private const val J0 = 9e-4
    private const val SUNRISE_ANGLE = -0.833

    fun getTimes(
        dateMs: Long,
        lat: Double,
        lng: Double,
        height: Double = 0.0,
        utcOffsetMinutes: Int,
    ): Pair<Long?, Long?> {
        val lw = RAD * -lng
        val phi = RAD * lat
        val dh = observerAngle(height)
        val dt = solarDayTransit(dateMs, lw, utcOffsetMinutes)
        val dec = sunCoords(toDaysTT(dt)).dec
        val sNoon = cos(phi - dec)
        val sNadir1 = -cos(phi + sunCoords(toDaysTT(dt - 0.5)).dec)
        val sNadir2 = -cos(phi + sunCoords(toDaysTT(dt + 0.5)).dec)
        val start = toDays(civilMidnight(dateMs, utcOffsetMinutes))
        val end = start + 1.0
        val prev = start < dt - 0.5
        val next = end > dt + 0.5
        val dt2 = when {
            prev -> solarTransit(dt - 1.0, lw)
            next -> solarTransit(dt + 1.0, lw)
            else -> dt
        }
        val dec2 = if (dt2 == dt) dec else sunCoords(toDaysTT(dt2)).dec
        val sNoon2 = cos(phi - dec2)

        val h0 = (SUNRISE_ANGLE + dh) * RAD
        var jrise = getSetJ(h0, dt - 0.5, dt, sNadir1, sNoon, dt, lw, phi, dec)
        var jset = getSetJ(h0, dt, dt + 0.5, sNoon, sNadir2, dt, lw, phi, dec)
        if (next && !(jrise >= start)) {
            jrise = getSetJ(h0, dt + 0.5, dt2, sNadir2, sNoon2, dt2, lw, phi, dec2)
        }
        if (prev && !(jset < end)) {
            jset = getSetJ(h0, dt2, dt - 0.5, sNoon2, sNadir1, dt2, lw, phi, dec2)
        }

        val sunrise = if (jrise >= start && jrise < end) fromJulian(jrise + J2000) else null
        val sunset = if (jset >= start && jset < end) fromJulian(jset + J2000) else null
        return sunrise to sunset
    }

    private fun fromJulian(j: Double): Long =
        ((j + 0.5 - J1970) * DAY_MS).toLong()

    private fun toDays(dateMs: Long): Double =
        dateMs / DAY_MS - 0.5 + J1970 - J2000

    private fun toDays(dateMs: Double): Double =
        dateMs / DAY_MS - 0.5 + J1970 - J2000

    private fun deltaT(d: Double): Double {
        val y = 2000.0 + d / 365.2425
        val t: Double
        when {
            y < 1920 -> {
                t = y - 1900
                return -2.79 + t * (1.494119 + t * (-0.0598939 + t * (0.0061966 - t * 0.000197)))
            }
            y < 1941 -> {
                t = y - 1920
                return 21.2 + t * (0.84493 + t * (-0.0761 + t * 0.0020936))
            }
            y < 1961 -> {
                t = y - 1950
                return 29.07 + t * (0.407 + t * (-1.0 / 233 + t / 2547))
            }
            y < 1986 -> {
                t = y - 1975
                return 45.45 + t * (1.067 + t * (-1.0 / 260 - t / 718))
            }
            y < 2005 -> {
                t = y - 2000
                return 63.86 + t * (
                    0.3345 + t * (
                        -0.060374 + t * (
                            0.0017275 + t * (0.000651814 + t * 0.00002373599)
                        )
                    )
                )
            }
            y < 2050 -> {
                t = y - 2000
                return 62.92 + t * (0.32217 + t * 0.005589)
            }
            else -> {
                t = (y - 1820) / 100
                return -20 + 32 * t * t - 0.5628 * (2150 - y)
            }
        }
    }

    private fun toDaysTT(d: Double): Double = d + deltaT(d) / 86400.0

    private fun siderealTime(d: Double, lw: Double): Double =
        RAD * (280.46061837 + 360.98564736629 * d) - lw

    private data class SunCoords(val ra: Double, val dec: Double)

    private fun sunCoords(d: Double): SunCoords {
        val t = d / 36525.0
        val L0 = RAD * (280.46646 + t * (36000.76983 + t * 0.0003032))
        val M = RAD * (357.52911 + t * (35999.05029 - t * 0.0001537))
        val sinM = sin(M)
        val cosM = cos(M)
        val C = RAD * (
            (1.914602 - t * (0.004817 + t * 0.000014)) * sinM +
                (0.019993 - 0.000101 * t) * 2 * sinM * cosM +
                0.000289 * sinM * (3 - 4 * sinM * sinM)
        )
        val Om = RAD * (125.04 - 1934.136 * t)
        val L = L0 + C - RAD * (0.00569 + 0.00478 * sin(Om))
        val e = RAD * (23.439291 - t * (0.0130042 + t * (0.00000016 - t * 0.000000504))) +
            RAD * 0.00256 * cos(Om)
        return SunCoords(
            ra = atan2(cos(e) * sin(L), cos(L)),
            dec = asin(sin(e) * sin(L)),
        )
    }

    private fun observerAngle(height: Double): Double =
        -2.076 * sqrt(height) / 60.0

    private fun wrapPi(a: Double): Double =
        a - 2 * PI * round(a / (2 * PI))

    private fun solarTransit(dtIn: Double, lw: Double): Double {
        var dt = dtIn
        repeat(3) {
            val H = wrapPi(siderealTime(dt, lw) - sunCoords(toDaysTT(dt)).ra)
            dt -= H / (2 * PI)
        }
        return dt
    }

    private fun getSetJ(
        h0: Double,
        aIn: Double,
        bIn: Double,
        sa: Double,
        sb: Double,
        dt: Double,
        lw: Double,
        phi: Double,
        decT: Double,
    ): Double {
        val s0 = sin(h0)
        val rising = sa < sb
        if (!((sa - s0) * (sb - s0) <= 0)) return Double.NaN
        val cosH0 = (s0 - sin(phi) * sin(decT)) / (cos(phi) * cos(decT))
        val H0 = when {
            cosH0 <= -1 -> PI
            cosH0 >= 1 -> 0.0
            else -> acos(cosH0)
        }
        var a = aIn
        var b = bIn
        var d = dt + (if (rising) -H0 else H0) / (2 * PI)
        var dx = b - a
        while (true) {
            val c = sunCoords(toDaysTT(d))
            val H = siderealTime(d, lw) - c.ra
            val k = cos(phi) * cos(c.dec)
            val f = sin(phi) * sin(c.dec) + k * cos(H) - s0
            if ((f < 0) == rising) a = d else b = d
            val step = f / (2 * PI * k * sin(H))
            if (d + step > a && d + step < b && abs(step) <= abs(dx) / 2) {
                dx = step
                d += step
                if (abs(step) < 1e-5) return d
            } else {
                dx = (b - a) / 2
                d = a + dx
                if (b - a < 1e-8) return d
            }
        }
    }

    private fun civilMidnight(dateMs: Long, utcOffsetMinutes: Int): Double {
        val offMs = utcOffsetMinutes * 60_000.0
        return floor((dateMs + offMs) / DAY_MS) * DAY_MS - offMs
    }

    private fun solarDayTransit(dateMs: Long, lw: Double, utcOffsetMinutes: Int): Double {
        val anchor = civilMidnight(dateMs, utcOffsetMinutes) + DAY_MS / 2
        val lon = J0 + lw / (2 * PI)
        return solarTransit(round(toDays(anchor) - lon) + lon, lw)
    }
}
