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
import androidx.compose.material.icons.rounded.Verified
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
            .background(InstaColors.CanvasBg)
    ) {
        InstaPageHeader(
            badge = "DIRECTORY · ${filtered.size} SERVICES",
            title = "Compliance Directory",
            subtitle = "Incorporation, GST, Trademark, Licenses & Secretarial Filings",
            trailing = {
                IconButton(
                    onClick = onRefresh,
                    colors = IconButtonDefaults.iconButtonColors(containerColor = Color.White.copy(alpha = 0.1f))
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "Refresh services", tint = Color.White)
                }
            },
            bottomContent = {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color.White,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    TextField(
                        value = query,
                        onValueChange = { query = it },
                        placeholder = { Text("Search Pvt Ltd, GST, Trademark, FSSAI...", fontSize = 13.sp, color = InstaColors.Muted) },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = InstaColors.ElectricViolet) },
                        trailingIcon = {
                            if (query.isNotEmpty()) {
                                IconButton(onClick = { query = "" }) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Clear search", tint = InstaColors.Muted, modifier = Modifier.size(18.dp))
                                }
                            }
                        },
                        singleLine = true,
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        )

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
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
                CircularProgressIndicator(color = InstaColors.ElectricViolet)
            }
        } else if (error != null && services.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(error, color = InstaColors.RoseAlert, fontSize = 13.sp)
                    Button(onClick = onRefresh, colors = ButtonDefaults.buttonColors(containerColor = InstaColors.ElectricViolet)) {
                        Text("Retry")
                    }
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    SectionHeader(
                        overline = if (selectedCategory == "All") "ALL MODULES" else selectedCategory.uppercase(),
                        title = "${filtered.size} Filing Services Ready",
                        actionLabel = if (query.isNotBlank() || selectedCategory != "All") "Reset Filters" else null,
                        onAction = {
                            query = ""
                            onSelectCategory("All")
                        }
                    )
                }
                items(filtered, key = { it.slug }) { svc ->
                    val (catIcon, catColor) = categoryVisuals(svc.category)
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .clickable { onSelectService(svc) },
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
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(30.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(catColor.copy(alpha = 0.12f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(catIcon, contentDescription = null, tint = catColor, modifier = Modifier.size(16.dp))
                                    }
                                    Text(
                                        text = svc.category.ifBlank { "Compliance" },
                                        color = catColor,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                                Surface(shape = RoundedCornerShape(8.dp), color = InstaColors.VioletSoft) {
                                    Text(
                                        text = svc.timelineDisplay.ifBlank { "5–10 Days" },
                                        fontSize = 10.sp,
                                        color = InstaColors.DeepViolet,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            Text(
                                text = svc.shortTitle.ifBlank { svc.title },
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = InstaColors.Ink
                            )
                            Text(
                                text = svc.shortDescription,
                                fontSize = 12.sp,
                                color = InstaColors.Muted,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                lineHeight = 17.sp
                            )

                            HorizontalDivider(color = InstaColors.Border)

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Icon(Icons.Rounded.Verified, contentDescription = null, tint = InstaColors.EmeraldMint, modifier = Modifier.size(14.dp))
                                    Text(
                                        text = "CA / CS Verified Scope",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = InstaColors.Muted
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = InstaColors.ElectricViolet
                                ) {
                                    Text(
                                        text = "Scope & Quote",
                                        color = Color.White,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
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
