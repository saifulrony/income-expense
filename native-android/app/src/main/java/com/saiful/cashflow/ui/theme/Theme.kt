package com.saiful.cashflow.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val EmeraldPrimary = Color(0xFF059669)
val EmeraldLight = Color(0xFF10B981)
val EmeraldSoftBg = Color(0xFFECFDF5)
val RoseExpense = Color(0xFFE11D48)
val RoseSoftBg = Color(0xFFFFF1F2)

private val LightColors = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = Color.White,
    secondary = Color(0xFF0F172A),
    background = Color(0xFFF8FAFC),
    surface = Color.White,
    onBackground = Color(0xFF0F172A),
    onSurface = Color(0xFF0F172A),
    error = RoseExpense
)

private val DarkColors = darkColorScheme(
    primary = EmeraldLight,
    onPrimary = Color(0xFF022C22),
    secondary = Color(0xFFE2E8F0),
    background = Color(0xFF020617),
    surface = Color(0xFF0F172A),
    onBackground = Color(0xFFF8FAFC),
    onSurface = Color(0xFFF8FAFC),
    error = Color(0xFFFB7185)
)

private val ForestColors = lightColorScheme(
    primary = Color(0xFF166534),
    onPrimary = Color.White,
    secondary = Color(0xFF14532D),
    background = Color(0xFFF0FDF4),
    surface = Color.White,
    onBackground = Color(0xFF052E16),
    onSurface = Color(0xFF052E16),
    error = RoseExpense
)

private val VoltColors = darkColorScheme(
    primary = Color(0xFF84CC16),
    onPrimary = Color(0xFF0F172A),
    secondary = Color(0xFFBEF264),
    background = Color(0xFF090D16),
    surface = Color(0xFF131A26),
    onBackground = Color(0xFFF8FAFC),
    onSurface = Color(0xFFF8FAFC),
    error = Color(0xFFFB7185)
)

private val OceanColors = darkColorScheme(
    primary = Color(0xFF38BDF8),
    onPrimary = Color(0xFF082F49),
    secondary = Color(0xFF7DD3FC),
    background = Color(0xFF061523),
    surface = Color(0xFF0C2338),
    onBackground = Color(0xFFF0F9FF),
    onSurface = Color(0xFFF0F9FF),
    error = Color(0xFFFB7185)
)

private val AmethystColors = darkColorScheme(
    primary = Color(0xFFA855F7),
    onPrimary = Color.White,
    secondary = Color(0xFFD8B4FE),
    background = Color(0xFF130B24),
    surface = Color(0xFF1E1238),
    onBackground = Color(0xFFFAF5FF),
    onSurface = Color(0xFFFAF5FF),
    error = Color(0xFFFB7185)
)

private val SunsetColors = lightColorScheme(
    primary = Color(0xFFEA580C),
    onPrimary = Color.White,
    secondary = Color(0xFFFB7185),
    background = Color(0xFFFFF7ED),
    surface = Color.White,
    onBackground = Color(0xFF431407),
    onSurface = Color(0xFF431407),
    error = RoseExpense
)

val APP_THEMES = listOf(
    "system" to "System Auto",
    "light" to "Light (Emerald)",
    "dark" to "Dark Mode",
    "forest" to "Forest Sheet",
    "volt" to "Volt Neon",
    "ocean" to "Midnight Ocean",
    "amethyst" to "Royal Amethyst",
    "sunset" to "Sunset Coral"
)

@Composable
fun CashFlowTheme(
    themeMode: String = "system",
    content: @Composable () -> Unit
) {
    val scheme = when (themeMode) {
        "dark" -> DarkColors
        "light" -> LightColors
        "forest" -> ForestColors
        "volt" -> VoltColors
        "ocean" -> OceanColors
        "amethyst" -> AmethystColors
        "sunset" -> SunsetColors
        else -> if (isSystemInDarkTheme()) DarkColors else LightColors
    }
    MaterialTheme(
        colorScheme = scheme,
        content = content
    )
}
