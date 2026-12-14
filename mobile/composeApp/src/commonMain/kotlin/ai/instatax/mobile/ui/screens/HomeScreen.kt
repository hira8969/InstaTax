package ai.instatax.mobile.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ai.instatax.mobile.data.ApplicationItem
import ai.instatax.mobile.data.ServiceItem
import ai.instatax.mobile.data.UserProfile
import ai.instatax.mobile.ui.*

private data class PopularGridTile(
    val label: String,
    val slugHint: String,
    val fallbackCategory: String,
    val icon: ImageVector,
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
    val gstService = remember(services) {
        services.firstOrNull { it.slug == "gst-registration" }
            ?: services.firstOrNull { it.shortTitle.contains("GST", ignoreCase = true) }
            ?: services.firstOrNull()
    }

    val popularTiles = remember {
        listOf(
            PopularGridTile("Company", "private-limited-company", "Registrations", Icons.Rounded.Business),
            PopularGridTile("GST", "gst-registration", "Filings", Icons.AutoMirrored.Rounded.ReceiptLong),
            PopularGridTile("Trademark", "trademark-registration", "Trademark", Icons.Rounded.Verified),
            PopularGridTile("ITR", "income-tax-return", "Filings", Icons.Rounded.Description),
            PopularGridTile("MSME", "msme-udyam-registration", "Registrations", Icons.Rounded.Factory),
            PopularGridTile("ROC", "annual-roc-tax-compliance", "Compliance", Icons.Rounded.AssignmentTurnedIn),
        )
    }

    val firstName = user?.name
        ?.trim()
        ?.substringBefore(' ')
        ?.takeIf { it.isNotBlank() }
        ?: "Founder"

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(InstaColors.White),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // 1. Top Brand Bar: Official Purple Logo + Notification Bell with Unread Dot
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                InstaBrandLogo(onDarkBg = false, iconSize = 25.dp, wordmarkHeight = 22.dp)

                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .clickable { onOpenSupportSection(2) },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.NotificationsNone,
                        contentDescription = "Notifications",
                        tint = InstaColors.PrimaryText,
                        modifier = Modifier.size(24.dp)
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = 7.dp, end = 8.dp)
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(InstaColors.ElectricViolet)
                    )
                }
            }
        }

        // 2. Greeting + Subtitle
        item {
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(
                    text = "Hello, $firstName",
                    fontSize = 25.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = InstaColors.PrimaryText,
                    letterSpacing = (-0.4).sp
                )
                Text(
                    text = "Manage your registrations, filings and compliance in one place.",
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    color = InstaColors.SecondaryText
                )
            }
        }

        // 3. Soft Rounded Search Bar
        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = InstaColors.SearchSurface,
                border = BorderStroke(1.dp, InstaColors.Border),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { onNavigateTab(1) }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = InstaColors.PrimaryText,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Search services, filings or help",
                        fontSize = 13.sp,
                        color = InstaColors.SecondaryText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // 4. Vivid Purple Featured Filing / Document Upload Banner
        item {
            val bannerTitle = activeApp?.serviceTitle?.ifBlank { "GST Registration" } ?: "GST\nRegistration"
            val pendingDocs = activeApp?.documents?.count {
                !it.status.equals("verified", ignoreCase = true) && !it.status.equals("uploaded", ignoreCase = true)
            } ?: 1
            val bannerSubtitle = if (activeApp != null) {
                if (pendingDocs > 0) "$pendingDocs document${if (pendingDocs > 1) "s" else ""} pending"
                else "Status: ${activeApp.status}"
            } else {
                "1 document pending"
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Color(0xFF5A31D8), Color(0xFF7B4EF2))
                        )
                    )
                    .clickable {
                        if (activeApp != null) {
                            onTrackApplication(activeApp.referenceId)
                        } else {
                            onTrackApplication("ITX-2026-8104")
                        }
                    }
                    .padding(horizontal = 20.dp, vertical = 20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = bannerTitle,
                            fontSize = 21.sp,
                            lineHeight = 26.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = bannerSubtitle,
                            fontSize = 13.sp,
                            color = Color(0xFFE6DFFE)
                        )
                        Spacer(Modifier.height(2.dp))
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = InstaColors.LimeHighlight,
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable {
                                    if (activeApp != null) {
                                        onTrackApplication(activeApp.referenceId)
                                    } else if (gstService != null) {
                                        onTrackApplication("ITX-2026-8104")
                                    } else {
                                        onNavigateTab(2)
                                    }
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "Upload now",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = InstaColors.PrimaryText
                                )
                                Icon(
                                    imageVector = Icons.Rounded.Upload,
                                    contentDescription = null,
                                    tint = InstaColors.PrimaryText,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                    }

                    Spacer(Modifier.width(12.dp))

                    // Layered 3D-inspired GST Folder & Cloud Upload Graphic
                    Box(
                        modifier = Modifier.size(104.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        // Back folder tab
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .width(86.dp)
                                .height(62.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(0xFF9F7BFF))
                        )
                        // Tilted white GST sheet
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color.White,
                            shadowElevation = 4.dp,
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .padding(top = 6.dp)
                                .width(64.dp)
                                .height(72.dp)
                                .rotate(5f)
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Text(
                                    text = "GST",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = InstaColors.PrimaryText
                                )
                                Box(Modifier.fillMaxWidth().height(3.dp).clip(RoundedCornerShape(50)).background(Color(0xFFD7D2EC)))
                                Box(Modifier.fillMaxWidth(0.8f).height(3.dp).clip(RoundedCornerShape(50)).background(Color(0xFFD7D2EC)))
                                Box(Modifier.fillMaxWidth(0.65f).height(3.dp).clip(RoundedCornerShape(50)).background(Color(0xFFD7D2EC)))
                            }
                        }
                        // Front folder pocket + Lime upload badge
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .width(92.dp)
                                .height(46.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(0xFFB799FF)),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(InstaColors.LimeHighlight),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CloudUpload,
                                    contentDescription = null,
                                    tint = InstaColors.PrimaryText,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 5. Popular Services — 3x2 Soft Lavender Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Popular services",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = InstaColors.PrimaryText
                )

                popularTiles.chunked(3).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowItems.forEach { tile ->
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = InstaColors.LavenderTile,
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable {
                                        val matched = services.firstOrNull { it.slug == tile.slugHint }
                                            ?: services.firstOrNull {
                                                it.shortTitle.contains(tile.label, ignoreCase = true) ||
                                                    it.title.contains(tile.label, ignoreCase = true)
                                            }
                                        if (matched != null) {
                                            onOpenService(matched)
                                        } else {
                                            onBrowseCategory(tile.fallbackCategory)
                                        }
                                    }
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 16.dp, horizontal = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = tile.icon,
                                        contentDescription = tile.label,
                                        tint = InstaColors.ElectricViolet,
                                        modifier = Modifier.size(27.dp)
                                    )
                                    Text(
                                        text = tile.label,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = InstaColors.PrimaryText,
                                        textAlign = TextAlign.Center,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 6. Talk to an Advisor Bottom Card with Lime Phone Action
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = InstaColors.SearchSurface,
                border = BorderStroke(1.dp, InstaColors.Border),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .clickable { onOpenQuickQuote("private-limited-company", "Expert Advisor Consultation") }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(InstaColors.LavenderTile),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.HeadsetMic,
                            contentDescription = null,
                            tint = InstaColors.ElectricViolet,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "Talk to an advisor",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = InstaColors.PrimaryText
                        )
                        Text(
                            text = "Get expert guidance for your business",
                            fontSize = 12.sp,
                            color = InstaColors.SecondaryText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(InstaColors.LimeHighlight)
                            .border(1.dp, Color(0xFFD0EE82), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PhoneInTalk,
                            contentDescription = "Call advisor",
                            tint = InstaColors.PrimaryText,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}
