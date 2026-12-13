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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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
    NavTab("Applications", Icons.Rounded.AssignmentTurnedIn),
    NavTab("Support", Icons.Rounded.SupportAgent),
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
fun InstaTaxMobileApp() {
    InstaTaxMobileTheme {
        var appStage by remember { mutableStateOf("splash") }

        var currentTab by remember { mutableStateOf(0) }
        var services by remember { mutableStateOf(DefaultServices.ITEMS) }
        var servicesLoading by remember { mutableStateOf(true) }
        var servicesError by remember { mutableStateOf<String?>(null) }

        var selectedCategory by remember { mutableStateOf("All") }
        var selectedSupportSubTab by remember { mutableStateOf(0) }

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
            refreshAllData()
            delay(1100)
            appStage = "welcome"
        }

        // Handle Android Hardware Back Navigation cleanly
        PlatformBackHandler(enabled = detailService != null || quoteTarget != null || (appStage == "main" && currentTab != 0)) {
            when {
                quoteTarget != null -> quoteTarget = null
                detailService != null -> detailService = null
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
                    currentTab = 4
                    appStage = "main"
                }
            )
            else -> {
                Scaffold(
                    containerColor = InstaColors.Background,
                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
                    bottomBar = {
                        Surface(
                            color = InstaColors.White,
                            shadowElevation = 6.dp,
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                HorizontalDivider(thickness = 1.dp, color = InstaColors.Border)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .navigationBarsPadding()
                                        .height(62.dp)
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
                                                    .width(24.dp)
                                                    .height(2.5.dp)
                                                    .background(
                                                        color = if (selected) InstaColors.AccentOrange else Color.Transparent,
                                                        shape = RoundedCornerShape(50)
                                                    )
                                            )
                                            Spacer(Modifier.height(5.dp))
                                            Icon(
                                                imageVector = tab.icon,
                                                contentDescription = tab.label,
                                                tint = if (selected) InstaColors.PrimaryNavy else InstaColors.SecondaryText,
                                                modifier = Modifier.size(21.dp)
                                            )
                                            Spacer(Modifier.height(2.dp))
                                            Text(
                                                text = tab.label,
                                                fontSize = 10.sp,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                                color = if (selected) InstaColors.PrimaryNavy else InstaColors.SecondaryText,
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
                                    onNavigateTab = { currentTab = it },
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
                                        currentTab = 3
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
                                3 -> SupportScreen(
                                    user = user,
                                    selectedSubTab = selectedSupportSubTab,
                                    onSubTabChange = { selectedSupportSubTab = it },
                                    onOpenQuickQuote = { slug, title -> quoteTarget = slug to title },
                                    onOpenTracker = { currentTab = 2 }
                                )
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
                                        currentTab = 3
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

        // Individual Service Details Sheet (Benefits, Eligibility, Required Docs, Process Steps, Configured Pricing)
        detailService?.let { svc ->
            ModalBottomSheet(
                onDismissRequest = { detailService = null },
                containerColor = InstaColors.White
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusPill(svc.category.ifBlank { "Compliance" })
                        Text(
                            text = svc.timelineDisplay.ifBlank { "Online Process" },
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = InstaColors.Success
                        )
                    }

                    Text(
                        text = svc.title.ifBlank { svc.shortTitle },
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = InstaColors.PrimaryText
                    )
                    Text(
                        text = svc.fullDescription.ifBlank { svc.shortDescription },
                        fontSize = 13.sp,
                        color = InstaColors.SecondaryText,
                        lineHeight = 19.sp
                    )

                    if (svc.startingFeeDisplay.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = InstaColors.OrangeSoft,
                            border = BorderStroke(1.dp, InstaColors.AccentOrange.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("Configured Starting Fee", fontSize = 11.sp, color = InstaColors.SecondaryText)
                                    Text(svc.startingFeeDisplay, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = InstaColors.PrimaryNavy)
                                }
                                if (svc.feeFootnote.isNotBlank()) {
                                    Text(svc.feeFootnote, fontSize = 10.sp, color = InstaColors.SecondaryText, modifier = Modifier.weight(1f, false))
                                }
                            }
                        }
                    }

                    if (detailLoading && svc.benefits.isEmpty()) {
                        LinearProgressIndicator(color = InstaColors.PrimaryNavy, modifier = Modifier.fillMaxWidth())
                    }

                    if (svc.benefits.isNotEmpty()) {
                        Text("Key Benefits", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = InstaColors.PrimaryText)
                        svc.benefits.take(4).forEach { b ->
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Top) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = InstaColors.Success, modifier = Modifier.size(16.dp).padding(top = 2.dp))
                                Column {
                                    Text(b.title, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = InstaColors.PrimaryText)
                                    if (b.description.isNotBlank()) {
                                        Text(b.description, fontSize = 11.sp, color = InstaColors.SecondaryText, lineHeight = 15.sp)
                                    }
                                }
                            }
                        }
                    }

                    if (svc.eligibility.isNotEmpty()) {
                        Text("Eligibility", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = InstaColors.PrimaryText)
                        svc.eligibility.take(4).forEach { el ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = InstaColors.Background,
                                border = BorderStroke(1.dp, InstaColors.Border),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(el.title, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = InstaColors.PrimaryText)
                                    if (el.description.isNotBlank()) {
                                        Text(el.description, fontSize = 11.sp, color = InstaColors.SecondaryText)
                                    }
                                }
                            }
                        }
                    }

                    if (svc.documentGroups.isNotEmpty()) {
                        Text("Required Documents", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = InstaColors.PrimaryText)
                        svc.documentGroups.forEach { grp ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = InstaColors.Background,
                                border = BorderStroke(1.dp, InstaColors.Border),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    if (grp.groupTitle.isNotBlank()) {
                                        Text(grp.groupTitle, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = InstaColors.PrimaryNavy)
                                    }
                                    grp.items.forEach { docItem ->
                                        Text("• ${docItem.label}", fontSize = 11.sp, color = InstaColors.SecondaryText)
                                    }
                                }
                            }
                        }
                    }

                    if (svc.processSteps.isNotEmpty()) {
                        Text("Filing Process Steps", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = InstaColors.PrimaryText)
                        svc.processSteps.forEach { st ->
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Surface(shape = RoundedCornerShape(4.dp), color = InstaColors.NavySoft) {
                                    Text(
                                        st.stepLabel.ifBlank { "Step" },
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = InstaColors.PrimaryNavy,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                    )
                                }
                                Column {
                                    Text(st.title, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = InstaColors.PrimaryText)
                                    if (st.description.isNotBlank()) {
                                        Text(st.description, fontSize = 11.sp, color = InstaColors.SecondaryText)
                                    }
                                }
                            }
                        }
                    }

                    if (svc.packages.isNotEmpty()) {
                        Text("Configured Packages", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = InstaColors.PrimaryText)
                        svc.packages.forEach { pkg ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (pkg.popular) InstaColors.NavySoft else InstaColors.Background,
                                border = BorderStroke(1.dp, if (pkg.popular) InstaColors.SecondaryBlue else InstaColors.Border),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(pkg.name, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = InstaColors.PrimaryText)
                                        Text(pkg.tierLabel, fontSize = 11.sp, color = InstaColors.SecondaryText)
                                    }
                                    if (pkg.feeDisplay.isNotBlank()) {
                                        Text(pkg.feeDisplay, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = InstaColors.PrimaryNavy)
                                    }
                                }
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = {
                                val title = svc.shortTitle.ifBlank { svc.title }
                                val slug = svc.slug
                                detailService = null
                                quoteTarget = slug to title
                            },
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, InstaColors.Border),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Text("Contact Expert", fontWeight = FontWeight.Bold, color = InstaColors.PrimaryNavy, fontSize = 13.sp)
                        }
                        Button(
                            onClick = {
                                val title = svc.shortTitle.ifBlank { svc.title }
                                val slug = svc.slug
                                detailService = null
                                quoteTarget = slug to title
                            },
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = InstaColors.AccentOrange),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Text("Apply Now", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }
                    Spacer(Modifier.height(20.dp))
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

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(InstaColors.DeepNavy)
    ) {
        // Upper 3:2 visual band preserves the full website `hero_tax_hologram.jpg` subject and blends into DeepNavy below
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1.38f)
                .align(Alignment.TopCenter)
        ) {
            Image(
                painter = painterResource(Res.drawable.hero_tax_hologram),
                contentDescription = "InstaTax.ai Workspace",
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
                                InstaColors.DeepNavy.copy(alpha = 0.80f),
                                InstaColors.PrimaryNavy.copy(alpha = 0.42f),
                                InstaColors.PrimaryNavy.copy(alpha = 0.56f),
                                InstaColors.DeepNavy,
                            )
                        )
                    )
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top bar: Original InstaTax logo + clean Skip button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                InstaBrandLogo(onDarkBg = true, iconSize = 24.dp, wordmarkHeight = 22.dp)
                TextButton(onClick = onSkip) {
                    Text("Skip", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                }
            }

            // Middle space lets the website background image breathe clearly above the crisp bottom panel
            Spacer(Modifier.weight(1f))

            // Crisp Bottom Content Card with Slide Switcher + Indicators + Get Started + Sign In
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = InstaColors.White,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    HorizontalPager(state = pagerState, modifier = Modifier.fillMaxWidth()) { pageIdx ->
                        val slide = ONBOARDING_SLIDES[pageIdx]
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = slide.eyebrow,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = InstaColors.SecondaryBlue,
                                letterSpacing = 0.8.sp
                            )
                            Text(
                                text = slide.title,
                                fontSize = 22.sp,
                                lineHeight = 28.sp,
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

                    // 3-dot slide indicators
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
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = InstaColors.AccentOrange),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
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
                        Text("Existing client? ", fontSize = 12.sp, color = InstaColors.SecondaryText)
                        Text(
                            text = "Sign In",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = InstaColors.PrimaryNavy,
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .clickable(onClick = onSignIn)
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                        )
                    }
                }
            }
        }
    }
}
