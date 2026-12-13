package ai.instatax.mobile

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ai.instatax.mobile.data.*
import ai.instatax.mobile.ui.InstaColors
import ai.instatax.mobile.ui.InstaTaxMobileTheme
import ai.instatax.mobile.ui.screens.*
import kotlinx.coroutines.launch

private data class NavTab(val label: String, val icon: ImageVector)

private val TABS = listOf(
    NavTab("Home", Icons.Rounded.Home),
    NavTab("Services", Icons.Rounded.GridView),
    NavTab("Tools", Icons.Rounded.Calculate),
    NavTab("Track", Icons.Rounded.TrackChanges),
    NavTab("Profile", Icons.Rounded.Person),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InstaTaxMobileApp() {
    InstaTaxMobileTheme {
        var currentTab by remember { mutableStateOf(0) }
        var services by remember { mutableStateOf(DefaultServices.ITEMS) }
        var servicesLoading by remember { mutableStateOf(true) }
        var servicesError by remember { mutableStateOf<String?>(null) }

        var selectedCategory by remember { mutableStateOf("All") }
        var selectedToolTab by remember { mutableStateOf(0) }

        var user by remember { mutableStateOf<UserProfile?>(null) }
        var authToken by remember { mutableStateOf("") }
        var localRegisteredClients by remember { mutableStateOf<Map<String, UserProfile>>(emptyMap()) }
        var trackRef by remember { mutableStateOf("ITX-2026-8492") }

        // Bottom Sheet states
        var detailService by remember { mutableStateOf<ServiceItem?>(null) }
        var quoteTarget by remember { mutableStateOf<Pair<String, String>?>(null) }

        val scope = rememberCoroutineScope()

        fun refreshServices() {
            scope.launch {
                servicesLoading = true
                servicesError = null
                InstaTaxApi.getServices()
                    .onSuccess { remoteList ->
                        if (remoteList.isNotEmpty()) {
                            val mergedMap = LinkedHashMap<String, ServiceItem>()
                            DefaultServices.ITEMS.forEach { mergedMap[it.slug] = it }
                            remoteList.forEach { mergedMap[it.slug] = it }
                            services = mergedMap.values.toList()
                        }
                    }
                    .onFailure {
                        servicesError = it.message
                    }
                servicesLoading = false
            }
        }

        LaunchedEffect(Unit) {
            refreshServices()
        }

        Scaffold(
            containerColor = InstaColors.CanvasBg,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                Surface(
                    color = InstaColors.CardWhite,
                    shadowElevation = 0.dp,
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        HorizontalDivider(thickness = 1.dp, color = InstaColors.Border)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .navigationBarsPadding()
                                .height(60.dp)
                                .padding(horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            TABS.forEachIndexed { index, tab ->
                                val selected = currentTab == index
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .clickable { currentTab = index },
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .width(20.dp)
                                            .height(2.5.dp)
                                            .background(
                                                color = if (selected) InstaColors.Ink else Color.Transparent,
                                                shape = RoundedCornerShape(50)
                                            )
                                    )
                                    Spacer(Modifier.height(5.dp))
                                    Icon(
                                        imageVector = tab.icon,
                                        contentDescription = tab.label,
                                        tint = if (selected) InstaColors.Ink else InstaColors.Muted,
                                        modifier = Modifier.size(21.dp)
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = tab.label,
                                        fontSize = 10.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (selected) InstaColors.Ink else InstaColors.Muted,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            Box(modifier = Modifier.fillMaxSize().padding(bottom = innerPadding.calculateBottomPadding())) {
                Crossfade(
                    targetState = currentTab,
                    animationSpec = tween(220),
                    label = "tab_crossfade"
                ) { tabIdx ->
                    when (tabIdx) {
                        0 -> HomeScreen(
                            user = user,
                            services = services,
                            onOpenService = { detailService = it },
                            onOpenQuickQuote = { slug, title -> quoteTarget = slug to title },
                            onNavigateTab = { currentTab = it },
                            onBrowseCategory = { cat ->
                                selectedCategory = cat
                                currentTab = 1
                            },
                            onOpenTool = { toolIdx ->
                                selectedToolTab = toolIdx
                                currentTab = 2
                            }
                        )
                        1 -> ServicesScreen(
                            services = services,
                            loading = servicesLoading,
                            error = servicesError,
                            selectedCategory = selectedCategory,
                            onSelectCategory = { selectedCategory = it },
                            onRefresh = { refreshServices() },
                            onSelectService = { detailService = it }
                        )
                        2 -> ToolsScreen(
                            selectedToolIndex = selectedToolTab,
                            onToolChange = { selectedToolTab = it },
                            onRequestService = { slug, title -> quoteTarget = slug to title }
                        )
                        3 -> TrackScreen(initialRef = trackRef)
                        4 -> AccountScreen(
                            user = user,
                            authToken = authToken,
                            localRegisteredClients = localRegisteredClients,
                            onRegisterLocalClient = { digits, profile ->
                                localRegisteredClients = localRegisteredClients + (digits to profile)
                            },
                            onAuthSuccess = { token, u ->
                                authToken = token
                                user = u
                            },
                            onLogout = {
                                authToken = ""
                                user = null
                            },
                            onTrackApplication = { ref ->
                                trackRef = ref
                                currentTab = 3
                            },
                            onNavigateServices = {
                                currentTab = 1
                            }
                        )
                    }
                }
            }
        }

        // Service Details Modal Sheet (Zero visible rupee clutter — Custom Itemized Scope)
        detailService?.let { svc ->
            ModalBottomSheet(
                onDismissRequest = { detailService = null },
                containerColor = InstaColors.CardWhite
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(shape = RoundedCornerShape(8.dp), color = InstaColors.VioletSoft) {
                            Text(
                                text = svc.category.ifBlank { "Compliance" },
                                color = InstaColors.ElectricViolet,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                        Text(
                            text = svc.timelineDisplay.ifBlank { "5–10 Days" },
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = InstaColors.EmeraldMint
                        )
                    }

                    Text(
                        text = svc.title.ifBlank { svc.shortTitle },
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = InstaColors.Ink
                    )
                    Text(
                        text = svc.fullDescription.ifBlank { svc.shortDescription },
                        fontSize = 13.sp,
                        color = InstaColors.Muted,
                        lineHeight = 19.sp
                    )

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = InstaColors.CanvasBg,
                        border = BorderStroke(1.dp, InstaColors.Border),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Filing Highlights", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = InstaColors.Ink)
                            listOf(
                                "100% online document verification & e-filing",
                                "Reviewed by qualified CA, CS, or legal experts",
                                "Itemized custom quote & govt challans shared upfront",
                            ).forEach { line ->
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = InstaColors.EmeraldMint, modifier = Modifier.size(16.dp))
                                    Text(line, fontSize = 12.sp, color = InstaColors.Ink)
                                }
                            }
                        }
                    }

                    if (svc.packages.isNotEmpty()) {
                        Text("Available Service Tiers", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = InstaColors.Ink)
                        svc.packages.forEach { pkg ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (pkg.popular) InstaColors.VioletSoft else InstaColors.CanvasBg,
                                border = BorderStroke(1.dp, if (pkg.popular) InstaColors.ElectricViolet else InstaColors.Border),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(pkg.name, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = InstaColors.Ink)
                                        Text(pkg.tierLabel, fontSize = 11.sp, color = InstaColors.Muted)
                                    }
                                    Text("Request Quote", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = InstaColors.ElectricViolet)
                                }
                            }
                        }
                    }

                    Button(
                        onClick = {
                            val title = svc.shortTitle.ifBlank { svc.title }
                            val slug = svc.slug
                            detailService = null
                            quoteTarget = slug to title
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = InstaColors.ElectricViolet),
                        modifier = Modifier.fillMaxWidth().height(50.dp)
                    ) {
                        Text("Request Custom Quote & Checklist", fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(20.dp))
                }
            }
        }

        // Instant Quote Submission Bottom Sheet
        quoteTarget?.let { (slug, title) ->
            var fullName by remember(user) { mutableStateOf(user?.name ?: "") }
            var phone by remember(user) { mutableStateOf(user?.phone ?: "") }
            var email by remember(user) { mutableStateOf(user?.email ?: "") }
            var cityState by remember(user) { mutableStateOf(user?.state?.takeIf { it.isNotBlank() } ?: "Bhubaneswar, Odisha") }
            var submitting by remember { mutableStateOf(false) }
            var errMsg by remember { mutableStateOf<String?>(null) }
            var result by remember { mutableStateOf<QuoteResult?>(null) }

            ModalBottomSheet(
                onDismissRequest = { quoteTarget = null },
                containerColor = InstaColors.CardWhite
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Request Quote: $title", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = InstaColors.Ink)

                    if (result != null) {
                        Surface(shape = RoundedCornerShape(14.dp), color = InstaColors.MintSoft, modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("Quote Confirmed!", fontWeight = FontWeight.ExtraBold, color = Color(0xFF065F46))
                                Text("Reference ID: ${result!!.referenceId}", fontSize = 13.sp, color = InstaColors.Ink)
                                if (result!!.linkedApplicationRef.isNotBlank()) {
                                    Text("Tracking ID: ${result!!.linkedApplicationRef}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = InstaColors.ElectricViolet)
                                }
                            }
                        }
                        if (result!!.linkedApplicationRef.isNotBlank()) {
                            Button(
                                onClick = {
                                    trackRef = result!!.linkedApplicationRef
                                    quoteTarget = null
                                    currentTab = 3
                                },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = InstaColors.DeepNight),
                                modifier = Modifier.fillMaxWidth().height(48.dp)
                            ) {
                                Text("Track Live Application")
                            }
                        }
                    } else {
                        OutlinedTextField(
                            value = fullName,
                            onValueChange = { fullName = it },
                            label = { Text("Full Name *") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = phone,
                            onValueChange = { phone = it },
                            label = { Text("Mobile / WhatsApp *") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it },
                            label = { Text("Email Address") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = cityState,
                            onValueChange = { cityState = it },
                            label = { Text("City / State") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (errMsg != null) {
                            Text(errMsg!!, color = InstaColors.RoseAlert, fontSize = 12.sp)
                        }
                        Button(
                            enabled = !submitting,
                            onClick = {
                                scope.launch {
                                    submitting = true
                                    errMsg = null
                                    InstaTaxApi.submitQuote(
                                        QuoteSubmitRequest(
                                            serviceSlug = slug,
                                            serviceTitle = title,
                                            estimatedFeeDisplay = "Custom Quote",
                                            fullName = fullName,
                                            phone = phone,
                                            email = email,
                                            cityState = cityState,
                                        )
                                    ).onSuccess {
                                        result = it
                                    }.onFailure {
                                        errMsg = it.message ?: "Submission failed"
                                    }
                                    submitting = false
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = InstaColors.ElectricViolet),
                            modifier = Modifier.fillMaxWidth().height(50.dp)
                        ) {
                            Text(if (submitting) "Submitting…" else "Request Custom Quote", fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(Modifier.height(20.dp))
                }
            }
        }
    }
}
