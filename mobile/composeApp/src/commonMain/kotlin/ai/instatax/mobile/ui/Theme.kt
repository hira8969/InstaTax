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
 * Official InstaTax.ai Mobile Design System synced to the #673EE5 & #EAF1F9 UI specification.
 */
object InstaSpacing {
    val xxs = 4.dp
    val sm = 8.dp
    val md = 16.dp
    val lg = 24.dp
    val xl = 32.dp
}

object InstaColors {
    // Core Reference UI Palette
    val HeaderPurple = Color(0xFF673EE5)
    val DeepViolet = Color(0xFF4F2BC0)
    val PrimaryNavy = Color(0xFF171525)
    val DeepNavy = Color(0xFF0D0A1B)

    // Screen Canvas & Surfaces (#EAF1F9 ice-blue body + crisp white cards)
    val Background = Color(0xFFEAF1F9)
    val White = Color(0xFFFFFFFF)
    val PrimaryText = Color(0xFF0F141F)
    val SecondaryText = Color(0xFF6E7787)
    val PlaceholderGray = Color(0xFF8B92A1)
    val NavInactive = Color(0xFF9499A6)

    // Brand Accents & Soft Surfaces
    val AccentOrange = HeaderPurple
    val SecondaryBlue = DeepViolet
    val IconLinePurple = Color(0xFF5D3FD3)
    val NavySoft = Color(0xFFEEE9FF)
    val LavenderTile = Color(0xFFF3EFFD)
    val LimeHighlight = Color(0xFFE0FA9A)
    val SearchSurface = Color(0xFFF5F8FC)
    val OrangeSoft = Color(0xFFEEE9FF)
    val BlueSoft = Color(0xFFF3EFFF)
    val SurfaceMuted = Color(0xFFE3ECF7)
    val Border = Color(0xFFDCE5F0)

    // Semantic Status
    val Success = Color(0xFF16A36A)
    val MintSoft = Color(0xFFDCFCE7)
    val WarningAmber = Color(0xFFD97706)
    val AmberSoft = Color(0xFFFEF3C7)
    val Error = Color(0xFFEF4444)
    val ErrorSoft = Color(0xFFFEE2E2)

    // Compatibility Aliases
    val DeepNight = DeepNavy
    val ElectricViolet = HeaderPurple
    val VioletSoft = NavySoft
    val VioletLightText = Color(0xFFD9CEFF)
    val EmeraldMint = Success
    val RoseAlert = Error
    val CanvasBg = Background
    val CardWhite = White
    val Ink = PrimaryText
    val Muted = SecondaryText
}

private val LightPalette = lightColorScheme(
    primary = InstaColors.HeaderPurple,
    onPrimary = InstaColors.White,
    primaryContainer = InstaColors.NavySoft,
    onPrimaryContainer = InstaColors.PrimaryNavy,
    secondary = InstaColors.DeepViolet,
    onSecondary = InstaColors.White,
    tertiary = InstaColors.HeaderPurple,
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
    titleLarge = TextStyle(fontWeight = FontWeight.Bold, fontSize = 19.sp, lineHeight = 25.sp, letterSpacing = (-0.2).sp),
    titleMedium = TextStyle(fontWeight = FontWeight.Bold, fontSize = 15.sp, lineHeight = 20.sp, letterSpacing = (-0.1).sp),
    bodyMedium = TextStyle(fontWeight = FontWeight.Normal, fontSize = 13.sp, lineHeight = 19.sp),
    bodySmall = TextStyle(fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 17.sp),
    labelMedium = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 11.sp, letterSpacing = 0.2.sp),
    labelSmall = TextStyle(fontWeight = FontWeight.Bold, fontSize = 10.sp, letterSpacing = 0.4.sp),
)

@Composable
fun InstaTaxMobileTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightPalette,
        typography = AppTypography,
        content = content,
    )
}
