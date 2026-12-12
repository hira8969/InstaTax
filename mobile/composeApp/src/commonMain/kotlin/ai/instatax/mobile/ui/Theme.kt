package ai.instatax.mobile.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object InstaColors {
    val DeepNight = Color(0xFF0F0D1D)
    val CardDark = Color(0xFF1A1730)
    val ElectricViolet = Color(0xFF6B42F6)
    val VioletSoft = Color(0xFFEDE8FF)
    val EmeraldMint = Color(0xFF10B981)
    val MintSoft = Color(0xFFD1FAE5)
    val WarmAmber = Color(0xFFF59E0B)
    val RoseAlert = Color(0xFFEF4444)
    val CanvasBg = Color(0xFFF5F6FA)
    val CardWhite = Color(0xFFFFFFFF)
    val Ink = Color(0xFF141223)
    val Muted = Color(0xFF646078)
    val Border = Color(0xFFE5E2F0)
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
    surfaceVariant = Color(0xFFECE9F7),
    onSurfaceVariant = InstaColors.Muted,
    outline = InstaColors.Border,
)

@Composable
fun InstaTaxMobileTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightPalette,
        content = content
    )
}

