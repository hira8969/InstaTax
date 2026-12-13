package ai.instatax.mobile.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ai.instatax.mobile.data.ApplicationItem
import ai.instatax.mobile.data.DefaultServices
import ai.instatax.mobile.data.ServiceItem
import ai.instatax.mobile.data.UserProfile
import ai.instatax.mobile.ui.*

private data class HomeTileItem(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val accent: Color,
    val softBg: Color,
)

@Composable
fun HomeScreen(
    user: UserProfile?,
    services: List<ServiceItem>,
    recentApplications: List<ApplicationItem>,
    onOpenService: (ServiceItem) -> Unit,
    onOpenQuickQuote: (String, String) -> Unit,
    onNavigateTab: (Int) -> Unit,
    onBrowseCategory: (String) -> Unit,
    onTrackApplication: (String) -> Unit,
    onOpenSupportSection: (Int) -> Unit,
) {
    val activeApp = recentApplications.firstOrNull()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(InstaColors.Background),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Official Website Hero Backdrop + Scrim Header + Search Trigger
        item {
            InstaPageHeader(
                badge = if (user != null) user.clientId.ifBlank { "CLIENT PORTAL" } else "INDIA'S COMPLIANCE DESK",
                title = if (user != null) "Namaste, ${user.name.substringBefore(' ')}" else "Business, Tax & Legal Hub",
                subtitle = "Company incorporation, GST returns, ITR filings & trademark protection managed cleanly online.",
                useHeroBg = true,
                trailing = {
                    val avatarBmp = remember(user?.avatarUrl) {
                        user?.avatarUrl?.let { decodeAvatarImageBitmap(it) }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        IconButton(
                            onClick = { onOpenSupportSection(2) },
                            colors = IconButtonDefaults.iconButtonColors(containerColor = Color.White.copy(alpha = 0.14f)),
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(Icons.Rounded.NotificationsNone, contentDescription = "Notifications", tint = Color.White, modifier = Modifier.size(19.dp))
                        }
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(InstaColors.AccentOrange)
                                .clickable { onNavigateTab(4) },
                            contentAlignment = Alignment.Center
                        ) {
                            if (avatarBmp != null) {
                                Image(
                                    bitmap = avatarBmp,
                                    contentDescription = user?.name ?: "Profile",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else if (user != null) {
                                Text(
                                    text = user.name.take(1).uppercase().ifBlank { "I" },
                                    color = Color.White,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            } else {
                                Icon(Icons.Rounded.Person, contentDescription = "Sign In", tint = Color.White, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                },
                bottomContent = {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = InstaColors.White,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onNavigateTab(1) }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.Search, contentDescription = null, tint = InstaColors.PrimaryNavy, modifier = Modifier.size(18.dp))
                            Text(
                                text = "Search GST, Pvt Ltd, ITR, Trademark...",
                                fontSize = 13.sp,
                                color = InstaColors.SecondaryText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            )
        }

        // 2. Statutory Announcement Strip
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = InstaSpacing.md)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { onOpenSupportSection(1) },
                shape = RoundedCornerShape(10.dp),
                color = InstaColors.OrangeSoft,
                border = BorderStroke(1.dp, InstaColors.AccentOrange.copy(alpha = 0.35f)),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Rounded.Campaign, contentDescription = null, tint = InstaColors.AccentOrange, modifier = Modifier.size(19.dp))
                    Text(
                        text = "Compliance Notice: GSTR-3B due 20th & TDS Deposit due 7th. View statutory calendar.",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = InstaColors.PrimaryText,
                        lineHeight = 15.sp,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 3. Active Application Summary Card
        item {
            Column(modifier = Modifier.padding(horizontal = InstaSpacing.md), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionHeader(
                    overline = "TRACKING OVERVIEW",
                    title = "Active Application",
                    actionLabel = "All Applications",
                    onAction = { onNavigateTab(2) }
                )
                if (activeApp != null) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = InstaColors.White,
                        border = BorderStroke(1.dp, InstaColors.Border),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onTrackApplication(activeApp.referenceId) }
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = activeApp.referenceId,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = InstaColors.SecondaryBlue
                                )
                                StatusPill(activeApp.status)
                            }
                            Text(
                                text = activeApp.serviceTitle,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = InstaColors.PrimaryText
                            )
                            val done = activeApp.milestones.count { it.status.equals("completed", ignoreCase = true) }
                            val total = activeApp.milestones.size.coerceAtLeast(1)
                            LinearProgressIndicator(
                                progress = { (done.toFloat() / total.toFloat()).coerceIn(0.1f, 1f) },
                                color = InstaColors.Success,
                                trackColor = InstaColors.SurfaceMuted,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(50))
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("$done of $total Stages Complete", fontSize = 11.sp, color = InstaColors.SecondaryText)
                                Text("Due: ${activeApp.nextComplianceDue}", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = InstaColors.PrimaryNavy)
                            }
                        }
                    }
                } else {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = InstaColors.White,
                        border = BorderStroke(1.dp, InstaColors.Border),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onNavigateTab(2) }
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text("Track Existing Application", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = InstaColors.PrimaryText)
                                Text("Check live filing stages or upload pending KYC documents.", fontSize = 11.sp, color = InstaColors.SecondaryText)
                            }
                            Surface(shape = RoundedCornerShape(8.dp), color = InstaColors.PrimaryNavy) {
                                Text(
                                    "Track",
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 4. Primary Service Categories Grid (Business, GST, ITR, Legal)
        item {
            Column(modifier = Modifier.padding(horizontal = InstaSpacing.md), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionHeader(
                    overline = "CORE CATEGORIES",
                    title = "Business, Tax & Legal",
                    actionLabel = "All (${services.size})",
                    onAction = { onNavigateTab(1) }
                )
                val categoryTiles = listOf(
                    HomeTileItem("Business Registration", "Pvt Ltd, LLP, OPC & NGO", Icons.Rounded.DomainAdd, InstaColors.PrimaryNavy, InstaColors.NavySoft) to "Start Business",
                    HomeTileItem("GST & Income Tax", "GSTIN, GSTR & ITR Returns", Icons.AutoMirrored.Rounded.ReceiptLong, InstaColors.SecondaryBlue, InstaColors.BlueSoft) to "Tax & Compliance",
                    HomeTileItem("Trademark & IP", "Brand Name & Copyright", Icons.Rounded.VerifiedUser, InstaColors.AccentOrange, InstaColors.OrangeSoft) to "IPR & Trademark",
                    HomeTileItem("Legal & Licenses", "Agreements, MSME & FSSAI", Icons.Rounded.Gavel, InstaColors.Success, InstaColors.MintSoft) to "Legal & Agreements",
                )
                categoryTiles.chunked(2).forEach { pair ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        pair.forEach { (tile, categoryFilter) ->
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onBrowseCategory(categoryFilter) },
                                shape = RoundedCornerShape(12.dp),
                                color = InstaColors.White,
                                border = BorderStroke(1.dp, InstaColors.Border),
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(tile.softBg),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(tile.icon, contentDescription = null, tint = tile.accent, modifier = Modifier.size(19.dp))
                                    }
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(tile.title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = InstaColors.PrimaryText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(tile.subtitle, fontSize = 11.sp, color = InstaColors.SecondaryText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 5. Popular Services Horizontal Strip (Real Catalog Data)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionHeader(
                    overline = "MOST REQUESTED",
                    title = "Popular Services",
                    actionLabel = "View Directory",
                    onAction = { onNavigateTab(1) },
                    modifier = Modifier.padding(horizontal = InstaSpacing.md)
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = InstaSpacing.md),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(services.take(8), key = { it.slug }) { svc ->
                        val (catIcon, catColor) = categoryVisuals(svc.category)
                        Surface(
                            modifier = Modifier
                                .width(228.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onOpenService(svc) },
                            shape = RoundedCornerShape(12.dp),
                            color = InstaColors.White,
                            border = BorderStroke(1.dp, InstaColors.Border),
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(catColor.copy(alpha = 0.12f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(catIcon, contentDescription = null, tint = catColor, modifier = Modifier.size(17.dp))
                                    }
                                    Text(
                                        text = svc.timelineDisplay.ifBlank { "5–10 Days" },
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = InstaColors.Success
                                    )
                                }
                                Text(
                                    text = svc.shortTitle.ifBlank { svc.title },
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = InstaColors.PrimaryText,
                                    maxLines = 2,
                                    minLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = svc.shortDescription,
                                    fontSize = 11.sp,
                                    color = InstaColors.SecondaryText,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    lineHeight = 15.sp
                                )
                                HorizontalDivider(color = InstaColors.Border)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = svc.startingFeeDisplay.ifBlank { "Verified Scope" },
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = InstaColors.PrimaryNavy
                                    )
                                    Text(
                                        text = "Inspect",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = InstaColors.SecondaryBlue
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 6. Expert Consultation & Support Shortcuts
        item {
            Column(modifier = Modifier.padding(horizontal = InstaSpacing.md), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionHeader(overline = "ADVISORY & TOOLS", title = "Consultation & Utilities")
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = InstaColors.White,
                    border = BorderStroke(1.dp, InstaColors.Border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        DashboardUtilityRow(
                            icon = Icons.Rounded.HeadsetMic,
                            title = "Book CA / CS Consultation",
                            subtitle = "Schedule 1-on-1 business, tax or legal advisory call",
                            ctaText = "Book",
                            ctaColor = InstaColors.AccentOrange
                        ) { onOpenQuickQuote("private-limited-company", "Expert Compliance Consultation") }
                        HorizontalDivider(color = InstaColors.Border)
                        DashboardUtilityRow(
                            icon = Icons.Rounded.Calculate,
                            title = "GST, Income Tax, TDS & Stamp Calculators",
                            subtitle = "Verify liability and statutory due dates before filing",
                            ctaText = "Open",
                            ctaColor = InstaColors.SecondaryBlue
                        ) { onOpenSupportSection(1) }
                        HorizontalDivider(color = InstaColors.Border)
                        DashboardUtilityRow(
                            icon = Icons.AutoMirrored.Rounded.HelpOutline,
                            title = "Customer Support & Searchable FAQs",
                            subtitle = "Mon–Sat, 10 AM – 6 PM · 9090607089 · contact@instatax.ai",
                            ctaText = "Support",
                            ctaColor = InstaColors.PrimaryNavy
                        ) { onNavigateTab(3) }
                    }
                }
            }
        }
    }
}

@Composable
private fun DashboardUtilityRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    ctaText: String,
    ctaColor: Color,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(InstaColors.NavySoft),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = InstaColors.PrimaryNavy, modifier = Modifier.size(18.dp))
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = InstaColors.PrimaryText)
            Text(subtitle, fontSize = 11.sp, color = InstaColors.SecondaryText, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Surface(shape = RoundedCornerShape(6.dp), color = ctaColor) {
            Text(
                text = ctaText,
                color = Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
            )
        }
    }
}
