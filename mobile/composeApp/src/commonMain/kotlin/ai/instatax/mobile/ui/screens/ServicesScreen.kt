package ai.instatax.mobile.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ai.instatax.mobile.data.DefaultServices
import ai.instatax.mobile.data.ServiceItem
import ai.instatax.mobile.ui.*

@Composable
fun ServicesScreen(
    services: List<ServiceItem>,
    loading: Boolean,
    error: String?,
    selectedCategory: String,
    initialQuery: String = "",
    onSelectCategory: (String) -> Unit,
    onRefresh: () -> Unit,
    onSelectService: (ServiceItem) -> Unit,
    onBack: (() -> Unit)? = null,
) {
    var query by remember(initialQuery) { mutableStateOf(initialQuery) }

    val filterCategories = remember {
        listOf("All Services") + DefaultServices.HOME_CATEGORIES.map { it.title }
    }

    val activeCategory = remember(selectedCategory) {
        if (selectedCategory.isBlank() || selectedCategory.equals("All", ignoreCase = true) || selectedCategory.equals("All Services", ignoreCase = true)) {
            "All Services"
        } else {
            DefaultServices.HOME_CATEGORIES.firstOrNull {
                it.title.equals(selectedCategory, ignoreCase = true) || it.id.equals(selectedCategory, ignoreCase = true)
            }?.title ?: selectedCategory
        }
    }

    val activeMeta = remember(activeCategory) {
        DefaultServices.HOME_CATEGORIES.firstOrNull { it.title.equals(activeCategory, ignoreCase = true) }
    }

    val filtered = remember(services, query, activeCategory) {
        val q = query.trim().lowercase()
        services.filter { svc ->
            val catOk = DefaultServices.matchesHomeCategory(svc, activeCategory)
            val qOk = q.isEmpty() ||
                svc.shortTitle.lowercase().contains(q) ||
                svc.title.lowercase().contains(q) ||
                svc.shortDescription.lowercase().contains(q) ||
                svc.badge.lowercase().contains(q) ||
                svc.category.lowercase().contains(q)
            catOk && qOk
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(InstaColors.Background)
    ) {
        // 1. Purple Top Header + Overlapping White Pill Search Bar matching Home UI
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(InstaColors.Background)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(InstaColors.HeaderPurple)
                    .statusBarsPadding()
                    .padding(start = 18.dp, end = 18.dp, top = 14.dp, bottom = 42.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        if (onBack != null) {
                            Surface(
                                shape = CircleShape,
                                color = Color.White.copy(alpha = 0.18f),
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .clickable(onClick = onBack)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                        contentDescription = "Back",
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                        Column {
                            Text(
                                text = if (activeCategory == "All Services") "Our Services" else activeCategory,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = activeMeta?.subtitle ?: "${filtered.size} online registrations, tax & compliance services",
                                fontSize = 12.sp,
                                color = Color(0xFFE7E0FF),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    IconButton(
                        onClick = onRefresh,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Sync services",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(50),
                color = InstaColors.White,
                shadowElevation = 6.dp,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .offset(y = 25.dp)
                    .padding(horizontal = 18.dp)
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = InstaColors.PlaceholderGray,
                        modifier = Modifier.size(20.dp)
                    )
                    BasicTextField(
                        value = query,
                        onValueChange = { query = it },
                        singleLine = true,
                        cursorBrush = SolidColor(InstaColors.HeaderPurple),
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
                                        text = "Search for services...",
                                        fontSize = 14.sp,
                                        color = InstaColors.PlaceholderGray,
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
                            tint = InstaColors.PlaceholderGray,
                            modifier = Modifier
                                .size(18.dp)
                                .clip(CircleShape)
                                .clickable { query = "" }
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(34.dp))

        // 2. Horizontal Category Chips matching the 8 Home Categories
        LazyRow(
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(filterCategories) { tab ->
                PillSelectorButton(
                    label = tab,
                    selected = activeCategory.equals(tab, ignoreCase = true),
                    onClick = { onSelectCategory(if (tab == "All Services") "All" else tab) }
                )
            }
        }

        // 3. Service Directory Cards pulled from Frontend Catalog + Live API
        if (loading && services.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = InstaColors.HeaderPurple)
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
                    subtitle = "Try clearing your search or selecting All Services.",
                    ctaLabel = "Reset Filters",
                    onCta = {
                        query = ""
                        onSelectCategory("All")
                    }
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 6.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filtered, key = { it.slug }) { svc ->
                    val matchedHomeCat = remember(svc.slug) {
                        DefaultServices.HOME_CATEGORIES.firstOrNull { svc.slug in it.slugs }
                    }

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onSelectService(svc) },
                        shape = RoundedCornerShape(16.dp),
                        color = InstaColors.White,
                        shadowElevation = 3.dp,
                    ) {
                        Column(
                            modifier = Modifier.padding(15.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = InstaColors.Background,
                                    modifier = Modifier.size(50.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        if (matchedHomeCat != null) {
                                            HomeCategoryLineIcon(
                                                categoryId = matchedHomeCat.id,
                                                tint = InstaColors.IconLinePurple,
                                                modifier = Modifier.size(30.dp)
                                            )
                                        } else {
                                            val (catIcon, _) = categoryVisuals(svc.category)
                                            Icon(
                                                imageVector = catIcon,
                                                contentDescription = null,
                                                tint = InstaColors.HeaderPurple,
                                                modifier = Modifier.size(24.dp)
                                            )
                                        }
                                    }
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
                                        text = svc.badge.ifBlank { svc.category },
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = InstaColors.HeaderPurple,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                if (svc.startingFeeDisplay.isNotBlank()) {
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = "Starts at",
                                            fontSize = 10.sp,
                                            color = InstaColors.SecondaryText
                                        )
                                        Text(
                                            text = svc.startingFeeDisplay,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = InstaColors.HeaderPurple
                                        )
                                    }
                                }
                            }

                            Text(
                                text = svc.shortDescription,
                                fontSize = 12.sp,
                                lineHeight = 17.sp,
                                color = InstaColors.SecondaryText,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )

                            HorizontalDivider(color = InstaColors.Border.copy(alpha = 0.7f))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Schedule,
                                        contentDescription = null,
                                        tint = InstaColors.SecondaryText,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = svc.timelineDisplay.ifBlank { "5–10 Working Days*" },
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = InstaColors.SecondaryText
                                    )
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text(
                                        text = "View Scope & Apply",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = InstaColors.HeaderPurple
                                    )
                                    Icon(
                                        imageVector = Icons.Rounded.ChevronRight,
                                        contentDescription = null,
                                        tint = InstaColors.HeaderPurple,
                                        modifier = Modifier.size(16.dp)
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
