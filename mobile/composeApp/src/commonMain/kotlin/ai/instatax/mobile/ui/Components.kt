package ai.instatax.mobile.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import instataxmobile.composeapp.generated.resources.Res
import instataxmobile.composeapp.generated.resources.instatax_icon
import instataxmobile.composeapp.generated.resources.instatax_wordmark
import org.jetbrains.compose.resources.painterResource
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Official InstaTax.ai Brand Logo bundled from the frontend website.
 */
@Composable
fun InstaBrandLogo(
    onDarkBg: Boolean = true,
    iconSize: Dp = 24.dp,
    wordmarkHeight: Dp = 21.dp,
    modifier: Modifier = Modifier,
) {
    val brandTint = if (onDarkBg) ColorFilter.tint(Color.White) else null

    Row(
        modifier = modifier.padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Image(
            painter = painterResource(Res.drawable.instatax_icon),
            contentDescription = null,
            colorFilter = brandTint,
            contentScale = ContentScale.Fit,
            modifier = Modifier.size(iconSize)
        )
        Image(
            painter = painterResource(Res.drawable.instatax_wordmark),
            contentDescription = "InstaTax.ai",
            colorFilter = brandTint,
            contentScale = ContentScale.Fit,
            modifier = Modifier.height(wordmarkHeight)
        )
    }
}

