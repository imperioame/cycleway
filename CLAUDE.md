# CycleWay Navigation App — Development Guide

## Project Overview

CycleWay is a free, open-source Android cycling navigation app for two tightly integrated components:
- **Mobile Android app** — Route import, map display, settings
- **Wear OS watch app** — Primary display during rides (watch face, compass, turn announcements)

**Core principles:** Freedom-first (route is a suggestion), offline-first, zero cost, glanceable watch UI.

## Tech Stack

**Language:** Kotlin throughout (mobile, wear, shared)

**Mobile (`:app` module):**
- UI: Jetpack Compose (Material 3)
- Maps: OSMDroid 6.x (OpenStreetMap tiles)
- Location: Android LocationManager / FusedLocationProvider
- Settings: DataStore Preferences
- Sound: Android AudioTrack (procedural generation, no audio files)
- Watch sync: Wearable Data Layer API
- HTTP: OkHttp (Open-Meteo weather)
- DI: Hilt
- Build: Gradle, minSdk 26, targetSdk 34

**Watch (`:wear` module):**
- UI: Jetpack Compose for Wear OS
- Compass: SensorManager TYPE_ROTATION_VECTOR (exponential smoothing alpha=0.15)
- Ambient mode: AmbientModeSupport
- Data Layer: ChannelClient + DataClient (Horologist recommended)
- Same DI/storage/sound/vibration as mobile
- minSdk 30 (Wear OS 3)

**Shared (`:shared` module):**
- Pure Kotlin, no Android deps
- Geometry (bearing, distance, cross-track, angle)
- GPX/KML parsers (Kotlin XML pull, no external lib)
- Data models: `LatLng`, `Route`, `Waypoint`, `TurnEvent`, `NavigationState`, etc.

## Key Files and Modules

```
cycleway/
├── app/
│   ├── navigation/       # NavigationEngine state machine
│   ├── map/             # OSMDroid integration
│   ├── route/           # GPX/KML parsing, route model
│   ├── sound/           # SoundManager (AudioTrack sine generation)
│   ├── sync/            # Wear Data Layer client
│   ├── weather/         # Open-Meteo API (temperature, wind)
│   ├── power/           # Battery/power saving, foreground service
│   ├── settings/        # DataStore settings management
│   ├── service/         # NavigationForegroundService (location updates)
│   └── ui/              # Compose screens: Home, Map, Route, Settings
├── wear/
│   ├── watchface/       # Canvas-based composable (compass ring, arrow, battery arc)
│   ├── compass/         # Bearing calculations, sensor fusion
│   ├── sound/           # Wear AudioTrack + VibratorManager
│   ├── sync/            # Data Layer listener
│   └── settings/        # Wear-side DataStore
└── shared/
    ├── model/           # NavigationState, Route, Waypoint, etc.
    ├── geometry/        # Bearing, cross-track distance, RDP simplification
    ├── parser/          # GpxParser, KmlParser
    └── constants/       # Shared thresholds
```

## Development Phases (Sequential)

1. **Project scaffold** — Gradle modules, Hilt setup, empty activities
2. **Shared module** — Data models, geometry functions, parsers, unit tests
3. **Mobile route import** — File picker, GPX/KML parsing, DataStore persistence, OSMDroid map
4. **Mobile navigation** — Foreground service, NavigationEngine, SoundManager, UI wiring
5. **Mobile settings** — Settings screen, power saving, home screen with recent routes
6. **Watch face** — Canvas composables (compass ring, arrow, battery arc, ambient mode)
7. **Watch sensors & sync** — Compass heading, Data Layer listener, watch-side sound/vibration
8. **Data Layer sync** — Phone pushes NavigationState on GPS tick, weather fetch, settings sync
9. **Themes** — ThemeManager, three bundled themes (default_dark, volt_racer, carbon), theme import
10. **Polish** — Onboarding, permission flow, error handling, GitHub Actions release workflow

## Critical Constraints

- ✓ **No Room database** — DataStore Preferences only
- ✓ **No paid APIs** — All external services are free/keyless
- ✓ **No Google Maps** — OSMDroid only
- ✓ **No audio files** — All sounds generated via AudioTrack
- ✓ **No analytics/crash reporting** — Keep lightweight
- ✓ **Permissions only from spec** — Location, audio, vibration, network
- ✓ **Geometry correctness critical** — Unit test all math before use

## Important Math & Config

### Compass Smoothing (Watch)
Exponential smoothing alpha = 0.15. Must handle 359°→0° wraparound correctly:
```kotlin
fun smoothHeading(current: Float, previous: Float, alpha: Float = 0.15f): Float {
    val currentRad = Math.toRadians(current.toDouble())
    val previousRad = Math.toRadians(previous.toDouble())
    val sinAvg = alpha * sin(currentRad) + (1 - alpha) * sin(previousRad)
    val cosAvg = alpha * cos(currentRad) + (1 - alpha) * cos(previousRad)
    return (Math.toDegrees(atan2(sinAvg, cosAvg)).toFloat() + 360) % 360
}
```

### Battery Arc (Watch Canvas)
- `startAngle = 200f` (8 o'clock)
- `sweepAngle = 140f` (sweeps to 4 o'clock)
Leaves top-centre gap for compass N marker.

### Data Layer JSON
`NavigationState` serialised JSON must stay < 512 bytes (pushed every ~3 seconds).

### OSMDroid in Compose
Wrap `MapView` in `AndroidView` factory block — MapView is not composable.

## Git & Versions

**Repository:** GitHub (MIT or Apache 2.0)
**Minimum SDK (mobile):** API 26 (Android 8.0)
**Minimum SDK (watch):** API 30 (Wear OS 3)
**Target SDK:** 34
**Kotlin:** 1.9+
**Gradle:** 8.x
**JDK:** 17

Feature-gate with `Build.VERSION.SDK_INT` checks for API 29+, 31+, 33+.

## Before Implementing

Developer must provide (ask before starting):
1. Signing keystore location (developer generates this)
2. GitHub repository URL (for About screen, release links)
3. Confirmation of Wear OS version on actual Galaxy Watch 5/6/7
4. Real device for testing (Data Layer, watch sensors don't work in emulator)

---

## Current Status

**Phase 2: Shared Module** — ✅ Complete
- All data models implemented
- All geometry functions with unit tests
- GPX and KML parsers complete
- Route processor with turn detection and markers

**Phase 3: Mobile Route Import & Map Display** — ⏳ In Progress
- File picker UI (HomeScreen)
- Route repository with file persistence
- Settings repository with DataStore
- RouteDetailScreen with map preview
- NavigationScreen placeholder
- SettingsScreen placeholder
- Hilt DI setup complete
- Material 3 theme with CycleWay design system

**Remaining Phases 4–10:** Pending implementation

### What's been set up

✅ Gradle monorepo with 3 modules
✅ Hilt dependency injection
✅ Jetpack Compose with Material 3
✅ All data models and geometry
✅ Unit tests for geometry
✅ GPX/KML parsing
✅ DataStore settings
✅ Mobile UI framework with screens
✅ OSMDroid map integration
✅ TypeScript (Exo 2, Share Tech Mono) support structure

### Next actions

1. Download Google Fonts and place in res/font directories
2. Test build: `./gradlew build`
3. Complete Phase 3: Implement actual file import flow
4. Proceed to Phase 4: NavigationForegroundService and NavigationEngine

