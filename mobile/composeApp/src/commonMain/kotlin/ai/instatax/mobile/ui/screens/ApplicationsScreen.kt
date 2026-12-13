package ai.instatax.mobile.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.*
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
    // Sub-tabs: 0 -> Live Tracker & Document Vault, 1 -> My Orders & History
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
                        // Offline demo snapshot update when server record has no Mongo _id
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
        InstaPageHeader(
            badge = "APPLICATIONS & ORDERS",
            title = "My Applications",
            subtitle = "Track real-time filing status, upload KYC documents & inspect orders",
            useHeroBg = false,
            bottomContent = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    PillSelectorButton(
                        label = "Live Tracker",
                        selected = subTab == 0,
                        onClick = { subTab = 0 },
                        modifier = Modifier.weight(1f)
                    )
                    PillSelectorButton(
                        label = "My Orders (${orders.size + quotes.size})",
                        selected = subTab == 1,
                        onClick = { subTab = 1 },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        )

        if (subTab == 0) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(top = 14.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Column(
                        modifier = Modifier.padding(horizontal = InstaSpacing.md),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = InstaColors.White,
                            border = BorderStroke(1.dp, InstaColors.Border),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            TextField(
                                value = refInput,
                                onValueChange = { refInput = it },
                                placeholder = { Text("Enter Reference ID (e.g. ITX-2026-8492)", fontSize = 13.sp, color = InstaColors.SecondaryText) },
                                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = InstaColors.PrimaryNavy, modifier = Modifier.size(18.dp)) },
                                singleLine = true,
                                colors = TextFieldDefaults.colors(
                                    focusedContainerColor = InstaColors.White,
                                    unfocusedContainerColor = InstaColors.White,
                                    focusedIndicatorColor = Color.Transparent,
                                    unfocusedIndicatorColor = Color.Transparent,
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        Button(
                            onClick = { fetchTrack(refInput) },
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = InstaColors.AccentOrange),
                            modifier = Modifier.fillMaxWidth().height(46.dp)
                        ) {
                            Text("Track Status", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("ITX-2026-8492", "ITX-2026-8104").forEach { demoRef ->
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = InstaColors.White,
                                    border = BorderStroke(1.dp, InstaColors.Border),
                                    onClick = {
                                        refInput = demoRef
                                        fetchTrack(demoRef)
                                    }
                                ) {
                                    Text(
                                        text = demoRef,
                                        color = InstaColors.PrimaryNavy,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                if (statusFeedback != null) {
                    item {
                        Surface(
                            modifier = Modifier.padding(horizontal = InstaSpacing.md).fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            color = InstaColors.MintSoft,
                            border = BorderStroke(1.dp, InstaColors.Success.copy(alpha = 0.35f))
                        ) {
                            Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = InstaColors.Success, modifier = Modifier.size(18.dp))
                                Text(statusFeedback!!, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF065F46))
                            }
                        }
                    }
                }

                if (loading) {
                    item {
                        Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = InstaColors.PrimaryNavy)
                        }
                    }
                } else if (error != null) {
                    item {
                        Surface(
                            modifier = Modifier.padding(horizontal = InstaSpacing.md).fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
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
                        Surface(
                            modifier = Modifier
                                .padding(horizontal = InstaSpacing.md)
                                .fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = InstaColors.DeepNavy
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(app.referenceId, color = InstaColors.VioletLightText, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    StatusPill(app.status)
                                }
                                Text(app.serviceTitle, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                                if (app.companyProposedName.isNotBlank()) {
                                    Text(app.companyProposedName, color = Color(0xFFD6E2F5), fontSize = 12.sp)
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("$doneCount of $totalCount Stages Complete", color = Color(0xFFD6E2F5), fontSize = 11.sp)
                                        Text("${(progressTarget * 100).toInt()}%", color = InstaColors.AccentOrange, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                    LinearProgressIndicator(
                                        progress = { animatedProgress },
                                        color = InstaColors.Success,
                                        trackColor = Color.White.copy(alpha = 0.16f),
                                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(50))
                                    )
                                }
                                HorizontalDivider(color = Color.White.copy(alpha = 0.15f))
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Advisor: ${app.coordinator.name}", color = Color(0xFFD6E2F5), fontSize = 11.sp)
                                    Text("Due: ${app.nextComplianceDue}", color = InstaColors.AccentOrange, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    if (app.milestones.isNotEmpty()) {
                        item {
                            Surface(
                                modifier = Modifier
                                    .padding(horizontal = InstaSpacing.md)
                                    .fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                color = InstaColors.White,
                                border = BorderStroke(1.dp, InstaColors.Border)
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = "Filing Timeline",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = InstaColors.PrimaryText,
                                        modifier = Modifier.padding(bottom = 10.dp)
                                    )
                                    app.milestones.forEachIndexed { idx, m ->
                                        val done = m.status.equals("completed", ignoreCase = true)
                                        val active = m.status.equals("in_progress", ignoreCase = true) || m.status.equals("action_needed", ignoreCase = true)
                                        val nodeColor = when {
                                            done -> InstaColors.Success
                                            active -> InstaColors.AccentOrange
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
                                                    fontSize = 11.sp,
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
                                title = "Document Vault (PDF / JPG)",
                                modifier = Modifier.padding(horizontal = InstaSpacing.md)
                            )
                        }
                        itemsIndexed(app.documents) { _, doc ->
                            val docIdentifier = doc.docKey.ifBlank { doc.id }
                            val isBusy = uploadingDocKey == docIdentifier
                            val isDone = doc.status.equals("verified", ignoreCase = true) || doc.status.equals("uploaded", ignoreCase = true)
                            Surface(
                                modifier = Modifier
                                    .padding(horizontal = InstaSpacing.md)
                                    .fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp),
                                color = InstaColors.White,
                                border = BorderStroke(1.dp, InstaColors.Border)
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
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
                                                .size(36.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(if (isDone) InstaColors.MintSoft else InstaColors.OrangeSoft),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = if (isDone) Icons.Rounded.TaskAlt else Icons.Rounded.UploadFile,
                                                contentDescription = null,
                                                tint = if (isDone) InstaColors.Success else InstaColors.AccentOrange,
                                                modifier = Modifier.size(18.dp)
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
                                    TextButton(
                                        enabled = !isBusy,
                                        onClick = {
                                            pendingTargetDoc = doc
                                            pickDocument()
                                        }
                                    ) {
                                        Text(
                                            text = if (isBusy) "Uploading…" else if (isDone) "Replace" else "Upload",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = InstaColors.SecondaryBlue
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // Sub-tab 1: My Orders & Applications List
            val filteredOrders = remember(orders, orderFilter) {
                if (orderFilter == "All") orders
                else orders.filter { it.status.equals(orderFilter, ignoreCase = true) }
            }
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(InstaSpacing.md),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        listOf("All", "In Progress", "Action Needed", "Completed").forEach { st ->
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
                            title = if (authToken.isBlank()) "Sign in or search Reference ID" else "No orders found",
                            subtitle = "Start a service request or use Live Tracker with your Reference ID (e.g. ITX-2026-8492).",
                            ctaLabel = "Browse Services",
                            onCta = onNavigateServices
                        )
                    }
                } else {
                    items(filteredOrders, key = { it.referenceId }) { ord ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = InstaColors.White,
                            border = BorderStroke(1.dp, InstaColors.Border),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { selectedOrderSheet = ord }
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(ord.referenceId, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = InstaColors.SecondaryBlue)
                                    StatusPill(ord.status)
                                }
                                Text(ord.serviceTitle, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = InstaColors.PrimaryText)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(ord.packageName.ifBlank { "Standard Scope" }, fontSize = 11.sp, color = InstaColors.SecondaryText)
                                    if (ord.estimatedFeeDisplay.isNotBlank()) {
                                        Text(ord.estimatedFeeDisplay, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = InstaColors.PrimaryNavy)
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
                                shape = RoundedCornerShape(12.dp),
                                color = InstaColors.White,
                                border = BorderStroke(1.dp, InstaColors.Border),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(q.serviceTitle, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = InstaColors.PrimaryText)
                                        Text("${q.referenceId} · ${q.cityState.ifBlank { "India" }}", fontSize = 11.sp, color = InstaColors.SecondaryText)
                                    }
                                    StatusPill(q.status.ifBlank { "New" })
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
                        Text("Configured Scope Fee: ${ord.estimatedFeeDisplay}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = InstaColors.PrimaryNavy)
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
                        subTab = 0
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = InstaColors.PrimaryNavy)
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

