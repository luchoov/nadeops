# NadeOps Android

NadeOps is a native Android app for fast CS2 utility lookup with fully local data.
The project is offline-first and, in practice, offline-only.

## What The App Solves

- Open a map and reach lineups in 1-2 taps.
- Focus on utility categories by type: smoke, flash, molotov, HE.
- Special quick access for Mirage instant window smokes.
- Keep all content local (no backend, no cloud, no auth, no Firebase).

## Current Product State

- Map pool: Ancient, Anubis, Dust 2, Inferno, Mirage, Nuke, Overpass.
- Local Room seed from JSON assets.
- Mirage content loaded with:
  - 5 instant window smokes (spawn 1-5, all `W + Jumpthrow`)
  - 2 general smokes from spawn trashcan
- Add your own lineups directly from phone media picker.
- Multi-media per lineup (images, GIFs, videos).
- Zoom support on screenshots (pinch + pan).

## Tech Stack

- Kotlin + Android Gradle Plugin 9.1
- Jetpack Compose + Material 3
- Navigation Compose
- ViewModel + StateFlow (UDF)
- Room
- Proto-style typed DataStore via `kotlinx.serialization`
- Media3 / ExoPlayer
- Coil 3 (`coil-compose` + `coil-gif`)
- Coroutines + Flow
- KSP
- Baseline Profiles

## Project Structure

```text
.
├── app
│   ├── src/main/assets/content
│   ├── src/main/assets/media
│   └── src/main/java/com/nadeops/app
│       ├── core
│       ├── data
│       ├── domain
│       └── ui
├── baselineprofile
└── specs/nadeops-android
```

## Local Content Seed

Files:

- `app/src/main/assets/content/maps.json`
- `app/src/main/assets/content/utilities.json`
- `app/src/main/assets/content/execute_packs.json`

Behavior:

- First launch imports seed into Room.
- Seed process is idempotent.
- Settings -> `Reset and Reseed` clears local DB and reimports.
- `ASSET_SEED_VERSION` controls forced reseed on app updates.

## Add Content From Phone

In app:

1. Open Home.
2. Tap `Add Lineup`.
3. Fill lineup metadata.
4. Select one or multiple media files from device (`PickMultipleVisualMedia`).
5. Save.

Implementation details:

- Imported media is copied to app-local files under `files/user_media/<utilityId>/`.
- DB stores local URI paths.
- Detail screen supports image/video lists and zoom for screenshots.

## Build

```powershell
.\gradlew.bat assembleDebug
.\gradlew.bat --no-configuration-cache :baselineprofile:assemble
```

Optional baseline profile generation:

```powershell
.\gradlew.bat generateBaselineProfile
```

## Open In Android Studio

Open the project root folder:

- `C:\Users\luchi\OneDrive\Documentos\GitHub\nadeops`

If local DB content looks stale after updates:

- Open app -> Settings -> Database -> `Reset and Reseed`

## Notes

- No backend, no sync, no remote APIs.
- The app is built to host manually curated local lineup content.
