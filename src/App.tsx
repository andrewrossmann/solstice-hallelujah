import { CalendarCountdown } from './components/CalendarCountdown'
import { PagesQr, PAGES_URL } from './components/PagesQr'
import { Snow } from './components/Snow'

export default function App() {
  return (
    <main className="relative flex min-h-full items-center justify-center overflow-hidden px-4 py-10">
      <div
        className="absolute inset-0"
        style={{
          background: `
            radial-gradient(ellipse 90% 60% at 50% -10%, rgba(110, 201, 184, 0.22), transparent 55%),
            radial-gradient(ellipse 70% 50% at 80% 80%, rgba(80, 130, 170, 0.18), transparent 50%),
            radial-gradient(ellipse 60% 40% at 15% 70%, rgba(40, 70, 100, 0.35), transparent 45%),
            linear-gradient(180deg, #071018 0%, #0d1f2d 48%, #0a1620 100%)
          `,
        }}
        aria-hidden
      />

      <div
        className="aurora-breathe pointer-events-none absolute left-1/2 top-[12%] h-48 w-[min(90vw,28rem)] -translate-x-1/2 rounded-full blur-3xl"
        style={{
          background:
            'radial-gradient(circle, rgba(168,212,230,0.35) 0%, rgba(110,201,184,0.15) 45%, transparent 70%)',
        }}
        aria-hidden
      />

      <Snow />

      <div className="relative z-10 flex flex-col items-center gap-8">
        <CalendarCountdown />

        <p className="max-w-[18rem] text-center text-[0.8rem] font-medium leading-relaxed tracking-wide text-[var(--ice)]/55">
          Solstice Hallelujah — days to the next summer or winter solstice, plus today’s sunrise and sunset in Pescadero.
        </p>

        {/* Bottom of page: phone QR + Android install, outside the calendar card. */}
        <div className="flex flex-col items-center gap-3">
          <a
            href={PAGES_URL}
            className="hidden flex-col items-center gap-2 sm:flex"
            title={PAGES_URL}
          >
            <p className="text-[0.7rem] font-semibold uppercase tracking-[0.22em] text-[var(--ice)]/60">
              Open on phone
            </p>
            <PagesQr className="h-[5.25rem] w-[5.25rem] rounded-md shadow-[0_8px_24px_rgba(0,0,0,0.35)]" />
          </a>
          <a
            href="https://github.com/andrewrossmann/solstice-hallelujah/releases/download/v1.0.6/solstice-hallelujah-widget-release.apk"
            className="text-center text-[0.72rem] font-semibold tracking-[0.1em] text-[var(--ice)]/80 underline decoration-[rgba(168,212,230,0.35)] underline-offset-4 transition-colors hover:text-[var(--frost)]"
          >
            Install Android widget
          </a>
        </div>
      </div>
    </main>
  )
}
