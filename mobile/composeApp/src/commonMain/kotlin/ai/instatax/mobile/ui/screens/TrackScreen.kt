package ai.instatax.mobile.ui.screens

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
import ai.instatax.mobile.data.InstaTaxApi
import ai.instatax.mobile.ui.*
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
            InstaTaxApi.trackApplication(ref.trim())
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
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            InstaPageHeader(
                badge = "REAL-TIME MILESTONES",
                title = "Live Filing Tracker",
                subtitle = "Enter your Reference ID to inspect stage progress & assigned coordinator.",
                bottomContent = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = Color.White,
                                modifier = Modifier.weight(1f)
                            ) {
                                TextField(
                                    value = refInput,
                                    onValueChange = { refInput = it },
                                    placeholder = { Text("ITX-2026-8492", fontSize = 13.sp) },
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
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = Color.White.copy(alpha = 0.14f),
                                    onClick = {
                                        refInput = demoRef
                                        fetchTrack(demoRef)
                                    }
                                ) {
                                    Text(
                                        text = demoRef,
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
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
                        .clip(RoundedCornerShape(20.dp))
                        .background(Brush.horizontalGradient(listOf(InstaColors.DeepNight, InstaColors.HeroGlow)))
                        .padding(18.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
                    Text(
                        text = "Filing Timeline",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = InstaColors.Ink,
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
                            modifier = Modifier.width(24.dp).fillMaxHeight()
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(nodeColor.copy(alpha = if (done || active) 0.18f else 0.35f)),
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
                            shape = RoundedCornerShape(16.dp),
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
        }
    }
}
