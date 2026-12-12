package ai.instatax.mobile

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
    NavTab("Account", Icons.Rounded.Person),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InstaTaxMobileApp() {
    InstaTaxMobileTheme {
        var currentTab by remember { mutableStateOf(0) }
        var services by remember { mutableStateOf<List<ServiceItem>>(emptyList()) }
        var servicesLoading by remember { mutableStateOf(true) }
        var servicesError by remember { mutableStateOf<String?>(null) }
        var backendConnected by remember { mutableStateOf(false) }

        var user by remember { mutableStateOf<UserProfile?>(null) }
        var trackRef by remember { mutableStateOf("ITX-2026-8492") }

        // Bottom Sheet states
        var detailService by remember { mutableStateOf<ServiceItem?>(null) }
        var quoteTarget by remember { mutableStateOf<Pair<String, String>?>(null) }

        val scope = rememberCoroutineScope()

        fun refreshServices() {
            scope.launch {
                servicesLoading = true
                servicesError = null
                InstaTaxApi.checkHealth().onSuccess { backendConnected = it.ok }
                InstaTaxApi.getServices()
                    .onSuccess {
                        services = it
                        backendConnected = true
                    }
                    .onFailure {
                        servicesError = it.message ?: "Unable to connect to Render API"
                    }
                servicesLoading = false
            }
        }

        LaunchedEffect(Unit) {
            refreshServices()
        }

        Scaffold(
            containerColor = InstaColors.CanvasBg,
            bottomBar = {
                NavigationBar(containerColor = InstaColors.CardWhite, tonalElevation = 4.dp) {
                    TABS.forEachIndexed { index, tab ->
                        NavigationBarItem(
                            selected = currentTab == index,
                            onClick = { currentTab = index },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label, fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = InstaColors.ElectricViolet,
                                selectedTextColor = InstaColors.ElectricViolet,
                                indicatorColor = InstaColors.VioletSoft,
                                unselectedIconColor = InstaColors.Muted,
                                unselectedTextColor = InstaColors.Muted,
                            )
                        )
                    }
                }
            }
        ) { innerPadding ->
            Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                when (currentTab) {
                    0 -> HomeScreen(
                        user = user,
                        services = services,
                        servicesLoading = servicesLoading,
                        backendConnected = backendConnected,
                        onOpenService = { detailService = it },
                        onOpenQuickQuote = { slug, title -> quoteTarget = slug to title },
                        onNavigateTab = { currentTab = it }
                    )
                    1 -> ServicesScreen(
                        services = services,
                        loading = servicesLoading,
                        error = servicesError,
                        onRefresh = { refreshServices() },
                        onSelectService = { detailService = it }
                    )
                    2 -> ToolsScreen(
                        onRequestService = { slug, title -> quoteTarget = slug to title }
                    )
                    3 -> TrackScreen(initialRef = trackRef)
                    4 -> AccountScreen(
                        user = user,
                        onAuthSuccess = { _, u -> user = u },
                        onLogout = { user = null }
                    )
                }
            }
        }

        // Service Details Bottom Sheet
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
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(shape = RoundedCornerShape(8.dp), color = InstaColors.VioletSoft) {
                        Text(
                            text = svc.category,
                            color = InstaColors.ElectricViolet,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Text(svc.title.ifBlank { svc.shortTitle }, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = InstaColors.Ink)
                    Text(
                        text = svc.fullDescription.ifBlank { svc.shortDescription },
                        fontSize = 13.sp,
                        color = InstaColors.Muted,
                        lineHeight = 19.sp
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Starting Fee", fontSize = 11.sp, color = InstaColors.Muted)
                            Text(svc.startingFeeDisplay.ifBlank { "Custom" }, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = InstaColors.ElectricViolet)
                        }
                        Column {
                            Text("Timeline", fontSize = 11.sp, color = InstaColors.Muted)
                            Text(svc.timelineDisplay.ifBlank { "5–10 Days" }, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = InstaColors.Ink)
                        }
                    }

                    if (svc.packages.isNotEmpty()) {
                        Text("Packages", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = InstaColors.Ink)
                        svc.packages.forEach { pkg ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = InstaColors.CanvasBg,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("${pkg.name} (${pkg.tierLabel})", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                    Text(pkg.feeDisplay, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = InstaColors.ElectricViolet)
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
                        Text("Request Instant Quote", fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(20.dp))
                }
            }
        }

        // Instant Quote Submission Bottom Sheet (Posts live to Render -> Admin Panel!)
        quoteTarget?.let { (slug, title) ->
            var fullName by remember(user) { mutableStateOf(user?.name ?: "") }
            var phone by remember(user) { mutableStateOf(user?.phone ?: "") }
            var cityState by remember { mutableStateOf("Bhubaneswar, Odisha") }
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
                                Text("Quote ID: ${result!!.referenceId}", fontSize = 13.sp, color = InstaColors.Ink)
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
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = phone,
                            onValueChange = { phone = it },
                            label = { Text("Phone / WhatsApp *") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = cityState,
                            onValueChange = { cityState = it },
                            label = { Text("City / State") },
                            singleLine = true,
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
                                            estimatedFeeDisplay = "₹2,899*",
                                            fullName = fullName,
                                            phone = phone,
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
                            Text(if (submitting) "Submitting..." else "Submit Quote Request", fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(Modifier.height(20.dp))
                }
            }
        }
    }
}

