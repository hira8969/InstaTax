package ai.instatax.mobile.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Geometric InstaTax.ai chevron logo mark rendered natively as vector Canvas.
 */
@Composable
fun InstaTaxChevronMark(
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
    tint: Color = Color.White,
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        val topWing = Path().apply {
            moveTo(w * 0.14f, h * 0.12f)
            lineTo(w * 0.52f, h * 0.30f)
            lineTo(w * 0.32f, h * 0.44f)
            lineTo(w * 0.14f, h * 0.35f)
            close()
        }
        drawPath(topWing, color = tint)

        val bottomSweep = Path().apply {
            moveTo(w * 0.14f, h * 0.65f)
            lineTo(w * 0.88f, h * 0.25f)
            lineTo(w * 0.88f, h * 0.48f)
            lineTo(w * 0.14f, h * 0.88f)
            close()
        }
        drawPath(bottomSweep, color = tint)
    }
}

/**
 * Interactive 360-degree rotatable minimal brand monogram.
 */
@Composable
fun InstaTaxAnimatedBadge(modifier: Modifier = Modifier) {
    var spinCount by remember { mutableStateOf(0) }
    val rotation by animateFloatAsState(
        targetValue = spinCount * 360f,
        animationSpec = tween(durationMillis = 620, easing = FastOutSlowInEasing),
        label = "logo_spin"
    )

    Box(
        modifier = modifier
            .size(32.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(InstaColors.DeepNight)
            .clickable { spinCount += 1 },
        contentAlignment = Alignment.Center
    ) {
        InstaTaxChevronMark(
            size = 18.dp,
            tint = Color.White,
            modifier = Modifier.graphicsLayer { rotationZ = rotation }
        )
    }
}

/**
 * Crisp white native editorial top bar with hairline separator — structured like a real fintech utility.
 */
@Composable
fun InstaPageHeader(
    badge: String,
    title: String,
    subtitle: String,
    trailing: (@Composable () -> Unit)? = null,
    bottomContent: (@Composable ColumnScope.() -> Unit)? = null,
) {
    Surface(
        color = InstaColors.CardWhite,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        InstaTaxAnimatedBadge()
                        Column {
                            Text(
                                text = "InstaTax.ai",
                                color = InstaColors.Ink,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = (-0.2).sp
                            )
                            Text(
                                text = badge,
                                color = InstaColors.Muted,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 0.5.sp
                            )
                        }
                    }
                    if (trailing != null) {
                        trailing()
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = title,
                        color = InstaColors.Ink,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = (-0.5).sp,
                        lineHeight = 27.sp
                    )
                    if (subtitle.isNotBlank()) {
                        Text(
                            text = subtitle,
                            color = InstaColors.Muted,
                            fontSize = 13.sp,
                            lineHeight = 18.sp,
                        )
                    }
                }

                if (bottomContent != null) {
                    bottomContent()
                }
            }
            HorizontalDivider(thickness = 1.dp, color = InstaColors.Border)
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
                    letterSpacing = 0.8.sp
                )
            }
            Text(
                text = title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = InstaColors.Ink,
                letterSpacing = (-0.3).sp
            )
        }
        if (actionLabel != null && onAction != null) {
            Text(
                text = actionLabel,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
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
        targetValue = if (selected) InstaColors.DeepNight else InstaColors.CardWhite,
        animationSpec = tween(150),
        label = "pill_bg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) InstaColors.DeepNight else InstaColors.Border,
        animationSpec = tween(150),
        label = "pill_border"
    )
    val txtColor by animateColorAsState(
        targetValue = if (selected) Color.White else InstaColors.Ink,
        animationSpec = tween(150),
        label = "pill_txt"
    )

    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(10.dp),
        color = bgColor,
        border = BorderStroke(width = 1.dp, color = borderColor),
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 13.dp, vertical = 9.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                color = txtColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

fun categoryVisuals(category: String): Pair<ImageVector, Color> = when {
    category.contains("Start", ignoreCase = true) -> Icons.Rounded.DomainAdd to InstaColors.DeepNight
    category.contains("Tax", ignoreCase = true) -> Icons.AutoMirrored.Rounded.ReceiptLong to InstaColors.ElectricViolet
    category.contains("IPR", ignoreCase = true) -> Icons.Rounded.VerifiedUser to InstaColors.DeepNight
    category.contains("License", ignoreCase = true) -> Icons.Rounded.Badge to InstaColors.EmeraldMint
    category.contains("Account", ignoreCase = true) -> Icons.Rounded.Calculate to InstaColors.Muted
    category.contains("Legal", ignoreCase = true) -> Icons.Rounded.Gavel to InstaColors.DeepNight
    category.contains("Growth", ignoreCase = true) -> Icons.AutoMirrored.Rounded.TrendingUp to InstaColors.EmeraldMint
    else -> Icons.Rounded.AccountBalance to InstaColors.DeepNight
}
