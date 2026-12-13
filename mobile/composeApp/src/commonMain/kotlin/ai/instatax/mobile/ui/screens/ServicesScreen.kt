package ai.instatax.mobile.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ai.instatax.mobile.data.ServiceItem
import ai.instatax.mobile.ui.*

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

    val categories = remember(services) {
        listOf("All") + services.map { it.category }.filter { it.isNotBlank() }.distinct()
    }

    val filtered = remember(services, query, selectedCategory) {
        val q = query.trim().lowercase()
        services.filter { svc ->
            val catOk = selectedCategory == "All" || svc.category.equals(selectedCategory, ignoreCase = true)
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
            .background(InstaColors.Background)
    ) {
        InstaLightHeader(
            title = "Our Services",
            subtitle = "${filtered.size} verified registrations, tax & legal filings",
            trailing = {
                IconButton(
                    onClick = onRefresh,
                    colors = IconButtonDefaults.iconButtonColors(containerColor = InstaColors.Background),
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "Refresh services", tint = InstaColors.PrimaryNavy, modifier = Modifier.size(18.dp))
                }
            },
            bottomContent = {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = InstaColors.Background,
                    border = BorderStroke(1.dp, InstaColors.Border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    TextField(
                        value = query,
                        onValueChange = { query = it },
                        placeholder = { Text("Search services (e.g. GST, ITR, Company...)", fontSize = 13.sp, color = InstaColors.SecondaryText) },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = InstaColors.AccentOrange, modifier = Modifier.size(18.dp)) },
                        trailingIcon = {
                            if (query.isNotEmpty()) {
                                IconButton(onClick = { query = "" }) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Clear search", tint = InstaColors.SecondaryText, modifier = Modifier.size(18.dp))
                                }
                            }
                        },
                        singleLine = true,
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = InstaColors.Background,
                            unfocusedContainerColor = InstaColors.Background,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        )

        LazyRow(
            contentPadding = PaddingValues(horizontal = InstaSpacing.md, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(categories) { cat ->
                PillSelectorButton(
                    label = cat,
                    selected = selectedCategory.equals(cat, ignoreCase = true),
                    onClick = { onSelectCategory(cat) }
                )
            }
        }

        if (loading && services.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = InstaColors.AccentOrange)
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
                    subtitle = "Try clearing your search or selecting All.",
                    ctaLabel = "Reset Filters",
                    onCta = {
                        query = ""
                        onSelectCategory("All")
                    }
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(start = InstaSpacing.md, end = InstaSpacing.md, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filtered, key = { it.slug }) { svc ->
                    val (catIcon, catColor) = categoryVisuals(svc.category)
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onSelectService(svc) },
                        shape = RoundedCornerShape(14.dp),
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
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(catColor.copy(alpha = 0.12f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(catIcon, contentDescription = null, tint = catColor, modifier = Modifier.size(22.dp))
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(
                                    text = svc.shortTitle.ifBlank { svc.title },
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = InstaColors.PrimaryText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = svc.shortDescription,
                                    fontSize = 12.sp,
                                    color = InstaColors.SecondaryText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (svc.timelineDisplay.isNotBlank()) {
                                Surface(shape = RoundedCornerShape(50), color = InstaColors.NavySoft) {
                                    Text(
                                        text = svc.timelineDisplay,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = InstaColors.AccentOrange,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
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
