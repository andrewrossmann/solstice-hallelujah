import {
  daysUntilSolstice,
  nextSolstice,
  solsticeInstant,
  summerSolsticeDate,
  winterSolsticeDate,
} from './solstice'

function assert(condition: boolean, message: string) {
  if (!condition) throw new Error(message)
}

function ymd(date: Date): string {
  const y = date.getFullYear()
  const m = String(date.getMonth() + 1).padStart(2, '0')
  const d = String(date.getDate()).padStart(2, '0')
  return `${y}-${m}-${d}`
}

function localDay(year: number, month: number, day: number): Date {
  return new Date(year, month - 1, day)
}

function addDays(date: Date, days: number): Date {
  return new Date(date.getFullYear(), date.getMonth(), date.getDate() + days)
}

function assertSameDay(actual: Date, expected: Date, message: string) {
  assert(ymd(actual) === ymd(expected), `${message}: expected ${ymd(expected)}, got ${ymd(actual)}`)
}

/** USNO UT instants; calendar day is taken in the runtime local zone, matching app day boundaries. */
const USNO = {
  summer2024: '2024-06-20T20:51:00Z',
  winter2024: '2024-12-21T09:20:00Z',
  summer2026: '2026-06-21T08:24:00Z',
  winter2026: '2026-12-21T20:50:00Z',
  summer2027: '2027-06-21T14:11:00Z',
  winter2027: '2027-12-22T02:42:00Z',
  summer2028: '2028-06-20T20:02:00Z',
} as const

function localDayOfInstant(iso: string): Date {
  return localDay(
    new Date(iso).getFullYear(),
    new Date(iso).getMonth() + 1,
    new Date(iso).getDate(),
  )
}

for (const [kind, year, iso] of [
  ['summer', 2024, USNO.summer2024],
  ['winter', 2024, USNO.winter2024],
  ['summer', 2026, USNO.summer2026],
  ['winter', 2026, USNO.winter2026],
  ['summer', 2027, USNO.summer2027],
  ['winter', 2027, USNO.winter2027],
  ['summer', 2028, USNO.summer2028],
] as const) {
  const computed = kind === 'summer' ? summerSolsticeDate(year) : winterSolsticeDate(year)
  assertSameDay(computed, localDayOfInstant(iso), `${kind} ${year} calendar day`)
  const deltaMin = Math.abs(solsticeInstant(year, kind).getTime() - new Date(iso).getTime()) / 60000
  assert(deltaMin < 2, `${kind} ${year} instant within 2 min of USNO, got ${deltaMin.toFixed(2)} min`)
}

// June 20 years must not be hardcoded as June 21.
const summer2024 = summerSolsticeDate(2024)
assert(
  ymd(summer2024) === ymd(localDayOfInstant(USNO.summer2024)),
  '2024 summer solstice uses the astronomical calendar day',
)

function assertAroundSolstice(
  kind: 'summer' | 'winter',
  year: number,
  iso: string,
  afterKind: 'summer' | 'winter',
  afterYear: number,
  afterIso: string,
) {
  const day = localDayOfInstant(iso)
  const before = addDays(day, -1)
  const after = addDays(day, 1)
  const afterTarget = localDayOfInstant(afterIso)

  const beforeNext = nextSolstice(before)
  assert(beforeNext.kind === kind, `${ymd(before)} should still count toward ${kind} ${year}`)
  assertSameDay(beforeNext.date, day, `${ymd(before)} target`)
  assert(daysUntilSolstice(before) === 1, `${ymd(before)} should be 1 day before ${kind}`)

  const onNext = nextSolstice(day)
  assert(onNext.kind === kind, `${ymd(day)} is ${kind} solstice day`)
  assert(daysUntilSolstice(day) === 0, `${ymd(day)} should show 0`)

  const afterNext = nextSolstice(after)
  assert(
    afterNext.kind === afterKind,
    `${ymd(after)} should switch to ${afterKind} ${afterYear}, got ${afterNext.kind}`,
  )
  assertSameDay(afterNext.date, afterTarget, `${ymd(after)} target after ${kind}`)
  assert(daysUntilSolstice(after) > 0, `${ymd(after)} should count toward the other solstice`)
}

assertAroundSolstice('summer', 2026, USNO.summer2026, 'winter', 2026, USNO.winter2026)
assertAroundSolstice('winter', 2026, USNO.winter2026, 'summer', 2027, USNO.summer2027)
assertAroundSolstice('summer', 2027, USNO.summer2027, 'winter', 2027, USNO.winter2027)
assertAroundSolstice('summer', 2024, USNO.summer2024, 'winter', 2024, USNO.winter2024)

// Project "today": 2026-12-23 counts toward summer solstice 2027.
const lateDecember = localDay(2026, 12, 23)
const lateNext = nextSolstice(lateDecember)
assert(lateNext.kind === 'summer', `2026-12-23 should count toward summer, got ${lateNext.kind}`)
assertSameDay(lateNext.date, localDayOfInstant(USNO.summer2027), '2026-12-23 target is summer 2027')
const expectedLateDays = Math.round(
  (localDayOfInstant(USNO.summer2027).getTime() - lateDecember.getTime()) / 86_400_000,
)
assert(
  daysUntilSolstice(lateDecember) === expectedLateDays,
  `2026-12-23 expected ${expectedLateDays} days to summer 2027, got ${daysUntilSolstice(lateDecember)}`,
)
assert(daysUntilSolstice(lateDecember) > 100, 'late December should not roll to next winter')

const beforeWinter2026 = localDay(2026, 12, 3)
assert(daysUntilSolstice(beforeWinter2026) === 18, `expected 18 from Dec 3 2026, got ${daysUntilSolstice(beforeWinter2026)}`)
assert(nextSolstice(beforeWinter2026).kind === 'winter', 'early December still winter')

console.log(`solstice tests passed (TZ=${Intl.DateTimeFormat().resolvedOptions().timeZone})`)
