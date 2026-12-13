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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ai.instatax.mobile.data.ApplicationItem
import ai.instatax.mobile.data.ServiceItem
import ai.instatax.mobile.data.UserProfile
import ai.instatax.mobile.ui.*

private data class HomeQuickTile(
    val label: String,
    val icon: ImageVector,
    val onClick: () -> Unit,
)

private data class HomeCatTile(
    val title: String,
    val subtitle: String,
    val categoryFilter: String,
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
    val itrService = remember(services) {
        services.firstOrNull { it.slug.contains("income-tax", ignoreCase = true) || it.shortTitle.contains("ITR", ignoreCase = true) }
            ?: services.firstOrNull()
    }

    val quickActions = listOf(
        HomeQuickTile("Apply\nService", Icons.Rounded.PostAdd) { onNavigateTab(1) },
        HomeQuickTile("Book\nConsult", Icons.Rounded.HeadsetMic) { onOpenQuickQuote("private-limited-company", "Expert Consultation") },
        HomeQuickTile("Track\nApplication", Icons.Rounded.TrackChanges) { onNavigateTab(2) },
        HomeQuickTile("Upload\nDocument", Icons.Rounded.UploadFile) {
            onTrackApplication(activeApp?.referenceId ?: "ITX-2026-8492")
        },
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(InstaColors.Background)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
        // 1. Clean Midnight Navy Hero Header + 4-Tile Quick Action Dock
        item {
            InstaPageHeader(
                badge = if (user != null) user.clientId.ifBlank { "VERIFIED" } else "CLIENT DESK",
                title = if (user != null) "Hello, ${user.name.substringBefore(' ')}" else "Hello, Founder",
                subtitle = "Manage your business, tax & compliance at one place.",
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
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        quickActions.forEach { action ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = InstaColors.White,
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable(onClick = action.onClick)
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(InstaColors.NavySoft),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(action.icon, contentDescription = null, tint = InstaColors.AccentOrange, modifier = Modifier.size(18.dp))
                                    }
                                    Text(
                                        text = action.label,
                                        fontSize = 10.sp,
                                        lineHeight = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = InstaColors.PrimaryText,
                                        textAlign = TextAlign.Center,
                                        maxLines = 2
                                    )
                                }
                            }
                        }
                    }
                }
            )
        }

        // 2. Simple Spotlight Filing Banner Card
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = InstaSpacing.md)
                    .clip(RoundedCornerShape(16.dp))
                    .clickable {
                        if (itrService != null) onOpenService(itrService) else onNavigateTab(1)
                    },
                shape = RoundedCornerShape(16.dp),
                color = InstaColors.NavySoft,
                border = BorderStroke(1.dp, InstaColors.AccentOrange.copy(alpha = 0.22f))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "File Your ITR & GST On Time",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = InstaColors.PrimaryText
                        )
                        Text(
                            text = "Avoid late fees with CA-assisted tax return & GST compliance.",
                            fontSize = 11.sp,
                            lineHeight = 15.sp,
                            color = InstaColors.SecondaryText
                        )
                        Spacer(Modifier.height(4.dp))
                        Button(
                            onClick = {
                                if (itrService != null) onOpenService(itrService) else onNavigateTab(1)
                            },
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(containerColor = InstaColors.AccentOrange),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
                            modifier = Modifier.height(34.dp)
                        ) {
                            Text("File Now", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(InstaColors.White),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ReceiptLong, contentDescription = null, tint = InstaColors.AccentOrange, modifier = Modifier.size(30.dp))
                    }
                }
            }
        }

        // 3. Popular Services (Clean Compact Tiles)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(
                    title = "Popular Services",
                    actionLabel = "View All",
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
                                .width(164.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onOpenService(svc) },
                            shape = RoundedCornerShape(14.dp),
                            color = InstaColors.White,
                            border = BorderStroke(1.dp, InstaColors.Border),
                        ) {
                            val iconTint = if (catColor == InstaColors.PrimaryNavy) InstaColors.AccentOrange else catColor
                            Column(
                                modifier = Modifier.padding(14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(iconTint.copy(alpha = 0.12f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(catIcon, contentDescription = null, tint = iconTint, modifier = Modifier.size(21.dp))
                                }
                                Text(
                                    text = svc.shortTitle.ifBlank { svc.title },
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = InstaColors.PrimaryText,
                                    textAlign = TextAlign.Center,
                                    maxLines = 2,
                                    minLines = 2,
                                    lineHeight = 15.sp,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = svc.timelineDisplay.ifBlank { "5–10 Days" },
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = InstaColors.AccentOrange,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }

        // 4. Core Business Categories (Simple 2x2 Grid)
        item {
            Column(
                modifier = Modifier.padding(horizontal = InstaSpacing.md),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SectionHeader(
                    title = "Browse Categories",
                    actionLabel = "${services.size} Total",
                    onAction = { onNavigateTab(1) }
                )
                val categoryTiles = listOf(
                    HomeCatTile("Business Setup", "Pvt Ltd & LLP", "Start Business", Icons.Rounded.DomainAdd, InstaColors.AccentOrange, InstaColors.NavySoft),
                    HomeCatTile("GST & Tax", "GSTIN & ITR", "Tax & Compliance", Icons.AutoMirrored.Rounded.ReceiptLong, InstaColors.SecondaryBlue, InstaColors.BlueSoft),
                    HomeCatTile("Trademark", "Brand & IP", "IPR & Trademark", Icons.Rounded.VerifiedUser, InstaColors.AccentOrange, InstaColors.OrangeSoft),
                    HomeCatTile("Legal & Docs", "MSME & FSSAI", "Legal & Agreements", Icons.Rounded.Gavel, InstaColors.Success, InstaColors.MintSoft),
                )
                categoryTiles.chunked(2).forEach { pair ->
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        pair.forEach { tile ->
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onBrowseCategory(tile.categoryFilter) },
                                shape = RoundedCornerShape(14.dp),
                                color = InstaColors.White,
                                border = BorderStroke(1.dp, InstaColors.Border),
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(tile.softBg),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(tile.icon, contentDescription = null, tint = tile.accent, modifier = Modifier.size(18.dp))
                                    }
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                        Text(tile.title, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = InstaColors.PrimaryText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(tile.subtitle, fontSize = 10.sp, color = InstaColors.SecondaryText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 5. Compact Active Application Pill (only when client has an active filing)
        if (activeApp != null) {
            item {
                Surface(
                    modifier = Modifier
                        .padding(horizontal = InstaSpacing.md)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onTrackApplication(activeApp.referenceId) },
                    shape = RoundedCornerShape(14.dp),
                    color = InstaColors.White,
                    border = BorderStroke(1.dp, InstaColors.Border),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(activeApp.referenceId, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = InstaColors.AccentOrange)
                            Text(activeApp.serviceTitle, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = InstaColors.PrimaryText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        StatusPill(activeApp.status)
                    }
                }
            }
        }
        }
        // Clean solid Midnight Navy status bar cap so scrolled cards never collide with clock/battery icons
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsTopHeight(WindowInsets.statusBars)
                .background(InstaColors.PrimaryNavy)
                .align(Alignment.TopCenter)
        )
    }
}
