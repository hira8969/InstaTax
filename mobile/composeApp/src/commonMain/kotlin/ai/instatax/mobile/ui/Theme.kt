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
    // Official Brand Palette (Phase 2)
    val PrimaryNavy = Color(0xFF082653)
    val DeepNavy = Color(0xFF061A38)
    val AccentOrange = Color(0xFFFF7900)
    val SecondaryBlue = Color(0xFF1769E8)
    val Background = Color(0xFFF5F7FA)
    val White = Color(0xFFFFFFFF)
    val PrimaryText = Color(0xFF17243A)
    val SecondaryText = Color(0xFF667085)

    // Soft Brand Surfaces
    val NavySoft = Color(0xFFEAF1FB)
    val OrangeSoft = Color(0xFFFFF3E8)
    val BlueSoft = Color(0xFFE8F1FD)
    val SurfaceMuted = Color(0xFFEEF2F6)
    val Border = Color(0xFFDDE3EC)

    // Semantic Status
    val Success = Color(0xFF16A36A)
    val MintSoft = Color(0xFFDCFCE7)
    val WarningAmber = Color(0xFFD97706)
    val AmberSoft = Color(0xFFFEF3C7)
    val Error = Color(0xFFDC3545)
    val ErrorSoft = Color(0xFFFEE2E2)

    // Semantic Compatibility Aliases (Zero Breaking Churn Across Modules)
    val DeepNight = DeepNavy
    val HeroMid = PrimaryNavy
    val HeroGlow = PrimaryNavy
    val CardDark = DeepNavy
    val ElectricViolet = AccentOrange
    val DeepViolet = SecondaryBlue
    val VioletSoft = NavySoft
    val VioletLightText = Color(0xFFC2D7F8)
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