/**
 * Clean Solid Purple Header (#673EE5) with zero animation/hologram images.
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
            .background(InstaColors.HeaderPurple)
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
                InstaBrandLogo(onDarkBg = true, iconSize = 22.dp, wordmarkHeight = 19.dp)
                if (trailing != null) {
                    trailing()
                } else if (badge.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color.White.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f))
                    ) {
                        Text(
                            text = badge,
                            color = Color.White,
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
                        color = Color(0xFFE7E0FF),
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
fun InstaPurpleSectionHeader(
    title: String,
    subtitle: String = "",
    onBack: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    bottomContent: (@Composable ColumnScope.() -> Unit)? = null,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(InstaColors.HeaderPurple, Color(0xFF5328C6))
                )
            )
            .statusBarsPadding()
            .padding(start = 18.dp, end = 18.dp, top = 14.dp, bottom = 18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                if (onBack != null) {
                    Surface(
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.18f),
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onBack)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = title,
                        color = Color.White,
                        fontSize = 21.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = (-0.3).sp
                    )
                    if (subtitle.isNotBlank()) {
                        Text(
                            text = subtitle,
                            color = Color(0xFFE7E0FF),
                            fontSize = 12.sp,
                            lineHeight = 16.sp
                        )
                    }
                }
            }
            if (trailing != null) {
                trailing()
            }
        }
        if (bottomContent != null) {
            bottomContent()
        }
    }
}

@Composable
fun InstaLightHeader(
    title: String,
    subtitle: String = "",
    trailing: (@Composable () -> Unit)? = null,
    bottomContent: (@Composable ColumnScope.() -> Unit)? = null,
) {
    InstaPurpleSectionHeader(
        title = title,
        subtitle = subtitle,
        trailing = trailing,
        bottomContent = bottomContent,
    )
}

@Composable
fun SectionHeader(
    overline: String = "",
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
                    color = InstaColors.SecondaryText,
                    letterSpacing = 0.6.sp
                )
            }
            Text(
                text = title,
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                color = InstaColors.PrimaryText,
                letterSpacing = (-0.2).sp
            )
        }
        if (actionLabel != null && onAction != null) {
            Text(
                text = actionLabel,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = InstaColors.HeaderPurple,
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
        targetValue = if (selected) InstaColors.HeaderPurple else InstaColors.White,
        animationSpec = tween(150),
        label = "pill_bg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) InstaColors.HeaderPurple else InstaColors.Border,
        animationSpec = tween(150),
        label = "pill_border"
    )
    val txtColor by animateColorAsState(
        targetValue = if (selected) Color.White else InstaColors.PrimaryText,
        animationSpec = tween(150),
        label = "pill_txt"
    )

    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(50),
        color = bgColor,
        border = BorderStroke(width = 1.dp, color = borderColor),
        shadowElevation = if (selected) 2.dp else 0.dp,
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

@Composable
fun StatusPill(status: String, modifier: Modifier = Modifier) {
    val (bg, fg) = when {
        status.equals("Completed", ignoreCase = true) || status.equals("Verified", ignoreCase = true) || status.equals("Approved", ignoreCase = true) ->
            InstaColors.MintSoft to Color(0xFF065F46)
        status.contains("Action", ignoreCase = true) || status.contains("Required", ignoreCase = true) || status.contains("PENDING", ignoreCase = true) ->
            InstaColors.AmberSoft to Color(0xFF92400E)
        status.contains("Reject", ignoreCase = true) ->
            InstaColors.ErrorSoft to InstaColors.Error
        else -> InstaColors.NavySoft to InstaColors.HeaderPurple
    }
    Surface(shape = RoundedCornerShape(50), color = bg, modifier = modifier) {
        Text(
            text = status.ifBlank { "In Progress" },
            color = fg,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun EmptyStateCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    ctaLabel: String? = null,
    onCta: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = InstaColors.White,
        shadowElevation = 2.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(InstaColors.NavySoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = InstaColors.HeaderPurple, modifier = Modifier.size(23.dp))
            }
            Text(title, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = InstaColors.PrimaryText, textAlign = TextAlign.Center)
            Text(subtitle, fontSize = 12.sp, color = InstaColors.SecondaryText, textAlign = TextAlign.Center, lineHeight = 17.sp)
            if (ctaLabel != null && onCta != null) {
                Button(
                    onClick = onCta,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = InstaColors.HeaderPurple),
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    Text(ctaLabel, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }
    }
}

fun categoryVisuals(category: String): Pair<ImageVector, Color> = when {
    category.contains("Start", ignoreCase = true) -> Icons.Rounded.RocketLaunch to InstaColors.HeaderPurple
    category.contains("Tax", ignoreCase = true) -> Icons.AutoMirrored.Rounded.ReceiptLong to InstaColors.HeaderPurple
    category.contains("IPR", ignoreCase = true) || category.contains("Protect", ignoreCase = true) -> Icons.Rounded.VerifiedUser to InstaColors.HeaderPurple
    category.contains("License", ignoreCase = true) || category.contains("Cert", ignoreCase = true) -> Icons.Rounded.WorkspacePremium to InstaColors.HeaderPurple
    category.contains("Account", ignoreCase = true) || category.contains("Manage", ignoreCase = true) -> Icons.Rounded.Groups to InstaColors.HeaderPurple
    category.contains("Legal", ignoreCase = true) -> Icons.Rounded.Gavel to InstaColors.HeaderPurple
    category.contains("Growth", ignoreCase = true) || category.contains("Grow", ignoreCase = true) -> Icons.AutoMirrored.Rounded.TrendingUp to InstaColors.HeaderPurple
    category.contains("Information", ignoreCase = true) -> Icons.Rounded.Computer to InstaColors.HeaderPurple
    else -> Icons.Rounded.AccountBalance to InstaColors.HeaderPurple
}

/**
 * Custom purple line-art icons drawn via Compose Canvas to match the exact 8 category tiles
 * in the reference screenshot (Rocket, Shield+Check, People+Gear, BarChart+Arrow,
 * TAX+Check Doc, Certificate+Seal, Building+Gear, Monitor+Gears).
 */
@Composable
fun HomeCategoryLineIcon(
    categoryId: String,
    tint: Color = InstaColors.IconLinePurple,
    modifier: Modifier = Modifier.size(36.dp),
) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val stroke = Stroke(
                width = (w * 0.048f).coerceAtLeast(2.4f),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
            val thinStroke = Stroke(
                width = (w * 0.038f).coerceAtLeast(1.9f),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )

            when (categoryId) {
                "start_business" -> drawRocketIcon(w, h, tint, stroke, thinStroke)
                "protect_business" -> drawShieldCheckIcon(w, h, tint, stroke, thinStroke)
                "manage_business" -> drawPeopleGearIcon(w, h, tint, stroke, thinStroke)
                "grow_business" -> drawGrowChartIcon(w, h, tint, stroke, thinStroke)
                "tax_compliance" -> drawTaxDocIcon(w, h, tint, stroke, thinStroke)
                "certification_licenses" -> drawCertificateIcon(w, h, tint, stroke, thinStroke)
                "restructure_planning" -> drawBuildingGearIcon(w, h, tint, stroke, thinStroke)
                "information_technology" -> drawMonitorGearIcon(w, h, tint, stroke, thinStroke)
                else -> drawShieldCheckIcon(w, h, tint, stroke, thinStroke)
            }
        }
        // Crisp "TAX" label overlay for the Tax Filing & Compliance document icon
        if (categoryId == "tax_compliance") {
            Text(
                text = "TAX",
                color = tint,
                fontSize = 6.5.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.2.sp,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 4.dp, end = 2.dp)
            )
        }
    }
}

