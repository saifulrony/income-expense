package com.saiful.cashflow.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val EmeraldPrimary = Color(0xFF059669)
val EmeraldVibrant = Color(0xFF10B981)
val EmeraldSoftBg = Color(0xFFECFDF5)
val EmeraldBorder = Color(0xFFA7F3D0)

val RoseExpense = Color(0xFFE11D48)
val RoseSoftBg = Color(0xFFFFF1F2)
val RoseBorder = Color(0xFFFECDD3)

val SlateCanvasLight = Color(0xFFF3F5F8)
val SlateSurfaceLight = Color(0xFFFFFFFF)
val SlateBorderLight = Color(0xFFE2E8F0)
val SlateTextPrimaryLight = Color(0xFF0F172A)
val SlateTextMutedLight = Color(0xFF64748B)

val SlateCanvasDark = Color(0xFF080C14)
val SlateSurfaceDark = Color(0xFF111827)
val SlateBorderDark = Color(0xFF1F2937)

private val LightColors = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = Color.White,
    secondary = SlateTextPrimaryLight,
    background = SlateCanvasLight,
    surface = SlateSurfaceLight,
    surfaceVariant = Color(0xFFE2E8F0),
    outline = SlateBorderLight,
    onBackground = SlateTextPrimaryLight,
    onSurface = SlateTextPrimaryLight,
    onSurfaceVariant = SlateTextMutedLight,
    error = RoseExpense
)

private val DarkColors = darkColorScheme(
    primary = EmeraldVibrant,
    onPrimary = Color(0xFF022C22),
    secondary = Color(0xFFE2E8F0),
    background = SlateCanvasDark,
    surface = SlateSurfaceDark,
    surfaceVariant = Color(0xFF1E293B),
    outline = SlateBorderDark,
    onBackground = Color(0xFFF8FAFC),
    onSurface = Color(0xFFF8FAFC),
    onSurfaceVariant = Color(0xFF94A3B8),
    error = Color(0xFFFB7185)
)

private val ForestColors = lightColorScheme(
    primary = Color(0xFF15803D),
    onPrimary = Color.White,
    secondary = Color(0xFF14532D),
    background = Color(0xFFF0FDF4),
    surface = Color.White,
    surfaceVariant = Color(0xFFDCFCE7),
    outline = Color(0xFFBBF7D0),
    onBackground = Color(0xFF052E16),
    onSurface = Color(0xFF052E16),
    onSurfaceVariant = Color(0xFF166534),
    error = RoseExpense
)

private val VoltColors = darkColorScheme(
    primary = Color(0xFF84CC16),
    onPrimary = Color(0xFF0F172A),
    secondary = Color(0xFFBEF264),
    background = Color(0xFF090D16),
    surface = Color(0xFF131A26),
    surfaceVariant = Color(0xFF1E293B),
    outline = Color(0xFF334155),
    onBackground = Color(0xFFF8FAFC),
    onSurface = Color(0xFFF8FAFC),
    onSurfaceVariant = Color(0xFF94A3B8),
    error = Color(0xFFFB7185)
)

private val OceanColors = darkColorScheme(
    primary = Color(0xFF38BDF8),
    onPrimary = Color(0xFF082F49),
    secondary = Color(0xFF7DD3FC),
    background = Color(0xFF061523),
    surface = Color(0xFF0C2338),
    surfaceVariant = Color(0xFF163450),
    outline = Color(0xFF1E4970),
    onBackground = Color(0xFFF0F9FF),
    onSurface = Color(0xFFF0F9FF),
    onSurfaceVariant = Color(0xFF7DD3FC),
    error = Color(0xFFFB7185)
)

private val AmethystColors = darkColorScheme(
    primary = Color(0xFFA855F7),
    onPrimary = Color.White,
    secondary = Color(0xFFD8B4FE),
    background = Color(0xFF130B24),
    surface = Color(0xFF1E1238),
    surfaceVariant = Color(0xFF2E1D54),
    outline = Color(0xFF4C2F8A),
    onBackground = Color(0xFFFAF5FF),
    onSurface = Color(0xFFFAF5FF),
    onSurfaceVariant = Color(0xFFC4B5FD),
    error = Color(0xFFFB7185)
)

private val SunsetColors = lightColorScheme(
    primary = Color(0xFFEA580C),
    onPrimary = Color.White,
    secondary = Color(0xFFFB7185),
    background = Color(0xFFFFF7ED),
    surface = Color.White,
    surfaceVariant = Color(0xFFFFEDD5),
    outline = Color(0xFFFED7AA),
    onBackground = Color(0xFF431407),
    onSurface = Color(0xFF431407),
    onSurfaceVariant = Color(0xFF9A3412),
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

private val CashFlowTypography = Typography(
    titleLarge = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.4).sp),
    titleMedium = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.2).sp),
    titleSmall = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.1.sp),
    bodyMedium = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Normal),
    bodySmall = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Normal),
    labelMedium = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.3.sp),
    labelSmall = TextStyle(fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp)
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
        typography = CashFlowTypography,
        content = content
    )
}
