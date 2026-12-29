package ai.instatax.mobile.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ai.instatax.mobile.data.ApplicationItem
import ai.instatax.mobile.data.DefaultServices
import ai.instatax.mobile.data.ServiceItem
import ai.instatax.mobile.data.UserProfile
import ai.instatax.mobile.ui.*
import instataxmobile.composeapp.generated.resources.Res
import instataxmobile.composeapp.generated.resources.whats_new_banner
import org.jetbrains.compose.resources.painterResource

@Composable
fun HomeScreen(
    user: UserProfile?,
    services: List<ServiceItem>,
    recentApplications: List<ApplicationItem>,
    onOpenService: (ServiceItem) -> Unit,
    onOpenQuickQuote: (String, String) -> Unit,
    onOpenAllServices: (String) -> Unit,
    onBrowseCategory: (String) -> Unit,
    onOpenProfile: () -> Unit,
    onOpenMenu: () -> Unit,
) {
    var searchQuery by remember { mutableStateOf("") }

    val displayName = user?.name
        ?.trim()
        ?.substringBefore(' ')
        ?.takeIf { it.isNotBlank() }
        ?: "John"

    val avatarBitmap = remember(user?.avatarUrl) {
        user?.avatarUrl?.takeIf { it.isNotBlank() }?.let { decodeAvatarImageBitmap(it) }
    }

    val searchMatches = remember(services, searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) {
            emptyList()
        } else {
            services.filter { svc ->
                svc.shortTitle.lowercase().contains(q) ||
                    svc.title.lowercase().contains(q) ||
                    svc.category.lowercase().contains(q) ||
                    svc.badge.lowercase().contains(q) ||
                    svc.shortDescription.lowercase().contains(q)
            }.take(12)
        }
    }

    val featuredFrontendServices = remember(services) {
        val featuredSlugs = listOf(
            "private-limited-company",
            "gst-registration",
            "trademark-registration",
            "udyam-registration",
            "income-tax-return",
            "annual-roc-tax-compliance",
        )
        featuredSlugs.mapNotNull { slug -> services.firstOrNull { it.slug == slug } }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(InstaColors.Background),
        contentPadding = PaddingValues(bottom = 24.dp),
    ) {
        // 1. Purple Top Header (#673EE5) + Overlapping White Pill Search Bar
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(InstaColors.Background)
            ) {
                // Purple backdrop extending down to the vertical midpoint of the search pill
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            brush = androidx.compose.ui.graphics.Brush.verticalGradient(
                                colors = listOf(InstaColors.HeaderPurple, Color(0xFF5128C4))
                            )
                        )
                        .statusBarsPadding()
                        .padding(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 44.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Left Avatar Circle + "Hi, <Name>"
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(11.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable(onClick = onOpenProfile)
                                .padding(end = 8.dp, top = 2.dp, bottom = 2.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .border(2.5.dp, Color.White, CircleShape)
                                    .background(Color.White),
                                contentAlignment = Alignment.Center
                            ) {
                                if (avatarBitmap != null) {
                                    Image(
                                        bitmap = avatarBitmap,
                                        contentDescription = displayName,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize().clip(CircleShape)
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .size(35.dp)
                                            .clip(CircleShape)
                                            .background(InstaColors.HeaderPurple),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Person,
                                            contentDescription = "Profile",
                                            tint = Color.White,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                Text(
                                    text = "Hi, $displayName",
                                    color = Color.White,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = (-0.3).sp
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFF34D399))
                                    )
                                    Text(
                                        text = "Verified Client",
                                        color = Color(0xFFE2D9FF),
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }

                        // Right Hamburger Menu Icon
                        IconButton(
                            onClick = onOpenMenu,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Menu,
                                contentDescription = "Open Menu",
                                tint = Color.White,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                }

                // Overlapping White Pill Search Bar straddling the bottom of the purple header
                Surface(
                    shape = RoundedCornerShape(50),
                    color = InstaColors.White,
                    shadowElevation = 7.dp,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .offset(y = 26.dp)
                        .padding(horizontal = 18.dp)
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "Search",
                            tint = InstaColors.PlaceholderGray,
                            modifier = Modifier.size(22.dp)
                        )
                        BasicTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            singleLine = true,
                            cursorBrush = SolidColor(InstaColors.HeaderPurple),
                            textStyle = TextStyle(
                                fontSize = 15.sp,
                                color = InstaColors.PrimaryText,
                                fontWeight = FontWeight.Medium
                            ),
                            modifier = Modifier.weight(1f),
                            decorationBox = { innerTextField ->
                                Box(contentAlignment = Alignment.CenterStart) {
                                    if (searchQuery.isEmpty()) {
                                        Text(
                                            text = "Search for services...",
                                            fontSize = 15.sp,
                                            color = InstaColors.PlaceholderGray,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    innerTextField()
                                }
                            }
                        )
                        if (searchQuery.isNotEmpty()) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Clear",
                                tint = InstaColors.PlaceholderGray,
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .clickable { searchQuery = "" }
                            )
                        }
                    }
                }
            }

            // Space below overlapping search pill
            Spacer(Modifier.height(46.dp))
        }

        // Live Frontend Search Results when user types in the search pill
        if (searchQuery.trim().isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Matching Services (${searchMatches.size})",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = InstaColors.PrimaryText
                    )
                    Text(
                        text = "View Directory",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = InstaColors.HeaderPurple,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable { onOpenAllServices(searchQuery.trim()) }
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                    )
                }
            }

            if (searchMatches.isEmpty()) {
                item {
                    Box(modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)) {
                        EmptyStateCard(
                            icon = Icons.Rounded.SearchOff,
                            title = "No matching services",
                            subtitle = "Try searching for GST, Trademark, or Pvt Ltd.",
                            ctaLabel = "Browse All Services",
                            onCta = {
                                searchQuery = ""
                                onOpenAllServices("")
                            }
                        )
                    }
                }
            } else {
                items(searchMatches, key = { it.slug }) { svc ->
                    FrontendServiceCompactCard(
                        svc = svc,
                        onClick = { onOpenService(svc) },
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 5.dp)
                    )
                }
            }
        } else {
            // 2. "Our Services" — Exact 4x2 White Rounded-Square Icon Grid
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    Text(
                        text = "Our Services",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = InstaColors.PrimaryText,
                        letterSpacing = (-0.3).sp
                    )

                    DefaultServices.HOME_CATEGORIES.chunked(4).forEach { rowCategories ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            rowCategories.forEach { cat ->
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable { onBrowseCategory(cat.title) }
                                        .padding(vertical = 2.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(9.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(20.dp),
                                        color = InstaColors.White,
                                        border = BorderStroke(1.dp, Color(0xFFE8E3F8)),
                                        shadowElevation = 3.dp,
                                        modifier = Modifier.size(68.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier.fillMaxSize(),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            HomeCategoryLineIcon(
                                                categoryId = cat.id,
                                                tint = InstaColors.IconLinePurple,
                                                modifier = Modifier.size(37.dp)
                                            )
                                        }
                                    }

                                    Text(
                                        text = cat.gridLabel,
                                        fontSize = 11.5.sp,
                                        lineHeight = 15.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = InstaColors.PrimaryText,
                                        textAlign = TextAlign.Center,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 3. "What's new" — Exact Promotional InstaTax.ai Banner Card
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 18.dp, end = 18.dp, top = 22.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "What's new",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = InstaColors.PrimaryText,
                        letterSpacing = (-0.3).sp
                    )

                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color(0xFF281768),
                        shadowElevation = 6.dp,
                        border = BorderStroke(1.5.dp, InstaColors.HeaderPurple.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .clickable { onOpenAllServices("") }
                    ) {
                        Image(
                            painter = painterResource(Res.drawable.whats_new_banner),
                            contentDescription = "InstaTax.ai — Registration to Compliance, We've Got You Covered",
                            contentScale = ContentScale.FillWidth,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // 4. Below-the-fold Popular Services from Frontend Website Catalog
            if (featuredFrontendServices.isNotEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 18.dp, end = 18.dp, top = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SectionHeader(
                            title = "Popular Filings",
                            actionLabel = "View all (${services.size})",
                            onAction = { onOpenAllServices("") }
                        )

                        featuredFrontendServices.forEach { svc ->
                            FrontendServiceCompactCard(
                                svc = svc,
                                onClick = { onOpenService(svc) }
                            )
                        }

                        // Expert CA / CS Consultation Card synced with Frontend Consultation Desk
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = InstaColors.White,
                            shadowElevation = 3.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { onOpenQuickQuote("private-limited-company", "CA / CS Expert Consultation") }
                        ) {
                            Row(
                                modifier = Modifier.padding(15.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(InstaColors.NavySoft),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.SupportAgent,
                                        contentDescription = null,
                                        tint = InstaColors.HeaderPurple,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = "Need filing assistance?",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = InstaColors.PrimaryText
                                    )
                                    Text(
                                        text = "Talk to a CA or CS expert",
                                        fontSize = 12.sp,
                                        color = InstaColors.SecondaryText
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = InstaColors.HeaderPurple
                                ) {
                                    Text(
                                        text = "Consult",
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

@Composable
private fun FrontendServiceCompactCard(
    svc: ServiceItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val (icon, _) = categoryVisuals(svc.category)
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = InstaColors.White,
        shadowElevation = 3.dp,
        border = BorderStroke(1.dp, Color(0xFFEBE6F8)),
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(InstaColors.NavySoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = InstaColors.HeaderPurple,
                    modifier = Modifier.size(24.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = svc.shortTitle.ifBlank { svc.title },
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = InstaColors.PrimaryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = InstaColors.NavySoft.copy(alpha = 0.6f)
                    ) {
                        Text(
                            text = svc.category,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = InstaColors.HeaderPurple,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                    Text(
                        text = svc.timelineDisplay.ifBlank { "100% Online" },
                        fontSize = 11.sp,
                        color = InstaColors.SecondaryText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (svc.startingFeeDisplay.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = InstaColors.NavySoft,
                        border = BorderStroke(1.dp, InstaColors.HeaderPurple.copy(alpha = 0.25f))
                    ) {
                        Text(
                            text = svc.startingFeeDisplay,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = InstaColors.HeaderPurple,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(InstaColors.NavySoft),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = null,
                        tint = InstaColors.HeaderPurple,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}