private fun DrawScope.drawGearWheel(
    cx: Float,
    cy: Float,
    innerR: Float,
    outerR: Float,
    teeth: Int,
    color: Color,
    stroke: Stroke,
    halfBottomOnly: Boolean = false,
) {
    drawCircle(
        color = color,
        radius = innerR * 0.52f,
        center = Offset(cx, cy),
        style = stroke
    )
    if (halfBottomOnly) {
        drawArc(
            color = color,
            startAngle = 0f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(cx - outerR * 0.82f, cy - outerR * 0.82f),
            size = Size(outerR * 1.64f, outerR * 1.64f),
            style = stroke
        )
        for (i in 0..4) {
            val angle = (i * 45.0) * PI / 180.0
            val x1 = cx + (outerR * 0.82f * cos(angle)).toFloat()
            val y1 = cy + (outerR * 0.82f * sin(angle)).toFloat()
            val x2 = cx + (outerR * 1.06f * cos(angle)).toFloat()
            val y2 = cy + (outerR * 1.06f * sin(angle)).toFloat()
            drawLine(color, Offset(x1, y1), Offset(x2, y2), strokeWidth = stroke.width, cap = StrokeCap.Round)
        }
    } else {
        drawCircle(
            color = color,
            radius = outerR * 0.80f,
            center = Offset(cx, cy),
            style = stroke
        )
        for (i in 0 until teeth) {
            val angle = (i * (360.0 / teeth)) * PI / 180.0
            val x1 = cx + (outerR * 0.80f * cos(angle)).toFloat()
            val y1 = cy + (outerR * 0.80f * sin(angle)).toFloat()
            val x2 = cx + (outerR * 1.05f * cos(angle)).toFloat()
            val y2 = cy + (outerR * 1.05f * sin(angle)).toFloat()
            drawLine(color, Offset(x1, y1), Offset(x2, y2), strokeWidth = stroke.width, cap = StrokeCap.Round)
        }
    }
}

private fun DrawScope.drawRocketIcon(w: Float, h: Float, color: Color, stroke: Stroke, thin: Stroke) {
    // Diagonal rocket body pointing top-right
    val body = Path().apply {
        moveTo(w * 0.84f, h * 0.16f) // Nose tip
        cubicTo(w * 0.84f, h * 0.36f, w * 0.68f, h * 0.58f, w * 0.46f, h * 0.72f)
        lineTo(w * 0.28f, h * 0.54f)
        cubicTo(w * 0.42f, h * 0.32f, w * 0.64f, h * 0.16f, w * 0.84f, h * 0.16f)
        close()
    }
    drawPath(body, color, style = stroke)

    // Nose separator curve
    drawLine(color, Offset(w * 0.65f, h * 0.22f), Offset(w * 0.78f, h * 0.35f), strokeWidth = thin.width, cap = StrokeCap.Round)

    // Left & bottom fins
    val leftFin = Path().apply {
        moveTo(w * 0.33f, h * 0.46f)
        lineTo(w * 0.16f, h * 0.48f)
        lineTo(w * 0.28f, h * 0.56f)
    }
    drawPath(leftFin, color, style = stroke)

    val rightFin = Path().apply {
        moveTo(w * 0.54f, h * 0.67f)
        lineTo(w * 0.52f, h * 0.84f)
        lineTo(w * 0.44f, h * 0.72f)
    }
    drawPath(rightFin, color, style = stroke)

    // Inner upward arrow / window inside fuselage
    drawLine(color, Offset(w * 0.48f, h * 0.52f), Offset(w * 0.61f, h * 0.39f), strokeWidth = thin.width, cap = StrokeCap.Round)
    drawLine(color, Offset(w * 0.53f, h * 0.39f), Offset(w * 0.61f, h * 0.39f), strokeWidth = thin.width, cap = StrokeCap.Round)
    drawLine(color, Offset(w * 0.61f, h * 0.39f), Offset(w * 0.61f, h * 0.47f), strokeWidth = thin.width, cap = StrokeCap.Round)

    // Exhaust streaks
    drawLine(color, Offset(w * 0.27f, h * 0.66f), Offset(w * 0.15f, h * 0.78f), strokeWidth = thin.width, cap = StrokeCap.Round)
    drawLine(color, Offset(w * 0.35f, h * 0.73f), Offset(w * 0.22f, h * 0.86f), strokeWidth = thin.width, cap = StrokeCap.Round)

    // Small star sparkles
    drawCircle(color, radius = w * 0.025f, center = Offset(w * 0.24f, h * 0.24f))
    drawCircle(color, radius = w * 0.022f, center = Offset(w * 0.76f, h * 0.66f))
}

