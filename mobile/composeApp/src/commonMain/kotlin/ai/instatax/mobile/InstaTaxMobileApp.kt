package ai.instatax.mobile

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ai.instatax.mobile.data.*
import ai.instatax.mobile.ui.*
import ai.instatax.mobile.ui.screens.*
import instataxmobile.composeapp.generated.resources.Res
import instataxmobile.composeapp.generated.resources.hero_consultant
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource

private data class NavTab(val label: String, val icon: ImageVector)

private val TABS = listOf(
    NavTab("Home", Icons.Rounded.Home),
    NavTab("Services", Icons.Rounded.GridView),
    NavTab("Tools", Icons.Rounded.Calculate),
    NavTab("Track", Icons.Rounded.AssignmentTurnedIn),
    NavTab("Profile", Icons.Rounded.Person),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InstaTaxMobileApp() {
    InstaTaxMobileTheme {
        // Stage: "splash" -> "welcome" -> "main"
        var appStage by remember { mutableStateOf("splash") }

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
            delay(1050)
            appStage = "welcome"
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
                    containerColor = InstaColors.CanvasBg,
                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
                    bottomBar = {
                        Surface(
                            color = InstaColors.CardWhite,
                            shadowElevation = 8.dp,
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
                                                    .width(22.dp)
                                                    .height(2.5.dp)
                                                    .background(
                                                        color = if (selected) InstaColors.ElectricViolet else Color.Transparent,
                                                        shape = RoundedCornerShape(50)
                                                    )
                                            )
                                            Spacer(Modifier.height(5.dp))
                                            Icon(
                                                imageVector = tab.icon,
                                                contentDescription = tab.label,
                                                tint = if (selected) InstaColors.ElectricViolet else InstaColors.Muted,
                                                modifier = Modifier.size(21.dp)
                                            )
                                            Spacer(Modifier.height(2.dp))
                                            Text(
                                                text = tab.label,
                                                fontSize = 10.sp,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                                color = if (selected) InstaColors.ElectricViolet else InstaColors.Muted,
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
                            animationSpec = tween(200),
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
                                    },
                                    onNavigateTools = {
                                        currentTab = 2
                                    },
                                    onOpenConsultation = {
                                        quoteTarget = "private-limited-company" to "Expert Consultation"
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Service Details Modal Sheet (Screen 6 Layout — Zero Visible Rupee Fees)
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
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = InstaColors.CanvasBg,
                        border = BorderStroke(1.dp, InstaColors.Border),
                        modifier = Modifier.fillMaxWidth()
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
                                val (catIcon, catColor) = categoryVisuals(svc.category)
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(catColor.copy(alpha = 0.14f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(catIcon, contentDescription = null, tint = catColor, modifier = Modifier.size(22.dp))
                                }
                                Column {
                                    Text(svc.category.ifBlank { "Compliance" }, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = InstaColors.ElectricViolet)
                                    Text("Timeline: ${svc.timelineDisplay.ifBlank { "5–10 Days" }}", fontSize = 11.sp, color = InstaColors.Muted)
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(InstaColors.MintSoft),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = InstaColors.EmeraldMint, modifier = Modifier.size(16.dp))
                            }
                        }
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

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(
                            "Expert Assistance by CA, CS & Legal Desk",
                            "Quick Online Processing & E-Filing",
                            "Dedicated Document Verification Guidance",
                            "Post-Registration Statutory Support",
                        ).forEach { line ->
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = InstaColors.EmeraldMint, modifier = Modifier.size(17.dp))
                                Text(line, fontSize = 12.sp, color = InstaColors.Ink, fontWeight = FontWeight.Medium)
                            }
                        }
                    }

                    if (svc.packages.isNotEmpty()) {
                        Text("Service Scope Tiers", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = InstaColors.Ink)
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
                                    Text("Included", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = InstaColors.ElectricViolet)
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
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, InstaColors.Border),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Text("Request Quote", fontWeight = FontWeight.Bold, color = InstaColors.Ink, fontSize = 13.sp)
                        }
                        Button(
                            onClick = {
                                val title = svc.shortTitle.ifBlank { svc.title }
                                val slug = svc.slug
                                detailService = null
                                quoteTarget = slug to title
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = InstaColors.ElectricViolet),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Text("Apply Now", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }
                    Spacer(Modifier.height(20.dp))
                }
            }
        }

        // Book Consultation / Custom Quote Sheet (Screen 7 Layout)
        quoteTarget?.let { (slug, title) ->
            val consultTypes = listOf(
                title,
                "Tax Consultation",
                "Business Advisory",
                "Legal & Agreements",
            ).distinct()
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
                containerColor = InstaColors.CardWhite
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Book Consultation & Quote", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = InstaColors.Ink)

                    if (result != null) {
                        Surface(shape = RoundedCornerShape(14.dp), color = InstaColors.MintSoft, modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("Request Confirmed!", fontWeight = FontWeight.ExtraBold, color = Color(0xFF065F46))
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
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = InstaColors.DeepNight),
                                modifier = Modifier.fillMaxWidth().height(48.dp)
                            ) {
                                Text("Track Live Application")
                            }
                        }
                    } else {
                        Text("Select Consultation Type", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = InstaColors.Ink)
                        consultTypes.forEach { opt ->
                            val active = selectedConsult == opt
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (active) InstaColors.VioletSoft else InstaColors.CanvasBg,
                                border = BorderStroke(1.dp, if (active) InstaColors.ElectricViolet else InstaColors.Border),
                                onClick = { selectedConsult = opt },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(opt, fontSize = 13.sp, fontWeight = if (active) FontWeight.Bold else FontWeight.Medium, color = InstaColors.Ink)
                                    RadioButton(
                                        selected = active,
                                        onClick = { selectedConsult = opt },
                                        colors = RadioButtonDefaults.colors(selectedColor = InstaColors.ElectricViolet)
                                    )
                                }
                            }
                        }

                        Text("Preferred Time Slot", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = InstaColors.Ink)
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
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = phone,
                            onValueChange = { phone = it },
                            label = { Text("Mobile / WhatsApp *") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it },
                            label = { Text("Email Address") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = cityState,
                            onValueChange = { cityState = it },
                            label = { Text("City / State") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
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
                                            serviceTitle = "$selectedConsult ($selectedSlot)",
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
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = InstaColors.ElectricViolet),
                            modifier = Modifier.fillMaxWidth().height(50.dp)
                        ) {
                            Text(if (submitting) "Submitting…" else "Book Appointment", fontWeight = FontWeight.Bold)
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
            .background(InstaColors.DeepNight)
    ) {
        CurvedBrandWave(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(180.dp)
        )
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            InstaBrandLogo(onDarkBg = true, iconSize = 36.dp, wordmarkHeight = 34.dp)
            Text(
                text = "Business Registration, Taxation,\nLegal & Compliance",
                color = Color(0xFFD4CEE8),
                fontSize = 13.sp,
                lineHeight = 19.sp,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(8.dp))
            CircularProgressIndicator(
                color = InstaColors.ElectricViolet,
                trackColor = Color.White.copy(alpha = 0.14f),
                strokeWidth = 3.dp,
                modifier = Modifier.size(34.dp)
            )
        }
    }
}

