package ai.instatax.mobile.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import instataxmobile.composeapp.generated.resources.Res
import instataxmobile.composeapp.generated.resources.hero_tax_hologram
import instataxmobile.composeapp.generated.resources.instatax_icon
import instataxmobile.composeapp.generated.resources.instatax_wordmark
import org.jetbrains.compose.resources.painterResource

/**
 * Official InstaTax.ai Brand Logo bundled straight from https://insta-tax.vercel.app/.
 */
@Composable
fun InstaBrandLogo(
    onDarkBg: Boolean = true,
    iconSize: Dp = 24.dp,
    wordmarkHeight: Dp = 21.dp,
    modifier: Modifier = Modifier,
) {
    var spinCount by remember { mutableStateOf(0) }
    val rotation by animateFloatAsState(
        targetValue = spinCount * 360f,
        animationSpec = tween(durationMillis = 620, easing = FastOutSlowInEasing),
        label = "brand_spin"
    )
    val brandTint = if (onDarkBg) ColorFilter.tint(Color.White) else null

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable { spinCount += 1 }
            .padding(vertical = 2.dp, horizontal = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Image(
            painter = painterResource(Res.drawable.instatax_icon),
            contentDescription = null,
            colorFilter = brandTint,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .size(iconSize)
                .graphicsLayer { rotationY = rotation }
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
 * Hero Header backed by the exact original website background image (`hero_tax_hologram.jpg`)
 * with high-contrast #171525 -> #0D0A1B Midnight Navy gradient overlay matching the website hero.
 */
@Composable
fun InstaPageHeader(
    badge: String,
    title: String,
    subtitle: String,
    useHeroBg: Boolean = true,
    trailing: (@Composable () -> Unit)? = null,
    bottomContent: (@Composable ColumnScope.() -> Unit)? = null,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp))
            .background(InstaColors.PrimaryNavy)
    ) {
        if (useHeroBg) {
            Image(
                painter = painterResource(Res.drawable.hero_tax_hologram),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alignment = Alignment.Center,
                modifier = Modifier.matchParentSize()
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                InstaColors.DeepNavy.copy(alpha = 0.88f),
                                InstaColors.PrimaryNavy.copy(alpha = 0.74f),
                                InstaColors.DeepNavy.copy(alpha = 0.92f),
                            )
                        )
                    )
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = InstaSpacing.md, vertical = 14.dp),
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
                } else {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = Color.White.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f))
                    ) {
                        Text(
                            text = badge,
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.4.sp,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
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
                        color = Color(0xFFD6E2F5),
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
fun InstaLightHeader(
    title: String,
    subtitle: String = "",
    trailing: (@Composable () -> Unit)? = null,
    bottomContent: (@Composable ColumnScope.() -> Unit)? = null,
) {
    Surface(
        color = InstaColors.White,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = InstaSpacing.md, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = title,
                            color = InstaColors.PrimaryText,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = (-0.3).sp
                        )
                        if (subtitle.isNotBlank()) {
                            Text(
                                text = subtitle,
                                color = InstaColors.SecondaryText,
                                fontSize = 12.sp,
                                lineHeight = 16.sp
                            )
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
            HorizontalDivider(thickness = 1.dp, color = InstaColors.Border)
        }
    }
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
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = InstaColors.PrimaryText,
                letterSpacing = (-0.2).sp
            )
        }
        if (actionLabel != null && onAction != null) {
            Text(
                text = actionLabel,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = InstaColors.SecondaryBlue,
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
        targetValue = if (selected) InstaColors.AccentOrange else InstaColors.White,
        animationSpec = tween(150),
        label = "pill_bg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) InstaColors.AccentOrange else InstaColors.Border,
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
        status.contains("Action", ignoreCase = true) || status.contains("Required", ignoreCase = true) ->
            InstaColors.AmberSoft to Color(0xFF92400E)
        status.contains("Reject", ignoreCase = true) ->
            InstaColors.ErrorSoft to InstaColors.Error
        else -> InstaColors.BlueSoft to InstaColors.PrimaryNavy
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
        shape = RoundedCornerShape(12.dp),
        color = InstaColors.White,
        border = BorderStroke(1.dp, InstaColors.Border),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(InstaColors.NavySoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = InstaColors.PrimaryNavy, modifier = Modifier.size(22.dp))
            }
            Text(title, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = InstaColors.PrimaryText, textAlign = TextAlign.Center)
            Text(subtitle, fontSize = 12.sp, color = InstaColors.SecondaryText, textAlign = TextAlign.Center, lineHeight = 17.sp)
            if (ctaLabel != null && onCta != null) {
                Button(
                    onClick = onCta,
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = InstaColors.AccentOrange),
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    Text(ctaLabel, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }
    }
}

fun categoryVisuals(category: String): Pair<ImageVector, Color> = when {
    category.contains("Start", ignoreCase = true) -> Icons.Rounded.DomainAdd to InstaColors.PrimaryNavy
    category.contains("Tax", ignoreCase = true) -> Icons.AutoMirrored.Rounded.ReceiptLong to InstaColors.SecondaryBlue
    category.contains("IPR", ignoreCase = true) -> Icons.Rounded.VerifiedUser to InstaColors.AccentOrange
    category.contains("License", ignoreCase = true) -> Icons.Rounded.Badge to InstaColors.Success
    category.contains("Account", ignoreCase = true) -> Icons.Rounded.Calculate to InstaColors.SecondaryBlue
    category.contains("Legal", ignoreCase = true) -> Icons.Rounded.Gavel to InstaColors.PrimaryNavy
    category.contains("Growth", ignoreCase = true) -> Icons.AutoMirrored.Rounded.TrendingUp to InstaColors.Success
    else -> Icons.Rounded.AccountBalance to InstaColors.PrimaryNavy
}
