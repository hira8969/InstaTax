package ai.instatax.mobile.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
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

@Composable
fun InstaTaxBrandPill(
    live: Boolean,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(Color.White.copy(alpha = 0.09f))
            .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(if (live) InstaColors.EmeraldMint else InstaColors.WarmAmber)
        )
        Text(
            text = if (live) "API Live" else "Quick Mode",
            color = Color.White,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

/**
 * Shared dark indigo header band for consistent visual identity across all tabs.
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
            .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(InstaColors.DeepNight, InstaColors.HeroMid, InstaColors.HeroGlow),
                    start = Offset(0f, 0f),
                    end = Offset(900f, 700f),
                )
            )
    ) {
        // Subtle glow accent circle in corner
        Canvas(modifier = Modifier.matchParentSize()) {
            drawCircle(
                color = InstaColors.ElectricViolet.copy(alpha = 0.20f),
                radius = size.maxDimension * 0.42f,
                center = Offset(size.width * 0.92f, size.height * 0.15f)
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
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(InstaColors.ElectricViolet),
                        contentAlignment = Alignment.Center
                    ) {
                        InstaTaxChevronMark(size = 20.dp, tint = Color.White)
                    }
                    Column {
                        Text(
                            text = "InstaTax.ai",
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = badge,
                            color = InstaColors.VioletLightText,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.6.sp
                        )
                    }
                }
                if (trailing != null) {
                    trailing()
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = title,
                    color = Color.White,
                    fontSize = 23.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = (-0.4).sp,
                )
                Text(
                    text = subtitle,
                    color = Color(0xFFD6D1EA),
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                )
            }

            if (bottomContent != null) {
                bottomContent()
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
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = if (selected) InstaColors.ElectricViolet else Color.White,
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) InstaColors.ElectricViolet else InstaColors.Border
        ),
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) Color.White else InstaColors.Ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

fun categoryVisuals(category: String): Pair<ImageVector, Color> = when {
    category.contains("Start", ignoreCase = true) -> Icons.Rounded.DomainAdd to InstaColors.ElectricViolet
    category.contains("Tax", ignoreCase = true) -> Icons.Rounded.ReceiptLong to InstaColors.SkyBlue
    category.contains("IPR", ignoreCase = true) -> Icons.Rounded.VerifiedUser to Color(0xFF9333EA)
    category.contains("License", ignoreCase = true) -> Icons.Rounded.Badge to InstaColors.EmeraldMint
    category.contains("Account", ignoreCase = true) -> Icons.Rounded.Calculate to InstaColors.WarmAmber
    category.contains("Legal", ignoreCase = true) -> Icons.Rounded.Gavel to Color(0xFFE11D48)
    category.contains("Growth", ignoreCase = true) -> Icons.Rounded.TrendingUp to Color(0xFF0D9488)
    else -> Icons.Rounded.AccountBalance to InstaColors.ElectricViolet
}

