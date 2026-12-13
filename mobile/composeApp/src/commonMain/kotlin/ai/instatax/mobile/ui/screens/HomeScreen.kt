package ai.instatax.mobile.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ai.instatax.mobile.data.DefaultServices
import ai.instatax.mobile.data.ServiceItem
import ai.instatax.mobile.data.UserProfile
import ai.instatax.mobile.ui.*

private data class LifecyclePillar(
    val title: String,
    val subtitle: String,
    val categoryFilter: String,
    val icon: ImageVector,
    val color: Color,
)

private val PILLARS = listOf(
    LifecyclePillar("Start", "Pvt Ltd, OPC & LLP", "Start Business", Icons.Rounded.RocketLaunch, InstaColors.ElectricViolet),
    LifecyclePillar("Protect", "Trademark & IP", "IPR & Trademark", Icons.Rounded.VerifiedUser, Color(0xFF9333EA)),
    LifecyclePillar("Manage", "ROC, GST & ITR", "Tax & Compliance", Icons.Rounded.AccountBalance, InstaColors.SkyBlue),
    LifecyclePillar("Licenses", "FSSAI, MSME & IEC", "Registrations & Licenses", Icons.Rounded.Badge, InstaColors.EmeraldMint),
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
            raisingVc -> Triple("Private Limited Company", "private-limited-company", "Preferred by angel investors, VCs & ESOP teams.")
            soloFounder -> Triple("One Person Company (OPC)", "one-person-company", "100% single-owner control with limited personal liability.")
            else -> Triple("LLP Registration", "llp-registration", "Ideal for partners seeking limited liability & simpler ROC rules.")
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(InstaColors.CanvasBg),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // 1. Sleek Indigo Fintech Hero
        item {
            InstaPageHeader(
                badge = "LEGAL · TAX · COMPLIANCE",
                title = if (user != null) "Namaste, ${user.name.substringBefore(' ')}" else "Simplify Business Legalities",
                subtitle = "Incorporate companies, register trademarks, file GST & ROC returns, and track filings 100% online.",
                trailing = {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color.White.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(InstaColors.EmeraldMint)
                            )
                            Text(
                                text = "CA Desk Live",
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                },
                bottomContent = {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                    ) {
                        Button(
                            onClick = { onOpenQuickQuote("private-limited-company", "Expert Compliance Consultation") },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = InstaColors.ElectricViolet),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                            modifier = Modifier.weight(1f).height(46.dp)
                        ) {
                            Icon(Icons.Rounded.HeadsetMic, contentDescription = null, modifier = Modifier.size(17.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Book Expert Call", fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = { onNavigateTab(3) },
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                            modifier = Modifier.weight(1f).height(46.dp)
                        ) {
                            Icon(Icons.Rounded.TrackChanges, contentDescription = null, modifier = Modifier.size(17.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Track Filing", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, maxLines = 1)
                        }
                    }
                }
            )
        }

        // 2. Startup Lifecycle Horizontal Strip (Start / Protect / Manage / Licenses)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionHeader(
                    overline = "LIFECYCLE",
                    title = "Explore by Stage",
                    actionLabel = "Directory",
                    onAction = { onNavigateTab(1) },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(PILLARS) { pillar ->
                        Surface(
                            modifier = Modifier
                                .width(156.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .clickable { onBrowseCategory(pillar.categoryFilter) },
                            shape = RoundedCornerShape(18.dp),
                            color = InstaColors.CardWhite,
                            shadowElevation = 2.dp,
                            border = BorderStroke(1.dp, InstaColors.Border),
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(9.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(pillar.color.copy(alpha = 0.12f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(pillar.icon, contentDescription = null, tint = pillar.color, modifier = Modifier.size(21.dp))
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(pillar.title, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = InstaColors.Ink)
                                    Text(pillar.subtitle, fontSize = 11.sp, color = InstaColors.Muted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                }
            }
        }

        // 3. Quick Launch Calculators & Tools 2x2 Grid
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(
                    overline = "FOUNDER TOOLS",
                    title = "Calculators & Desk",
                    actionLabel = "All 6 Tools",
                    onAction = { onNavigateTab(2) }
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    QuickActionTile("GST Calculator", "5% to 28% slabs", Icons.Rounded.Percent, InstaColors.ElectricViolet, Modifier.weight(1f)) {
                        onOpenTool(0)
                    }
                    QuickActionTile("TDS Calculator", "194C / 194J / 194I", Icons.Rounded.Calculate, InstaColors.SkyBlue, Modifier.weight(1f)) {
                        onOpenTool(2)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    QuickActionTile("Stamp Duty", "State-wise ROC", Icons.Rounded.AccountBalance, InstaColors.EmeraldMint, Modifier.weight(1f)) {
                        onOpenTool(3)
                    }
                    QuickActionTile("Due Dates", "ROC & GST Calendar", Icons.Rounded.EventAvailable, InstaColors.WarmAmber, Modifier.weight(1f)) {
                        onOpenTool(5)
                    }
                }
            }
        }

        // 4. Smart Structure Finder Card
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(22.dp),
                color = InstaColors.CardWhite,
                shadowElevation = 2.dp,
                border = BorderStroke(1.dp, InstaColors.Border),
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(11.dp))
                                .background(InstaColors.VioletSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = InstaColors.ElectricViolet, modifier = Modifier.size(20.dp))
                        }
                        Column {
                            Text("Smart Entity Finder", fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, color = InstaColors.Ink)
                            Text("Toggle founders & funding to match your ideal structure", fontSize = 11.sp, color = InstaColors.Muted)
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        PillSelectorButton(
                            label = "Solo Founder",
                            selected = soloFounder,
                            onClick = { soloFounder = true },
                            modifier = Modifier.weight(1f)
                        )
                        PillSelectorButton(
                            label = "2+ Co-Founders",
                            selected = !soloFounder,
                            onClick = { soloFounder = false },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        PillSelectorButton(
                            label = "Raising Equity",
                            selected = raisingVc,
                            onClick = { raisingVc = true },
                            modifier = Modifier.weight(1f)
                        )
                        PillSelectorButton(
                            label = "Bootstrapped",
                            selected = !raisingVc,
                            onClick = { raisingVc = false },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    AnimatedContent(targetState = recommendation, label = "entity_rec") { rec ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(Brush.horizontalGradient(listOf(InstaColors.DeepNight, InstaColors.HeroGlow)))
                                .clickable { onOpenQuickQuote(rec.second, rec.first) }
                                .padding(15.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text("RECOMMENDED STRUCTURE", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = InstaColors.VioletLightText, letterSpacing = 0.6.sp)
                                    Text(rec.first, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                                    Text(rec.third, fontSize = 11.sp, color = Color(0xFFD5D1E4), lineHeight = 15.sp)
                                }
                                Spacer(Modifier.width(10.dp))
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = InstaColors.ElectricViolet,
                                ) {
                                    Text(
                                        text = "Get Quote",
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 5. Horizontal Featured Services Carousel (Clean Scope & Timelines, Zero Clutter)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionHeader(
                    overline = "POPULAR MODULES",
                    title = "Compliance Filings",
                    actionLabel = "View All (${services.size})",
                    onAction = { onNavigateTab(1) },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(services.take(10), key = { it.slug }) { svc ->
                        val (catIcon, catColor) = categoryVisuals(svc.category)
                        Surface(
                            modifier = Modifier
                                .width(250.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .clickable { onOpenService(svc) },
                            shape = RoundedCornerShape(20.dp),
                            color = InstaColors.CardWhite,
                            shadowElevation = 2.dp,
                            border = BorderStroke(1.dp, InstaColors.Border),
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(RoundedCornerShape(9.dp))
                                            .background(catColor.copy(alpha = 0.12f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(catIcon, contentDescription = null, tint = catColor, modifier = Modifier.size(17.dp))
                                    }
                                    Surface(shape = RoundedCornerShape(8.dp), color = InstaColors.VioletSoft) {
                                        Text(
                                            text = svc.timelineDisplay.ifBlank { "5–10 Days" },
                                            color = InstaColors.DeepViolet,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }

                                Text(
                                    text = svc.shortTitle.ifBlank { svc.title },
                                    fontSize = 15.sp,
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

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "100% Online · CA Review",
                                        fontSize = 11.sp,
                                        color = InstaColors.Muted,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Text(
                                        text = "View Scope",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = InstaColors.ElectricViolet
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 6. Founder Trust Metrics Strip
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(
                    overline = "TRACK RECORD",
                    title = "Trusted Across India",
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val metrics = listOf(
                        Triple("5,000+", "Businesses Served", InstaColors.ElectricViolet),
                        Triple("15,000+", "Filings Completed", InstaColors.EmeraldMint),
                        Triple("50+", "CAs, CS & Lawyers", InstaColors.SkyBlue),
                        Triple("98%", "On-Time Delivery", InstaColors.WarmAmber),
                    )
                    items(metrics) { (stat, label, color) ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = InstaColors.CardWhite,
                            shadowElevation = 2.dp,
                            border = BorderStroke(1.dp, InstaColors.Border),
                            modifier = Modifier.width(142.dp)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Box(
                                    modifier = Modifier
                                        .width(28.dp)
                                        .height(3.dp)
                                        .clip(RoundedCornerShape(50))
                                        .background(color)
                                )
                                Text(stat, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold, color = color)
                                Text(label, fontSize = 11.sp, color = InstaColors.Muted, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }

        // 7. 21 Free Startup Legal Agreements Vault Card
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .clickable { showAgreementsSheet = true },
                shape = RoundedCornerShape(20.dp),
                color = InstaColors.DeepNight,
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(InstaColors.ElectricViolet.copy(alpha = 0.25f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Description, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("21 Legal Agreements Kit", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                        Text(
                            "Founders Agreement, NDA, ESOP, SaaS MSA & Employment templates ready for your team.",
                            fontSize = 11.sp,
                            color = Color(0xFFCFCBE0),
                            lineHeight = 15.sp
                        )
                    }
                    Surface(shape = RoundedCornerShape(10.dp), color = InstaColors.ElectricViolet) {
                        Text(
                            "View Kit",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                        )
                    }
                }
            }
        }

        // 8. Founder Testimonials
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(
                    overline = "FOUNDER STORIES",
                    title = "Verified Reviews",
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val reviews = listOf(
                        Triple(
                            "Bikash Garabadau",
                            "Cosmo Trade · Bhubaneswar",
                            "Seamless Pvt Ltd incorporation and zero-hassle online compliance tracking from start to finish."
                        ),
                        Triple(
                            "Rakesh Gupta",
                            "Appiuss Software · Mumbai",
                            "Prompt queries resolved on WhatsApp & clear milestone updates through every ROC filing step."
                        ),
                        Triple(
                            "Manoj Kumar",
                            "Geo Eco-Initiative · Delhi",
                            "Our trademark & GST registrations finished smoothly ahead of schedule without visiting any office."
                        ),
                    )
                    items(reviews) { (author, company, quote) ->
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = InstaColors.CardWhite,
                            shadowElevation = 2.dp,
                            border = BorderStroke(1.dp, InstaColors.Border),
                            modifier = Modifier.width(270.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                    repeat(5) {
                                        Icon(Icons.Rounded.Star, contentDescription = null, tint = InstaColors.WarmAmber, modifier = Modifier.size(14.dp))
                                    }
                                }
                                Text("\"$quote\"", fontSize = 12.sp, color = InstaColors.Ink, lineHeight = 17.sp)
                                HorizontalDivider(color = InstaColors.Border)
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                    Column {
                                        Text(author, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = InstaColors.Ink)
                                        Text(company, fontSize = 11.sp, color = InstaColors.Muted)
                                    }
                                    Icon(Icons.Rounded.Verified, contentDescription = null, tint = InstaColors.EmeraldMint, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        // 9. Dedicated Advisory Support Banner
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(20.dp),
                color = InstaColors.VioletSoft,
                border = BorderStroke(1.dp, InstaColors.ElectricViolet.copy(alpha = 0.25f)),
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(InstaColors.ElectricViolet),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Verified, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("Need Guidance Before Filing?", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = InstaColors.Ink)
                        Text("Talk with qualified CAs & Company Secretaries · Mon–Sat, 10 AM – 6 PM", fontSize = 11.sp, color = InstaColors.Muted, lineHeight = 15.sp)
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
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("21 Legal Agreements Kit", fontSize = 19.sp, fontWeight = FontWeight.ExtraBold, color = InstaColors.Ink)
                Text(
                    "Standardized Indian startup & HR templates drafted for immediate use.",
                    fontSize = 12.sp,
                    color = InstaColors.Muted
                )
                DefaultServices.STARTUP_AGREEMENTS.forEach { (category, docTitle) ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = InstaColors.CanvasBg,
                        border = BorderStroke(1.dp, InstaColors.Border),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(docTitle, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = InstaColors.Ink, modifier = Modifier.weight(1f))
                            Surface(shape = RoundedCornerShape(6.dp), color = InstaColors.VioletSoft) {
                                Text(
                                    category,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = InstaColors.ElectricViolet,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                }
                Button(
                    onClick = {
                        showAgreementsSheet = false
                        onOpenQuickQuote("legal-agreements", "Legal & Agreements")
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = InstaColors.ElectricViolet),
                    modifier = Modifier.fillMaxWidth().padding(top = 6.dp).height(50.dp)
                ) {
                    Text("Request Custom Lawyer Review", fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(20.dp))
            }
        }
    }
}

@Composable
private fun QuickActionTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = InstaColors.CardWhite,
        shadowElevation = 2.dp,
        border = BorderStroke(1.dp, InstaColors.Border),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
            }
            Column {
                Text(title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = InstaColors.Ink, maxLines = 1)
                Text(subtitle, fontSize = 11.sp, color = InstaColors.Muted, maxLines = 1)
            }
        }
    }
}
