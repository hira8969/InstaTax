package ai.instatax.mobile.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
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
    size: Dp = 28.dp,
    tint: Color = Color.White,
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        // Top chevron wing
        val topWing = Path().apply {
            moveTo(w * 0.14f, h * 0.12f)
            lineTo(w * 0.52f, h * 0.30f)
            lineTo(w * 0.32f, h * 0.44f)
            lineTo(w * 0.14f, h * 0.35f)
            close()
        }
        drawPath(topWing, color = tint)

        // Lower angled chevron sweep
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
 * Interactive 360-degree rotatable InstaTax logo badge.
 */
@Composable
fun InstaTaxAnimatedBadge(modifier: Modifier = Modifier) {
    var spinCount by remember { mutableStateOf(0) }
    val rotation by animateFloatAsState(
        targetValue = spinCount * 360f,
        animationSpec = tween(durationMillis = 720, easing = FastOutSlowInEasing),
        label = "logo_spin"
    )
    val scale by animateFloatAsState(
        targetValue = if (spinCount > 0) 1.04f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "logo_scale"
    )

    Box(
        modifier = modifier
            .size(36.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(11.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFF7C55FF), InstaColors.ElectricViolet, InstaColors.DeepViolet)
                )
            )
            .border(1.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(11.dp))
            .clickable { spinCount += 1 },
        contentAlignment = Alignment.Center
    ) {
        InstaTaxChevronMark(
            size = 20.dp,
            tint = Color.White,
            modifier = Modifier.graphicsLayer { rotationZ = rotation }
        )
    }
}

/**
 * Shared dark indigo header band with layered atmospheric glows and architectural grid.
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
            .clip(RoundedCornerShape(bottomStart = 30.dp, bottomEnd = 30.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(InstaColors.DeepNight, InstaColors.HeroMid, InstaColors.HeroGlow),
                    start = Offset(0f, 0f),
                    end = Offset(950f, 760f),
                )
            )
    ) {
        // Subtle architectural grid + ambient violet & emerald glow orbs
        Canvas(modifier = Modifier.matchParentSize()) {
            val step = 44.dp.toPx()
            var x = 0f
            while (x < size.width) {
                drawLine(
                    color = Color.White.copy(alpha = 0.03f),
                    start = Offset(x, 0f),
                    end = Offset(x, size.height),
                    strokeWidth = 1f
                )
                x += step
            }
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(InstaColors.ElectricViolet.copy(alpha = 0.34f), Color.Transparent),
                    center = Offset(size.width * 0.90f, size.height * 0.16f),
                    radius = size.maxDimension * 0.55f
                ),
                radius = size.maxDimension * 0.55f,
                center = Offset(size.width * 0.90f, size.height * 0.16f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(InstaColors.EmeraldMint.copy(alpha = 0.14f), Color.Transparent),
                    center = Offset(size.width * 0.12f, size.height * 0.92f),
                    radius = size.maxDimension * 0.38f
                ),
                radius = size.maxDimension * 0.38f,
                center = Offset(size.width * 0.12f, size.height * 0.92f)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 18.dp, vertical = 18.dp),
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
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = (-0.2).sp
                        )
                        Text(
                            text = badge,
                            color = InstaColors.VioletLightText,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.7.sp
                        )
                    }
                }
                if (trailing != null) {
                    trailing()
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(
                    text = title,
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = (-0.5).sp,
                    lineHeight = 29.sp
                )
                Text(
                    text = subtitle,
                    color = Color(0xFFD6D1EA),
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                )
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
        verticalAlignment = Alignment.Bottom
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = overline,
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold,
                color = InstaColors.ElectricViolet,
                letterSpacing = 0.9.sp
            )
            Text(
                text = title,
                fontSize = 17.sp,
                fontWeight = FontWeight.ExtraBold,
                color = InstaColors.Ink,
                letterSpacing = (-0.3).sp
            )
        }
        if (actionLabel != null && onAction != null) {
            Surface(
                shape = RoundedCornerShape(50),
                color = InstaColors.VioletSoft,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .clickable(onClick = onAction)
            ) {
                Text(
                    text = actionLabel,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = InstaColors.ElectricViolet,
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp)
                )
            }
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
        animationSpec = tween(180),
        label = "pill_bg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) InstaColors.ElectricViolet else InstaColors.Border,
        animationSpec = tween(180),
        label = "pill_border"
    )
    val txtColor by animateColorAsState(
        targetValue = if (selected) Color.White else InstaColors.Ink,
        animationSpec = tween(180),
        label = "pill_txt"
    )

    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(13.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(13.dp),
        color = bgColor,
        shadowElevation = if (selected) 4.dp else 0.dp,
        border = BorderStroke(width = 1.dp, color = borderColor),
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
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
    category.contains("IPR", ignoreCase = true) -> Icons.Rounded.VerifiedUser to Color(0xFF9333EA)
    category.contains("License", ignoreCase = true) -> Icons.Rounded.Badge to InstaColors.EmeraldMint
    category.contains("Account", ignoreCase = true) -> Icons.Rounded.Calculate to InstaColors.WarmAmber
    category.contains("Legal", ignoreCase = true) -> Icons.Rounded.Gavel to Color(0xFFE11D48)
    category.contains("Growth", ignoreCase = true) -> Icons.AutoMirrored.Rounded.TrendingUp to Color(0xFF0D9488)
    else -> Icons.Rounded.AccountBalance to InstaColors.ElectricViolet
}

