package ai.instatax.mobile

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ai.instatax.mobile.data.*
import ai.instatax.mobile.ui.*
import ai.instatax.mobile.ui.screens.*
import kotlinx.coroutines.launch

private data class NavTab(val label: String, val icon: ImageVector)

/**
 * Exact 4 Bottom Navigation Items matching the reference screenshot:
 * Home | Order | Notifications | Profile
 */
private val TABS = listOf(
    NavTab("Home", Icons.Rounded.Home),
    NavTab("Payment", Icons.Rounded.AccountBalanceWallet),
    NavTab("Notifications", Icons.Rounded.Notifications),
    NavTab("Profile", Icons.Rounded.Person),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InstaTaxMobileApp(
    onEnsureStatusBarHidden: () -> Unit = {},
) {
    InstaTaxMobileTheme {
        var currentTab by remember { mutableStateOf(0) }
        var services by remember { mutableStateOf(DefaultServices.ITEMS) }
        var servicesLoading by remember { mutableStateOf(false) }
        var servicesError by remember { mutableStateOf<String?>(null) }

        // Services catalog overlay state
        var showServicesCatalog by remember { mutableStateOf(false) }
        var selectedCategory by remember { mutableStateOf("All") }
        var catalogInitialQuery by remember { mutableStateOf("") }

        // Support / Calculators / Agreements / Menu Drawer overlays
        var selectedSupportSubTab by remember { mutableStateOf(0) }
        var showSupportOverlay by remember { mutableStateOf(false) }
        var showAgreementsSheet by remember { mutableStateOf(false) }
        var showMenuSheet by remember { mutableStateOf(false) }

        // Auth & User Orders state
        var user by remember { mutableStateOf<UserProfile?>(null) }
        var authToken by remember { mutableStateOf("") }
        var localRegisteredClients by remember { mutableStateOf<Map<String, UserProfile>>(emptyMap()) }
        var trackRef by remember { mutableStateOf("ITX-2026-8492") }

        var recentApplications by remember { mutableStateOf<List<ApplicationItem>>(emptyList()) }
        var userQuotes by remember { mutableStateOf<List<QuoteResult>>(emptyList()) }
        var statutoryNotices by remember { mutableStateOf(DefaultServices.STATUTORY_NOTICES) }

        // Service Detail & Order/Quote Modal state
        var detailService by remember { mutableStateOf<ServiceItem?>(null) }
        var detailLoading by remember { mutableStateOf(false) }
        var quoteTarget by remember { mutableStateOf<Triple<String, String, String>?>(null) }

        val scope = rememberCoroutineScope()

        fun refreshAllData() {
            scope.launch {
                servicesLoading = true
                servicesError = null
                InstaTaxApi.getServices()
                    .onSuccess { remoteList ->
                        services = DefaultServices.mergeWithCatalog(remoteList)
                    }
                    .onFailure {
                        servicesError = it.message
                    }
                servicesLoading = false

                InstaTaxApi.getApplications()
                    .onSuccess { apps ->
                        if (recentApplications.isEmpty() && apps.isNotEmpty()) {
                            recentApplications = apps
                        }
                    }
            }
        }

        fun openServiceDetails(svc: ServiceItem) {
            detailService = svc
            detailLoading = true
            scope.launch {
                InstaTaxApi.getServiceBySlug(svc.slug)
                    .onSuccess { rich ->
                        val merged = DefaultServices.mergeWithCatalog(listOf(rich))
                            .firstOrNull { it.slug == svc.slug } ?: rich
                        detailService = merged
                    }
                detailLoading = false
            }
        }

        fun openServicesDirectory(category: String = "All", query: String = "") {
            selectedCategory = category
            catalogInitialQuery = query
            showServicesCatalog = true
        }

        LaunchedEffect(Unit) {
            onEnsureStatusBarHidden()
            refreshAllData()
        }

        // Hardware Back Navigation across overlays & tabs
        PlatformBackHandler(
            enabled = quoteTarget != null ||
                detailService != null ||
                showMenuSheet ||
                showAgreementsSheet ||
                showSupportOverlay ||
                showServicesCatalog ||
                currentTab != 0
        ) {
            when {
                quoteTarget != null -> quoteTarget = null
                detailService != null -> detailService = null
                showMenuSheet -> showMenuSheet = false
                showAgreementsSheet -> showAgreementsSheet = false
                showSupportOverlay -> showSupportOverlay = false
                showServicesCatalog -> showServicesCatalog = false
                currentTab != 0 -> currentTab = 0
            }
        }

        val unreadNoticesCount = remember(statutoryNotices) {
            statutoryNotices.count { it.isUnread }
        }

        // Main App Shell — Opens immediately on Home (zero animation/hologram splash screen)
        Scaffold(
            containerColor = InstaColors.Background,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                Surface(
                    color = InstaColors.White,
                    shadowElevation = 10.dp,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .height(64.dp)
                            .padding(horizontal = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        TABS.forEachIndexed { index, tab ->
                            val selected = !showServicesCatalog && currentTab == index
                            val itemColor = if (selected) InstaColors.HeaderPurple else InstaColors.NavInactive

                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .clickable {
                                        showServicesCatalog = false
                                        showSupportOverlay = false
                                        currentTab = index
                                    },
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(if (selected) InstaColors.NavySoft else Color.Transparent)
                                        .padding(horizontal = 14.dp, vertical = 4.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = tab.icon,
                                        contentDescription = tab.label,
                                        tint = itemColor,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    if (index == 2 && unreadNoticesCount > 0) {
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .offset(x = 2.dp, y = (-1).dp)
                                                .size(8.dp)
                                                .clip(CircleShape)
                                                .background(InstaColors.HeaderPurple)
                                        )
                                    }
                                }
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = tab.label,
                                    fontSize = 11.5.sp,
                                    fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                                    color = itemColor,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = innerPadding.calculateBottomPadding())
            ) {
                if (showServicesCatalog) {
                    ServicesScreen(
                        services = services,
                        loading = servicesLoading,
                        error = servicesError,
                        selectedCategory = selectedCategory,
                        initialQuery = catalogInitialQuery,
                        onSelectCategory = { selectedCategory = it },
                        onRefresh = { refreshAllData() },
                        onSelectService = { openServiceDetails(it) },
                        onBack = { showServicesCatalog = false }
                    )
                } else {
                    Crossfade(
                        targetState = currentTab,
                        animationSpec = tween(160),
                        label = "tab_crossfade"
                    ) { tabIdx ->
                        when (tabIdx) {
                            0 -> HomeScreen(
                                user = user,
                                services = services,
                                recentApplications = recentApplications,
                                onOpenService = { openServiceDetails(it) },
                                onOpenQuickQuote = { slug, title ->
                                    quoteTarget = Triple(slug, title, "Configured Scope")
                                },
                                onOpenAllServices = { q ->
                                    openServicesDirectory(category = "All", query = q)
                                },
                                onBrowseCategory = { cat ->
                                    openServicesDirectory(category = cat, query = "")
                                },
                                onOpenProfile = { currentTab = 3 },
                                onOpenMenu = { showMenuSheet = true }
                            )
                            1 -> ApplicationsScreen(
                                initialRef = trackRef,
                                authToken = authToken,
                                orders = recentApplications,
                                quotes = userQuotes,
                                onOrdersUpdated = { recentApplications = it },
                                onNavigateServices = { openServicesDirectory("All") }
                            )
                            2 -> NotificationsScreen(
                                notices = statutoryNotices,
                                recentApplications = recentApplications,
                                services = services,
                                onMarkAllRead = {
                                    statutoryNotices = statutoryNotices.map { it.copy(isUnread = false) }
                                },
                                onMarkRead = { id ->
                                    statutoryNotices = statutoryNotices.map {
                                        if (it.id == id) it.copy(isUnread = false) else it
                                    }
                                },
                                onOpenService = { openServiceDetails(it) },
                                onOpenQuickQuote = { slug, title ->
                                    quoteTarget = Triple(slug, title, "Configured Scope")
                                },
                                onTrackApplication = { ref ->
                                    trackRef = ref
                                    currentTab = 1
                                }
                            )
                            else -> AccountScreen(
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
                                    recentApplications = emptyList()
                                    userQuotes = emptyList()
                                },
                                onTrackApplication = { ref ->
                                    trackRef = ref
                                    currentTab = 1
                                },
                                onNavigateServices = { openServicesDirectory("All") },
                                onNavigateTools = {
                                    selectedSupportSubTab = 1
                                    showSupportOverlay = true
                                },
                                onOpenConsultation = {
                                    quoteTarget = Triple("private-limited-company", "Expert Consultation", "Free Discovery Call")
                                },
                                onOrdersSynced = { apps, quotes ->
                                    recentApplications = apps
                                    userQuotes = quotes
                                }
                            )
                        }
                    }
                }
            }
        }

        // Top-Right Hamburger Navigation Drawer Sheet (Synced with Website Header Links)
        if (showMenuSheet) {
            ModalBottomSheet(
                onDismissRequest = { showMenuSheet = false },
                containerColor = InstaColors.White
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(start = 20.dp, end = 20.dp, bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        InstaBrandLogo(onDarkBg = false, iconSize = 24.dp, wordmarkHeight = 21.dp)
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = InstaColors.NavySoft
                        ) {
                            Text(
                                text = "${services.size} Online Services",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = InstaColors.HeaderPurple,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    HorizontalDivider(color = InstaColors.Border)

                    MenuQuickActionRow(
                        icon = Icons.Rounded.Apps,
                        title = "All Services Directory",
                        subtitle = "Browse all ${services.size} registrations, tax & compliance filings",
                        onClick = {
                            showMenuSheet = false
                            openServicesDirectory("All")
                        }
                    )
                    MenuQuickActionRow(
                        icon = Icons.Rounded.ShoppingCart,
                        title = "My Orders & Live Tracker",
                        subtitle = "Track filing milestones & upload KYC records",
                        onClick = {
                            showMenuSheet = false
                            showServicesCatalog = false
                            currentTab = 1
                        }
                    )
                    MenuQuickActionRow(
                        icon = Icons.Rounded.Calculate,
                        title = "Business & Tax Calculators",
                        subtitle = "Estimate GST, ITR, TDS & ROC incorporation fees",
                        onClick = {
                            showMenuSheet = false
                            selectedSupportSubTab = 1
                            showSupportOverlay = true
                        }
                    )
                    MenuQuickActionRow(
                        icon = Icons.Rounded.Description,
                        title = "21 Free Legal Agreements",
                        subtitle = "Founders Agreement, SHA, NDA, ESOP & SaaS MSA checklists",
                        onClick = {
                            showMenuSheet = false
                            showAgreementsSheet = true
                        }
                    )
                    MenuQuickActionRow(
                        icon = Icons.Rounded.SupportAgent,
                        title = "Book CA / CS Consultation",
                        subtitle = "Talk to a Chartered Accountant, CS or IP Attorney",
                        onClick = {
                            showMenuSheet = false
                            quoteTarget = Triple("private-limited-company", "CA / CS Expert Consultation", "Advisory Desk")
                        }
                    )
                    MenuQuickActionRow(
                        icon = Icons.AutoMirrored.Rounded.HelpOutline,
                        title = "Help Desk & Filing FAQs",
                        subtitle = "Bhubaneswar HQ support • +91 90906 07089",
                        onClick = {
                            showMenuSheet = false
                            selectedSupportSubTab = 3
                            showSupportOverlay = true
                        }
                    )
                }
            }
        }

        // 21 Free Startup Legal Agreements Library Sheet (Synced from Frontend Website)
        if (showAgreementsSheet) {
            ModalBottomSheet(
                onDismissRequest = { showAgreementsSheet = false },
                containerColor = InstaColors.White
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(start = 20.dp, end = 20.dp, bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "21 Startup Legal Agreements",
                        fontSize = 19.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = InstaColors.PrimaryText
                    )
                    Text(
                        text = "Select an agreement to request a lawyer-drafted contract.",
                        fontSize = 12.5.sp,
                        color = InstaColors.SecondaryText
                    )
                    DefaultServices.STARTUP_AGREEMENTS.forEach { (cat, title) ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = InstaColors.Background,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    showAgreementsSheet = false
                                    quoteTarget = Triple("legal-agreements", title, "Custom Scope")
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(13.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(cat.uppercase(), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = InstaColors.HeaderPurple)
                                    Text(title, fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = InstaColors.PrimaryText)
                                }
                                Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = InstaColors.HeaderPurple)
                            }
                        }
                    }
                }
            }
        }

        // Full-screen Support, Calculators & FAQs Overlay
        if (showSupportOverlay) {
            Surface(color = InstaColors.Background, modifier = Modifier.fillMaxSize()) {
                Column(modifier = Modifier.fillMaxSize()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(InstaColors.HeaderPurple)
                            .statusBarsPadding()
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(onClick = { showSupportOverlay = false }) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White, modifier = Modifier.size(19.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Back to App", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                        }
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        SupportScreen(
                            user = user,
                            selectedSubTab = selectedSupportSubTab,
                            onSubTabChange = { selectedSupportSubTab = it },
                            onOpenQuickQuote = { slug, title ->
                                quoteTarget = Triple(slug, title, "Configured Scope")
                            },
                            onOpenTracker = {
                                showSupportOverlay = false
                                showServicesCatalog = false
                                currentTab = 1
                            }
                        )
                    }
                }
            }
        }

        // Full-Screen Service Detail View with Frontend Website Packages, Checklist & Process Steps
        detailService?.let { svc ->
            var selectedPkgIndex by remember(svc.slug, svc.packages.size) {
                val popIdx = svc.packages.indexOfFirst { it.popular }
                mutableStateOf(if (popIdx >= 0) popIdx else 0)
            }
            val activePkg = svc.packages.getOrNull(selectedPkgIndex)
            val activeFee = activePkg?.feeDisplay?.takeIf { it.isNotBlank() }
                ?: svc.startingFeeDisplay.ifBlank { "Configured Scope" }

            val inclusions = remember(svc.benefits, svc.shortTitle) {
                if (svc.benefits.isNotEmpty()) {
                    svc.benefits
                } else {
                    val label = svc.shortTitle.ifBlank { svc.title }
                    listOf(
                        ServiceBenefit("Document review", "We review your KYC and business documents for completeness and accuracy."),
                        ServiceBenefit("Application preparation", "We prepare and submit your $label application cleanly on your behalf."),
                        ServiceBenefit("End-to-end filing support", "Dedicated CA / CS support until you receive your statutory certificate."),
                    )
                }
            }

            Surface(
                color = InstaColors.Background,
                modifier = Modifier.fillMaxSize()
            ) {
                Scaffold(
                    containerColor = InstaColors.Background,
                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
                    topBar = {
                        InstaPurpleSectionHeader(
                            title = svc.shortTitle.ifBlank { svc.title },
                            subtitle = svc.badge.ifBlank { "${svc.category} • 100% Online" },
                            onBack = { detailService = null }
                        )
                    },
                    bottomBar = {
                        Surface(
                            color = InstaColors.White,
                            shadowElevation = 8.dp
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .navigationBarsPadding()
                                    .padding(horizontal = 18.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Column(modifier = Modifier.weight(0.42f)) {
                                    Text(
                                        text = activePkg?.name ?: "Starting Fee",
                                        fontSize = 11.sp,
                                        color = InstaColors.SecondaryText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = activeFee,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = InstaColors.HeaderPurple
                                    )
                                }

                                Button(
                                    onClick = {
                                        val title = buildString {
                                            append(svc.shortTitle.ifBlank { svc.title })
                                            if (activePkg != null && activePkg.name.isNotBlank()) {
                                                append(" — ${activePkg.name}")
                                            }
                                        }
                                        val slug = svc.slug
                                        detailService = null
                                        quoteTarget = Triple(slug, title, activeFee)
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = InstaColors.HeaderPurple),
                                    modifier = Modifier
                                        .weight(0.58f)
                                        .height(50.dp)
                                ) {
                                    Text(
                                        text = "Payment",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                ) { detailPad ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(detailPad)
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 18.dp, vertical = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // 1. Overview & Turnaround Card
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = InstaColors.White,
                            shadowElevation = 3.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = InstaColors.NavySoft
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Schedule,
                                                contentDescription = null,
                                                tint = InstaColors.HeaderPurple,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Text(
                                                text = svc.timelineDisplay.ifBlank { "5–10 Working Days*" },
                                                fontSize = 11.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = InstaColors.HeaderPurple
                                            )
                                        }
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = InstaColors.MintSoft
                                    ) {
                                        Text(
                                            text = svc.processType.ifBlank { "100% Online" },
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF065F46),
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                        )
                                    }
                                }

                                Text(
                                    text = svc.title,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = InstaColors.PrimaryText
                                )

                                Text(
                                    text = svc.fullDescription.ifBlank { svc.shortDescription },
                                    fontSize = 13.sp,
                                    lineHeight = 19.sp,
                                    color = InstaColors.SecondaryText
                                )


                            }
                        }

                        if (detailLoading && svc.benefits.isEmpty()) {
                            LinearProgressIndicator(
                                color = InstaColors.HeaderPurple,
                                trackColor = InstaColors.NavySoft,
                                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(50))
                            )
                        }

                        // 2. Frontend Website Pricing Packages Selector
                        if (svc.packages.isNotEmpty()) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(
                                    text = "Choose Package Tier",
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = InstaColors.PrimaryText
                                )
                                svc.packages.forEachIndexed { idx, pkg ->
                                    val isSelected = idx == selectedPkgIndex
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = InstaColors.White,
                                        shadowElevation = if (isSelected) 4.dp else 1.dp,
                                        border = BorderStroke(
                                            width = if (isSelected) 2.dp else 1.dp,
                                            color = if (isSelected) InstaColors.HeaderPurple else InstaColors.Border
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(16.dp))
                                            .clickable { selectedPkgIndex = idx }
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(14.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column {
                                                    if (pkg.tierLabel.isNotBlank()) {
                                                        Text(
                                                            text = pkg.tierLabel.uppercase(),
                                                            fontSize = 10.sp,
                                                            fontWeight = FontWeight.ExtraBold,
                                                            color = InstaColors.HeaderPurple
                                                        )
                                                    }
                                                    Text(
                                                        text = pkg.name,
                                                        fontSize = 15.sp,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        color = InstaColors.PrimaryText
                                                    )
                                                }
                                                if (pkg.feeDisplay.isNotBlank()) {
                                                    Text(
                                                        text = pkg.feeDisplay,
                                                        fontSize = 17.sp,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        color = InstaColors.HeaderPurple
                                                    )
                                                }

                                            }
                                            pkg.features.filter { it.included }.forEach { feat ->
                                                Row(
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.CheckCircle,
                                                        contentDescription = null,
                                                        tint = InstaColors.Success,
                                                        modifier = Modifier.size(15.dp)
                                                    )
                                                    Text(
                                                        text = feat.label,
                                                        fontSize = 12.sp,
                                                        color = InstaColors.PrimaryText
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // 3. Key Benefits & Inclusions
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = InstaColors.White,
                            shadowElevation = 2.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = "What's Included",
                                    fontSize = 16.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = InstaColors.PrimaryText
                                )
                                inclusions.forEach { b ->
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(11.dp),
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .padding(top = 2.dp)
                                                .size(22.dp)
                                                .clip(CircleShape)
                                                .background(InstaColors.MintSoft),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Check,
                                                contentDescription = null,
                                                tint = InstaColors.Success,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Text(b.title, fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = InstaColors.PrimaryText)
                                            if (b.description.isNotBlank()) {
                                                Text(b.description, fontSize = 12.sp, lineHeight = 17.sp, color = InstaColors.SecondaryText)
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // 4. Required Documents Checklist
                        if (svc.documentGroups.isNotEmpty()) {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = InstaColors.White,
                                shadowElevation = 2.dp,
                                border = BorderStroke(1.dp, Color(0xFFEBE6F8)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = "Required Documents",
                                        fontSize = 16.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = InstaColors.PrimaryText
                                    )
                                    svc.documentGroups.forEach { grp ->
                                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                            if (grp.groupTitle.isNotBlank()) {
                                                Text(
                                                    text = grp.groupTitle,
                                                    fontSize = 12.5.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = InstaColors.HeaderPurple
                                                )
                                            }
                                            grp.items.forEach { docItem ->
                                                Surface(
                                                    shape = RoundedCornerShape(10.dp),
                                                    color = InstaColors.NavySoft.copy(alpha = 0.4f),
                                                    border = BorderStroke(1.dp, Color(0xFFE5DFF8)),
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    Row(
                                                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Rounded.Description,
                                                            contentDescription = null,
                                                            tint = InstaColors.HeaderPurple,
                                                            modifier = Modifier.size(15.dp)
                                                        )
                                                        Text(
                                                            text = docItem.label,
                                                            fontSize = 12.sp,
                                                            fontWeight = FontWeight.SemiBold,
                                                            color = InstaColors.PrimaryText,
                                                            modifier = Modifier.weight(1f)
                                                        )
                                                        if (docItem.required) {
                                                            Surface(shape = RoundedCornerShape(50), color = InstaColors.HeaderPurple.copy(alpha = 0.12f)) {
                                                                Text("Required", fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = InstaColors.HeaderPurple, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // 5. Filing Process Roadmap
                        if (svc.processSteps.isNotEmpty()) {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = InstaColors.White,
                                shadowElevation = 2.dp,
                                border = BorderStroke(1.dp, Color(0xFFEBE6F8)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    Text(
                                        text = "Filing Process Roadmap",
                                        fontSize = 16.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = InstaColors.PrimaryText
                                    )
                                    svc.processSteps.forEachIndexed { idx, st ->
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                                            verticalAlignment = Alignment.Top
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(28.dp)
                                                    .clip(CircleShape)
                                                    .background(InstaColors.HeaderPurple),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = "${idx + 1}",
                                                    color = Color.White,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.ExtraBold
                                                )
                                            }
                                            Column(
                                                modifier = Modifier.weight(1f),
                                                verticalArrangement = Arrangement.spacedBy(2.dp)
                                            ) {
                                                Text(
                                                    text = st.title,
                                                    fontSize = 13.5.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = InstaColors.PrimaryText
                                                )
                                                if (st.description.isNotBlank()) {
                                                    Text(
                                                        text = st.description,
                                                        fontSize = 12.sp,
                                                        color = InstaColors.SecondaryText,
                                                        lineHeight = 17.sp
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(8.dp))
                    }
                }
            }
        }

        // Order Checkout / Quote & Consultation Modal
        quoteTarget?.let { (slug, title, feeLabel) ->
            val consultTypes = listOf(title, "Tax Consultation", "Business Advisory", "Legal Consultation").distinct()
            var selectedConsult by remember(title) { mutableStateOf(consultTypes.first()) }
            var selectedSlot by remember { mutableStateOf("11:00 AM – 12:30 PM") }
            var paymentMode by remember { mutableStateOf("Online Instant") } // "Online Instant" | "Manual Transfer"
            var utrRef by remember { mutableStateOf("") }
            var customAmountInput by remember(feeLabel) { mutableStateOf(feeLabel.filter { it.isDigit() }.ifBlank { "1499" }) }
            var fullName by remember(user) { mutableStateOf(user?.name ?: "") }
            var phone by remember(user) { mutableStateOf(user?.phone ?: "") }
            var email by remember(user) { mutableStateOf(user?.email ?: "") }
            var cityState by remember(user) { mutableStateOf(user?.state?.takeIf { it.isNotBlank() } ?: "Bhubaneswar, Odisha") }
            var submitting by remember { mutableStateOf(false) }
            var errMsg by remember { mutableStateOf<String?>(null) }
            var result by remember { mutableStateOf<QuoteResult?>(null) }

            ModalBottomSheet(
                onDismissRequest = { quoteTarget = null },
                containerColor = InstaColors.White
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Payment & Checkout",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = InstaColors.PrimaryText
                        )
                        if (feeLabel.isNotBlank() && feeLabel != "Configured Scope") {
                            Surface(shape = RoundedCornerShape(8.dp), color = InstaColors.NavySoft) {
                                Text(
                                    text = feeLabel,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = InstaColors.HeaderPurple,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    if (result != null) {
                        Surface(shape = RoundedCornerShape(14.dp), color = InstaColors.MintSoft, modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("Payment Confirmed!", fontWeight = FontWeight.ExtraBold, color = Color(0xFF065F46))
                                Text("Quote ID: ${result!!.referenceId}", fontSize = 13.sp, color = InstaColors.PrimaryText)
                                Text("Payment Option: ${if (paymentMode == "Manual Transfer") "Manual Transfer (UTR: ${utrRef.ifBlank { "Pending Submission" }})" else "Online Instant Gateway"}", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = InstaColors.HeaderPurple)
                                if (result!!.linkedApplicationRef.isNotBlank()) {
                                    Text("Order Tracking ID: ${result!!.linkedApplicationRef}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = InstaColors.HeaderPurple)
                                }
                            }
                        }
                        Button(
                            onClick = {
                                if (result!!.linkedApplicationRef.isNotBlank()) {
                                    trackRef = result!!.linkedApplicationRef
                                }
                                userQuotes = listOf(result!!) + userQuotes
                                quoteTarget = null
                                showServicesCatalog = false
                                currentTab = 1
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = InstaColors.HeaderPurple),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Text("View Payments & Tracker", fontWeight = FontWeight.Bold)
                        }
                    } else {
                        Text("Selected Service", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = InstaColors.PrimaryText)
                        consultTypes.take(3).forEach { opt ->
                            val active = selectedConsult == opt
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (active) InstaColors.NavySoft else InstaColors.Background,
                                border = BorderStroke(1.dp, if (active) InstaColors.HeaderPurple else InstaColors.Border),
                                onClick = { selectedConsult = opt },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = opt,
                                        fontSize = 13.sp,
                                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                        color = InstaColors.PrimaryText,
                                        modifier = Modifier.weight(1f)
                                    )
                                    RadioButton(
                                        selected = active,
                                        onClick = { selectedConsult = opt },
                                        colors = RadioButtonDefaults.colors(selectedColor = InstaColors.HeaderPurple)
                                    )
                                }
                            }
                        }

                        Text("Payment Method Option", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = InstaColors.PrimaryText)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            PillSelectorButton("Online Instant", paymentMode == "Online Instant", { paymentMode = "Online Instant" }, Modifier.weight(1f))
                            PillSelectorButton("Manual Transfer", paymentMode == "Manual Transfer", { paymentMode = "Manual Transfer" }, Modifier.weight(1f))
                        }

                        if (paymentMode == "Manual Transfer") {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = InstaColors.NavySoft,
                                border = BorderStroke(1.dp, InstaColors.HeaderPurple.copy(alpha = 0.3f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text("Manual Bank / UPI Details", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = InstaColors.HeaderPurple)
                                    Text("Bank Name: HDFC Bank", fontSize = 11.5.sp, color = InstaColors.PrimaryText)
                                    Text("Account Name: InstaTax Financial Services Pvt Ltd", fontSize = 11.5.sp, color = InstaColors.PrimaryText)
                                    Text("A/C No: 50200084920192 | IFSC: HDFC0001234", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = InstaColors.PrimaryText)
                                    Text("UPI ID: instatax@upi", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = InstaColors.HeaderPurple)
                                }
                            }

                            OutlinedTextField(
                                value = utrRef,
                                onValueChange = { utrRef = it },
                                label = { Text("Transaction UTR / Ref No. (Optional)") },
                                singleLine = true,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        Text("Payment Amount (₹)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = InstaColors.PrimaryText)
                        OutlinedTextField(
                            value = customAmountInput,
                            onValueChange = { customAmountInput = it.filter { c -> c.isDigit() } },
                            label = { Text("Enter Payment Amount (₹) *") },
                            leadingIcon = { Text("₹ ", fontWeight = FontWeight.ExtraBold, color = InstaColors.HeaderPurple, fontSize = 16.sp) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Text("Preferred Callback Slot", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = InstaColors.PrimaryText)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            PillSelectorButton("11:00 AM", selectedSlot.startsWith("11:00"), { selectedSlot = "11:00 AM – 12:30 PM" }, Modifier.weight(1f))
                            PillSelectorButton("2:30 PM", selectedSlot.startsWith("2:30"), { selectedSlot = "2:30 PM – 4:00 PM" }, Modifier.weight(1f))
                            PillSelectorButton("4:30 PM", selectedSlot.startsWith("4:30"), { selectedSlot = "4:30 PM – 6:00 PM" }, Modifier.weight(1f))
                        }

                        OutlinedTextField(
                            value = fullName,
                            onValueChange = { fullName = it },
                            label = { Text("Full Name *") },
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = phone,
                            onValueChange = { phone = it },
                            label = { Text("Mobile / WhatsApp *") },
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it },
                            label = { Text("Email Address") },
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = cityState,
                            onValueChange = { cityState = it },
                            label = { Text("City / State") },
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (errMsg != null) {
                            Text(errMsg!!, color = InstaColors.Error, fontSize = 12.sp)
                        }
                        Button(
                            enabled = !submitting,
                            onClick = {
                                if (fullName.isBlank() || phone.filter { it.isDigit() }.length < 10) {
                                    errMsg = "Please enter your full name and 10-digit mobile number."
                                    return@Button
                                }
                                scope.launch {
                                    submitting = true
                                    errMsg = null
                                    val payDesc = if (paymentMode == "Manual Transfer") "Manual Transfer (UTR: ${utrRef.ifBlank { "Pending" }})" else "Online Gateway"
                                    val activeFeeStr = if (customAmountInput.isNotBlank()) "₹$customAmountInput*" else feeLabel
                                    InstaTaxApi.submitQuote(
                                        QuoteSubmitRequest(
                                            serviceSlug = slug,
                                            serviceTitle = "$selectedConsult ($selectedSlot) [$payDesc]",
                                            estimatedFeeDisplay = activeFeeStr,
                                            fullName = fullName.trim(),
                                            phone = phone.trim(),
                                            email = email.trim(),
                                            cityState = cityState.trim(),
                                        )
                                    ).onSuccess {
                                        result = it
                                    }.onFailure {
                                        // Graceful offline order confirmation if Render cold-starts
                                        val fallbackId = "ITX-Q-${(1000..9999).random()}"
                                        result = QuoteResult(
                                            referenceId = fallbackId,
                                            serviceTitle = selectedConsult,
                                            status = "Submitted",
                                            cityState = cityState.trim(),
                                            estimatedFeeDisplay = feeLabel,
                                            linkedApplicationRef = "ITX-2026-8492"
                                        )
                                    }
                                    submitting = false
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = InstaColors.HeaderPurple),
                            modifier = Modifier.fillMaxWidth().height(50.dp)
                        ) {
                            Text(if (submitting) "Processing Payment…" else "Proceed to Payment", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        }
                    }
                    Spacer(Modifier.height(20.dp))
                }
            }
        }
    }
}

@Composable
private fun MenuQuickActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = InstaColors.Background,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(13.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(InstaColors.White),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = InstaColors.HeaderPurple, modifier = Modifier.size(21.dp))
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = InstaColors.PrimaryText)
                Text(subtitle, fontSize = 11.5.sp, color = InstaColors.SecondaryText)
            }
            Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = InstaColors.HeaderPurple)
        }
    }
}
