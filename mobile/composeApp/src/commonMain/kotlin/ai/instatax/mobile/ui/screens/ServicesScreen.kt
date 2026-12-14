package ai.instatax.mobile.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ai.instatax.mobile.data.ServiceItem
import ai.instatax.mobile.ui.*

private val SERVICE_FILTER_TABS = listOf(
    "All",
    "Registrations",
    "Filings",
    "Compliance",
    "Trademark",
    "Legal",
)

private fun matchesServiceTab(svc: ServiceItem, tab: String): Boolean {
    if (tab.equals("All", ignoreCase = true) || tab.equals("All services", ignoreCase = true)) return true
    val hay = "${svc.category} ${svc.title} ${svc.shortTitle} ${svc.slug}".lowercase()
    return when (tab.lowercase()) {
        "registrations", "start business" ->
            svc.category.equals("Start Business", ignoreCase = true) ||
                hay.contains("registration") || hay.contains("company") || hay.contains("llp") || hay.contains("msme") || hay.contains("incorporation")
        "filings", "tax & compliance" ->
            hay.contains("gst") || hay.contains("itr") || hay.contains("income tax") || hay.contains("return") || hay.contains("tds")
        "compliance" ->
            hay.contains("compliance") || hay.contains("roc") || hay.contains("annual") || hay.contains("audit") || hay.contains("director")
        "trademark", "ipr & trademark" ->
            svc.category.contains("IPR", ignoreCase = true) || hay.contains("trademark") || hay.contains("copyright") || hay.contains("patent")
        "legal", "legal & agreements" ->
            svc.category.contains("Legal", ignoreCase = true) || hay.contains("legal") || hay.contains("agreement") || hay.contains("license") || hay.contains("fssai")
        else -> svc.category.equals(tab, ignoreCase = true)
    }
}

@Composable
fun ServicesScreen(
    services: List<ServiceItem>,
    loading: Boolean,
    error: String?,
    selectedCategory: String,
    onSelectCategory: (String) -> Unit,
    onRefresh: () -> Unit,
    onSelectService: (ServiceItem) -> Unit,
) {
    var query by remember { mutableStateOf("") }

    val activeFilter = remember(selectedCategory) {
        when {
            selectedCategory.equals("Start Business", ignoreCase = true) -> "Registrations"
            selectedCategory.equals("Tax & Compliance", ignoreCase = true) -> "Filings"
            selectedCategory.equals("IPR & Trademark", ignoreCase = true) -> "Trademark"
            selectedCategory.equals("Legal & Agreements", ignoreCase = true) -> "Legal"
            SERVICE_FILTER_TABS.any { it.equals(selectedCategory, ignoreCase = true) } ->
                SERVICE_FILTER_TABS.first { it.equals(selectedCategory, ignoreCase = true) }
            else -> "All"
        }
    }

    val filtered = remember(services, query, activeFilter) {
        val q = query.trim().lowercase()
        services.filter { svc ->
            val catOk = matchesServiceTab(svc, activeFilter)
            val qOk = q.isEmpty() ||
                svc.shortTitle.lowercase().contains(q) ||
                svc.title.lowercase().contains(q) ||
                svc.shortDescription.lowercase().contains(q) ||
                svc.category.lowercase().contains(q)
            catOk && qOk
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(InstaColors.White)
    ) {
        // 1. Clean White Top Header + Search Field
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 18.dp, end = 18.dp, top = 18.dp, bottom = 6.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Services",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = InstaColors.PrimaryText,
                    letterSpacing = (-0.5).sp
                )
                IconButton(
                    onClick = onRefresh,
                    colors = IconButtonDefaults.iconButtonColors(containerColor = InstaColors.SearchSurface),
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Refresh services",
                        tint = InstaColors.PrimaryText,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = InstaColors.SearchSurface,
                border = BorderStroke(1.dp, InstaColors.Border),
                modifier = Modifier.fillMaxWidth()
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
                    BasicTextField(
                        value = query,
                        onValueChange = { query = it },
                        singleLine = true,
                        cursorBrush = SolidColor(InstaColors.ElectricViolet),
                        textStyle = TextStyle(
                            fontSize = 14.sp,
                            color = InstaColors.PrimaryText,
                            fontWeight = FontWeight.Medium
                        ),
                        modifier = Modifier.weight(1f),
                        decorationBox = { inner ->
                            Box(contentAlignment = Alignment.CenterStart) {
                                if (query.isEmpty()) {
                                    Text(
                                        text = "Search for a service (e.g. GST, ITR, Company)",
                                        fontSize = 13.sp,
                                        color = InstaColors.SecondaryText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                inner()
                            }
                        }
                    )
                    if (query.isNotEmpty()) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Clear search",
                            tint = InstaColors.SecondaryText,
                            modifier = Modifier
                                .size(18.dp)
                                .clickable { query = "" }
                        )
                    }
                }
            }
        }

        // 2. Pill Category Chips ("All services", "Registrations", "Filings", "Compliance"...)
        LazyRow(
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(SERVICE_FILTER_TABS) { tab ->
                val label = if (tab == "All") "All services" else tab
                PillSelectorButton(
                    label = label,
                    selected = activeFilter.equals(tab, ignoreCase = true),
                    onClick = { onSelectCategory(tab) }
                )
            }
        }

        // 3. Clean Service List Cards with Soft Lavender Icon Tile + Lime Highlight Pill
        if (loading && services.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = InstaColors.ElectricViolet)
            }
        } else if (error != null && services.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(InstaSpacing.lg), contentAlignment = Alignment.Center) {
                EmptyStateCard(
                    icon = Icons.Rounded.SearchOff,
                    title = "Unable to load services",
                    subtitle = error,
                    ctaLabel = "Retry",
                    onCta = onRefresh
                )
            }
        } else if (filtered.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(InstaSpacing.lg), contentAlignment = Alignment.Center) {
                EmptyStateCard(
                    icon = Icons.Rounded.SearchOff,
                    title = "No matching services",
                    subtitle = "Try clearing your search or selecting All services.",
                    ctaLabel = "Reset Filters",
                    onCta = {
                        query = ""
                        onSelectCategory("All")
                    }
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 4.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filtered, key = { it.slug }) { svc ->
                    val (catIcon, _) = categoryVisuals(svc.category)
                    val hasFee = svc.startingFeeDisplay.isNotBlank()
                    val pillValue = if (hasFee) svc.startingFeeDisplay else svc.timelineDisplay.ifBlank { "Online" }
                    val topLabel = if (hasFee) "From" else "Timeline"

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onSelectService(svc) },
                        shape = RoundedCornerShape(16.dp),
                        color = InstaColors.White,
                        border = BorderStroke(1.dp, InstaColors.Border),
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(InstaColors.LavenderTile),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = catIcon,
                                    contentDescription = null,
                                    tint = InstaColors.ElectricViolet,
                                    modifier = Modifier.size(23.dp)
                                )
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(
                                    text = svc.shortTitle.ifBlank { svc.title },
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = InstaColors.PrimaryText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = svc.shortDescription,
                                    fontSize = 12.sp,
                                    lineHeight = 16.sp,
                                    color = InstaColors.SecondaryText,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Column(
                                horizontalAlignment = Alignment.End,
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(
                                    text = topLabel,
                                    fontSize = 10.sp,
                                    color = InstaColors.SecondaryText
                                )
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = InstaColors.LimeHighlight
                                ) {
                                    Text(
                                        text = pillValue,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = InstaColors.PrimaryText,
                                        maxLines = 1,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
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
