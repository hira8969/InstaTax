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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ai.instatax.mobile.data.DefaultServices
import ai.instatax.mobile.data.ServiceItem
import ai.instatax.mobile.data.UserProfile
import ai.instatax.mobile.ui.*

private data class QuickCategoryItem(
    val title: String,
    val subtitle: String,
    val categoryFilter: String,
    val icon: ImageVector,
)

private val QUICK_CATEGORIES = listOf(
    QuickCategoryItem("Incorporation", "Pvt Ltd, OPC & LLP", "Start Business", Icons.Rounded.DomainAdd),
    QuickCategoryItem("Tax & GST", "GST, ITR & ROC", "Tax & Compliance", Icons.AutoMirrored.Rounded.ReceiptLong),
    QuickCategoryItem("Trademark & IP", "Brand & Copyright", "IPR & Trademark", Icons.Rounded.VerifiedUser),
    QuickCategoryItem("Licenses", "FSSAI, MSME & IEC", "Registrations & Licenses", Icons.Rounded.Badge),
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
            raisingVc -> Triple("Private Limited Company", "private-limited-company", "Standard entity for equity rounds, ESOPs & institutional vendors.")
            soloFounder -> Triple("One Person Company (OPC)", "one-person-company", "Single-director limited liability company with separate legal status.")
            else -> Triple("LLP Registration", "llp-registration", "Partnership flexibility with limited liability and lower annual ROC load.")
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(InstaColors.CanvasBg),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Clean White Workspace Header + Quick Search Trigger
        item {
            InstaPageHeader(
                badge = if (user != null) user.clientId.ifBlank { "CLIENT WORKSPACE" } else "BUSINESS COMPLIANCE",
                title = if (user != null) "Welcome, ${user.name.substringBefore(' ')}" else "Compliance Workspace",
                subtitle = if (user != null) "Manage filings, statutory due dates & advisor requests" else "Incorporations, GST, Trademarks & ROC filings",
                trailing = {
                    val avatarBmp = remember(user?.avatarUrl) {
                        user?.avatarUrl?.let { decodeAvatarImageBitmap(it) }
                    }
                    if (user != null) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(InstaColors.DeepNight)
                                .clickable { onNavigateTab(4) },
                            contentAlignment = Alignment.Center
                        ) {
                            if (avatarBmp != null) {
                                Image(
                                    bitmap = avatarBmp,
                                    contentDescription = user.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Text(
                                    text = user.name.take(1).uppercase().ifBlank { "I" },
                                    color = Color.White,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    } else {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = InstaColors.DeepNight,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onNavigateTab(4) }
                        ) {
                            Text(
                                text = "Sign In",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                            )
                        }
                    }
                },
                bottomContent = {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = InstaColors.SurfaceMuted,
                        border = BorderStroke(1.dp, InstaColors.Border),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onNavigateTab(1) }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.Search, contentDescription = null, tint = InstaColors.Muted, modifier = Modifier.size(18.dp))
                            Text(
                                text = "Search Pvt Ltd, GST, Trademark, FSSAI...",
                                fontSize = 13.sp,
                                color = InstaColors.Muted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            )
        }

        // 2. Concise Matte Action Card
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(16.dp),
                color = InstaColors.DeepNight,
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = "ADVISORY & TRACKING",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF94A3B8),
                                letterSpacing = 0.8.sp
                            )
                            Text(
                                text = "Start a filing or track live status",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = { onOpenQuickQuote("private-limited-company", "Expert Compliance Consultation") },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = InstaColors.ElectricViolet),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                            modifier = Modifier.weight(1f).height(42.dp)
                        ) {
                            Text("Book Consultation", fontWeight = FontWeight.SemiBold, fontSize = 12.sp, maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = { onNavigateTab(3) },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                            modifier = Modifier.weight(1f).height(42.dp)
                        ) {
                            Text("Track Filing", fontWeight = FontWeight.Medium, fontSize = 12.sp, maxLines = 1)
                        }
                    }
                }
            }
        }

        // 3. Clean 2x2 Category Bento Grid
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(
                    overline = "CATEGORIES",
                    title = "Compliance Services",
                    actionLabel = "View All (${services.size})",
                    onAction = { onNavigateTab(1) }
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    CategoryBentoTile(QUICK_CATEGORIES[0], Modifier.weight(1f)) { onBrowseCategory(QUICK_CATEGORIES[0].categoryFilter) }
                    CategoryBentoTile(QUICK_CATEGORIES[1], Modifier.weight(1f)) { onBrowseCategory(QUICK_CATEGORIES[1].categoryFilter) }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    CategoryBentoTile(QUICK_CATEGORIES[2], Modifier.weight(1f)) { onBrowseCategory(QUICK_CATEGORIES[2].categoryFilter) }
                    CategoryBentoTile(QUICK_CATEGORIES[3], Modifier.weight(1f)) { onBrowseCategory(QUICK_CATEGORIES[3].categoryFilter) }
                }
            }
        }

        // 4. Smart Entity Selector (Clean Segmented Control)
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(16.dp),
                color = InstaColors.CardWhite,
                border = BorderStroke(1.dp, InstaColors.Border),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Entity Structure Selector", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = InstaColors.Ink)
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
                            shape = RoundedCornerShape(12.dp),
                            color = InstaColors.SurfaceMuted,
                            border = BorderStroke(1.dp, InstaColors.Border),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onOpenQuickQuote(rec.second, rec.first) }
                        ) {
                            Row(
                                modifier = Modifier.padding(13.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text("RECOMMENDED", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = InstaColors.ElectricViolet)
                                    Text(rec.first, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = InstaColors.Ink)
                                    Text(rec.third, fontSize = 11.sp, color = InstaColors.Muted, lineHeight = 15.sp)
                                }
                                Spacer(Modifier.width(8.dp))
                                Surface(shape = RoundedCornerShape(8.dp), color = InstaColors.DeepNight) {
                                    Text(
                                        text = "Select",
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 5. Financial Calculators & Legal Templates List
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(
                    overline = "UTILITIES",
                    title = "Calculators & Templates",
                    actionLabel = "All Tools",
                    onAction = { onNavigateTab(2) }
                )
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = InstaColors.CardWhite,
                    border = BorderStroke(1.dp, InstaColors.Border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        UtilityRowItem("GST & Slab Calculator", "5%, 12%, 18%, 28% inclusive/exclusive", Icons.Rounded.Percent) { onOpenTool(0) }
                        HorizontalDivider(color = InstaColors.Border)
                        UtilityRowItem("TDS Deduction Calculator", "Sections 194J, 194C, 194I & 194H", Icons.Rounded.Calculate) { onOpenTool(2) }
                        HorizontalDivider(color = InstaColors.Border)
                        UtilityRowItem("State Stamp Duty Estimator", "ROC MoA, AoA & SPICe+ fees", Icons.Rounded.AccountBalance) { onOpenTool(3) }
                        HorizontalDivider(color = InstaColors.Border)
                        UtilityRowItem("21 Legal Agreements Kit", "Founders Agreement, NDA, ESOP & HR", Icons.Rounded.Description) { showAgreementsSheet = true }
                    }
                }
            }
        }

        // 6. Statutory Due Dates Preview (Real Utility)
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(
                    overline = "STATUTORY WATCH",
                    title = "Upcoming Due Dates",
                    actionLabel = "Full Calendar",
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
                                    Text(title, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = InstaColors.Ink)
                                    Text(applicability, fontSize = 11.sp, color = InstaColors.Muted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                Spacer(Modifier.width(8.dp))
                                Surface(shape = RoundedCornerShape(6.dp), color = InstaColors.SurfaceMuted) {
                                    Text(
                                        text = dueDate,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = InstaColors.Ink,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 7. Popular Filings Horizontal Cards
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(
                    overline = "DIRECTORY",
                    title = "Popular Filings",
                    actionLabel = "Browse All",
                    onAction = { onNavigateTab(1) },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(services.take(8), key = { it.slug }) { svc ->
                        Surface(
                            modifier = Modifier
                                .width(236.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { onOpenService(svc) },
                            shape = RoundedCornerShape(16.dp),
                            color = InstaColors.CardWhite,
                            border = BorderStroke(1.dp, InstaColors.Border),
                        ) {
                            Column(modifier = Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = svc.category.uppercase(),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = InstaColors.Muted,
                                        letterSpacing = 0.5.sp
                                    )
                                    Text(
                                        text = svc.timelineDisplay.ifBlank { "5–10 Days" },
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = InstaColors.EmeraldMint
                                    )
                                }
                                Text(
                                    text = svc.shortTitle.ifBlank { svc.title },
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = InstaColors.Ink,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    minLines = 2
                                )
                                Text(
                                    text = svc.shortDescription,
                                    fontSize = 12.sp,
                                    color = InstaColors.Muted,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    lineHeight = 16.sp
                                )
                                HorizontalDivider(color = InstaColors.Border)
                                Text(
                                    text = "View Scope",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = InstaColors.ElectricViolet
                                )
                            }
                        }
                    }
                }
            }
        }

        // 8. Discreet Desk Footer Note
        item {
            Text(
                text = "TSMTX Solutions Pvt. Ltd. · CA, CS & Legal Desk · Mon–Sat, 10 AM – 6 PM",
                fontSize = 11.sp,
                color = InstaColors.Muted,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )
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
                Text("21 Legal Agreements Kit", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = InstaColors.Ink)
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
                            Text(category, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = InstaColors.Muted)
                        }
                    }
                }
                Button(
                    onClick = {
                        showAgreementsSheet = false
                        onOpenQuickQuote("legal-agreements", "Legal & Agreements")
                    },
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = InstaColors.DeepNight),
                    modifier = Modifier.fillMaxWidth().padding(top = 6.dp).height(46.dp)
                ) {
                    Text("Request Lawyer Review", fontWeight = FontWeight.SemiBold)
                }
                Spacer(Modifier.height(20.dp))
            }
        }
    }
}

@Composable
private fun CategoryBentoTile(
    item: QuickCategoryItem,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = InstaColors.CardWhite,
        border = BorderStroke(1.dp, InstaColors.Border),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(InstaColors.SurfaceMuted),
                contentAlignment = Alignment.Center
            ) {
                Icon(item.icon, contentDescription = null, tint = InstaColors.Ink, modifier = Modifier.size(18.dp))
            }
            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(item.title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = InstaColors.Ink, maxLines = 1)
                Text(item.subtitle, fontSize = 11.sp, color = InstaColors.Muted, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
private fun UtilityRowItem(
    title: String,
    subtitle: String,
    icon: ImageVector,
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
                .size(34.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(InstaColors.SurfaceMuted),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = InstaColors.Ink, modifier = Modifier.size(17.dp))
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(title, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = InstaColors.Ink)
            Text(subtitle, fontSize = 11.sp, color = InstaColors.Muted, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Text("Open", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = InstaColors.ElectricViolet)
    }
}
