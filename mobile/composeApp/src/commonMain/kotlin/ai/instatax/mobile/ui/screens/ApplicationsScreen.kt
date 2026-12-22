package ai.instatax.mobile.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ai.instatax.mobile.data.*
import ai.instatax.mobile.ui.*
import kotlinx.coroutines.launch

@Composable
fun ApplicationsScreen(
    initialRef: String = "ITX-2026-8492",
    authToken: String,
    orders: List<ApplicationItem>,
    quotes: List<QuoteResult>,
    onOrdersUpdated: (List<ApplicationItem>) -> Unit = {},
    onNavigateServices: () -> Unit = {},
) {
    // Sub-tabs: 0 -> My Orders & Quotes, 1 -> Live Filing Tracker & KYC Vault
    var subTab by remember { mutableStateOf(0) }
    var orderFilter by remember { mutableStateOf("All") }

    var refInput by remember(initialRef) { mutableStateOf(initialRef) }
    var loading by remember { mutableStateOf(false) }
    var uploadingDocKey by remember { mutableStateOf<String?>(null) }
    var statusFeedback by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var application by remember { mutableStateOf<ApplicationItem?>(null) }
    var offlineSnapshot by remember { mutableStateOf(false) }
    var pendingTargetDoc by remember { mutableStateOf<DocumentItem?>(null) }
    var selectedOrderSheet by remember { mutableStateOf<ApplicationItem?>(null) }

    val scope = rememberCoroutineScope()

    val displayOrders = remember(orders) {
        orders.ifEmpty { DefaultServices.DEMO_APPLICATIONS.values.toList() }
    }

    val pickDocument = rememberDocumentPickerLauncher(
        onDocumentSelected = { pickedName, _ ->
            val targetDoc = pendingTargetDoc
            val activeApp = application
            if (targetDoc != null && activeApp != null) {
                scope.launch {
                    uploadingDocKey = targetDoc.docKey.ifBlank { targetDoc.id }
                    error = null
                    statusFeedback = null
                    val docId = targetDoc.id
                    if (docId.isNotBlank() && !offlineSnapshot) {
                        InstaTaxApi.uploadApplicationDocument(activeApp.referenceId, docId, pickedName)
                            .onSuccess { updatedApp ->
                                application = updatedApp
                                onOrdersUpdated(orders.map { if (it.referenceId == updatedApp.referenceId) updatedApp else it })
                                statusFeedback = "Uploaded \"$pickedName\" to ${activeApp.referenceId}."
                            }
                            .onFailure { err ->
                                error = err.message ?: "Unable to upload document."
                            }
                    } else {
                        val updatedDocs = activeApp.documents.map { d ->
                            if (d.docKey == targetDoc.docKey && d.title == targetDoc.title) {
                                d.copy(fileName = pickedName, status = "uploaded", notes = "Uploaded — Pending Review")
                            } else d
                        }
                        application = activeApp.copy(documents = updatedDocs)
                        statusFeedback = "Attached \"$pickedName\" cleanly."
                    }
                    uploadingDocKey = null
                    pendingTargetDoc = null
                }
            }
        },
        onError = { msg ->
            error = msg
            pendingTargetDoc = null
        }
    )

    fun fetchTrack(ref: String) {
        val cleanRef = ref.trim().uppercase()
        if (cleanRef.isBlank()) return
        scope.launch {
            loading = true
            error = null
            statusFeedback = null
            offlineSnapshot = false
            InstaTaxApi.trackApplication(cleanRef)
                .onSuccess { application = it }
                .onFailure {
                    val demoMatch = DefaultServices.DEMO_APPLICATIONS[cleanRef]
                        ?: orders.firstOrNull { it.referenceId.equals(cleanRef, ignoreCase = true) }
                    if (demoMatch != null) {
                        application = demoMatch
                        offlineSnapshot = true
                    } else {
                        application = null
                        error = it.message ?: "Application not found"
                    }
                }
            loading = false
        }
    }

    LaunchedEffect(initialRef) {
        fetchTrack(initialRef)
    }

    val doneCount = application?.milestones?.count { it.status.equals("completed", ignoreCase = true) } ?: 0
    val totalCount = application?.milestones?.size?.coerceAtLeast(1) ?: 1
    val progressTarget = if (application != null) (doneCount.toFloat() / totalCount.toFloat()).coerceIn(0.08f, 1f) else 0f
    val animatedProgress by animateFloatAsState(
        targetValue = progressTarget,
        animationSpec = tween(500),
        label = "app_progress"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(InstaColors.Background)
    ) {
        // Purple Top Header + Sub-Tab Toggle Pills matching the Reference UI
        InstaPurpleSectionHeader(
            title = "My Orders & Filings",
            subtitle = "Manage service orders, track SRN stages & upload KYC documents",
            trailing = {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.White.copy(alpha = 0.2f),
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable(onClick = onNavigateServices)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(15.dp))
                        Text("New Order", color = Color.White, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                    }
                }
            },
            bottomContent = {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    listOf(
                        "My Orders (${displayOrders.size + quotes.size})" to 0,
                        "Live Tracker & Vault" to 1,
                    ).forEach { (label, idx) ->
                        val active = subTab == idx
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (active) Color.White else Color.White.copy(alpha = 0.16f),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(50))
                                .clickable { subTab = idx }
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 9.dp, horizontal = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (active) InstaColors.HeaderPurple else Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        )

        if (subTab == 0) {
            // Sub-tab 0: Clean Orders & Service Requests List
            val filteredOrders = remember(displayOrders, orderFilter) {
                if (orderFilter == "All") displayOrders
                else displayOrders.filter { it.status.equals(orderFilter, ignoreCase = true) }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 14.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(listOf("All", "In Progress", "Action Needed", "Completed")) { st ->
                            PillSelectorButton(
                                label = st,
                                selected = orderFilter == st,
                                onClick = { orderFilter = st }
                            )
                        }
                    }
                }

                if (filteredOrders.isEmpty() && quotes.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.AutoMirrored.Rounded.ReceiptLong,
                            title = "No matching orders",
                            subtitle = "Start a new registration or tax filing from our 68+ online services.",
                            ctaLabel = "Browse Services",
                            onCta = onNavigateServices
                        )
                    }
                } else {
                    items(filteredOrders, key = { it.referenceId }) { ord ->
                        val completedMilestones = ord.milestones.count { it.status.equals("completed", ignoreCase = true) }
                        val totalMilestones = ord.milestones.size.coerceAtLeast(1)

                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = InstaColors.White,
                            shadowElevation = 3.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .clickable {
                                    refInput = ord.referenceId
                                    fetchTrack(ord.referenceId)
                                    subTab = 1
                                }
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
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = InstaColors.NavySoft
                                    ) {
                                        Text(
                                            text = ord.referenceId,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = InstaColors.HeaderPurple,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                    StatusPill(ord.status)
                                }

                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = ord.serviceTitle,
                                        fontSize = 15.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = InstaColors.PrimaryText
                                    )
                                    if (ord.companyProposedName.isNotBlank()) {
                                        Text(
                                            text = ord.companyProposedName,
                                            fontSize = 12.sp,
                                            color = InstaColors.SecondaryText
                                        )
                                    }
                                }

                                if (ord.milestones.isNotEmpty()) {
                                    LinearProgressIndicator(
                                        progress = { (completedMilestones.toFloat() / totalMilestones.toFloat()).coerceIn(0.1f, 1f) },
                                        color = InstaColors.HeaderPurple,
                                        trackColor = InstaColors.Background,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(6.dp)
                                            .clip(RoundedCornerShape(50))
                                    )
                                }

                                HorizontalDivider(color = InstaColors.Border.copy(alpha = 0.7f))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = buildString {
                                            append(ord.packageName.ifBlank { "Standard Filing" })
                                            if (ord.estimatedFeeDisplay.isNotBlank()) {
                                                append(" • ")
                                                append(ord.estimatedFeeDisplay)
                                            }
                                        },
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = InstaColors.SecondaryText
                                    )

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Text(
                                            text = "Track & Upload KYC",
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

                    if (quotes.isNotEmpty()) {
                        item {
                            SectionHeader(overline = "RECENT QUOTES", title = "Service Quote Requests")
                        }
                        items(quotes, key = { it.referenceId }) { q ->
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = InstaColors.White,
                                shadowElevation = 2.dp,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(q.serviceTitle, fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = InstaColors.PrimaryText)
                                        Text("${q.referenceId} · ${q.cityState.ifBlank { "India" }}", fontSize = 11.5.sp, color = InstaColors.SecondaryText)
                                    }
                                    StatusPill(q.status.ifBlank { "Submitted" })
                                }
                            }
                        }
                    }
                }

                // Quick CTA Banner to Place a New Order from the 68+ Frontend Services
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = InstaColors.White,
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable(onClick = onNavigateServices)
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
                                    .background(InstaColors.NavySoft),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AddShoppingCart,
                                    contentDescription = null,
                                    tint = InstaColors.HeaderPurple,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Start a New Filing or Registration",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = InstaColors.PrimaryText
                                )
                                Text(
                                    text = "Explore 68+ business, GST, ITR, ROC & trademark services",
                                    fontSize = 12.sp,
                                    color = InstaColors.SecondaryText
                                )
                            }
                            Icon(
                                imageVector = Icons.Rounded.ChevronRight,
                                contentDescription = null,
                                tint = InstaColors.HeaderPurple
                            )
                        }
                    }
                }
            }
        } else {
            // Sub-tab 1: Live Reference ID Tracker + Milestone Timeline + KYC Document Vault
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 14.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        // Pill Search Box matching Home UI
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = InstaColors.White,
                            shadowElevation = 3.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(start = 16.dp, end = 6.dp),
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
                                    value = refInput,
                                    onValueChange = { refInput = it },
                                    singleLine = true,
                                    cursorBrush = SolidColor(InstaColors.HeaderPurple),
                                    textStyle = TextStyle(
                                        fontSize = 14.sp,
                                        color = InstaColors.PrimaryText,
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    modifier = Modifier.weight(1f),
                                    decorationBox = { inner ->
                                        Box(contentAlignment = Alignment.CenterStart) {
                                            if (refInput.isEmpty()) {
                                                Text(
                                                    text = "Enter Reference ID (e.g. ITX-2026-8492)",
                                                    fontSize = 13.5.sp,
                                                    color = InstaColors.PlaceholderGray
                                                )
                                            }
                                            inner()
                                        }
                                    }
                                )
                                Button(
                                    onClick = { fetchTrack(refInput) },
                                    shape = RoundedCornerShape(50),
                                    colors = ButtonDefaults.buttonColors(containerColor = InstaColors.HeaderPurple),
                                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
                                    modifier = Modifier.height(38.dp)
                                ) {
                                    Text("Track", fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("ITX-2026-8492", "ITX-2026-8104").forEach { demoRef ->
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = InstaColors.White,
                                    border = BorderStroke(1.dp, InstaColors.Border),
                                    onClick = {
                                        refInput = demoRef
                                        fetchTrack(demoRef)
                                    }
                                ) {
                                    Text(
                                        text = demoRef,
                                        color = InstaColors.HeaderPurple,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                if (statusFeedback != null) {
                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = InstaColors.MintSoft,
                            border = BorderStroke(1.dp, InstaColors.Success.copy(alpha = 0.35f))
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = InstaColors.Success, modifier = Modifier.size(18.dp))
                                Text(statusFeedback!!, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF065F46))
                            }
                        }
                    }
                }

                if (loading) {
                    item {
                        Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = InstaColors.HeaderPurple)
                        }
                    }
                } else if (error != null) {
                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = InstaColors.ErrorSoft,
                            border = BorderStroke(1.dp, InstaColors.Error.copy(alpha = 0.35f))
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = InstaColors.Error)
                                Text(error!!, color = Color(0xFF991B1B), fontSize = 12.sp, fontWeight = FontWeight.Medium)
                            }
                        }
                    }
                } else if (application != null) {
                    val app = application!!
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(InstaColors.HeaderPurple, Color(0xFF3E1DA8))
                                    )
                                )
                                .padding(18.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(app.referenceId, color = Color(0xFFE7E0FF), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    Surface(shape = RoundedCornerShape(50), color = Color.White) {
                                        Text(
                                            text = app.status.ifBlank { "In Progress" },
                                            color = InstaColors.HeaderPurple,
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                                Text(app.serviceTitle, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
                                if (app.companyProposedName.isNotBlank()) {
                                    Text(app.companyProposedName, color = Color(0xFFE7E0FF), fontSize = 12.sp)
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("$doneCount of $totalCount Stages Complete", color = Color(0xFFE7E0FF), fontSize = 11.sp)
                                        Text("${(progressTarget * 100).toInt()}%", color = InstaColors.LimeHighlight, fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold)
                                    }
                                    LinearProgressIndicator(
                                        progress = { animatedProgress },
                                        color = InstaColors.LimeHighlight,
                                        trackColor = Color.White.copy(alpha = 0.22f),
                                        modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(50))
                                    )
                                }
                                HorizontalDivider(color = Color.White.copy(alpha = 0.18f))
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Advisor: ${app.coordinator.name}", color = Color(0xFFE7E0FF), fontSize = 11.sp)
                                    Text("Due: ${app.nextComplianceDue}", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    if (app.milestones.isNotEmpty()) {
                        item {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(18.dp),
                                color = InstaColors.White,
                                shadowElevation = 2.dp
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = "Filing Timeline",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = InstaColors.PrimaryText,
                                        modifier = Modifier.padding(bottom = 10.dp)
                                    )
                                    app.milestones.forEachIndexed { idx, m ->
                                        val done = m.status.equals("completed", ignoreCase = true)
                                        val active = m.status.equals("in_progress", ignoreCase = true) || m.status.equals("action_needed", ignoreCase = true)
                                        val nodeColor = when {
                                            done -> InstaColors.Success
                                            active -> InstaColors.HeaderPurple
                                            else -> Color(0xFFCBD5E1)
                                        }
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(IntrinsicSize.Min),
                                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            Column(
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                modifier = Modifier.width(22.dp).fillMaxHeight()
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(20.dp)
                                                        .clip(CircleShape)
                                                        .background(nodeColor.copy(alpha = if (done || active) 0.18f else 0.25f)),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(
                                                        imageVector = when {
                                                            done -> Icons.Rounded.CheckCircle
                                                            active -> Icons.Rounded.Schedule
                                                            else -> Icons.Rounded.RadioButtonUnchecked
                                                        },
                                                        contentDescription = null,
                                                        tint = nodeColor,
                                                        modifier = Modifier.size(15.dp)
                                                    )
                                                }
                                                if (idx < app.milestones.lastIndex) {
                                                    Box(
                                                        modifier = Modifier
                                                            .width(2.dp)
                                                            .weight(1f)
                                                            .padding(vertical = 3.dp)
                                                            .background(if (done) InstaColors.Success.copy(alpha = 0.45f) else InstaColors.Border)
                                                    )
                                                }
                                            }
                                            Column(modifier = Modifier.weight(1f).padding(bottom = if (idx < app.milestones.lastIndex) 14.dp else 0.dp)) {
                                                Text(
                                                    text = m.title,
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (done || active) InstaColors.PrimaryText else InstaColors.SecondaryText
                                                )
                                                Text(
                                                    text = m.description,
                                                    fontSize = 11.5.sp,
                                                    color = InstaColors.SecondaryText,
                                                    lineHeight = 16.sp
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (app.documents.isNotEmpty()) {
                        item {
                            SectionHeader(
                                overline = "DOCUMENT UPLOAD",
                                title = "KYC & Document Vault"
                            )
                        }
                        itemsIndexed(app.documents) { _, doc ->
                            val docIdentifier = doc.docKey.ifBlank { doc.id }
                            val isBusy = uploadingDocKey == docIdentifier
                            val isDone = doc.status.equals("verified", ignoreCase = true) || doc.status.equals("uploaded", ignoreCase = true)
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                color = InstaColors.White,
                                shadowElevation = 2.dp
                            ) {
                                Row(
                                    modifier = Modifier.padding(13.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(40.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(if (isDone) InstaColors.MintSoft else InstaColors.NavySoft),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = if (isDone) Icons.Rounded.TaskAlt else Icons.Rounded.UploadFile,
                                                contentDescription = null,
                                                tint = if (isDone) InstaColors.Success else InstaColors.HeaderPurple,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Text(doc.title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = InstaColors.PrimaryText)
                                            Text(
                                                text = if (doc.fileName.isNotBlank()) "File: ${doc.fileName}" else doc.notes.ifBlank { "PDF or Image (Max 10 MB)" },
                                                fontSize = 11.sp,
                                                color = InstaColors.SecondaryText
                                            )
                                            StatusPill(doc.status.replace('_', ' ').uppercase())
                                        }
                                    }
                                    Button(
                                        enabled = !isBusy,
                                        onClick = {
                                            pendingTargetDoc = doc
                                            pickDocument()
                                        },
                                        shape = RoundedCornerShape(10.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (isDone) InstaColors.NavySoft else InstaColors.HeaderPurple,
                                            contentColor = if (isDone) InstaColors.HeaderPurple else Color.White
                                        ),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                    ) {
                                        Text(
                                            text = if (isBusy) "Uploading…" else if (isDone) "Replace" else "Upload",
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Bold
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

    selectedOrderSheet?.let { ord ->
        AlertDialog(
            onDismissRequest = { selectedOrderSheet = null },
            containerColor = InstaColors.White,
            title = { Text("Order ${ord.referenceId}", fontWeight = FontWeight.Bold, color = InstaColors.PrimaryText) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(ord.serviceTitle, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = InstaColors.PrimaryText)
                    Text("Package: ${ord.packageName.ifBlank { "Standard Scope" }}", fontSize = 12.sp, color = InstaColors.SecondaryText)
                    if (ord.estimatedFeeDisplay.isNotBlank()) {
                        Text("Fee: ${ord.estimatedFeeDisplay}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = InstaColors.HeaderPurple)
                    }
                    Text("State: ${ord.state.ifBlank { "India" }}", fontSize = 12.sp, color = InstaColors.SecondaryText)
                    Text("Coordinator: ${ord.coordinator.name}", fontSize = 12.sp, color = InstaColors.SecondaryText)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        refInput = ord.referenceId
                        fetchTrack(ord.referenceId)
                        selectedOrderSheet = null
                        subTab = 1
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = InstaColors.HeaderPurple)
                ) {
                    Text("Open Tracker & Docs")
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedOrderSheet = null }) {
                    Text("Close")
                }
            }
        )
    }
}
