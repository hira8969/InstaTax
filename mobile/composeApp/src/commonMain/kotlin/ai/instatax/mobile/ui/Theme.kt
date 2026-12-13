package ai.instatax.mobile.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Official InstaTax.ai Mobile FinTech Design System (8pt Grid + Section 4 Palette).
 */
object InstaSpacing {
    val xxs = 4.dp
    val sm = 8.dp
    val md = 16.dp
    val lg = 24.dp
    val xl = 32.dp
}

object InstaColors {
    // Official Website Brand Palette (client/src/index.css)
    val PrimaryNavy = Color(0xFF171525)
    val DeepNavy = Color(0xFF0D0A1B)
    val AccentOrange = Color(0xFF673EE4) // Brand Electric Violet (kept property name for zero-break compatibility)
    val SecondaryBlue = Color(0xFF4F2BC0) // Hover / Deep Violet
    val Background = Color(0xFFF7F5FF)
    val White = Color(0xFFFFFFFF)
    val PrimaryText = Color(0xFF171525)
    val SecondaryText = Color(0xFF5A566E)

    // Soft Brand Surfaces
    val NavySoft = Color(0xFFEEE9FF)
    val OrangeSoft = Color(0xFFEEE9FF)
    val BlueSoft = Color(0xFFF3EFFF)
    val SurfaceMuted = Color(0xFFF1EEF9)
    val Border = Color(0xFFEAE6F3)

    // Semantic Status
    val Success = Color(0xFF16A36A)
    val MintSoft = Color(0xFFDCFCE7)
    val WarningAmber = Color(0xFFD97706)
    val AmberSoft = Color(0xFFFEF3C7)
    val Error = Color(0xFFEF4444)
    val ErrorSoft = Color(0xFFFEE2E2)

    // Semantic Compatibility Aliases (Zero Breaking Churn Across Modules)
    val DeepNight = DeepNavy
    val HeroMid = PrimaryNavy
    val HeroGlow = PrimaryNavy
    val CardDark = DeepNavy
    val ElectricViolet = AccentOrange
    val DeepViolet = SecondaryBlue
    val VioletSoft = NavySoft
    val VioletLightText = Color(0xFFC4B5FD)
    val EmeraldMint = Success
    val WarmAmber = WarningAmber
    val SkyBlue = SecondaryBlue
    val SkySoft = BlueSoft
    val RoseAlert = Error
    val CanvasBg = Background
    val CardWhite = White
    val Ink = PrimaryText
    val Muted = SecondaryText
}

private val LightPalette = lightColorScheme(
    primary = InstaColors.PrimaryNavy,
    onPrimary = InstaColors.White,
    primaryContainer = InstaColors.NavySoft,
    onPrimaryContainer = InstaColors.DeepNavy,
    secondary = InstaColors.SecondaryBlue,
    onSecondary = InstaColors.White,
    tertiary = InstaColors.AccentOrange,
    onTertiary = InstaColors.White,
    background = InstaColors.Background,
    onBackground = InstaColors.PrimaryText,
    surface = InstaColors.White,
    onSurface = InstaColors.PrimaryText,
    surfaceVariant = InstaColors.SurfaceMuted,
    onSurfaceVariant = InstaColors.SecondaryText,
    outline = InstaColors.Border,
    error = InstaColors.Error,
)

private val AppTypography = Typography(
    displaySmall = TextStyle(fontWeight = FontWeight.ExtraBold, fontSize = 28.sp, lineHeight = 34.sp, letterSpacing = (-0.6).sp),
    headlineSmall = TextStyle(fontWeight = FontWeight.ExtraBold, fontSize = 22.sp, lineHeight = 28.sp, letterSpacing = (-0.4).sp),
    titleLarge = TextStyle(fontWeight = FontWeight.Bold, fontSize = 18.sp, lineHeight = 24.sp, letterSpacing = (-0.2).sp),
    titleMedium = TextStyle(fontWeight = FontWeight.Bold, fontSize = 15.sp, lineHeight = 20.sp, letterSpacing = (-0.1).sp),
    bodyMedium = TextStyle(fontWeight = FontWeight.Normal, fontSize = 13.sp, lineHeight = 19.sp),
    bodySmall = TextStyle(fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 17.sp),
    labelMedium = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 11.sp, letterSpacing = 0.3.sp),
    labelSmall = TextStyle(fontWeight = FontWeight.Bold, fontSize = 10.sp, letterSpacing = 0.5.sp),
)

@Composable
fun InstaTaxMobileTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightPalette,
        typography = AppTypography,
        content = content,
    )
}
