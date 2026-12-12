package ai.instatax.mobile.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ai.instatax.mobile.data.ServiceItem
import ai.instatax.mobile.ui.InstaColors

@Composable
fun ServicesScreen(
    services: List<ServiceItem>,
    loading: Boolean,
    error: String?,
    onRefresh: () -> Unit,
    onSelectService: (ServiceItem) -> Unit,
) {
    var query by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }

    val categories = remember(services) {
        listOf("All") + services.map { it.category }.filter { it.isNotBlank() }.distinct()
    }

    val filtered = remember(services, query, selectedCategory) {
        val q = query.trim().lowercase()
        services.filter { svc ->
            val catOk = selectedCategory == "All" || svc.category == selectedCategory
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
        // Search Header
        Surface(color = InstaColors.CardWhite, shadowElevation = 1.dp) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Compliance Directory", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = InstaColors.Ink)
                        Text("${filtered.size} live filings synced with MongoDB", fontSize = 12.sp, color = InstaColors.Muted)
                    }
                    IconButton(onClick = onRefresh) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Refresh services", tint = InstaColors.ElectricViolet)
                    }
                }

                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search GST, Pvt Ltd, Trademark, ISO...", fontSize = 13.sp) },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(categories) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat, fontSize = 12.sp) }
                        )
                    }
                }
            }
        }

        if (loading && services.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    CircularProgressIndicator(color = InstaColors.ElectricViolet)
                    Text("Waking Render API & loading services...", fontSize = 12.sp, color = InstaColors.Muted)
                }
            }
        } else if (error != null && services.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(error, color = InstaColors.RoseAlert, fontSize = 13.sp)
                    Button(onClick = onRefresh) { Text("Retry") }
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filtered, key = { it.slug }) { svc ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectService(svc) },
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = InstaColors.CardWhite),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(shape = RoundedCornerShape(8.dp), color = InstaColors.VioletSoft) {
                                    Text(
                                        text = svc.category.ifBlank { "Service" },
                                        color = InstaColors.ElectricViolet,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                                Text(
                                    text = svc.timelineDisplay.ifBlank { "5–10 Days" },
                                    fontSize = 11.sp,
                                    color = InstaColors.Muted,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            Text(
                                text = svc.shortTitle.ifBlank { svc.title },
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = InstaColors.Ink
                            )
                            Text(
                                text = svc.shortDescription,
                                fontSize = 12.sp,
                                color = InstaColors.Muted,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "From ${svc.startingFeeDisplay.ifBlank { "Custom" }}",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = InstaColors.DeepNight
                                )
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = InstaColors.ElectricViolet
                                ) {
                                    Text(
                                        text = "Details & Quote",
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

