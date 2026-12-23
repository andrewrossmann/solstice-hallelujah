# Solstice Hallelujah — Android widget

Home-screen widget that shows **days left until the next summer or winter solstice** (and Pescadero, CA sunrise/sunset) so you can glance at it without opening an app. On a solstice day the tile reads **0**; the next calendar day it counts toward the other solstice.

Default placement is a **2×2** launcher cell (≈110×110 dp / `targetCellWidth/Height=2`). Resize larger to reveal sunrise/sunset.

The existing web app in the repo root stays as the full browser experience.

## Install the APK (sideload)

1. Copy `dist/solstice-hallelujah-widget-release.apk` (or `app/build/outputs/apk/release/app-release.apk`) to your phone.
2. On Android: **Settings → Security** (or **Apps**) → allow **Install unknown apps** for Files/Chrome.
3. Open the APK and install **Solstice Hallelujah**.
4. Long-press the home screen → **Widgets** → **Solstice Hallelujah** → place the tile.
5. Optional: open the app once so WorkManager schedules the ~12-hour refresh (also runs after reboot).

The widget also asks the system to update about every 30 minutes (`updatePeriodMillis`); Android may batch that. WorkManager refreshes about every 12 hours so the day count rolls without tapping. Resize larger to see sunrise/sunset with brand-fit sun graphics.

## Build from source

Needs JDK 17+ and Android SDK (platform 35, build-tools 35).

```bash
cd android
# point at your SDK (once):
echo "sdk.dir=$HOME/android-sdk" > local.properties

./gradlew assembleRelease
```

APK path:

`android/app/build/outputs/apk/release/app-release.apk`

(Release is debug-keystore-signed for personal sideload.)

## Tap behavior

Tapping the widget opens the in-app countdown. Use **Open full web countdown** in the app after you set `web_app_url` in `res/values/strings.xml` to your published Cursor app URL.
