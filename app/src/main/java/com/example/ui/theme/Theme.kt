package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val AuroraColorScheme = darkColorScheme(
    primary = AuroraCyan,
    onPrimary = Color(0xFF03101F),
    primaryContainer = Color(0xFF0C2A45),
    onPrimaryContainer = AuroraCyanLight,
    secondary = AuroraViolet,
    onSecondary = Color(0xFF150A2B),
    secondaryContainer = Color(0xFF231845),
    onSecondaryContainer = Color(0xFFE9E2FF),
    tertiary = AuroraTeal,
    onTertiary = Color(0xFF021C18),
    background = AuroraBg,
    onBackground = AuroraTextPrimary,
    surface = AuroraSurface,
    onSurface = AuroraTextPrimary,
    surfaceVariant = Color(0xFF111C38),
    onSurfaceVariant = AuroraTextMuted,
    error = AuroraRose,
    onError = Color(0xFF2D060E),
    outline = AuroraCyanBorder
)

val AuroraShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun SolidStateTheme(
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = AuroraColorScheme,
            typography = AuroraTypography,
            shapes = AuroraShapes,
            content = content
        )
    }
}
