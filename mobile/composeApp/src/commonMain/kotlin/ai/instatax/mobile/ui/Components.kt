package ai.instatax.mobile.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import instataxmobile.composeapp.generated.resources.Res
import instataxmobile.composeapp.generated.resources.instatax_icon
import instataxmobile.composeapp.generated.resources.instatax_wordmark
import org.jetbrains.compose.resources.painterResource

/**
 * Official InstaTax.ai Website Logo (Icon Mark + Wordmark from insta-tax.vercel.app).
 * Tapping rotates ONLY the chevron mark 360 degrees while keeping the wordmark crisp & upright.
 */
@Composable
fun InstaBrandLogo(
    onDarkBg: Boolean = true,
    iconSize: Dp = 24.dp,
    wordmarkHeight: Dp = 22.dp,
    modifier: Modifier = Modifier,
) {
    var spinCount by remember { mutableStateOf(0) }
    val rotation by animateFloatAsState(
        targetValue = spinCount * 360f,
        animationSpec = tween(durationMillis = 680, easing = FastOutSlowInEasing),
        label = "brand_spin"
    )
    val tint = if (onDarkBg) ColorFilter.tint(Color.White) else null

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable { spinCount += 1 }
            .padding(vertical = 2.dp, horizontal = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Image(
            painter = painterResource(Res.drawable.instatax_icon),
            contentDescription = null,
            colorFilter = tint,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .size(iconSize)
                .graphicsLayer { rotationY = rotation }
        )
        Image(
            painter = painterResource(Res.drawable.instatax_wordmark),
            contentDescription = "InstaTax.ai",
            colorFilter = tint,
            contentScale = ContentScale.Fit,
            modifier = Modifier.height(wordmarkHeight)
        )
    }
}

/**
 * Sweeping bottom brand wave inspired by the InstaTax mobile design language,
 * rendered in official #673EE4 Electric Violet & #4F2BC0 Deep Violet.
 */
@Composable
fun CurvedBrandWave(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        val backWave = Path().apply {
            moveTo(0f, h * 0.45f)
            cubicTo(w * 0.35f, h * 0.12f, w * 0.68f, h * 0.86f, w, h * 0.34f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(backWave, color = InstaColors.DeepViolet.copy(alpha = 0.85f))

        val frontWave = Path().apply {
            moveTo(0f, h * 0.62f)
            cubicTo(w * 0.30f, h * 0.30f, w * 0.72f, h * 0.94f, w, h * 0.56f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(frontWave, color = InstaColors.ElectricViolet)
    }
}

/**
 * Official Dark Midnight Brand Header (#171525) matching InstaTax.ai web & mockup theme.
 */
@Composable
fun InstaPageHeader(
    badge: String,
    title: String,
    subtitle: String,
    trailing: (@Composable () -> Unit)? = null,
    bottomContent: (@Composable ColumnScope.() -> Unit)? = null,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
            .background(InstaColors.DeepNight)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                InstaBrandLogo(onDarkBg = true, iconSize = 22.dp, wordmarkHeight = 20.dp)
                if (trailing != null) {
                    trailing()
                } else {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = InstaColors.ElectricViolet.copy(alpha = 0.22f)
                    ) {
                        Text(
                            text = badge,
                            color = InstaColors.VioletLightText,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.4.sp,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = title,
                    color = Color.White,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = (-0.4).sp,
                    lineHeight = 26.sp
                )
                if (subtitle.isNotBlank()) {
                    Text(
                        text = subtitle,
                        color = Color(0xFFD4CEE8),
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                    )
                }
            }

            if (bottomContent != null) {
                bottomContent()
            }
        }
    }
}

@Composable
fun SectionHeader(
    overline: String,
    title: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
            if (overline.isNotBlank()) {
                Text(
                    text = overline,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = InstaColors.Muted,
                    letterSpacing = 0.7.sp
                )
            }
            Text(
                text = title,
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold,
                color = InstaColors.Ink,
                letterSpacing = (-0.2).sp
            )
        }
        if (actionLabel != null && onAction != null) {
            Text(
                text = actionLabel,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = InstaColors.ElectricViolet,
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .clickable(onClick = onAction)
                    .padding(horizontal = 6.dp, vertical = 4.dp)
            )
        }
    }
}

@Composable
fun PillSelectorButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bgColor by animateColorAsState(
        targetValue = if (selected) InstaColors.ElectricViolet else InstaColors.CardWhite,
        animationSpec = tween(160),
        label = "pill_bg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) InstaColors.ElectricViolet else InstaColors.Border,
        animationSpec = tween(160),
        label = "pill_border"
    )
    val txtColor by animateColorAsState(
        targetValue = if (selected) Color.White else InstaColors.Ink,
        animationSpec = tween(160),
        label = "pill_txt"
    )

    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(50),
        color = bgColor,
        border = BorderStroke(width = 1.dp, color = borderColor),
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = txtColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

fun categoryVisuals(category: String): Pair<ImageVector, Color> = when {
    category.contains("Start", ignoreCase = true) -> Icons.Rounded.DomainAdd to InstaColors.ElectricViolet
    category.contains("Tax", ignoreCase = true) -> Icons.AutoMirrored.Rounded.ReceiptLong to InstaColors.SkyBlue
    category.contains("IPR", ignoreCase = true) -> Icons.Rounded.VerifiedUser to InstaColors.DeepViolet
    category.contains("License", ignoreCase = true) -> Icons.Rounded.Badge to InstaColors.EmeraldMint
    category.contains("Account", ignoreCase = true) -> Icons.Rounded.Calculate to InstaColors.WarmAmber
    category.contains("Legal", ignoreCase = true) -> Icons.Rounded.Gavel to Color(0xFFDC2626)
    category.contains("Growth", ignoreCase = true) -> Icons.AutoMirrored.Rounded.TrendingUp to InstaColors.EmeraldMint
    else -> Icons.Rounded.AccountBalance to InstaColors.ElectricViolet
}
