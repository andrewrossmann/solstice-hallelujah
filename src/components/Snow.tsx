const FLAKES = Array.from({ length: 36 }, (_, i) => {
  const size = 1.5 + ((i * 17) % 7) * 0.45
  return {
    id: i,
    left: `${(i * 29) % 100}%`,
    size,
    duration: 11 + ((i * 13) % 18),
    delay: -((i * 7) % 20),
    opacity: 0.25 + ((i * 11) % 50) / 100,
  }
})

export function Snow() {
  return (
    <div className="pointer-events-none absolute inset-0 overflow-hidden" aria-hidden>
      {FLAKES.map((flake) => (
        <span
          key={flake.id}
          className="snowflake"
          style={{
            left: flake.left,
            width: flake.size,
            height: flake.size,
            opacity: flake.opacity,
            animationDuration: `${flake.duration}s`,
            animationDelay: `${flake.delay}s`,
            boxShadow: flake.size > 3 ? '0 0 6px rgba(255,255,255,0.35)' : undefined,
          }}
        />
      ))}
    </div>
  )
}
