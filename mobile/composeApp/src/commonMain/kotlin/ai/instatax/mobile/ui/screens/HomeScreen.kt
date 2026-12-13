package ai.instatax.mobile.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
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
import ai.instatax.mobile.data.DefaultServices
import ai.instatax.mobile.data.ServiceItem
import ai.instatax.mobile.data.UserProfile
import ai.instatax.mobile.ui.*

private data class HomeQuickTile(
    val title: String,
    val icon: ImageVector,
    val tint: Color,
    val bg: Color,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    user: UserProfile?,
    services: List<ServiceItem>,
    onOpenService: (ServiceItem) -> Unit,
    onOpenQuickQuote: (String, String) -> Unit,
    onNavigateTab: (Int) -> Unit,
    onBrowseCategory: (String) -> Unit,
    onOpenTool: (Int) -> Unit,
) {
    var soloFounder by remember { mutableStateOf(false) }
    var raisingVc by remember { mutableStateOf(true) }
    var showAgreementsSheet by remember { mutableStateOf(false) }

    val recommendation = remember(soloFounder, raisingVc) {
        when {
            raisingVc -> Triple("Private Limited Company", "private-limited-company", "Preferred by investors & corporate vendors.")
            soloFounder -> Triple("One Person Company (OPC)", "one-person-company", "100% single-owner control with limited liability.")
            else -> Triple("LLP Registration", "llp-registration", "Partnership flexibility with lower annual ROC cost.")
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(InstaColors.CanvasBg),
        contentPadding = PaddingValues(bottom = 26.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Official Brand Midnight Navy Top Bar + Quick Action 4-Square Row (Screen 4)
        item {
            Column {
                InstaPageHeader(
                    badge = if (user != null) user.clientId.ifBlank { "VERIFIED" } else "BUSINESS DESK",
                    title = if (user != null) "Hello, ${user.name.substringBefore(' ')}" else "Hello, Founder",
                    subtitle = "Manage your business, tax & compliance at one place.",
                    trailing = {
                        val avatarBmp = remember(user?.avatarUrl) {
                            user?.avatarUrl?.let { decodeAvatarImageBitmap(it) }
                        }
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(InstaColors.ElectricViolet)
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
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            } else {
                                Icon(Icons.Rounded.Person, contentDescription = "Profile", tint = Color.White, modifier = Modifier.size(18.dp))
                            }
                        }
                    },
                    bottomContent = {
                        // 4 Quick Action Square Tiles right inside/below header look
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                        ) {
                            val quickActions = listOf(
                                Triple("Apply\nService", Icons.Rounded.PostAdd) { onNavigateTab(1) },
                                Triple("Book\nConsult", Icons.Rounded.HeadsetMic) {
                                    onOpenQuickQuote("private-limited-company", "Expert Consultation")
                                },
                                Triple("Track\nFiling", Icons.Rounded.TrackChanges) { onNavigateTab(3) },
                                Triple("Tax\nTools", Icons.Rounded.Calculate) { onNavigateTab(2) },
                            )
                            quickActions.forEach { (label, icon, onClick) ->
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable(onClick = onClick),
                                    shape = RoundedCornerShape(14.dp),
                                    color = InstaColors.CardWhite,
                                ) {
                                    Column(
                                        modifier = Modifier.padding(vertical = 11.dp, horizontal = 4.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(34.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(InstaColors.VioletSoft),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(icon, contentDescription = null, tint = InstaColors.ElectricViolet, modifier = Modifier.size(18.dp))
                                        }
                                        Text(
                                            text = label,
                                            fontSize = 10.sp,
                                            lineHeight = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = InstaColors.Ink,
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
        }

        // 2. Highlight Callout Banner ("File Your ITR & GST Now") matching Screen 4
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(18.dp),
                color = InstaColors.VioletSoft,
                border = BorderStroke(1.dp, InstaColors.ElectricViolet.copy(alpha = 0.25f)),
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text(
                            text = "File Your ITR & GST Now",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = InstaColors.Ink
                        )
                        Text(
                            text = "Avoid late fees & let our CAs handle accurate tax return filings online.",
                            fontSize = 11.sp,
                            color = InstaColors.Muted,
                            lineHeight = 15.sp
                        )
                        Spacer(Modifier.height(2.dp))
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = InstaColors.ElectricViolet,
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { onOpenQuickQuote("income-tax-return", "Income Tax Return (ITR)") }
                        ) {
                            Text(
                                text = "File Tax Now",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                            )
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(InstaColors.CardWhite),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ReceiptLong,
                            contentDescription = null,
                            tint = InstaColors.ElectricViolet,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }
            }
        }

        // 3. Popular Services 3-Card Row (Screen 4 Bottom Style)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(
                    overline = "",
                    title = "Popular Services",
                    actionLabel = "View All",
                    onAction = { onNavigateTab(1) },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val popularList = services.take(6)
                    items(popularList, key = { it.slug }) { svc ->
                        val (catIcon, catColor) = categoryVisuals(svc.category)
                        Surface(
                            modifier = Modifier
                                .width(116.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { onOpenService(svc) },
                            shape = RoundedCornerShape(16.dp),
                            color = InstaColors.CardWhite,
                            border = BorderStroke(1.dp, InstaColors.Border),
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(catColor.copy(alpha = 0.14f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(catIcon, contentDescription = null, tint = catColor, modifier = Modifier.size(22.dp))
                                }
                                Text(
                                    text = svc.shortTitle.ifBlank { svc.title },
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = InstaColors.Ink,
                                    textAlign = TextAlign.Center,
                                    lineHeight = 14.sp,
                                    maxLines = 2,
                                    minLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        // 4. Smart Entity Selector Card
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(18.dp),
                color = InstaColors.CardWhite,
                border = BorderStroke(1.dp, InstaColors.Border),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Business Incorporation Advisor", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = InstaColors.Ink)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        PillSelectorButton("Solo Founder", soloFounder, { soloFounder = true }, Modifier.weight(1f))
                        PillSelectorButton("2+ Founders", !soloFounder, { soloFounder = false }, Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        PillSelectorButton("Raising Equity", raisingVc, { raisingVc = true }, Modifier.weight(1f))
                        PillSelectorButton("Bootstrapped", !raisingVc, { raisingVc = false }, Modifier.weight(1f))
                    }
                    AnimatedContent(targetState = recommendation, label = "entity_rec") { rec ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = InstaColors.DeepNight,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onOpenQuickQuote(rec.second, rec.first) }
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text("RECOMMENDED ENTITY", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = InstaColors.VioletLightText)
                                    Text(rec.first, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                                    Text(rec.third, fontSize = 11.sp, color = Color(0xFFD4CEE8), lineHeight = 15.sp)
                                }
                                Spacer(Modifier.width(8.dp))
                                Surface(shape = RoundedCornerShape(50), color = InstaColors.ElectricViolet) {
                                    Text(
                                        text = "Apply",
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 5. Explore Categories & Legal Kit
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(
                    overline = "",
                    title = "Browse Categories",
                    actionLabel = "21 Legal Kits",
                    onAction = { showAgreementsSheet = true }
                )
                val cats = listOf(
                    HomeQuickTile("Company Reg.", Icons.Rounded.DomainAdd, InstaColors.ElectricViolet, InstaColors.VioletSoft) to "Start Business",
                    HomeQuickTile("GST & ITR", Icons.AutoMirrored.Rounded.ReceiptLong, InstaColors.SkyBlue, InstaColors.SkySoft) to "Tax & Compliance",
                    HomeQuickTile("Trademark & IP", Icons.Rounded.VerifiedUser, InstaColors.DeepViolet, InstaColors.VioletSoft) to "IPR & Trademark",
                    HomeQuickTile("MSME & FSSAI", Icons.Rounded.Badge, InstaColors.EmeraldMint, InstaColors.MintSoft) to "Registrations & Licenses",
                )
                cats.chunked(2).forEach { pair ->
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        pair.forEach { (tile, catFilter) ->
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onBrowseCategory(catFilter) },
                                shape = RoundedCornerShape(14.dp),
                                color = InstaColors.CardWhite,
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
                                            .background(tile.bg),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(tile.icon, contentDescription = null, tint = tile.tint, modifier = Modifier.size(18.dp))
                                    }
                                    Text(tile.title, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = InstaColors.Ink, maxLines = 1)
                                }
                            }
                        }
                    }
                }
            }
        }

        // 6. Statutory Due Dates Watch
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(
                    overline = "",
                    title = "Upcoming Statutory Due Dates",
                    actionLabel = "Calendar",
                    onAction = { onOpenTool(5) }
                )
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = InstaColors.CardWhite,
                    border = BorderStroke(1.dp, InstaColors.Border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        DefaultServices.COMPLIANCE_DATES.take(3).forEachIndexed { idx, (dueDate, title, applicability) ->
                            if (idx > 0) HorizontalDivider(color = InstaColors.Border)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                    Text(title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = InstaColors.Ink)
                                    Text(applicability, fontSize = 11.sp, color = InstaColors.Muted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                Spacer(Modifier.width(8.dp))
                                Surface(shape = RoundedCornerShape(50), color = InstaColors.VioletSoft) {
                                    Text(
                                        text = dueDate,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = InstaColors.ElectricViolet,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAgreementsSheet) {
        ModalBottomSheet(
            onDismissRequest = { showAgreementsSheet = false },
            containerColor = InstaColors.CardWhite
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("21 Legal Agreements Kit", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = InstaColors.Ink)
                Text("Standardized Indian startup & HR templates.", fontSize = 12.sp, color = InstaColors.Muted)
                DefaultServices.STARTUP_AGREEMENTS.forEach { (category, docTitle) ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = InstaColors.CanvasBg,
                        border = BorderStroke(1.dp, InstaColors.Border),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(docTitle, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = InstaColors.Ink, modifier = Modifier.weight(1f))
                            Text(category, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = InstaColors.ElectricViolet)
                        }
                    }
                }
                Button(
                    onClick = {
                        showAgreementsSheet = false
                        onOpenQuickQuote("legal-agreements", "Legal & Agreements")
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = InstaColors.ElectricViolet),
                    modifier = Modifier.fillMaxWidth().padding(top = 6.dp).height(48.dp)
                ) {
                    Text("Request Lawyer Review", fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(20.dp))
            }
        }
    }
}
