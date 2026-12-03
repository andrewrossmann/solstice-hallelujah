/** Northern-hemisphere winter solstice date for a given year (calendar day). */
export function winterSolsticeDate(year: number): Date {
  // Astronomical winter solstice falls on Dec 21 or 22 UTC.
  // For a day-count widget, use Dec 21 — the date people expect on a calendar.
  return new Date(year, 11, 21)
}

export function nextWinterSolstice(from: Date = new Date()): Date {
  const year = from.getFullYear()
  const thisYear = winterSolsticeDate(year)
  const startOfToday = new Date(from.getFullYear(), from.getMonth(), from.getDate())

  if (startOfToday.getTime() <= thisYear.getTime()) {
    return thisYear
  }
  return winterSolsticeDate(year + 1)
}

/** Whole calendar days from today (local) until the next winter solstice. */
export function daysUntilSolstice(from: Date = new Date()): number {
  const solstice = nextWinterSolstice(from)
  const startOfToday = new Date(from.getFullYear(), from.getMonth(), from.getDate())
  const startOfSolstice = new Date(
    solstice.getFullYear(),
    solstice.getMonth(),
    solstice.getDate(),
  )
  const msPerDay = 24 * 60 * 60 * 1000
  return Math.round((startOfSolstice.getTime() - startOfToday.getTime()) / msPerDay)
}

export function formatSolsticeLabel(date: Date): string {
  return date.toLocaleDateString(undefined, {
    weekday: 'long',
    month: 'long',
    day: 'numeric',
    year: 'numeric',
  })
}
