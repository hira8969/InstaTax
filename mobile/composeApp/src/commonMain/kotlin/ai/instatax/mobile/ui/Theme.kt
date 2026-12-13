package ai.instatax.mobile.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object InstaColors {
    val DeepNight = Color(0xFF0F172A)
    val HeroMid = Color(0xFF1E293B)
    val HeroGlow = Color(0xFF1E293B)
    val CardDark = Color(0xFF0F172A)

    val ElectricViolet = Color(0xFF4F46E5)
    val DeepViolet = Color(0xFF3730A3)
    val VioletSoft = Color(0xFFEEF2FF)
    val VioletLightText = Color(0xFFA5B4FC)

    val EmeraldMint = Color(0xFF059669)
    val MintSoft = Color(0xFFECFDF5)
    val WarmAmber = Color(0xFFD97706)
    val AmberSoft = Color(0xFFFFFBEB)
    val SkyBlue = Color(0xFF0284C7)
    val SkySoft = Color(0xFFF0F9FF)
    val RoseAlert = Color(0xFFDC2626)

    val CanvasBg = Color(0xFFF8FAFC)
    val SurfaceMuted = Color(0xFFF1F5F9)
    val CardWhite = Color(0xFFFFFFFF)
    val Ink = Color(0xFF0F172A)
    val Muted = Color(0xFF64748B)
    val Border = Color(0xFFE2E8F0)
}

private val LightPalette = lightColorScheme(
    primary = InstaColors.ElectricViolet,
    onPrimary = Color.White,
    primaryContainer = InstaColors.VioletSoft,
    onPrimaryContainer = InstaColors.DeepNight,
    secondary = InstaColors.EmeraldMint,
    onSecondary = Color.White,
    background = InstaColors.CanvasBg,
    onBackground = InstaColors.Ink,
    surface = InstaColors.CardWhite,
    onSurface = InstaColors.Ink,
    surfaceVariant = InstaColors.SurfaceMuted,
    onSurfaceVariant = InstaColors.Muted,
    outline = InstaColors.Border,
)

private val AppTypography = Typography(
    headlineSmall = TextStyle(fontWeight = FontWeight.ExtraBold, fontSize = 22.sp, letterSpacing = (-0.4).sp),
    titleMedium = TextStyle(fontWeight = FontWeight.Bold, fontSize = 16.sp, letterSpacing = (-0.2).sp),
    bodyMedium = TextStyle(fontWeight = FontWeight.Normal, fontSize = 13.sp, lineHeight = 19.sp),
    labelMedium = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 11.sp, letterSpacing = 0.2.sp),
)

@Composable
fun InstaTaxMobileTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightPalette,
        typography = AppTypography,
        content = content,
    )
}
