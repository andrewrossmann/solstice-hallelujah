type IconProps = {
  className?: string
  title?: string
}

/** Brand-fit sunrise: warm disk rising over a cool horizon. */
export function SunriseIcon({ className, title = 'Sunrise' }: IconProps) {
  return (
    <svg
      className={className}
      viewBox="0 0 48 48"
      role="img"
      aria-label={title}
    >
      <defs>
        <radialGradient id="sunrise-glow" cx="50%" cy="70%" r="55%">
          <stop offset="0%" stopColor="#f4d9a8" stopOpacity="0.9" />
          <stop offset="55%" stopColor="#d4b483" stopOpacity="0.35" />
          <stop offset="100%" stopColor="#d4b483" stopOpacity="0" />
        </radialGradient>
        <linearGradient id="sunrise-disk" x1="0" y1="0" x2="0" y2="1">
          <stop offset="0%" stopColor="#f7e3bc" />
          <stop offset="100%" stopColor="#e0b57a" />
        </linearGradient>
      </defs>
      <circle className="sun-glow" cx="24" cy="30" r="16" fill="url(#sunrise-glow)" />
      <g className="sun-rays" stroke="#d4b483" strokeWidth="1.6" strokeLinecap="round">
        <line x1="24" y1="6" x2="24" y2="12" />
        <line x1="12.5" y1="11.5" x2="16.2" y2="15.2" />
        <line x1="35.5" y1="11.5" x2="31.8" y2="15.2" />
        <line x1="8.5" y1="22" x2="14" y2="22" />
        <line x1="39.5" y1="22" x2="34" y2="22" />
      </g>
      <path
        className="sun-disk"
        d="M12 30a12 12 0 0 1 24 0z"
        fill="url(#sunrise-disk)"
      />
      <rect x="6" y="29.5" width="36" height="3.2" rx="1.2" fill="#1a5366" />
      <rect x="6" y="32.2" width="36" height="1.4" rx="0.6" fill="#64748b" opacity="0.55" />
    </svg>
  )
}

/** Brand-fit sunset: deeper dusk disk settling behind the horizon. */
export function SunsetIcon({ className, title = 'Sunset' }: IconProps) {
  return (
    <svg
      className={className}
      viewBox="0 0 48 48"
      role="img"
      aria-label={title}
    >
      <defs>
        <radialGradient id="sunset-glow" cx="50%" cy="70%" r="55%">
          <stop offset="0%" stopColor="#e0b57a" stopOpacity="0.75" />
          <stop offset="50%" stopColor="#8a6a3a" stopOpacity="0.28" />
          <stop offset="100%" stopColor="#8a6a3a" stopOpacity="0" />
        </radialGradient>
        <linearGradient id="sunset-disk" x1="0" y1="0" x2="0" y2="1">
          <stop offset="0%" stopColor="#e8c48a" />
          <stop offset="100%" stopColor="#c49a62" />
        </linearGradient>
      </defs>
      <circle className="sun-glow" cx="24" cy="30" r="15" fill="url(#sunset-glow)" />
      <g className="sun-rays" stroke="#c49a62" strokeWidth="1.5" strokeLinecap="round" opacity="0.85">
        <line x1="24" y1="8" x2="24" y2="13.5" />
        <line x1="13.2" y1="13" x2="16.6" y2="16.4" />
        <line x1="34.8" y1="13" x2="31.4" y2="16.4" />
      </g>
      <path
        className="sun-disk"
        d="M13 30a11 11 0 0 1 22 0z"
        fill="url(#sunset-disk)"
      />
      <rect x="6" y="29.5" width="36" height="3.6" rx="1.2" fill="#123d4c" />
      <rect x="6" y="32.6" width="36" height="1.5" rx="0.6" fill="#1a5366" />
    </svg>
  )
}
