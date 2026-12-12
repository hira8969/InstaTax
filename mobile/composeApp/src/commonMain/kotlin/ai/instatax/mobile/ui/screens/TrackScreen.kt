package ai.instatax.mobile.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.HourglassBottom
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Search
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
import ai.instatax.mobile.data.InstaTaxApi
import ai.instatax.mobile.ui.InstaColors
import kotlinx.coroutines.launch

@Composable
fun TrackScreen(initialRef: String = "ITX-2026-8492") {
    var refInput by remember(initialRef) { mutableStateOf(initialRef) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var application by remember { mutableStateOf<ApplicationItem?>(null) }
    val scope = rememberCoroutineScope()

    fun fetchTrack(ref: String) {
        if (ref.isBlank()) return
        scope.launch {
            loading = true
            error = null
            InstaTaxApi.trackApplication(ref)
                .onSuccess { application = it }
                .onFailure {
                    application = null
                    error = it.message ?: "Application not found"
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
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Live Filing Tracker", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = InstaColors.Ink)
                Text("Enter your InstaTax Reference ID to view real-time milestones from MongoDB", fontSize = 12.sp, color = InstaColors.Muted)

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = refInput,
                        onValueChange = { refInput = it },
                        placeholder = { Text("ITX-2026-8492") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = { fetchTrack(refInput) },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = InstaColors.ElectricViolet),
                        modifier = Modifier.height(54.dp)
                    ) {
                        Icon(Icons.Rounded.Search, contentDescription = "Track")
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("ITX-2026-8492", "ITX-2026-8104").forEach { demoRef ->
                        SuggestionChip(
                            onClick = {
                                refInput = demoRef
                                fetchTrack(demoRef)
                            },
                            label = { Text(demoRef, fontSize = 11.sp, fontWeight = FontWeight.SemiBold) }
                        )
                    }
                }
            }
        }

        if (loading) {
            item {
                Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = InstaColors.ElectricViolet)
                }
            }
        } else if (error != null) {
            item {
                Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFFFEE2E2))) {
                    Text(
                        text = error!!,
                        color = Color(0xFF991B1B),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else if (application != null) {
            val app = application!!
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = InstaColors.DeepNight),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(app.referenceId, color = Color(0xFFB49DFF), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Surface(shape = RoundedCornerShape(50), color = InstaColors.EmeraldMint.copy(alpha = 0.2f)) {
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
                    Text("Filing Milestones", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = InstaColors.Ink)
                }
                items(app.milestones) { m ->
                    val isDone = m.status == "completed"
                    val isActive = m.status == "in_progress" || m.status == "action_needed"
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = InstaColors.CardWhite),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            isDone -> InstaColors.MintSoft
                                            isActive -> InstaColors.VioletSoft
                                            else -> Color(0xFFF1F5F9)
                                        }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = when {
                                        isDone -> Icons.Rounded.CheckCircle
                                        isActive -> Icons.Rounded.HourglassBottom
                                        else -> Icons.Rounded.RadioButtonUnchecked
                                    },
                                    contentDescription = null,
                                    tint = when {
                                        isDone -> InstaColors.EmeraldMint
                                        isActive -> InstaColors.ElectricViolet
                                        else -> InstaColors.Muted
                                    },
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Stage ${m.stage}: ${m.title}", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = InstaColors.Ink)
                                Text(m.description, fontSize = 12.sp, color = InstaColors.Muted)
                            }
                        }
                    }
                }
            }

            if (app.documents.isNotEmpty()) {
                item {
                    Text("Document Checklist", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = InstaColors.Ink)
                }
                items(app.documents) { doc ->
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = InstaColors.CardWhite),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(doc.title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = InstaColors.Ink)
                                if (doc.notes.isNotBlank()) {
                                    Text(doc.notes, fontSize = 11.sp, color = InstaColors.Muted)
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (doc.status == "verified") InstaColors.MintSoft else Color(0xFFFEF3C7)
                            ) {
                                Text(
                                    text = doc.status.replace('_', ' ').uppercase(),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (doc.status == "verified") Color(0xFF065F46) else Color(0xFF92400E),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

