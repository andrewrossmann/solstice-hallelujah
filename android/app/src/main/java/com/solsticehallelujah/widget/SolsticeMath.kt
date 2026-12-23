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

enum class SolsticeKind { SUMMER, WINTER }

data class UpcomingSolstice(val date: Calendar, val kind: SolsticeKind)

object SolsticeMath {
    /** Meeus, Astronomical Algorithms, table 27.B (years 1000–3000). */
    private val JUNE_JDE0 = doubleArrayOf(2451716.56767, 365241.62603, 0.00325, 0.00888, -0.00030)
    private val DECEMBER_JDE0 = doubleArrayOf(2451900.05952, 365242.74049, -0.06223, -0.00823, 0.00032)

    /** Meeus table 27.C: A·cos(B + C·T), A in 1e-5 day, B and C in degrees. */
    private val PERIODIC_TERMS = arrayOf(
        doubleArrayOf(485.0, 324.96, 1934.136),
        doubleArrayOf(203.0, 337.23, 32964.467),
        doubleArrayOf(199.0, 342.08, 20.186),
        doubleArrayOf(182.0, 27.85, 445267.112),
        doubleArrayOf(156.0, 73.14, 45036.886),
        doubleArrayOf(136.0, 171.52, 22518.443),
        doubleArrayOf(77.0, 222.54, 65928.934),
        doubleArrayOf(74.0, 296.72, 3034.906),
        doubleArrayOf(70.0, 243.58, 9037.513),
        doubleArrayOf(58.0, 119.81, 33718.147),
        doubleArrayOf(52.0, 297.17, 150.678),
        doubleArrayOf(50.0, 21.02, 2281.226),
        doubleArrayOf(45.0, 247.54, 29929.562),
        doubleArrayOf(44.0, 325.15, 31555.956),
        doubleArrayOf(29.0, 60.93, 443.417),
        doubleArrayOf(18.0, 155.12, 67555.328),
        doubleArrayOf(17.0, 288.79, 4562.452),
        doubleArrayOf(16.0, 198.04, 62894.029),
        doubleArrayOf(14.0, 199.76, 31436.921),
        doubleArrayOf(12.0, 95.39, 14577.848),
        doubleArrayOf(12.0, 287.11, 31931.756),
        doubleArrayOf(12.0, 320.81, 34777.259),
        doubleArrayOf(9.0, 227.73, 1222.114),
        doubleArrayOf(8.0, 15.45, 16859.074),
    )

    fun summerSolstice(year: Int, zone: TimeZone = TimeZone.getDefault()): Calendar =
        solsticeCalendarDay(year, SolsticeKind.SUMMER, zone)

    fun winterSolstice(year: Int, zone: TimeZone = TimeZone.getDefault()): Calendar =
        solsticeCalendarDay(year, SolsticeKind.WINTER, zone)

    fun solsticeInstantMs(year: Int, kind: SolsticeKind): Long {
        val jde0 = meanJde(year, if (kind == SolsticeKind.SUMMER) JUNE_JDE0 else DECEMBER_JDE0)
        val t = (jde0 - 2451545.0) / 36525.0
        val w = 35999.373 * t - 2.47
        val dl = 1.0 + 0.0334 * cos(w * RAD) + 0.0007 * cos(2.0 * w * RAD)
        var s = 0.0
        for (term in PERIODIC_TERMS) {
            s += term[0] * cos((term[1] + term[2] * t) * RAD)
        }
        val jdeTt = jde0 + 0.00001 * s / dl
        val jdeUt = jdeTt - deltaTSeconds(year) / 86400.0
        return ((jdeUt + 0.5 - J1970) * DAY_MS).toLong()
    }

    /**
     * Upcoming solstice for the local calendar day of [from].
     * On a solstice day itself, that solstice is still current (0 days).
     * The next calendar day, the count switches to the other solstice.
     */
    fun nextSolstice(from: Calendar = Calendar.getInstance()): UpcomingSolstice {
        val today = startOfDay(from)
        val year = today.get(Calendar.YEAR)
        val zone = from.timeZone
        val candidates = mutableListOf<UpcomingSolstice>()
        for (y in (year - 1)..(year + 1)) {
            candidates += UpcomingSolstice(summerSolstice(y, zone), SolsticeKind.SUMMER)
            candidates += UpcomingSolstice(winterSolstice(y, zone), SolsticeKind.WINTER)
        }
        candidates.sortBy { it.date.timeInMillis }
        return candidates.first { startOfDay(it.date).timeInMillis >= today.timeInMillis }
    }

    fun daysUntilSolstice(from: Calendar = Calendar.getInstance()): Int {
        val today = startOfDay(from)
        val solstice = startOfDay(nextSolstice(from).date)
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

    private const val RAD = PI / 180.0
    private const val DAY_MS = 86_400_000.0
    private const val J1970 = 2_440_588.0

    private fun solsticeCalendarDay(year: Int, kind: SolsticeKind, zone: TimeZone): Calendar =
        Calendar.getInstance(zone).apply {
            timeInMillis = solsticeInstantMs(year, kind)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

    private fun meanJde(year: Int, coeffs: DoubleArray): Double {
        val y = (year - 2000) / 1000.0
        return coeffs[0] + y * (coeffs[1] + y * (coeffs[2] + y * (coeffs[3] + y * coeffs[4])))
    }

    /** ΔT = TT − UT in seconds (same Espenak & Meeus fits as SunCalc). */
    private fun deltaTSeconds(year: Int): Double {
        val y = year.toDouble()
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
