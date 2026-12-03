type IconProps = {
  className?: string
  title?: string
}

/** Cheerful sunrise: bright yellow/gold sun rising over a clear horizon. */
export function SunriseIcon({ className, title = 'Sunrise' }: IconProps) {
  return (
    <svg
      className={className}
      viewBox="0 0 48 48"
      role="img"
      aria-label={title}
    >
      <defs>
        <radialGradient id="sunrise-glow" cx="50%" cy="72%" r="58%">
          <stop offset="0%" stopColor="#fff59d" stopOpacity="0.95" />
          <stop offset="45%" stopColor="#ffd54f" stopOpacity="0.45" />
          <stop offset="100%" stopColor="#ffc107" stopOpacity="0" />
        </radialGradient>
        <linearGradient id="sunrise-disk" x1="0" y1="0" x2="0" y2="1">
          <stop offset="0%" stopColor="#fffde7" />
          <stop offset="45%" stopColor="#ffd54f" />
          <stop offset="100%" stopColor="#ffb300" />
        </linearGradient>
        <linearGradient id="sunrise-sky" x1="0" y1="0" x2="0" y2="1">
          <stop offset="0%" stopColor="#fff59d" stopOpacity="0.55" />
          <stop offset="70%" stopColor="#ffd54f" stopOpacity="0.18" />
          <stop offset="100%" stopColor="#ffc107" stopOpacity="0" />
        </linearGradient>
      </defs>
      <rect x="4" y="4" width="40" height="26" rx="2" fill="url(#sunrise-sky)" />
      <circle className="sun-glow" cx="24" cy="30" r="17" fill="url(#sunrise-glow)" />
      <g className="sun-rays" stroke="#ffb300" strokeWidth="2.2" strokeLinecap="round">
        <line x1="24" y1="4.5" x2="24" y2="11" />
        <line x1="11.2" y1="10" x2="15.4" y2="14.2" />
        <line x1="36.8" y1="10" x2="32.6" y2="14.2" />
        <line x1="6.5" y1="22" x2="13" y2="22" />
        <line x1="41.5" y1="22" x2="35" y2="22" />
      </g>
      <path
        className="sun-disk"
        d="M11 30a13 13 0 0 1 26 0z"
        fill="url(#sunrise-disk)"
      />
      <path d="M17.5 30a6.5 6.5 0 0 1 13 0z" fill="#fffde7" opacity="0.85" />
      <rect x="5" y="29.5" width="38" height="3.4" rx="1.2" fill="#1a5366" />
      <rect x="5" y="32.4" width="38" height="1.4" rx="0.6" fill="#64748b" opacity="0.55" />
    </svg>
  )
}

/** Colorful beach sunset: blue/orange/red sky with a warm disk over blue water. */
export function SunsetIcon({ className, title = 'Sunset' }: IconProps) {
  return (
    <svg
      className={className}
      viewBox="0 0 48 48"
      role="img"
      aria-label={title}
    >
      <defs>
        <linearGradient id="sunset-sky" x1="0" y1="0" x2="0" y2="1">
          <stop offset="0%" stopColor="#3b7dd8" />
          <stop offset="28%" stopColor="#6b8fce" />
          <stop offset="52%" stopColor="#ff7a45" />
          <stop offset="78%" stopColor="#e53935" />
          <stop offset="100%" stopColor="#c62828" />
        </linearGradient>
        <radialGradient id="sunset-glow" cx="50%" cy="78%" r="55%">
          <stop offset="0%" stopColor="#ffcc80" stopOpacity="0.9" />
          <stop offset="40%" stopColor="#ff7043" stopOpacity="0.4" />
          <stop offset="100%" stopColor="#3b7dd8" stopOpacity="0" />
        </radialGradient>
        <linearGradient id="sunset-disk" x1="0" y1="0" x2="0" y2="1">
          <stop offset="0%" stopColor="#ffcc80" />
          <stop offset="40%" stopColor="#ff8a50" />
          <stop offset="100%" stopColor="#e53935" />
        </linearGradient>
        <linearGradient id="sunset-sea" x1="0" y1="0" x2="0" y2="1">
          <stop offset="0%" stopColor="#1565c0" />
          <stop offset="100%" stopColor="#0d47a1" />
        </linearGradient>
      </defs>
      <rect x="4" y="4" width="40" height="26" rx="2" fill="url(#sunset-sky)" />
      <circle className="sun-glow" cx="24" cy="30" r="15" fill="url(#sunset-glow)" />
      <path
        className="sun-disk"
        d="M12.5 30a11.5 11.5 0 0 1 23 0z"
        fill="url(#sunset-disk)"
      />
      <path d="M18.5 30a5.5 5.5 0 0 1 11 0z" fill="#ffab91" opacity="0.9" />
      <rect x="5" y="29.5" width="38" height="4.2" rx="1.2" fill="url(#sunset-sea)" />
      <rect x="5" y="33.2" width="38" height="1.3" rx="0.5" fill="#0a3d8f" opacity="0.85" />
    </svg>
  )
}