private fun DrawScope.drawShieldCheckIcon(w: Float, h: Float, color: Color, stroke: Stroke, thin: Stroke) {
    val outer = Path().apply {
        moveTo(w * 0.50f, h * 0.12f)
        lineTo(w * 0.80f, h * 0.23f)
        cubicTo(w * 0.80f, h * 0.56f, w * 0.68f, h * 0.76f, w * 0.50f, h * 0.88f)
        cubicTo(w * 0.32f, h * 0.76f, w * 0.20f, h * 0.56f, w * 0.20f, h * 0.23f)
        close()
    }
    drawPath(outer, color, style = stroke)

    val check = Path().apply {
        moveTo(w * 0.37f, h * 0.50f)
        lineTo(w * 0.47f, h * 0.60f)
        lineTo(w * 0.65f, h * 0.41f)
    }
    drawPath(check, color, style = Stroke(width = stroke.width * 1.1f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    // Subtle inner top crest accent
    drawLine(color, Offset(w * 0.36f, h * 0.27f), Offset(w * 0.50f, h * 0.22f), strokeWidth = thin.width, cap = StrokeCap.Round)
}

private fun DrawScope.drawPeopleGearIcon(w: Float, h: Float, color: Color, stroke: Stroke, thin: Stroke) {
    // Upper gear cog
    drawGearWheel(w * 0.50f, h * 0.29f, w * 0.09f, w * 0.16f, 8, color, thin)

    // Center person
    drawCircle(color, radius = w * 0.085f, center = Offset(w * 0.50f, h * 0.56f), style = stroke)
    drawArc(
        color = color,
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = false,
        topLeft = Offset(w * 0.34f, h * 0.67f),
        size = Size(w * 0.32f, h * 0.32f),
        style = stroke
    )

    // Left person
    drawCircle(color, radius = w * 0.068f, center = Offset(w * 0.26f, h * 0.60f), style = thin)
    drawArc(
        color = color,
        startAngle = 180f,
        sweepAngle = 150f,
        useCenter = false,
        topLeft = Offset(w * 0.13f, h * 0.70f),
        size = Size(w * 0.24f, h * 0.26f),
        style = thin
    )

    // Right person
    drawCircle(color, radius = w * 0.068f, center = Offset(w * 0.74f, h * 0.60f), style = thin)
    drawArc(
        color = color,
        startAngle = 210f,
        sweepAngle = 150f,
        useCenter = false,
        topLeft = Offset(w * 0.63f, h * 0.70f),
        size = Size(w * 0.24f, h * 0.26f),
        style = thin
    )
    drawLine(color, Offset(w * 0.13f, h * 0.84f), Offset(w * 0.87f, h * 0.84f), strokeWidth = thin.width, cap = StrokeCap.Round)
}

private fun DrawScope.drawGrowChartIcon(w: Float, h: Float, color: Color, stroke: Stroke, thin: Stroke) {
    // Baseline
    drawLine(color, Offset(w * 0.14f, h * 0.84f), Offset(w * 0.86f, h * 0.84f), strokeWidth = stroke.width, cap = StrokeCap.Round)

    // 3 Rising Bars
    drawRoundRect(color, topLeft = Offset(w * 0.20f, h * 0.60f), size = Size(w * 0.14f, h * 0.24f), cornerRadius = CornerRadius(3f, 3f), style = thin)
    drawRoundRect(color, topLeft = Offset(w * 0.43f, h * 0.47f), size = Size(w * 0.14f, h * 0.37f), cornerRadius = CornerRadius(3f, 3f), style = thin)
    drawRoundRect(color, topLeft = Offset(w * 0.66f, h * 0.33f), size = Size(w * 0.14f, h * 0.51f), cornerRadius = CornerRadius(3f, 3f), style = thin)

    // Rising Curve Arrow
    val curve = Path().apply {
        moveTo(w * 0.18f, h * 0.48f)
        quadraticBezierTo(w * 0.48f, h * 0.38f, w * 0.78f, h * 0.16f)
    }
    drawPath(curve, color, style = stroke)
    drawLine(color, Offset(w * 0.65f, h * 0.16f), Offset(w * 0.79f, h * 0.16f), strokeWidth = stroke.width, cap = StrokeCap.Round)
    drawLine(color, Offset(w * 0.79f, h * 0.16f), Offset(w * 0.78f, h * 0.30f), strokeWidth = stroke.width, cap = StrokeCap.Round)
}

private fun DrawScope.drawTaxDocIcon(w: Float, h: Float, color: Color, stroke: Stroke, thin: Stroke) {
    // Document with folded right corner
    val doc = Path().apply {
        moveTo(w * 0.26f, h * 0.14f)
        lineTo(w * 0.66f, h * 0.14f)
        lineTo(w * 0.82f, h * 0.30f)
        lineTo(w * 0.82f, h * 0.84f)
        lineTo(w * 0.34f, h * 0.84f)
        moveTo(w * 0.26f, h * 0.56f)
        lineTo(w * 0.26f, h * 0.14f)
    }
    drawPath(doc, color, style = stroke)

    // Folded corner flap
    val flap = Path().apply {
        moveTo(w * 0.66f, h * 0.14f)
        lineTo(w * 0.66f, h * 0.30f)
        lineTo(w * 0.82f, h * 0.30f)
    }
    drawPath(flap, color, style = thin)

    // Content lines
    drawLine(color, Offset(w * 0.36f, h * 0.44f), Offset(w * 0.72f, h * 0.44f), strokeWidth = thin.width, cap = StrokeCap.Round)
    drawLine(color, Offset(w * 0.36f, h * 0.55f), Offset(w * 0.72f, h * 0.55f), strokeWidth = thin.width, cap = StrokeCap.Round)
    drawLine(color, Offset(w * 0.46f, h * 0.66f), Offset(w * 0.72f, h * 0.66f), strokeWidth = thin.width, cap = StrokeCap.Round)
    drawLine(color, Offset(w * 0.46f, h * 0.75f), Offset(w * 0.66f, h * 0.75f), strokeWidth = thin.width, cap = StrokeCap.Round)

    // Bottom-left Checkmark Circle Badge
    drawCircle(color, radius = w * 0.15f, center = Offset(w * 0.27f, h * 0.72f), style = stroke)
    val chk = Path().apply {
        moveTo(w * 0.21f, h * 0.72f)
        lineTo(w * 0.26f, h * 0.77f)
        lineTo(w * 0.34f, h * 0.67f)
    }
    drawPath(chk, color, style = thin)
}

private fun DrawScope.drawCertificateIcon(w: Float, h: Float, color: Color, stroke: Stroke, thin: Stroke) {
    // Certificate page outline
    val doc = Path().apply {
        moveTo(w * 0.20f, h * 0.14f)
        lineTo(w * 0.60f, h * 0.14f)
        lineTo(w * 0.74f, h * 0.28f)
        lineTo(w * 0.74f, h * 0.45f)
        moveTo(w * 0.56f, h * 0.84f)
        lineTo(w * 0.20f, h * 0.84f)
        lineTo(w * 0.20f, h * 0.14f)
    }
    drawPath(doc, color, style = stroke)

    val flap = Path().apply {
        moveTo(w * 0.60f, h * 0.14f)
        lineTo(w * 0.60f, h * 0.28f)
        lineTo(w * 0.74f, h * 0.28f)
    }
    drawPath(flap, color, style = thin)

    // Text lines
    drawLine(color, Offset(w * 0.30f, h * 0.32f), Offset(w * 0.52f, h * 0.32f), strokeWidth = thin.width, cap = StrokeCap.Round)
    drawLine(color, Offset(w * 0.30f, h * 0.44f), Offset(w * 0.60f, h * 0.44f), strokeWidth = thin.width, cap = StrokeCap.Round)
    drawLine(color, Offset(w * 0.30f, h * 0.56f), Offset(w * 0.52f, h * 0.56f), strokeWidth = thin.width, cap = StrokeCap.Round)
    drawLine(color, Offset(w * 0.30f, h * 0.68f), Offset(w * 0.48f, h * 0.68f), strokeWidth = thin.width, cap = StrokeCap.Round)

    // Ribbon medallion on bottom-right
    drawCircle(color, radius = w * 0.13f, center = Offset(w * 0.72f, h * 0.61f), style = stroke)
    drawCircle(color, radius = w * 0.06f, center = Offset(w * 0.72f, h * 0.61f), style = thin)
    val ribbons = Path().apply {
        moveTo(w * 0.66f, h * 0.73f)
        lineTo(w * 0.64f, h * 0.88f)
        lineTo(w * 0.72f, h * 0.82f)
        lineTo(w * 0.80f, h * 0.88f)
        lineTo(w * 0.78f, h * 0.73f)
    }
    drawPath(ribbons, color, style = thin)
}

private fun DrawScope.drawBuildingGearIcon(w: Float, h: Float, color: Color, stroke: Stroke, thin: Stroke) {
    // Left tall office tower
    drawRect(color, topLeft = Offset(w * 0.22f, h * 0.18f), size = Size(w * 0.24f, h * 0.38f), style = stroke)
    drawLine(color, Offset(w * 0.29f, h * 0.27f), Offset(w * 0.39f, h * 0.27f), strokeWidth = thin.width, cap = StrokeCap.Round)
    drawLine(color, Offset(w * 0.29f, h * 0.36f), Offset(w * 0.39f, h * 0.36f), strokeWidth = thin.width, cap = StrokeCap.Round)
    drawLine(color, Offset(w * 0.29f, h * 0.45f), Offset(w * 0.39f, h * 0.45f), strokeWidth = thin.width, cap = StrokeCap.Round)

    // Middle building + right tower antenna
    drawRect(color, topLeft = Offset(w * 0.46f, h * 0.28f), size = Size(w * 0.22f, h * 0.28f), style = stroke)
    drawCircle(color, radius = w * 0.025f, center = Offset(w * 0.57f, h * 0.37f))
    drawCircle(color, radius = w * 0.025f, center = Offset(w * 0.57f, h * 0.46f))
    drawLine(color, Offset(w * 0.76f, h * 0.20f), Offset(w * 0.76f, h * 0.56f), strokeWidth = thin.width, cap = StrokeCap.Round)
    drawCircle(color, radius = w * 0.03f, center = Offset(w * 0.76f, h * 0.18f), style = thin)

    // Horizontal divider & bottom half gear
    drawLine(color, Offset(w * 0.16f, h * 0.56f), Offset(w * 0.84f, h * 0.56f), strokeWidth = stroke.width, cap = StrokeCap.Round)
    drawGearWheel(w * 0.50f, h * 0.58f, w * 0.13f, w * 0.25f, 8, color, thin, halfBottomOnly = true)
}

private fun DrawScope.drawMonitorGearIcon(w: Float, h: Float, color: Color, stroke: Stroke, thin: Stroke) {
    // Computer Monitor Frame
    drawRoundRect(
        color = color,
        topLeft = Offset(w * 0.15f, h * 0.18f),
        size = Size(w * 0.70f, h * 0.50f),
        cornerRadius = CornerRadius(w * 0.06f, w * 0.06f),
        style = stroke
    )
    // Lower bezel line
    drawLine(color, Offset(w * 0.16f, h * 0.58f), Offset(w * 0.84f, h * 0.58f), strokeWidth = thin.width)

    // Stand & base
    drawLine(color, Offset(w * 0.42f, h * 0.68f), Offset(w * 0.39f, h * 0.82f), strokeWidth = thin.width, cap = StrokeCap.Round)
    drawLine(color, Offset(w * 0.58f, h * 0.68f), Offset(w * 0.61f, h * 0.82f), strokeWidth = thin.width, cap = StrokeCap.Round)
    drawLine(color, Offset(w * 0.30f, h * 0.82f), Offset(w * 0.70f, h * 0.82f), strokeWidth = stroke.width, cap = StrokeCap.Round)

    // Two interlocking gears on monitor screen
    drawGearWheel(w * 0.36f, h * 0.34f, w * 0.06f, w * 0.105f, 6, color, thin)
    drawGearWheel(w * 0.58f, h * 0.42f, w * 0.075f, w * 0.125f, 8, color, thin)
}
