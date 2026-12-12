package ai.instatax.mobile.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import ai.instatax.mobile.data.ServiceItem
import ai.instatax.mobile.data.UserProfile
import ai.instatax.mobile.ui.InstaColors

@Composable
fun HomeScreen(
    user: UserProfile?,
    services: List<ServiceItem>,
    servicesLoading: Boolean,
    backendConnected: Boolean,
    onOpenService: (ServiceItem) -> Unit,
    onOpenQuickQuote: (String, String) -> Unit,
    onNavigateTab: (Int) -> Unit,
) {
    var soloFounder by remember { mutableStateOf(false) }
    var raisingVc by remember { mutableStateOf(true) }

    val recommendation = remember(soloFounder, raisingVc) {
        when {
            raisingVc -> Triple("Private Limited Company", "private-limited-company", "Preferred by angel investors, VCs & ESOP teams.")
            soloFounder -> Triple("One Person Company (OPC)", "one-person-company", "100% single-owner control with limited liability.")
            else -> Triple("LLP Registration", "llp-registration", "Ideal for partners with fewer annual ROC rules.")
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(InstaColors.CanvasBg),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // 1. Mobile Banking / Fintech Header Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(InstaColors.DeepNight, InstaColors.CardDark)
                        )
                    )
                    .padding(horizontal = 20.dp, vertical = 22.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "InstaTax.ai Mobile",
                                color = Color(0xFFB49DFF),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (user != null) "Namaste, ${user.name}" else "Namaste, Founder",
                                color = Color.White,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(Color.White.copy(alpha = 0.08f))
                                .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(50))
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(if (backendConnected) InstaColors.EmeraldMint else InstaColors.WarmAmber)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (backendConnected) "API Live" else "Syncing",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Text(
                        text = "Incorporate, file GST, register trademarks, and track compliance directly from your phone.",
                        color = Color(0xFFD5D1E4),
                        fontSize = 13.sp,
                        lineHeight = 19.sp
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { onOpenQuickQuote("private-limited-company", "Private Limited Company") },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = InstaColors.ElectricViolet),
                            modifier = Modifier.weight(1f).height(46.dp)
                        ) {
                            Icon(Icons.Rounded.SupportAgent, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Book CA Call", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                        OutlinedButton(
                            onClick = { onNavigateTab(3) },
                            shape = RoundedCornerShape(14.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                            modifier = Modifier.weight(1f).height(46.dp)
                        ) {
                            Icon(Icons.Rounded.TrackChanges, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Track Filing", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        }
                    }
                }
            }
        }

        // 2. Quick Actions 2x2 Fintech Grid
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Quick Launch",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = InstaColors.Ink
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    QuickActionTile("GST Calc", "5% to 28% slabs", Icons.Rounded.Calculate, InstaColors.ElectricViolet, Modifier.weight(1f)) {
                        onNavigateTab(2)
                    }
                    QuickActionTile("Stamp Duty", "State-wise ROC", Icons.Rounded.AccountBalance, InstaColors.EmeraldMint, Modifier.weight(1f)) {
                        onNavigateTab(2)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    QuickActionTile("All Services", "${services.size.coerceAtLeast(38)} filings", Icons.Rounded.Apps, Color(0xFF2563EB), Modifier.weight(1f)) {
                        onNavigateTab(1)
                    }
                    QuickActionTile("Track Status", "Live milestones", Icons.Rounded.Verified, InstaColors.WarmAmber, Modifier.weight(1f)) {
                        onNavigateTab(3)
                    }
                }
            }
        }

        // 3. Interactive 3-Tap Business Structure Finder Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = InstaColors.CardWhite),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(InstaColors.VioletSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = InstaColors.ElectricViolet, modifier = Modifier.size(18.dp))
                        }
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text("Smart Entity Finder", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = InstaColors.Ink)
                            Text("Tap to match your ideal legal structure", fontSize = 11.sp, color = InstaColors.Muted)
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = soloFounder,
                            onClick = { soloFounder = true },
                            label = { Text("Solo Founder", fontSize = 12.sp) }
                        )
                        FilterChip(
                            selected = !soloFounder,
                            onClick = { soloFounder = false },
                            label = { Text("2+ Co-Founders", fontSize = 12.sp) }
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = raisingVc,
                            onClick = { raisingVc = true },
                            label = { Text("VC / Equity Funding", fontSize = 12.sp) }
                        )
                        FilterChip(
                            selected = !raisingVc,
                            onClick = { raisingVc = false },
                            label = { Text("Bootstrapped", fontSize = 12.sp) }
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = InstaColors.DeepNight,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenQuickQuote(recommendation.second, recommendation.first) }
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("RECOMMENDED", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFFB49DFF))
                                Text(recommendation.first, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                                Text(recommendation.third, fontSize = 11.sp, color = Color(0xFFCFCBE0))
                            }
                            Spacer(Modifier.width(10.dp))
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = InstaColors.ElectricViolet
                            ) {
                                Text(
                                    text = "Start",
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 4. Horizontal Featured Services Carousel
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Popular Filings", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = InstaColors.Ink)
                    Text(
                        text = "View All",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = InstaColors.ElectricViolet,
                        modifier = Modifier.clickable { onNavigateTab(1) }
                    )
                }

                if (servicesLoading && services.isEmpty()) {
                    Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = InstaColors.ElectricViolet)
                    }
                } else {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(services.take(8)) { svc ->
                            Card(
                                modifier = Modifier
                                    .width(235.dp)
                                    .clickable { onOpenService(svc) },
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = InstaColors.CardWhite),
                                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = InstaColors.VioletSoft
                                    ) {
                                        Text(
                                            text = svc.category.ifBlank { "Compliance" },
                                            color = InstaColors.ElectricViolet,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                    Text(
                                        text = svc.shortTitle.ifBlank { svc.title },
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = InstaColors.Ink,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = svc.shortDescription,
                                        fontSize = 12.sp,
                                        color = InstaColors.Muted,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    HorizontalDivider(color = InstaColors.Border)
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = svc.timelineDisplay.ifBlank { "5–10 Days" },
                                            fontSize = 11.sp,
                                            color = InstaColors.Muted,
                                            fontWeight = FontWeight.Medium
                                        )
                                        Text(
                                            text = svc.startingFeeDisplay.ifBlank { "Get Quote" },
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = InstaColors.ElectricViolet
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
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
    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = InstaColors.CardWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(accent.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
            }
            Column {
                Text(title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = InstaColors.Ink)
                Text(subtitle, fontSize = 11.sp, color = InstaColors.Muted)
            }
        }
    }
}

