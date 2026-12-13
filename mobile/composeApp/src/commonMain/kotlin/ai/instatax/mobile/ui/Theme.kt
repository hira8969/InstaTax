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
    val DeepNight = Color(0xFF171525)
    val HeroMid = Color(0xFF1F1B33)
    val HeroGlow = Color(0xFF2B234A)
    val CardDark = Color(0xFF171525)

    val ElectricViolet = Color(0xFF673EE4)
    val DeepViolet = Color(0xFF4F2BC0)
    val VioletSoft = Color(0xFFEEE9FF)
    val VioletLightText = Color(0xFFC4B5FD)

    val EmeraldMint = Color(0xFF16A36A)
    val MintSoft = Color(0xFFDCFCE7)
    val WarmAmber = Color(0xFFF59E0B)
    val AmberSoft = Color(0xFFFEF3C7)
    val SkyBlue = Color(0xFF2563EB)
    val SkySoft = Color(0xFFDBEAFE)
    val RoseAlert = Color(0xFFEF4444)

    val CanvasBg = Color(0xFFF7F5FF)
    val SurfaceMuted = Color(0xFFF1EEF9)
    val CardWhite = Color(0xFFFFFFFF)
    val Ink = Color(0xFF171525)
    val Muted = Color(0xFF5A566E)
    val Border = Color(0xFFEAE6F3)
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
