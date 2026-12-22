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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ai.instatax.mobile.data.ApplicationItem
import ai.instatax.mobile.data.DefaultServices
import ai.instatax.mobile.data.ServiceItem
import ai.instatax.mobile.data.StatutoryNotice
import ai.instatax.mobile.ui.*

@Composable
fun NotificationsScreen(
    notices: List<StatutoryNotice>,
    recentApplications: List<ApplicationItem>,
    services: List<ServiceItem>,
    onMarkAllRead: () -> Unit,
    onMarkRead: (String) -> Unit,
    onOpenService: (ServiceItem) -> Unit,
    onOpenQuickQuote: (String, String) -> Unit,
    onTrackApplication: (String) -> Unit,
) {
    var selectedFilter by remember { mutableStateOf("All") }
    val categories = listOf("All", "GST", "ROC / MCA", "TDS / Payroll", "Income Tax")

    val filteredNotices = remember(notices, selectedFilter) {
        if (selectedFilter == "All") notices
        else notices.filter { it.category.equals(selectedFilter, ignoreCase = true) }
    }

    val unreadCount = remember(notices) { notices.count { it.isUnread } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(InstaColors.Background)
    ) {
        InstaPurpleSectionHeader(
            title = "Notifications",
            subtitle = "Statutory GST, ROC & Income Tax reminders from InstaTax.ai",
            trailing = {
                if (unreadCount > 0) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color.White.copy(alpha = 0.2f),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable(onClick = onMarkAllRead)
                    ) {
                        Text(
                            text = "Mark all read ($unreadCount)",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        )

        LazyRow(
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(categories) { cat ->
                PillSelectorButton(
                    label = cat,
                    selected = selectedFilter == cat,
                    onClick = { selectedFilter = cat }
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 2.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Active order status updates if present
            if (selectedFilter == "All" && recentApplications.isNotEmpty()) {
                items(recentApplications.take(2), key = { "app_${it.referenceId}" }) { app ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = InstaColors.White,
                        shadowElevation = 3.dp,
                        border = BorderStroke(1.dp, InstaColors.HeaderPurple.copy(alpha = 0.22f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onTrackApplication(app.referenceId) }
                    ) {
                        Row(
                            modifier = Modifier.padding(15.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(InstaColors.NavySoft),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Inventory2,
                                    contentDescription = null,
                                    tint = InstaColors.HeaderPurple,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "ORDER UPDATE • ${app.referenceId}",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = InstaColors.HeaderPurple
                                    )
                                    StatusPill(app.status)
                                }
                                Text(
                                    text = app.serviceTitle,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = InstaColors.PrimaryText
                                )
                                Text(
                                    text = "Tap to inspect live milestones or upload KYC documents in Order tracker.",
                                    fontSize = 12.sp,
                                    color = InstaColors.SecondaryText,
                                    lineHeight = 16.sp
                                )
                            }
                        }
                    }
                }
            }

            // Frontend Website Statutory Due Date Alerts
            items(filteredNotices, key = { it.id }) { notice ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = InstaColors.White,
                    shadowElevation = if (notice.isUnread) 3.dp else 1.dp,
                    border = if (notice.isUnread) BorderStroke(1.dp, InstaColors.HeaderPurple.copy(alpha = 0.3f)) else null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable {
                            onMarkRead(notice.id)
                            val matched = services.firstOrNull { it.slug == notice.serviceSlug }
                                ?: DefaultServices.ITEMS.firstOrNull { it.slug == notice.serviceSlug }
                            if (matched != null) {
                                onOpenService(matched)
                            } else {
                                onOpenQuickQuote(notice.serviceSlug, notice.form)
                            }
                        }
                ) {
                    Column(
                        modifier = Modifier.padding(15.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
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
                                if (notice.isUnread) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(InstaColors.HeaderPurple)
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = InstaColors.NavySoft
                                ) {
                                    Text(
                                        text = notice.category,
                                        color = InstaColors.HeaderPurple,
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Event,
                                    contentDescription = null,
                                    tint = InstaColors.SecondaryText,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = "Due: ${notice.due}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = InstaColors.PrimaryText
                                )
                            }
                        }

                        Text(
                            text = notice.form,
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = InstaColors.PrimaryText
                        )

                        Text(
                            text = notice.applicability,
                            fontSize = 12.sp,
                            lineHeight = 17.sp,
                            color = InstaColors.SecondaryText
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Late fee: ${notice.penalty}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFFB91C1C),
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "File Now →",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = InstaColors.HeaderPurple
                            )
                        }
                    }
                }
            }
        }
    }
}