@Composable
private fun WelcomeIntroStage(
    onSkip: () -> Unit,
    onGetStarted: () -> Unit,
    onSignIn: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        CurvedBrandWave(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(115.dp)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 22.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                InstaBrandLogo(onDarkBg = false, iconSize = 24.dp, wordmarkHeight = 22.dp)
                TextButton(onClick = onSkip) {
                    Text("Skip", color = InstaColors.Muted, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = buildAnnotatedString {
                        append("Your Complete\n")
                        withStyle(SpanStyle(color = InstaColors.ElectricViolet)) {
                            append("Business & Tax Partner")
                        }
                    },
                    fontSize = 26.sp,
                    lineHeight = 32.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = InstaColors.Ink,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Registration, Tax Filing, Compliance, Legal & Expert Consultation — All in One App.",
                    fontSize = 13.sp,
                    color = InstaColors.Muted,
                    lineHeight = 19.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )

                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = InstaColors.VioletSoft,
                    border = BorderStroke(2.dp, InstaColors.ElectricViolet.copy(alpha = 0.25f)),
                    modifier = Modifier.size(width = 240.dp, height = 220.dp)
                ) {
                    Image(
                        painter = painterResource(Res.drawable.hero_consultant),
                        contentDescription = "InstaTax.ai Advisor",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth().padding(bottom = 18.dp)
            ) {
                Button(
                    onClick = onGetStarted,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = InstaColors.ElectricViolet),
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Text("Get Started", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
                TextButton(onClick = onSignIn) {
                    Text(
                        text = "Already registered? Sign In with Mobile OTP",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}
