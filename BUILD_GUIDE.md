# CycleWay Development Guide

## Building the Project

### Prerequisites
- Android Studio Hedgehog (2023.1.1) or newer
- JDK 17 (bundled with Android Studio)
- Android SDK: API 26 (min) to API 34 (compile)
- Wear OS SDK: API 30+

### Build Commands

```bash
# Build debug APKs for all modules
./gradlew assembleDebug

# Build mobile (phone) debug APK
./gradlew :app:assembleDebug

# Build watch debug APK
./gradlew :wear:assembleDebug

# Run shared module tests
./gradlew :shared:test

# Build release APKs
./gradlew assembleRelease
```

### Font Setup

Before building:
1. Download Google Fonts (free, OFL licensed):
   - Share Tech Mono: https://fonts.google.com/specimen/Share+Tech+Mono
   - Exo 2: https://fonts.google.com/specimen/Exo+2

2. Extract TTF files:
   - `share_tech_mono_regular.ttf`
   - `exo2_regular.ttf`
   - `exo2_semibold.ttf`
   - `exo2_bold.ttf`

3. Place in both:
   - `app/src/main/res/font/`
   - `wear/src/main/res/font/`

Without these fonts, the app will fail to compile.

## Project Structure

### Modules

**`:shared`** — Pure Kotlin, no Android deps
- Data models (Route, Waypoint, TurnEvent, ProcessedRoute, NavigationState)
- Geometry functions (bearing, distance, cross-track, RDP simplification)
- GPX/KML parsers
- Route processor (turn detection, intermediate markers)
- Unit tests for all geometry functions

**`:app`** — Mobile Android app
- MainActivity with Compose UI
- Screens: HomeScreen, RouteDetailScreen, NavigationScreen, SettingsScreen
- Route import and management
- OSMDroid map integration
- Settings repository with DataStore

**`:wear`** — Wear OS watch app
- WearMainActivity (placeholder)
- Watch face composables (to be implemented in Phase 6)

## Development Phases

✅ **Phase 1: Project Scaffold** — Complete
- Gradle modules, Hilt setup, empty activities

✅ **Phase 2: Shared Module** — Complete
- All data models, geometry, parsers, route processing

⏳ **Phase 3: Mobile Route Import & Map** — In Progress
- File picker for GPX/KML
- Route persistence to DataStore
- OSMDroid map display with route drawing
- RouteDetailScreen with statistics

📋 **Phase 4: Mobile Navigation Engine** — Pending
- NavigationForegroundService with GPS
- NavigationEngine state machine
- SoundManager and VibrationManager
- Real-time navigation state computation

📋 **Phase 5: Mobile Settings** — Pending
- Complete SettingsScreen UI
- Power saving mode implementation
- Theme and font selection

📋 **Phase 6: Watch Face** — Pending
- Compass ring composable
- Central navigation arrow
- Battery arc display
- Info text (instruction, distance, ETA)
- Ambient mode support

📋 **Phase 7: Watch Sensors & Sync** — Pending
- Compass sensor with exponential smoothing
- Wearable Data Layer listener
- Watch-side sound and vibration

📋 **Phase 8: Data Layer Sync** — Pending
- Phone → Watch navigation state push
- Weather API integration
- Settings bidirectional sync

📋 **Phase 9: Themes** — Pending
- ThemeManager and theme system
- Three bundled themes (default_dark, volt_racer, carbon)
- Theme import from ZIP files

📋 **Phase 10: Polish** — Pending
- Onboarding screen
- Runtime permission flow
- Error handling
- GitHub Actions CI/CD

## Key Implementation Notes

- All geometry calculations are tested with unit tests
- Route processing includes turn detection and classification
- Shared module has NO Android dependencies (testable in pure Kotlin)
- Mobile app uses Compose with Material 3 + CycleWay design overrides
- OSMDroid MapView is wrapped in AndroidView composable
- Settings use DataStore Preferences (no Room database)
- DI handled by Hilt throughout

## Next Steps

1. Download and place Google Fonts
2. Build the project: `./gradlew build`
3. Run on emulator or device: `./gradlew :app:installDebug`
4. Continue with Phase 3: Complete route import flow with actual file handling
