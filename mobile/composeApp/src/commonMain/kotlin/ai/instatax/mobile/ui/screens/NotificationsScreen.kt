package ai.instatax.mobile.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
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
            subtitle = "Statutory tax & compliance reminders",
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

        if (filteredNotices.isEmpty() && (selectedFilter != "All" || recentApplications.isEmpty())) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                EmptyStateCard(
                    icon = Icons.Rounded.NotificationsNone,
                    title = "No notifications in $selectedFilter",
                    subtitle = "You are all caught up with your compliance reminders!",
                    ctaLabel = "View All Notifications",
                    onCta = { selectedFilter = "All" }
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 2.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Active order status updates if present
                if (selectedFilter == "All" && recentApplications.isNotEmpty()) {
                    items(recentApplications.take(1), key = { "app_${it.referenceId}" }) { app ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = InstaColors.White,
                            shadowElevation = 3.dp,
                            border = BorderStroke(1.dp, InstaColors.HeaderPurple.copy(alpha = 0.25f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { onTrackApplication(app.referenceId) }
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(14.dp))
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
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "ORDER STATUS • ${app.referenceId}",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = InstaColors.HeaderPurple
                                        )
                                        StatusPill(app.status)
                                    }
                                    Text(
                                        text = app.serviceTitle,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = InstaColors.PrimaryText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "Tap to view status & upload documents.",
                                        fontSize = 11.5.sp,
                                        color = InstaColors.SecondaryText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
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

                // Statutory Due Date Alerts
                items(filteredNotices, key = { it.id }) { notice ->
                    ModernNotificationTile(
                        notice = notice,
                        onClick = {
                            onMarkRead(notice.id)
                            val matched = services.firstOrNull { it.slug == notice.serviceSlug }
                                ?: DefaultServices.ITEMS.firstOrNull { it.slug == notice.serviceSlug }
                            if (matched != null) {
                                onOpenService(matched)
                            } else {
                                onOpenQuickQuote(notice.serviceSlug, notice.form)
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun ModernNotificationTile(
    notice: StatutoryNotice,
    onClick: () -> Unit,
) {
    val (icon, bgColor, iconTint) = when (notice.category.uppercase()) {
        "GST" -> Triple(Icons.AutoMirrored.Rounded.ReceiptLong, Color(0xFFEFF6FF), Color(0xFF2563EB))
        "ROC / MCA" -> Triple(Icons.Rounded.Business, Color(0xFFF3E8FF), Color(0xFF7C3AED))
        "TDS / PAYROLL" -> Triple(Icons.Rounded.AccountBalance, Color(0xFFFEF3C7), Color(0xFFD97706))
        else -> Triple(Icons.Rounded.Description, Color(0xFFD1FAE5), Color(0xFF059669))
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = InstaColors.White,
        shadowElevation = if (notice.isUnread) 3.dp else 1.dp,
        border = BorderStroke(1.dp, if (notice.isUnread) InstaColors.HeaderPurple.copy(alpha = 0.3f) else Color(0xFFECE7FA)),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(bgColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(23.dp)
                    )
                }
                if (notice.isUnread) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = 2.dp, y = (-2).dp)
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(InstaColors.HeaderPurple)
                            .border(1.5.dp, Color.White, CircleShape)
                    )
                }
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
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = bgColor
                    ) {
                        Text(
                            text = notice.category,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = iconTint,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                    Text(
                        text = "Due: ${notice.due}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = InstaColors.HeaderPurple
                    )
                }

                Text(
                    text = notice.form,
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = InstaColors.PrimaryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = notice.applicability,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    color = InstaColors.SecondaryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(Modifier.height(2.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Penalty: ${notice.penalty}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFDC2626),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = InstaColors.HeaderPurple
                    ) {
                        Text(
                            text = "File Now",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp)
                        )
                    }
                }
            }
        }
    }
}
