/** QR for the live GitHub Pages URL (constant; not the APK). */
export const PAGES_URL = 'https://andrewrossmann.github.io/solstice-hallelujah/'

export function PagesQr({ className = '' }: { className?: string }) {
  return (
    <svg
      xmlns="http://www.w3.org/2000/svg"
      viewBox="0 0 41 41"
      shapeRendering="crispEdges"
      className={className}
      role="img"
      aria-label={`QR code linking to ${PAGES_URL}`}
    >
      <title>Open Solstice Hallelujah on phone</title>
      <path fill="#ffffff" d="M0 0h41v41H0z" />
      <path
        fill="none"
        stroke="#000000"
        d="M4 4.5h7m2 0h2m1 0h1m4 0h4m1 0h2m2 0h7M4 5.5h1m5 0h1m4 0h1m3 0h1m1 0h1m3 0h2m3 0h1m5 0h1M4 6.5h1m1 0h3m1 0h1m1 0h1m5 0h1m4 0h3m4 0h1m1 0h3m1 0h1M4 7.5h1m1 0h3m1 0h1m1 0h4m3 0h1m2 0h2m2 0h1m1 0h1m1 0h1m1 0h3m1 0h1M4 8.5h1m1 0h3m1 0h1m1 0h3m2 0h7m1 0h1m1 0h1m2 0h1m1 0h3m1 0h1M4 9.5h1m5 0h1m1 0h1m1 0h1m2 0h2m2 0h1m4 0h1m3 0h1m5 0h1M4 10.5h7m1 0h1m1 0h1m1 0h1m1 0h1m1 0h1m1 0h1m1 0h1m1 0h1m1 0h1m1 0h7M12 11.5h2m6 0h1m1 0h1m2 0h2m1 0h1M4 12.5h1m1 0h5m2 0h2m2 0h2m2 0h3m2 0h1m1 0h1m1 0h5M4 13.5h1m4 0h1m1 0h3m1 0h1m1 0h1m2 0h5m1 0h2m2 0h2m1 0h4M4 14.5h1m1 0h1m2 0h6m2 0h5m2 0h3m1 0h1m1 0h1m1 0h1m1 0h2M4 15.5h1m2 0h2m5 0h2m1 0h1m1 0h4m2 0h1m1 0h3m2 0h5M4 16.5h3m3 0h2m1 0h1m2 0h1m1 0h3m5 0h1m1 0h2m1 0h3m1 0h2M4 17.5h1m2 0h1m1 0h1m3 0h2m2 0h1m1 0h1m1 0h5m1 0h1m2 0h1m3 0h3M5 18.5h3m1 0h2m3 0h1m2 0h5m2 0h1m3 0h4m1 0h1m1 0h1M4 19.5h1m3 0h1m2 0h1m2 0h3m2 0h1m2 0h1m2 0h1m2 0h3m2 0h2M4 20.5h1m3 0h3m3 0h2m1 0h5m4 0h2m1 0h1m1 0h2m3 0h1M7 21.5h3m2 0h1m2 0h1m4 0h1m1 0h4m1 0h1m2 0h2m1 0h2m1 0h1M4 22.5h2m1 0h7m4 0h2m2 0h1m1 0h3m1 0h1m2 0h2m1 0h1M4 23.5h3m5 0h2m1 0h1m3 0h1m4 0h3m2 0h8M5 24.5h1m2 0h3m4 0h1m1 0h1m4 0h2m2 0h1m1 0h2m2 0h2m1 0h2M4 25.5h4m5 0h1m3 0h1m1 0h2m2 0h2m2 0h1m2 0h1m2 0h1m2 0h1M4 26.5h1m3 0h1m1 0h1m3 0h1m1 0h2m3 0h1m4 0h1m5 0h2m1 0h1M4 27.5h1m2 0h2m3 0h1m1 0h3m3 0h1m2 0h1m1 0h2m2 0h1m1 0h1m1 0h3M4 28.5h1m2 0h1m2 0h4m2 0h2m3 0h1m1 0h1m2 0h7m2 0h1M12 29.5h1m5 0h1m1 0h5m1 0h1m1 0h1m3 0h1m1 0h1m1 0h1M4 30.5h7m8 0h1m1 0h1m2 0h5m1 0h1m1 0h1m1 0h2M4 31.5h1m5 0h1m1 0h3m2 0h1m1 0h5m1 0h1m1 0h2m3 0h4M4 32.5h1m1 0h3m1 0h1m1 0h2m1 0h1m1 0h1m1 0h2m5 0h1m1 0h6m2 0h1M4 33.5h1m1 0h3m1 0h1m1 0h2m4 0h2m1 0h6m2 0h1m2 0h2m1 0h2M4 34.5h1m1 0h3m1 0h1m1 0h1m1 0h1m4 0h2m1 0h1m1 0h1m2 0h1m2 0h2m2 0h1M4 35.5h1m5 0h1m2 0h1m1 0h2m2 0h1m4 0h3m2 0h1m2 0h3M4 36.5h7m1 0h2m1 0h1m1 0h1m1 0h3m2 0h1m1 0h1m1 0h2m1 0h1m1 0h1m1 0h1"
      />
    </svg>
  )
}
