import { daysUntilSolstice, nextWinterSolstice, winterSolsticeDate } from './solstice'

function assert(condition: boolean, message: string) {
  if (!condition) throw new Error(message)
}

const solstice2026 = winterSolsticeDate(2026)
assert(solstice2026.getMonth() === 11 && solstice2026.getDate() === 21, 'solstice is Dec 21')

const before = new Date(2026, 11, 3)
assert(daysUntilSolstice(before) === 18, `expected 18 days from Dec 3, got ${daysUntilSolstice(before)}`)

const onDay = new Date(2026, 11, 21)
assert(daysUntilSolstice(onDay) === 0, 'solstice day should be 0')

const after = new Date(2026, 11, 22)
const next = nextWinterSolstice(after)
assert(next.getFullYear() === 2027, 'after solstice, next year')
assert(daysUntilSolstice(after) > 300, 'late December should roll to next year')

const midYear = new Date(2026, 5, 21)
assert(daysUntilSolstice(midYear) === 183, `expected 183 from Jun 21, got ${daysUntilSolstice(midYear)}`)

console.log('solstice tests passed')
