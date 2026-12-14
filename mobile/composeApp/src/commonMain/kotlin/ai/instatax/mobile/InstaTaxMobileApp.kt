package ai.instatax.mobile

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ai.instatax.mobile.data.*
import ai.instatax.mobile.ui.*
import ai.instatax.mobile.ui.screens.*
import instataxmobile.composeapp.generated.resources.Res
import instataxmobile.composeapp.generated.resources.hero_tax_hologram
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource

private data class NavTab(val label: String, val icon: ImageVector)

private val TABS = listOf(
    NavTab("Home", Icons.Rounded.Home),
    NavTab("Services", Icons.Rounded.GridView),
    NavTab("Filings", Icons.Rounded.Description),
    NavTab("Profile", Icons.Rounded.Person),
)

private data class OnboardingSlide(
    val eyebrow: String,
    val title: String,
    val subtitle: String,
)

private val ONBOARDING_SLIDES = listOf(
    OnboardingSlide(
        eyebrow = "BUSINESS · TAX · COMPLIANCE",
        title = "Your Complete Business & Tax Partner",
        subtitle = "Registration, Tax Filing, Compliance, Legal & Expert Consultation — All in One App."
    ),
    OnboardingSlide(
        eyebrow = "DOCUMENT VAULT & TRACKER",
        title = "Track Milestones & Upload KYC Safely",
        subtitle = "Upload PAN, Aadhaar & office documents directly and follow every statutory stage live."
    ),
    OnboardingSlide(
        eyebrow = "CA, CS & LEGAL DESK",
        title = "Instant Tax Tools & Expert Support",
        subtitle = "Estimate GST, TDS & Income Tax accurately or book an advisor consultation in seconds."
    ),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InstaTaxMobileApp(
    onEnsureStatusBarHidden: () -> Unit = {},
) {
    InstaTaxMobileTheme {
        var appStage by remember { mutableStateOf("splash") }

        var currentTab by remember { mutableStateOf(0) }
        var services by remember { mutableStateOf(DefaultServices.ITEMS) }
        var servicesLoading by remember { mutableStateOf(true) }
        var servicesError by remember { mutableStateOf<String?>(null) }

        var selectedCategory by remember { mutableStateOf("All") }
        var selectedSupportSubTab by remember { mutableStateOf(0) }
        var showSupportOverlay by remember { mutableStateOf(false) }

        var user by remember { mutableStateOf<UserProfile?>(null) }
        var authToken by remember { mutableStateOf("") }
        var localRegisteredClients by remember { mutableStateOf<Map<String, UserProfile>>(emptyMap()) }
        var trackRef by remember { mutableStateOf("ITX-2026-8492") }

        var recentApplications by remember { mutableStateOf<List<ApplicationItem>>(emptyList()) }
        var userQuotes by remember { mutableStateOf<List<QuoteResult>>(emptyList()) }

        // Bottom Sheet states
        var detailService by remember { mutableStateOf<ServiceItem?>(null) }
        var detailLoading by remember { mutableStateOf(false) }
        var quoteTarget by remember { mutableStateOf<Pair<String, String>?>(null) }

        val scope = rememberCoroutineScope()

        fun refreshAllData() {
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
                    .onSuccess { rich -> detailService = rich }
                detailLoading = false
            }
        }

        LaunchedEffect(Unit) {
            onEnsureStatusBarHidden()
            refreshAllData()
            delay(1100)
            appStage = "welcome"
        }

        LaunchedEffect(appStage, currentTab, user != null, detailService != null, quoteTarget != null, showSupportOverlay) {
            onEnsureStatusBarHidden()
        }

        // Handle Android Hardware Back Navigation cleanly
        PlatformBackHandler(
            enabled = detailService != null || quoteTarget != null || showSupportOverlay || (appStage == "main" && currentTab != 0)
        ) {
            when {
                quoteTarget != null -> quoteTarget = null
                detailService != null -> detailService = null
                showSupportOverlay -> showSupportOverlay = false
                appStage == "main" && currentTab != 0 -> currentTab = 0
            }
        }

        when (appStage) {
            "splash" -> SplashStage()
            "welcome" -> WelcomeIntroStage(
                onSkip = { appStage = "main" },
                onGetStarted = {
                    currentTab = 0
                    appStage = "main"
                },
                onSignIn = {
                    currentTab = 3
                    appStage = "main"
                }
            )
            else -> {
                Scaffold(
                    containerColor = InstaColors.White,
                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
                    bottomBar = {
                        Surface(
                            color = InstaColors.White,
                            shadowElevation = 4.dp,
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                HorizontalDivider(thickness = 1.dp, color = InstaColors.Border)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .navigationBarsPadding()
                                        .height(60.dp)
                                        .padding(horizontal = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceAround
                                ) {
                                    TABS.forEachIndexed { index, tab ->
                                        val selected = currentTab == index
                                        Column(
                                            modifier = Modifier
                                                .weight(1f)
                                                .fillMaxHeight()
                                                .clickable {
                                                    showSupportOverlay = false
                                                    currentTab = index
                                                },
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Center
                                        ) {
                                            Icon(
                                                imageVector = tab.icon,
                                                contentDescription = tab.label,
                                                tint = if (selected) InstaColors.ElectricViolet else InstaColors.SecondaryText,
                                                modifier = Modifier.size(22.dp)
                                            )
                                            Spacer(Modifier.height(3.dp))
                                            Text(
                                                text = tab.label,
                                                fontSize = 11.sp,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                                color = if (selected) InstaColors.ElectricViolet else InstaColors.SecondaryText,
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
                            animationSpec = tween(180),
                            label = "tab_crossfade"
                        ) { tabIdx ->
                            when (tabIdx) {
                                0 -> HomeScreen(
                                    user = user,
                                    services = services,
                                    recentApplications = recentApplications,
                                    onOpenService = { openServiceDetails(it) },
                                    onOpenQuickQuote = { slug, title -> quoteTarget = slug to title },
                                    onNavigateTab = { idx ->
                                        currentTab = idx.coerceIn(0, TABS.lastIndex)
                                    },
                                    onBrowseCategory = { cat ->
                                        selectedCategory = cat
                                        currentTab = 1
                                    },
                                    onTrackApplication = { ref ->
                                        trackRef = ref
                                        currentTab = 2
                                    },
                                    onOpenSupportSection = { sec ->
                                        selectedSupportSubTab = sec
                                        showSupportOverlay = true
                                    }
                                )
                                1 -> ServicesScreen(
                                    services = services,
                                    loading = servicesLoading,
                                    error = servicesError,
                                    selectedCategory = selectedCategory,
                                    onSelectCategory = { selectedCategory = it },
                                    onRefresh = { refreshAllData() },
                                    onSelectService = { openServiceDetails(it) }
                                )
                                2 -> ApplicationsScreen(
                                    initialRef = trackRef,
                                    authToken = authToken,
                                    orders = recentApplications,
                                    quotes = userQuotes,
                                    onOrdersUpdated = { recentApplications = it },
                                    onNavigateServices = { currentTab = 1 }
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
                                        currentTab = 2
                                    },
                                    onNavigateServices = { currentTab = 1 },
                                    onNavigateTools = {
                                        selectedSupportSubTab = 1
                                        showSupportOverlay = true
                                    },
                                    onOpenConsultation = {
                                        quoteTarget = "private-limited-company" to "Expert Consultation"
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
        }

        // Full-screen Support, Alerts, Calculators & FAQs Overlay
        if (showSupportOverlay) {
            Surface(color = InstaColors.Background, modifier = Modifier.fillMaxSize()) {
                Column(modifier = Modifier.fillMaxSize()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(InstaColors.White)
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(onClick = { showSupportOverlay = false }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Close", tint = InstaColors.PrimaryText, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Close", color = InstaColors.PrimaryText, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        SupportScreen(
                            user = user,
                            selectedSubTab = selectedSupportSubTab,
                            onSubTabChange = { selectedSupportSubTab = it },
                            onOpenQuickQuote = { slug, title -> quoteTarget = slug to title },
                            onOpenTracker = {
                                showSupportOverlay = false
                                currentTab = 2
                            }
                        )
                    }
                }
            }
        }

        // Full-screen Individual Service Detail Page (Screen 3 Style)
        detailService?.let { svc ->
            val shortTag = remember(svc.slug, svc.shortTitle) {
                val lower = "${svc.slug} ${svc.shortTitle}".lowercase()
                when {
                    lower.contains("gst") -> "GST"
                    lower.contains("trademark") || lower.contains("copyright") -> "TM"
                    lower.contains("income") || lower.contains("itr") || lower.contains("tds") -> "TAX"
                    lower.contains("msme") || lower.contains("udyam") -> "MSME"
                    lower.contains("roc") || lower.contains("compliance") -> "ROC"
                    lower.contains("company") || lower.contains("llp") || lower.contains("opc") -> "MCA"
                    else -> "FILING"
                }
            }

            val inclusions = remember(svc.benefits, svc.shortTitle) {
                if (svc.benefits.isNotEmpty()) {
                    svc.benefits.take(4)
                } else {
                    val label = svc.shortTitle.ifBlank { svc.title }
                    listOf(
                        ServiceBenefit(
                            title = "Document review",
                            description = "We review your KYC and business documents for completeness and accuracy."
                        ),
                        ServiceBenefit(
                            title = "Application preparation",
                            description = "We prepare and submit your $label application cleanly on your behalf."
                        ),
                        ServiceBenefit(
                            title = "Filing support",
                            description = "End-to-end advisor support until you receive your statutory approval and credentials."
                        ),
                    )
                }
            }

            Surface(
                color = InstaColors.White,
                modifier = Modifier.fillMaxSize()
            ) {
                Scaffold(
                    containerColor = InstaColors.White,
                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
                    topBar = {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            IconButton(
                                onClick = { detailService = null },
                                colors = IconButtonDefaults.iconButtonColors(containerColor = InstaColors.SearchSurface),
                                modifier = Modifier.size(38.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Back",
                                    tint = InstaColors.PrimaryText,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Text(
                                text = svc.shortTitle.ifBlank { svc.title },
                                fontSize = 19.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = InstaColors.PrimaryText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    },
                    bottomBar = {
                        Surface(
                            color = InstaColors.White,
                            shadowElevation = 6.dp
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                HorizontalDivider(color = InstaColors.Border)
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .navigationBarsPadding()
                                        .padding(horizontal = 18.dp, vertical = 14.dp)
                                ) {
                                    Button(
                                        onClick = {
                                            val title = svc.shortTitle.ifBlank { svc.title }
                                            val slug = svc.slug
                                            detailService = null
                                            quoteTarget = slug to title
                                        },
                                        shape = RoundedCornerShape(14.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = InstaColors.ElectricViolet),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(52.dp)
                                    ) {
                                        Text(
                                            text = "Request a quote",
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                    }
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
                            .padding(horizontal = 18.dp, vertical = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // 1. Soft Lavender Hero Visual Card
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(186.dp)
                                .clip(RoundedCornerShape(22.dp))
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(Color(0xFFF3EEFE), Color(0xFFE5DBFE))
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            // Pedestal base
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(bottom = 18.dp)
                                    .width(176.dp)
                                    .height(26.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(Color(0xFFC5AEFD))
                            )
                            // Left decorative binders
                            Row(
                                modifier = Modifier
                                    .align(Alignment.CenterStart)
                                    .padding(start = 52.dp, top = 26.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.Bottom
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(18.dp)
                                        .height(62.dp)
                                        .clip(RoundedCornerShape(5.dp))
                                        .background(Color(0xFFB7F068)),
                                    contentAlignment = Alignment.BottomCenter
                                ) {
                                    Box(Modifier.padding(bottom = 10.dp).size(6.dp).clip(CircleShape).background(InstaColors.PrimaryText))
                                }
                                Box(
                                    modifier = Modifier
                                        .width(22.dp)
                                        .height(68.dp)
                                        .clip(RoundedCornerShape(5.dp))
                                        .background(Color(0xFF9366FA)),
                                    contentAlignment = Alignment.BottomCenter
                                ) {
                                    Box(Modifier.padding(bottom = 10.dp).size(6.dp).clip(CircleShape).background(Color.White))
                                }
                            }
                            // Center tilted white statutory document + Verified Lime Checkmark
                            Box(
                                modifier = Modifier
                                    .padding(start = 34.dp, bottom = 8.dp)
                                    .width(114.dp)
                                    .height(126.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = Color.White,
                                    shadowElevation = 6.dp,
                                    modifier = Modifier
                                        .width(98.dp)
                                        .height(114.dp)
                                        .rotate(-4f)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = shortTag,
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = InstaColors.PrimaryText
                                        )
                                        Box(Modifier.fillMaxWidth(0.9f).height(4.dp).clip(RoundedCornerShape(50)).background(Color(0xFFD6CEF5)))
                                        Box(Modifier.fillMaxWidth(0.75f).height(4.dp).clip(RoundedCornerShape(50)).background(Color(0xFFD6CEF5)))
                                        Box(Modifier.fillMaxWidth(0.6f).height(4.dp).clip(RoundedCornerShape(50)).background(Color(0xFFD6CEF5)))
                                    }
                                }
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF9BE846)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }

                        // 2. Highlight Pill + Estimated Working Days Capsule
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            if (svc.startingFeeDisplay.isNotBlank()) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "From",
                                        fontSize = 21.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = InstaColors.PrimaryText
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = InstaColors.LimeHighlight
                                    ) {
                                        Text(
                                            text = svc.startingFeeDisplay,
                                            fontSize = 21.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = InstaColors.PrimaryText,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            } else {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = InstaColors.LimeHighlight
                                    ) {
                                        Text(
                                            text = svc.badge.ifBlank { "100% Online CA Filing" },
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = InstaColors.PrimaryText,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(50),
                                color = InstaColors.LavenderTile
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DateRange,
                                        contentDescription = null,
                                        tint = InstaColors.PrimaryText,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = "Estimated ${svc.timelineDisplay.ifBlank { "3–7 working days" }}",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = InstaColors.PrimaryText
                                    )
                                }
                            }
                        }

                        if (detailLoading && svc.benefits.isEmpty()) {
                            LinearProgressIndicator(
                                color = InstaColors.ElectricViolet,
                                trackColor = InstaColors.LavenderTile,
                                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(50))
                            )
                        }

                        // 3. What's Included Checklist
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            Text(
                                text = "What's included",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = InstaColors.PrimaryText
                            )

                            inclusions.forEach { b ->
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.Top,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .padding(top = 2.dp)
                                            .size(24.dp)
                                            .clip(CircleShape)
                                            .background(InstaColors.MintSoft),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = null,
                                            tint = InstaColors.Success,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            text = b.title,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = InstaColors.PrimaryText
                                        )
                                        if (b.description.isNotBlank()) {
                                            Text(
                                                text = b.description,
                                                fontSize = 12.sp,
                                                lineHeight = 17.sp,
                                                color = InstaColors.SecondaryText
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (svc.documentGroups.isNotEmpty()) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = "Required documents",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = InstaColors.PrimaryText
                                )
                                svc.documentGroups.forEach { grp ->
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = InstaColors.SearchSurface,
                                        border = BorderStroke(1.dp, InstaColors.Border),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(12.dp),
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            if (grp.groupTitle.isNotBlank()) {
                                                Text(
                                                    text = grp.groupTitle,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = InstaColors.ElectricViolet
                                                )
                                            }
                                            grp.items.forEach { docItem ->
                                                Text(
                                                    text = "• ${docItem.label}",
                                                    fontSize = 12.sp,
                                                    color = InstaColors.SecondaryText
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        if (svc.processSteps.isNotEmpty()) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = "Filing process",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = InstaColors.PrimaryText
                                )
                                svc.processSteps.forEach { st ->
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = InstaColors.LavenderTile
                                        ) {
                                            Text(
                                                text = st.stepLabel.ifBlank { "Step" },
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = InstaColors.ElectricViolet,
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                            )
                                        }
                                        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                            Text(
                                                text = st.title,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = InstaColors.PrimaryText
                                            )
                                            if (st.description.isNotBlank()) {
                                                Text(
                                                    text = st.description,
                                                    fontSize = 12.sp,
                                                    color = InstaColors.SecondaryText,
                                                    lineHeight = 16.sp
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(16.dp))
                    }
                }
            }
        }

        // Application Checkout / Consultation Booking Modal
        quoteTarget?.let { (slug, title) ->
            val consultTypes = listOf(title, "Tax Consultation", "Business Advisory", "Legal Consultation").distinct()
            var selectedConsult by remember(title) { mutableStateOf(consultTypes.first()) }
            var selectedSlot by remember { mutableStateOf("11:00 AM – 12:30 PM") }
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
                    Text("Apply / Book Consultation", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = InstaColors.PrimaryText)

                    if (result != null) {
                        Surface(shape = RoundedCornerShape(10.dp), color = InstaColors.MintSoft, modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("Request Confirmed!", fontWeight = FontWeight.ExtraBold, color = Color(0xFF065F46))
                                Text("Reference ID: ${result!!.referenceId}", fontSize = 13.sp, color = InstaColors.PrimaryText)
                                if (result!!.linkedApplicationRef.isNotBlank()) {
                                    Text("Tracking ID: ${result!!.linkedApplicationRef}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = InstaColors.SecondaryBlue)
                                }
                            }
                        }
                        if (result!!.linkedApplicationRef.isNotBlank()) {
                            Button(
                                onClick = {
                                    trackRef = result!!.linkedApplicationRef
                                    quoteTarget = null
                                    currentTab = 2
                                },
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = InstaColors.PrimaryNavy),
                                modifier = Modifier.fillMaxWidth().height(48.dp)
                            ) {
                                Text("Track Live Application")
                            }
                        }
                    } else {
                        Text("Service / Consultation Type", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = InstaColors.PrimaryText)
                        consultTypes.forEach { opt ->
                            val active = selectedConsult == opt
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (active) InstaColors.NavySoft else InstaColors.Background,
                                border = BorderStroke(1.dp, if (active) InstaColors.SecondaryBlue else InstaColors.Border),
                                onClick = { selectedConsult = opt },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(opt, fontSize = 13.sp, fontWeight = if (active) FontWeight.Bold else FontWeight.Medium, color = InstaColors.PrimaryText)
                                    RadioButton(
                                        selected = active,
                                        onClick = { selectedConsult = opt },
                                        colors = RadioButtonDefaults.colors(selectedColor = InstaColors.PrimaryNavy)
                                    )
                                }
                            }
                        }

                        Text("Preferred Time Slot", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = InstaColors.PrimaryText)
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
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = phone,
                            onValueChange = { phone = it },
                            label = { Text("Mobile / WhatsApp *") },
                            singleLine = true,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it },
                            label = { Text("Email Address") },
                            singleLine = true,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = cityState,
                            onValueChange = { cityState = it },
                            label = { Text("City / State") },
                            singleLine = true,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (errMsg != null) {
                            Text(errMsg!!, color = InstaColors.Error, fontSize = 12.sp)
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
                                            serviceTitle = "$selectedConsult ($selectedSlot)",
                                            estimatedFeeDisplay = "Configured Scope",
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
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = InstaColors.AccentOrange),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Text(if (submitting) "Submitting…" else "Confirm Request", fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(Modifier.height(20.dp))
                }
            }
        }
    }
}

@Composable
private fun SplashStage() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(InstaColors.DeepNavy)
    ) {
        // Framed in natural 3:2 landscape ratio so the full laptop + TAX hologram graphic shows cleanly without harsh portrait cropping
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1.45f)
                .align(Alignment.Center)
        ) {
            Image(
                painter = painterResource(Res.drawable.hero_tax_hologram),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alignment = Alignment.Center,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                InstaColors.DeepNavy,
                                InstaColors.PrimaryNavy.copy(alpha = 0.68f),
                                InstaColors.PrimaryNavy.copy(alpha = 0.72f),
                                InstaColors.DeepNavy,
                            )
                        )
                    )
            )
        }
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            InstaBrandLogo(onDarkBg = true, iconSize = 36.dp, wordmarkHeight = 32.dp)
            Text(
                text = "Business Registration, Taxation,\nLegal & Compliance",
                color = Color(0xFFE0DCFA),
                fontSize = 13.sp,
                lineHeight = 19.sp,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(6.dp))
            CircularProgressIndicator(
                color = InstaColors.AccentOrange,
                trackColor = Color.White.copy(alpha = 0.16f),
                strokeWidth = 3.dp,
                modifier = Modifier.size(32.dp)
            )
        }
    }
}

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
private fun WelcomeIntroStage(
    onSkip: () -> Unit,
    onGetStarted: () -> Unit,
    onSignIn: () -> Unit,
) {
    val pagerState = rememberPagerState(pageCount = { ONBOARDING_SLIDES.size })
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(InstaColors.White)
            .navigationBarsPadding()
            .padding(horizontal = 22.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Top bar: Original purple InstaTax logo on crisp white + clean Skip button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            InstaBrandLogo(onDarkBg = false, iconSize = 24.dp, wordmarkHeight = 22.dp)
            TextButton(onClick = onSkip) {
                Text("Skip", color = InstaColors.SecondaryText, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            }
        }

        // Crisp 3:2 Product Showcase Card with exact website `hero_tax_hologram.jpg` (zero muddy overlay)
        Surface(
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, InstaColors.Border),
            shadowElevation = 2.dp,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1.48f)
        ) {
            Image(
                painter = painterResource(Res.drawable.hero_tax_hologram),
                contentDescription = "InstaTax.ai Workspace",
                contentScale = ContentScale.Crop,
                alignment = Alignment.Center,
                modifier = Modifier.fillMaxSize()
            )
        }

        // Clean Airy Copy, Indicators & Primary Violet CTA
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            HorizontalPager(state = pagerState, modifier = Modifier.fillMaxWidth()) { pageIdx ->
                val slide = ONBOARDING_SLIDES[pageIdx]
                Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = slide.eyebrow,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = InstaColors.AccentOrange,
                        letterSpacing = 0.8.sp
                    )
                    Text(
                        text = slide.title,
                        fontSize = 23.sp,
                        lineHeight = 29.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = InstaColors.PrimaryText
                    )
                    Text(
                        text = slide.subtitle,
                        fontSize = 13.sp,
                        lineHeight = 19.sp,
                        color = InstaColors.SecondaryText
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(ONBOARDING_SLIDES.size) { idx ->
                    val selected = pagerState.currentPage == idx
                    Box(
                        modifier = Modifier
                            .width(if (selected) 24.dp else 8.dp)
                            .height(6.dp)
                            .clip(RoundedCornerShape(50))
                            .background(if (selected) InstaColors.AccentOrange else InstaColors.Border)
                            .clickable {
                                scope.launch { pagerState.animateScrollToPage(idx) }
                            }
                    )
                }
            }

            Button(
                onClick = {
                    if (pagerState.currentPage < ONBOARDING_SLIDES.lastIndex) {
                        scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                    } else {
                        onGetStarted()
                    }
                },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = InstaColors.AccentOrange),
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Text(
                    text = if (pagerState.currentPage < ONBOARDING_SLIDES.lastIndex) "Next" else "Get Started",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Existing client? ", fontSize = 13.sp, color = InstaColors.SecondaryText)
                Text(
                    text = "Sign In",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = InstaColors.AccentOrange,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .clickable(onClick = onSignIn)
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                )
            }
        }
    }
}
