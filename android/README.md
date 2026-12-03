# Solstice Hallelujah — Android widget

Home-screen widget that shows **days left until the winter solstice** (and Pescadero, CA sunrise/sunset) so you can glance at it without opening an app.

Default placement is a **2×2** launcher cell (≈110×110 dp / `targetCellWidth/Height=2`). Resize larger to reveal sunrise/sunset.

The existing web app in the repo root stays as the full browser experience.

## Install the APK (sideload)

1. Copy `app/build/outputs/apk/debug/app-debug.apk` to your phone  
   (or download the `solstice-hallelujah-widget-debug.apk` artifact from this project if provided).
2. On Android: **Settings → Security** (or **Apps**) → allow **Install unknown apps** for Files/Chrome.
3. Open the APK and install **Solstice Hallelujah**.
4. Long-press the home screen → **Widgets** → **Solstice Hallelujah** → place the tile.
5. Optional: open the app once so WorkManager schedules the ~12-hour refresh (also runs after reboot).

The widget also asks the system to update about every 30 minutes (`updatePeriodMillis`); Android may batch that. WorkManager refreshes about every 12 hours so the day count rolls without tapping.

## Build from source

Needs JDK 17+ and Android SDK (platform 35, build-tools 35).

```bash
cd android
# point at your SDK (once):
echo "sdk.dir=$HOME/android-sdk" > local.properties

./gradlew assembleDebug
```

APK path:

`android/app/build/outputs/apk/debug/app-debug.apk`

Release build (unsigned by default — use your keystore for Play/distribution):

```bash
./gradlew assembleRelease
```

## Tap behavior

Tapping the widget opens the in-app countdown. Use **Open full web countdown** in the app after you set `web_app_url` in `res/values/strings.xml` to your published Cursor app URL.
