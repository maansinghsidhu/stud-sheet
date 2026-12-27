package com.northfield.studsheet.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

val BlueprintLightBackground = Color(0xFFF5F7FA)
val BlueprintLightSurface = Color(0xFFFFFFFF)
val BlueprintLightSurfaceVariant = Color(0xFFE6ECF4)
val BlueprintLightInk = Color(0xFF0F1724)
val BlueprintLightInkMuted = Color(0xFF3B495E)
val BlueprintLightOutline = Color(0xFFB7C4D6)

val BlueprintLightPrimary = Color(0xFF0F62FE)
val BlueprintLightOnPrimary = Color(0xFFFFFFFF)
val BlueprintLightPrimaryContainer = Color(0xFFDCE8FF)
val BlueprintLightOnPrimaryContainer = Color(0xFF0A2E75)

val BlueprintLightSecondary = Color(0xFFA84F05)
val BlueprintLightOnSecondary = Color(0xFFFFFFFF)
val BlueprintLightSecondaryContainer = Color(0xFFFDE8D4)
val BlueprintLightOnSecondaryContainer = Color(0xFF4E2300)

val BlueprintLightTertiary = Color(0xFF0E6B5B)
val BlueprintLightOnTertiary = Color(0xFFFFFFFF)
val BlueprintLightTertiaryContainer = Color(0xFFD2F4EC)
val BlueprintLightOnTertiaryContainer = Color(0xFF063A31)

val BlueprintLightError = Color(0xFFB42318)
val BlueprintLightOnError = Color(0xFFFFFFFF)

val ChalkboardDarkBackground = Color(0xFF111821)
val ChalkboardDarkSurface = Color(0xFF1A2431)
val ChalkboardDarkSurfaceVariant = Color(0xFF222E3D)
val ChalkboardDarkInk = Color(0xFFF0F4F8)
val ChalkboardDarkInkMuted = Color(0xFFB8C5D6)
val ChalkboardDarkOutline = Color(0xFF3B4B5E)

val ChalkboardDarkPrimary = Color(0xFF6FA8FF)
val ChalkboardDarkOnPrimary = Color(0xFF091E3A)
val ChalkboardDarkPrimaryContainer = Color(0xFF0F47B8)
val ChalkboardDarkOnPrimaryContainer = Color(0xFFFFFFFF)

val ChalkboardDarkSecondary = Color(0xFFE67E22)
val ChalkboardDarkOnSecondary = Color(0xFF1A1004)
val ChalkboardDarkSecondaryContainer = Color(0xFF592B04)
val ChalkboardDarkOnSecondaryContainer = Color(0xFFFFE3C7)

val ChalkboardDarkTertiary = Color(0xFF4FD1B8)
val ChalkboardDarkOnTertiary = Color(0xFF042620)
val ChalkboardDarkTertiaryContainer = Color(0xFF0A473C)
val ChalkboardDarkOnTertiaryContainer = Color(0xFFCFFBF0)

val ChalkboardDarkError = Color(0xFFFF8A80)
val ChalkboardDarkOnError = Color(0xFF3B0906)

val StudSheetLightColors = lightColorScheme(
    primary = BlueprintLightPrimary,
    onPrimary = BlueprintLightOnPrimary,
    primaryContainer = BlueprintLightPrimaryContainer,
    onPrimaryContainer = BlueprintLightOnPrimaryContainer,
    secondary = BlueprintLightSecondary,
    onSecondary = BlueprintLightOnSecondary,
    secondaryContainer = BlueprintLightSecondaryContainer,
    onSecondaryContainer = BlueprintLightOnSecondaryContainer,
    tertiary = BlueprintLightTertiary,
    onTertiary = BlueprintLightOnTertiary,
    tertiaryContainer = BlueprintLightTertiaryContainer,
    onTertiaryContainer = BlueprintLightOnTertiaryContainer,
    background = BlueprintLightBackground,
    onBackground = BlueprintLightInk,
    surface = BlueprintLightSurface,
    onSurface = BlueprintLightInk,
    surfaceVariant = BlueprintLightSurfaceVariant,
    onSurfaceVariant = BlueprintLightInkMuted,
    outline = BlueprintLightOutline,
    error = BlueprintLightError,
    onError = BlueprintLightOnError,
)

val StudSheetDarkColors = darkColorScheme(
    primary = ChalkboardDarkPrimary,
    onPrimary = ChalkboardDarkOnPrimary,
    primaryContainer = ChalkboardDarkPrimaryContainer,
    onPrimaryContainer = ChalkboardDarkOnPrimaryContainer,
    secondary = ChalkboardDarkSecondary,
    onSecondary = ChalkboardDarkOnSecondary,
    secondaryContainer = ChalkboardDarkSecondaryContainer,
    onSecondaryContainer = ChalkboardDarkOnSecondaryContainer,
    tertiary = ChalkboardDarkTertiary,
    onTertiary = ChalkboardDarkOnTertiary,
    tertiaryContainer = ChalkboardDarkTertiaryContainer,
    onTertiaryContainer = ChalkboardDarkOnTertiaryContainer,
    background = ChalkboardDarkBackground,
    onBackground = ChalkboardDarkInk,
    surface = ChalkboardDarkSurface,
    onSurface = ChalkboardDarkInk,
    surfaceVariant = ChalkboardDarkSurfaceVariant,
    onSurfaceVariant = ChalkboardDarkInkMuted,
    outline = ChalkboardDarkOutline,
    error = ChalkboardDarkError,
    onError = ChalkboardDarkOnError,
)
