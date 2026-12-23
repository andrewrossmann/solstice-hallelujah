import { useEffect, useState } from 'react'
import {
  formatPescaderoTime,
  sunTimesForPescadero,
} from '../lib/pescaderoSun'
import {
  daysUntilSolstice,
  formatSolsticeLabel,
  nextSolstice,
  solsticeDisplayName,
} from '../lib/solstice'
import { SunriseIcon, SunsetIcon } from './SunIcons'

function useSolsticeCountdown() {
  const [now, setNow] = useState(() => new Date())

  useEffect(() => {
    const tick = () => setNow(new Date())
    const id = window.setInterval(tick, 60_000)
    // Refresh at local midnight so the day count rolls over on time.
    const tomorrow = new Date()
    tomorrow.setHours(24, 0, 0, 0)
    const untilMidnight = tomorrow.getTime() - Date.now()
    const midnightId = window.setTimeout(() => {
      tick()
      window.setInterval(tick, 60_000)
    }, untilMidnight + 50)

    return () => {
      window.clearInterval(id)
      window.clearTimeout(midnightId)
    }
  }, [])

  const days = daysUntilSolstice(now)
  const upcoming = nextSolstice(now)
  const sun = sunTimesForPescadero(now)
  return { days, solstice: upcoming.date, kind: upcoming.kind, sun, now }
}

export function CalendarCountdown() {
  const { days, solstice, kind, sun } = useSolsticeCountdown()
  const isToday = days === 0
  const label = isToday ? 'TODAY' : days === 1 ? 'DAY' : 'DAYS'
  const seasonName = solsticeDisplayName(kind)
  const seasonTitle = kind === 'summer' ? 'Summer' : 'Winter'
  const sunriseLabel = sun.sunrise ? formatPescaderoTime(sun.sunrise) : '—'
  const sunsetLabel = sun.sunset ? formatPescaderoTime(sun.sunset) : '—'
  const todayMessage = kind === 'summer' ? 'The longest day is here' : 'The longest night is here'

  return (
    <div className="calendar-float relative w-[min(88vw,22rem)] select-none">
      <div
        className="absolute -inset-6 rounded-[2.5rem] opacity-60 blur-2xl"
        style={{
          background:
            'radial-gradient(circle at 50% 40%, rgba(110,201,184,0.35), transparent 65%)',
        }}
        aria-hidden
      />

      <article
        className="relative overflow-hidden rounded-[1.75rem] shadow-[0_28px_60px_rgba(0,0,0,0.55),0_0_0_1px_rgba(255,255,255,0.08)]"
        style={{ background: 'linear-gradient(180deg, #fbfcfe 0%, #eef3f7 100%)' }}
        aria-live="polite"
        aria-label={
          isToday
            ? `${seasonTitle} solstice is today. Sunrise ${sunriseLabel}, sunset ${sunsetLabel} in Pescadero.`
            : `${days} ${label.toLowerCase()} left until the ${seasonName}. Sunrise ${sunriseLabel}, sunset ${sunsetLabel} in Pescadero.`
        }
      >
        <header
          className="relative px-4 pb-3.5 pt-4 text-center"
          style={{
            background: 'linear-gradient(180deg, var(--header) 0%, var(--header-deep) 100%)',
          }}
        >
          <p className="font-display text-[1.55rem] leading-none tracking-[0.12em] text-[var(--frost)] sm:text-[1.7rem] sm:tracking-[0.14em]">
            {seasonName.toUpperCase()}
          </p>
          <p className="font-display mt-1 text-[1.15rem] leading-none tracking-[0.2em] text-[var(--ice)] sm:text-[1.25rem]">
            HALLELUJAH
          </p>
          <div
            className="pointer-events-none absolute inset-x-0 bottom-0 h-px opacity-40"
            style={{
              background:
                'linear-gradient(90deg, transparent, rgba(255,255,255,0.7), transparent)',
            }}
            aria-hidden
          />
        </header>

        <div className="flex flex-col items-center px-6 pb-7 pt-6 text-[var(--calendar-ink)]">
          <p className="number-reveal font-display text-[8.5rem] leading-none tracking-tight sm:text-[9.5rem]">
            {isToday ? '0' : days}
          </p>
          <p className="mt-1 text-[0.95rem] font-semibold uppercase tracking-[0.35em] text-slate-500">
            {isToday ? 'Solstice day' : `${label} left`}
          </p>

          <div className="mt-4 grid w-full max-w-[16rem] grid-cols-2 gap-3">
            <div className="flex flex-col items-center text-center">
              <SunriseIcon className="sun-mark sun-mark-rise h-10 w-10" />
              <p className="mt-1.5 text-[0.65rem] font-semibold uppercase tracking-[0.22em] text-slate-400">
                Sunrise
              </p>
              <p className="mt-1 font-display text-[1.55rem] leading-none tracking-wide text-[var(--calendar-ink)]">
                {sunriseLabel}
              </p>
            </div>
            <div className="flex flex-col items-center text-center">
              <SunsetIcon className="sun-mark sun-mark-set h-10 w-10" />
              <p className="mt-1.5 text-[0.65rem] font-semibold uppercase tracking-[0.22em] text-slate-400">
                Sunset
              </p>
              <p className="mt-1 font-display text-[1.55rem] leading-none tracking-wide text-[var(--calendar-ink)]">
                {sunsetLabel}
              </p>
            </div>
          </div>
          <p className="mt-2 text-center text-[0.65rem] font-medium tracking-[0.12em] text-slate-400">
            Pescadero, CA
          </p>

          <div
            className="my-5 h-px w-16"
            style={{
              background:
                'linear-gradient(90deg, transparent, rgba(26,83,102,0.35), transparent)',
            }}
            aria-hidden
          />
          <p className="text-center text-[0.8rem] font-semibold tracking-[0.08em] text-[#8a6a3a]">
            {isToday ? todayMessage : `Until ${seasonName}`}
          </p>
          <p className="mt-2 text-center text-[0.75rem] font-medium text-slate-500">
            {formatSolsticeLabel(solstice)}
          </p>
        </div>
      </article>
    </div>
  )
}
