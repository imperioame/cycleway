package com.cycleway.app.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.graphics.Color

val Black = Color(0xFF000000)
val Black05 = Color(0xFF0D0D0D)
val Black10 = Color(0xFF1A1A1A)
val Black20 = Color(0xFF2A2A2A)

val White = Color(0xFFFFFFFF)
val Grey88 = Color(0xFF888888)
val Grey55 = Color(0xFF555555)
val Grey33 = Color(0xFF333333)
val Grey66 = Color(0xFF666666)

val AccentOrange = Color(0xFFFF6B00)
val AccentMuted = Color(0xFF994000)
val AccentGlow = Color(0x33FF6B00)

val CompassTicks = Color(0xFF333333)
val CompassCardinals = Color(0xFF666666)
val CompassRingBg = Color(0xFF111111)

val BatteryFull = Color(0xFF44FF88)
val BatteryWarning = Color(0xFFFFB300)
val BatteryDanger = Color(0xFFFF3333)

val DestinationMarker = Color(0xFFFF6B00)
val IntermediateMarker = Color(0x77FF6B00)

val CycleWayColorScheme = darkColorScheme(
    primary = AccentOrange,
    secondary = AccentMuted,
    tertiary = AccentOrange,
    background = Black,
    surface = Black05,
    surfaceVariant = Black10,
    onBackground = White,
    onSurface = White,
    onSurfaceVariant = Grey88,
    outline = Black20
)
