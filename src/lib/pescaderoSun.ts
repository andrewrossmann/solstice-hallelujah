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

export function sunTimesForPescadero(date: Date = new Date()): DaySunTimes {
  const times = SunCalc.getTimes(date, PESCADERO.lat, PESCADERO.lng)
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
