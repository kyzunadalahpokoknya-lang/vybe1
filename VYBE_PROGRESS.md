# Vybe fork - progress notes

This fork is an initial brand/theme pass over Metrolist upstream, not a completed UI redesign or tested APK.

## Included so far
- Android application label changed to Vybe (release) and Vybe Debug (debug).
- Launcher adaptive icon resources use the Vybe logo resources already staged in the source.
- Theme seed changed to a neutral silver and palette style defaulted to Monochrome.
- Legacy fallback theme colors changed from green to neutral silver/black.
- Existing playback/network/backend code intentionally left intact.

## Build
Build from Android Studio or with `./gradlew :androidApp:assembleDebug`. The build was not verified in this environment because Gradle 9.9.2 could not be downloaded (`services.gradle.org` unavailable).

## Next UI work
Home, search, library, player, and navigation redesigns are still pending. Changes to those screens require compilation and device testing to ensure playback, queue, downloads, and navigation remain functional.

## License
The upstream GPL-3.0 license and notices are retained. This fork is subject to applicable GPL-3.0 obligations.

## Pass 2 (safe, resource-level changes only)
- `app_name` string changed from Metrolist to Vybe (shared strings).
- Splash/night startup background set to pure black (AMOLED).
- Android 12+ launcher background fixed to black and glyph to white (no wallpaper tint).
- Material shape radii tightened (extraSmall 8dp ... extraLarge 28dp, CardShape 16dp) for a more minimal look.
- No Kotlin logic, navigation, playback or database code was touched.

## Status
Not built or tested: no Gradle, Android SDK or network in the authoring environment. Run `./gradlew :androidApp:assembleDebug` locally.
Full redesign of Home, Search, Library, Player and Navigation is still pending.
