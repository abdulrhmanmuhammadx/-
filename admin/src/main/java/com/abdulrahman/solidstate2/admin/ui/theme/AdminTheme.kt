package com.abdulrahman.solidstate2.admin.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection

val AdminBg = Color(0xFF050811)
val AdminBgDeep = Color(0xFF080E1C)
val AdminSurface = Color(0xFF0F172A)
val AdminSurfaceElevated = Color(0xFF16213B)
val AdminCyan = Color(0xFF38BDF8)
val AdminCyanLight = Color(0xFF93E0FD)
val AdminViolet = Color(0xFFA78BFA)
val AdminEmerald = Color(0xFF34D399)
val AdminAmber = Color(0xFFFBBF24)
val AdminRose = Color(0xFFFB7185)
val AdminTextPrimary = Color(0xFFF4F8FF)
val AdminTextMuted = Color(0xFFB7C5D8)
val AdminBorder = Color(0x26FFFFFF)

private val AdminDarkColors = darkColorScheme(
    primary = AdminCyan,
    onPrimary = Color(0xFF04101D),
    secondary = AdminViolet,
    onSecondary = Color(0xFF120826),
    tertiary = AdminEmerald,
    background = AdminBg,
    onBackground = AdminTextPrimary,
    surface = AdminSurface,
    onSurface = AdminTextPrimary,
    surfaceVariant = AdminSurfaceElevated,
    onSurfaceVariant = AdminTextMuted,
    error = AdminRose,
    onError = Color.White,
    outline = AdminBorder
)

@Composable
fun SolidStateAdminTheme(content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = AdminDarkColors,
            content = content
        )
    }
}
