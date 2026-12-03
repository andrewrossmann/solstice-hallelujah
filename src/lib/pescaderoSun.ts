import * as SunCalc from 'suncalc'

/** Pescadero, California */
export const PESCADERO = {
  lat: 37.2552,
  lng: -122.3839,
  timeZone: 'America/Los_Angeles',
} as const

export type DaySunTimes = {
  sunrise: Date | null
  sunset: Date | null
}

/**
 * Minutes east of UTC for a zone at `date` (e.g. PST = -480, PDT = -420).
 * Matches SunCalc's `utcOffset` so rise/set follow the civil calendar day.
 */
export function utcOffsetMinutes(timeZone: string, date: Date): number {
  const parts = new Intl.DateTimeFormat('en-US', {
    timeZone,
    timeZoneName: 'longOffset',
    hour: '2-digit',
  }).formatToParts(date)
  const name = parts.find((p) => p.type === 'timeZoneName')?.value ?? ''
  const match = name.match(/GMT([+-])(\d+)(?::(\d+))?/)
  if (!match) {
    throw new Error(`Could not parse offset from ${name || '(empty)'}`)
  }
  const sign = match[1] === '-' ? -1 : 1
  const hours = Number(match[2])
  const minutes = Number(match[3] ?? '0')
  return sign * (hours * 60 + minutes)
}

/**
 * Sunrise/sunset for the America/Los_Angeles calendar day containing `date`.
 * Passes civil-day `utcOffset` into SunCalc so times stay on that day near midnight
 * (solar-day mode alone can still show the previous day's events for ~1h after LA midnight).
 */
export function sunTimesForPescadero(date: Date = new Date()): DaySunTimes {
  const offset = utcOffsetMinutes(PESCADERO.timeZone, date)
  const times = SunCalc.getTimes(date, PESCADERO.lat, PESCADERO.lng, 0, offset)
  const sunrise = times.sunrise
  const sunset = times.sunset
  return {
    sunrise: sunrise && !Number.isNaN(sunrise.getTime()) ? sunrise : null,
    sunset: sunset && !Number.isNaN(sunset.getTime()) ? sunset : null,
  }
}

export function formatPescaderoTime(date: Date): string {
  return date.toLocaleTimeString('en-US', {
    timeZone: PESCADERO.timeZone,
    hour: 'numeric',
    minute: '2-digit',
  })
}
