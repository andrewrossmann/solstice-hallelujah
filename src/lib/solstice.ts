export type SolsticeKind = 'summer' | 'winter'

export type UpcomingSolstice = {
  /** Local calendar day of the upcoming (or current) solstice. */
  date: Date
  kind: SolsticeKind
}

/** Meeus, Astronomical Algorithms, table 27.B (years 1000–3000). */
const JUNE_JDE0 = [2451716.56767, 365241.62603, 0.00325, 0.00888, -0.0003] as const
const DECEMBER_JDE0 = [2451900.05952, 365242.74049, -0.06223, -0.00823, 0.00032] as const

/** Meeus table 27.C: A·cos(B + C·T), A in 1e-5 day, B and C in degrees. */
const PERIODIC_TERMS: ReadonlyArray<readonly [number, number, number]> = [
  [485, 324.96, 1934.136],
  [203, 337.23, 32964.467],
  [199, 342.08, 20.186],
  [182, 27.85, 445267.112],
  [156, 73.14, 45036.886],
  [136, 171.52, 22518.443],
  [77, 222.54, 65928.934],
  [74, 296.72, 3034.906],
  [70, 243.58, 9037.513],
  [58, 119.81, 33718.147],
  [52, 297.17, 150.678],
  [50, 21.02, 2281.226],
  [45, 247.54, 29929.562],
  [44, 325.15, 31555.956],
  [29, 60.93, 443.417],
  [18, 155.12, 67555.328],
  [17, 288.79, 4562.452],
  [16, 198.04, 62894.029],
  [14, 199.76, 31436.921],
  [12, 95.39, 14577.848],
  [12, 287.11, 31931.756],
  [12, 320.81, 34777.259],
  [9, 227.73, 1222.114],
  [8, 15.45, 16859.074],
]

const RAD = Math.PI / 180
const J1970 = 2440588
const DAY_MS = 86_400_000

function startOfLocalDay(from: Date): Date {
  return new Date(from.getFullYear(), from.getMonth(), from.getDate())
}

function localCalendarDay(instant: Date): Date {
  return new Date(instant.getFullYear(), instant.getMonth(), instant.getDate())
}

/** ΔT = TT − UT in seconds (same Espenak & Meeus fits as SunCalc). */
function deltaTSeconds(year: number): number {
  const y = year
  let t: number
  if (y < 1920) {
    t = y - 1900
    return -2.79 + t * (1.494119 + t * (-0.0598939 + t * (0.0061966 - t * 0.000197)))
  }
  if (y < 1941) {
    t = y - 1920
    return 21.2 + t * (0.84493 + t * (-0.0761 + t * 0.0020936))
  }
  if (y < 1961) {
    t = y - 1950
    return 29.07 + t * (0.407 + t * (-1 / 233 + t / 2547))
  }
  if (y < 1986) {
    t = y - 1975
    return 45.45 + t * (1.067 + t * (-1 / 260 - t / 718))
  }
  if (y < 2005) {
    t = y - 2000
    return 63.86 + t * (0.3345 + t * (-0.060374 + t * (0.0017275 + t * (0.000651814 + t * 0.00002373599))))
  }
  if (y < 2050) {
    t = y - 2000
    return 62.92 + t * (0.32217 + t * 0.005589)
  }
  t = (y - 1820) / 100
  return -20 + 32 * t * t - 0.5628 * (2150 - y)
}

function meanJde(year: number, coeffs: readonly [number, number, number, number, number]): number {
  const y = (year - 2000) / 1000
  return coeffs[0] + y * (coeffs[1] + y * (coeffs[2] + y * (coeffs[3] + y * coeffs[4])))
}

/** Instant of the June (summer) or December (winter) solstice, Meeus ch. 27. */
export function solsticeInstant(year: number, kind: SolsticeKind): Date {
  const jde0 = meanJde(year, kind === 'summer' ? JUNE_JDE0 : DECEMBER_JDE0)
  const t = (jde0 - 2451545) / 36525
  const w = 35999.373 * t - 2.47
  const dl = 1 + 0.0334 * Math.cos(w * RAD) + 0.0007 * Math.cos(2 * w * RAD)
  let s = 0
  for (const [a, b, c] of PERIODIC_TERMS) {
    s += a * Math.cos((b + c * t) * RAD)
  }
  const jdeTt = jde0 + (0.00001 * s) / dl
  const jdeUt = jdeTt - deltaTSeconds(year) / 86400
  return new Date((jdeUt + 0.5 - J1970) * DAY_MS)
}

function solsticeCalendarDay(year: number, kind: SolsticeKind): Date {
  return localCalendarDay(solsticeInstant(year, kind))
}

/** Northern-hemisphere summer solstice calendar day for a given year (local). */
export function summerSolsticeDate(year: number): Date {
  return solsticeCalendarDay(year, 'summer')
}

/** Northern-hemisphere winter solstice calendar day for a given year (local). */
export function winterSolsticeDate(year: number): Date {
  return solsticeCalendarDay(year, 'winter')
}

/**
 * Upcoming solstice for the local calendar day of `from`.
 * On a solstice day itself, that solstice is still current (0 days).
 * The next calendar day, the count switches to the other solstice.
 */
export function nextSolstice(from: Date = new Date()): UpcomingSolstice {
  const today = startOfLocalDay(from)
  const year = today.getFullYear()
  const candidates: UpcomingSolstice[] = []
  for (const y of [year - 1, year, year + 1]) {
    candidates.push({ date: summerSolsticeDate(y), kind: 'summer' })
    candidates.push({ date: winterSolsticeDate(y), kind: 'winter' })
  }
  candidates.sort((a, b) => a.date.getTime() - b.date.getTime())
  const upcoming = candidates.find((c) => c.date.getTime() >= today.getTime())
  if (!upcoming) {
    throw new Error(`No upcoming solstice found for ${today.toISOString()}`)
  }
  return upcoming
}

/** Whole calendar days from today (local) until the next summer or winter solstice. */
export function daysUntilSolstice(from: Date = new Date()): number {
  const solstice = nextSolstice(from).date
  const startOfToday = startOfLocalDay(from)
  const startOfSolstice = startOfLocalDay(solstice)
  return Math.round((startOfSolstice.getTime() - startOfToday.getTime()) / DAY_MS)
}

export function formatSolsticeLabel(date: Date): string {
  return date.toLocaleDateString(undefined, {
    weekday: 'long',
    month: 'long',
    day: 'numeric',
    year: 'numeric',
  })
}

export function solsticeDisplayName(kind: SolsticeKind): string {
  return kind === 'summer' ? 'summer solstice' : 'winter solstice'
}
