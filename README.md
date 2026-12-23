# Solstice Hallelujah

A glanceable solstice countdown that looks like a phone calendar icon. Open it and see immediately how many days remain until the next summer or winter solstice — plus today’s sunrise and sunset times for Pescadero, California.

## Links

| | URL |
| --- | --- |
| **Repository** | https://github.com/andrewrossmann/solstice-hallelujah |
| **Live countdown (GitHub Pages)** | https://andrewrossmann.github.io/solstice-hallelujah/ |
| **Android widget APK (Release)** | https://github.com/andrewrossmann/solstice-hallelujah/releases/download/v1.0.8/solstice-hallelujah-widget-release.apk |

## Run locally

```bash
npm install
npm run dev
```

Then open the URL Vite prints (default `http://127.0.0.1:4731`).

## What it shows

- A large calendar-style tile branded **Solstice Hallelujah**
- The big number is **days left** until the next northern-hemisphere solstice: summer after winter, winter after summer
- The footer names that upcoming solstice, using each year’s astronomical calendar date
- Under “days left”: **sunrise** and **sunset** for Pescadero, CA (Pacific time)
- On solstice day itself, the tile reads **0** / solstice day; the next calendar day it counts toward the other solstice
- Soft winter night background with falling snow

Sunrise and sunset are calculated locally from Pescadero’s coordinates — no weather API required.

## Build

```bash
npm run build
npm run preview
```

The production `base` is `/solstice-hallelujah/` for GitHub Pages.

## Android home-screen widget

For a countdown that updates on your home screen **without opening the app**, install the Android widget:

See [`android/README.md`](android/README.md). Download the APK from the [latest Release](https://github.com/andrewrossmann/solstice-hallelujah/releases/tag/v1.0.8), or use the file in-repo at [`android/dist/solstice-hallelujah-widget-release.apk`](android/dist/solstice-hallelujah-widget-release.apk).

1. Sideload the APK (allow unknown apps).
2. Long-press home screen → **Widgets** → **Solstice Hallelujah**.
