package ai.instatax.mobile.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ai.instatax.mobile.data.ApplicationItem
import ai.instatax.mobile.data.DefaultServices
import ai.instatax.mobile.data.InstaTaxApi
import ai.instatax.mobile.ui.*
import kotlinx.coroutines.launch

@Composable
fun TrackScreen(initialRef: String = "ITX-2026-8492") {
    var refInput by remember(initialRef) { mutableStateOf(initialRef) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var application by remember { mutableStateOf<ApplicationItem?>(null) }
    var uploadedDocs by remember { mutableStateOf<Set<String>>(emptySet()) }
    var offlineSnapshot by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    val doneCount = application?.milestones?.count { it.status.equals("completed", ignoreCase = true) } ?: 0
    val totalCount = application?.milestones?.size?.coerceAtLeast(1) ?: 1
    val progressTarget = if (application != null) (doneCount.toFloat() / totalCount.toFloat()).coerceIn(0.08f, 1f) else 0f
    val animatedProgress by animateFloatAsState(
        targetValue = progressTarget,
        animationSpec = tween(600),
        label = "track_progress"
    )
    val pulseTransition = rememberInfiniteTransition(label = "stage_pulse")
    val activePulse by pulseTransition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.72f,
        animationSpec = infiniteRepeatable(animation = tween(900), repeatMode = RepeatMode.Reverse),
        label = "pulse_alpha"
    )

    fun fetchTrack(ref: String) {
        val cleanRef = ref.trim().uppercase()
        if (cleanRef.isBlank()) return
        scope.launch {
            loading = true
            error = null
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

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(InstaColors.CanvasBg),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            InstaPageHeader(
                badge = "LIVE STATUS",
                title = "Filing Tracker",
                subtitle = "Enter your Reference ID to check milestone progress & documents.",
                bottomContent = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = InstaColors.SurfaceMuted,
                                border = BorderStroke(1.dp, InstaColors.Border),
                                modifier = Modifier.weight(1f)
                            ) {
                                TextField(
                                    value = refInput,
                                    onValueChange = { refInput = it },
                                    placeholder = { Text("ITX-2026-8492", fontSize = 13.sp, color = InstaColors.Muted) },
                                    singleLine = true,
                                    colors = TextFieldDefaults.colors(
                                        focusedContainerColor = InstaColors.SurfaceMuted,
                                        unfocusedContainerColor = InstaColors.SurfaceMuted,
                                        focusedIndicatorColor = Color.Transparent,
                                        unfocusedIndicatorColor = Color.Transparent,
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            Button(
                                onClick = { fetchTrack(refInput) },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = InstaColors.DeepNight),
                                modifier = Modifier.height(54.dp)
                            ) {
                                Icon(Icons.Rounded.Search, contentDescription = "Track", tint = Color.White)
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("ITX-2026-8492", "ITX-2026-8104").forEach { demoRef ->
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = InstaColors.SurfaceMuted,
                                    border = BorderStroke(1.dp, InstaColors.Border),
                                    onClick = {
                                        refInput = demoRef
                                        fetchTrack(demoRef)
                                    }
                                ) {
                                    Text(
                                        text = demoRef,
                                        color = InstaColors.Ink,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            )
        }

        if (loading) {
            item {
                Box(modifier = Modifier.fillMaxWidth().padding(36.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = InstaColors.ElectricViolet)
                }
            }
        } else if (error != null) {
            item {
                Surface(
                    modifier = Modifier.padding(horizontal = 16.dp).fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = Color(0xFFFEF2F2),
                    border = BorderStroke(1.dp, Color(0xFFFECACA))
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = InstaColors.RoseAlert)
                        Text(error!!, color = Color(0xFF991B1B), fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }
        } else if (application != null) {
            val app = application!!

            item {
                Box(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(Brush.horizontalGradient(listOf(InstaColors.DeepNight, InstaColors.HeroGlow)))
                        .padding(18.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(app.referenceId, color = InstaColors.VioletLightText, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Surface(shape = RoundedCornerShape(50), color = InstaColors.EmeraldMint.copy(alpha = 0.22f)) {
                                Text(
                                    text = app.status,
                                    color = Color(0xFF6EE7B7),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Text(app.serviceTitle, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                        if (app.companyProposedName.isNotBlank()) {
                            Text(app.companyProposedName, color = Color(0xFFD5D1E4), fontSize = 13.sp)
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "$doneCount of $totalCount Stages Verified",
                                    color = Color(0xFFCFCBE0),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "${(progressTarget * 100).toInt()}%",
                                    color = Color(0xFF34D399),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                            LinearProgressIndicator(
                                progress = { animatedProgress },
                                color = InstaColors.EmeraldMint,
                                trackColor = Color.White.copy(alpha = 0.14f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(50))
                            )
                        }
                        HorizontalDivider(color = Color.White.copy(alpha = 0.14f))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Advisor: ${app.coordinator.name}", color = Color(0xFFCFCBE0), fontSize = 11.sp)
                            Text("Due: ${app.nextComplianceDue}", color = Color(0xFFFCD34D), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            if (app.milestones.isNotEmpty()) {
                item {
                    SectionHeader(
                        overline = "MILESTONES",
                        title = "Filing Timeline",
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
                itemsIndexed(app.milestones) { idx, m ->
                    val done = m.status.equals("completed", ignoreCase = true)
                    val active = m.status.equals("in_progress", ignoreCase = true)
                    val nodeColor = when {
                        done -> InstaColors.EmeraldMint
                        active -> InstaColors.ElectricViolet
                        else -> Color(0xFFD1CDE2)
                    }

                    Row(
                        modifier = Modifier
                            .padding(horizontal = 16.dp)
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.width(26.dp).fillMaxHeight()
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(
                                        nodeColor.copy(
                                            alpha = when {
                                                done -> 0.18f
                                                active -> activePulse
                                                else -> 0.35f
                                            }
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = when {
                                        done -> Icons.Rounded.CheckCircle
                                        active -> Icons.Rounded.Schedule
                                        else -> Icons.Rounded.RadioButtonUnchecked
                                    },
                                    contentDescription = null,
                                    tint = if (active) Color.White else nodeColor,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            if (idx < app.milestones.lastIndex) {
                                Box(
                                    modifier = Modifier
                                        .width(2.dp)
                                        .weight(1f)
                                        .padding(vertical = 3.dp)
                                        .background(if (done) InstaColors.EmeraldMint.copy(alpha = 0.5f) else InstaColors.Border)
                                )
                            }
                        }

                        Surface(
                            modifier = Modifier.weight(1f).padding(bottom = 10.dp),
                            shape = RoundedCornerShape(12.dp),
                            color = InstaColors.CardWhite,
                            border = BorderStroke(
                                1.dp,
                                if (active) InstaColors.ElectricViolet.copy(alpha = 0.45f) else InstaColors.Border
                            )
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(m.title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = InstaColors.Ink)
                                Text(m.description, fontSize = 12.sp, color = InstaColors.Muted, lineHeight = 16.sp)
                            }
                        }
                    }
                }
            }

            if (app.documents.isNotEmpty()) {
                item {
                    Text(
                        text = "Document Vault",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = InstaColors.Ink,
                        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 4.dp)
                    )
                }
                itemsIndexed(app.documents) { _, doc ->
                    val docId = doc.docKey.ifBlank { doc.title }
                    val isVerified = doc.status.equals("verified", ignoreCase = true) ||
                        doc.status.equals("uploaded", ignoreCase = true) ||
                        uploadedDocs.contains(docId)
                    val statusBg = if (isVerified) InstaColors.MintSoft else Color(0xFFFEF3C7)
                    val statusFg = if (isVerified) Color(0xFF065F46) else Color(0xFF92400E)

                    Surface(
                        modifier = Modifier
                            .padding(horizontal = 16.dp)
                            .fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = InstaColors.CardWhite,
                        border = BorderStroke(1.dp, InstaColors.Border)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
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
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (isVerified) InstaColors.MintSoft else InstaColors.VioletSoft),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (isVerified) Icons.Rounded.TaskAlt else Icons.Rounded.UploadFile,
                                        contentDescription = null,
                                        tint = if (isVerified) InstaColors.EmeraldMint else InstaColors.ElectricViolet,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(doc.title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = InstaColors.Ink)
                                    Surface(shape = RoundedCornerShape(6.dp), color = statusBg) {
                                        Text(
                                            text = if (uploadedDocs.contains(docId)) "SUBMITTED" else doc.status.replace('_', ' ').uppercase(),
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = statusFg,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                            if (!isVerified) {
                                TextButton(onClick = { uploadedDocs = uploadedDocs + docId }) {
                                    Text("Attach KYC", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = InstaColors.ElectricViolet)
                                }
                            }
                        }
                    }
                }
            }

            item {
                Surface(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = InstaColors.VioletSoft,
                    border = BorderStroke(1.dp, InstaColors.ElectricViolet.copy(alpha = 0.25f))
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(InstaColors.ElectricViolet),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.SupportAgent, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "${app.coordinator.name} · ${app.coordinator.role}",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = InstaColors.Ink
                            )
                            Text(
                                text = if (offlineSnapshot) "Offline tracker snapshot · Desk: +91 90906 07089"
                                else "Assigned Filing Desk · +91 90906 07089",
                                fontSize = 11.sp,
                                color = InstaColors.Muted
                            )
                        }
                    }
                }
            }
        }
    }
}
