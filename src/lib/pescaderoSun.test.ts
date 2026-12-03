import {
  formatPescaderoTime,
  sunTimesForPescadero,
  utcOffsetMinutes,
  PESCADERO,
} from './pescaderoSun'

function assert(condition: boolean, message: string) {
  if (!condition) throw new Error(message)
}

function laDay(date: Date): string {
  return date.toLocaleDateString('en-CA', { timeZone: PESCADERO.timeZone })
}

function laClock(date: Date): string {
  // Normalize narrow no-break spaces from some Intl implementations.
  return formatPescaderoTime(date).replace(/\u202f/g, ' ')
}

// Civil-day boundary: just after LA midnight must use the new calendar day.
const justAfterMidnight = new Date('2026-03-04T00:00:30-08:00')
assert(utcOffsetMinutes(PESCADERO.timeZone, justAfterMidnight) === -480, 'PST offset')
const after = sunTimesForPescadero(justAfterMidnight)
assert(after.sunrise != null && after.sunset != null, 'times present after midnight')
assert(laDay(after.sunrise!) === '2026-03-04', `sunrise day after midnight, got ${laDay(after.sunrise!)}`)
assert(laDay(after.sunset!) === '2026-03-04', `sunset day after midnight, got ${laDay(after.sunset!)}`)

const justBeforeMidnight = new Date('2026-03-03T23:30:00-08:00')
const before = sunTimesForPescadero(justBeforeMidnight)
assert(laDay(before.sunrise!) === '2026-03-03', 'sunrise day before midnight')
assert(laDay(before.sunset!) === '2026-03-03', 'sunset day before midnight')

// Known midday sample (must stay stable for Android parity).
const midday = new Date('2026-03-03T12:00:00-08:00')
const mid = sunTimesForPescadero(midday)
assert(laClock(mid.sunrise!) === '6:37 AM', `expected 6:37 AM sunrise, got ${laClock(mid.sunrise!)}`)
assert(laClock(mid.sunset!) === '6:05 PM', `expected 6:05 PM sunset, got ${laClock(mid.sunset!)}`)

// DST spring forward day still uses Pacific civil day.
const dst = new Date('2026-03-08T15:00:00-07:00')
assert(utcOffsetMinutes(PESCADERO.timeZone, dst) === -420, 'PDT offset')
const dstTimes = sunTimesForPescadero(dst)
assert(laDay(dstTimes.sunrise!) === '2026-03-08', 'DST sunrise day')
assert(laDay(dstTimes.sunset!) === '2026-03-08', 'DST sunset day')

console.log('pescaderoSun tests passed')
