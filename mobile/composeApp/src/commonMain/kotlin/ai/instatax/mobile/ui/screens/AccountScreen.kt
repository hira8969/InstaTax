package ai.instatax.mobile.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ai.instatax.mobile.data.*
import ai.instatax.mobile.ui.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val MOBILE_STATES = listOf(
    "Odisha", "Bihar", "Delhi", "Maharashtra", "Karnataka", "Gujarat",
    "Uttar Pradesh", "Tamil Nadu", "Telangana", "West Bengal", "Rajasthan",
    "Haryana", "Madhya Pradesh", "Kerala", "Punjab", "Assam", "Jharkhand", "Chhattisgarh",
)

private fun normalizeIndianDigits(raw: String): String {
    val d = raw.filter { it.isDigit() }
    return when {
        d.length == 12 && d.startsWith("91") -> d.drop(2)
        d.length == 11 && d.startsWith("0") -> d.drop(1)
        else -> d
    }
}

@Composable
fun AccountScreen(
    user: UserProfile?,
    authToken: String,
    localRegisteredClients: Map<String, UserProfile>,
    onRegisterLocalClient: (String, UserProfile) -> Unit,
    onAuthSuccess: (String, UserProfile) -> Unit,
    onLogout: () -> Unit,
    onTrackApplication: (String) -> Unit,
    onNavigateServices: () -> Unit,
    onNavigateTools: () -> Unit = {},
    onOpenConsultation: () -> Unit = {},
    onOrdersSynced: (List<ApplicationItem>, List<QuoteResult>) -> Unit = { _, _ -> },
) {
    // OTP Flow State: "phone" | "otp" | "onboarding"
    var step by remember { mutableStateOf("phone") }
    var phoneInput by remember { mutableStateOf("") }
    var normalizedPhone by remember { mutableStateOf("") }
    var otpInput by remember { mutableStateOf("") }
    var demoOtpBanner by remember { mutableStateOf("") }
    var onboardingToken by remember { mutableStateOf("") }
    var localFallback by remember { mutableStateOf(false) }
    var resendCooldown by remember { mutableStateOf(0) }
    val otpFocusRequester = remember { FocusRequester() }

    // First-time Onboarding fields
    var nameInput by remember { mutableStateOf("") }
    var emailInput by remember { mutableStateOf("") }
    var genderInput by remember { mutableStateOf("Male") }
    var stateInput by remember { mutableStateOf("Odisha") }
    var avatarInput by remember { mutableStateOf("") }

    // Purchases & Profile editing
    var purchasesApps by remember { mutableStateOf<List<ApplicationItem>>(emptyList()) }
    var purchasesQuotes by remember { mutableStateOf<List<QuoteResult>>(emptyList()) }
    var purchasesLoading by remember { mutableStateOf(false) }
    var editingProfile by remember { mutableStateOf(false) }
    var showSupportCard by remember { mutableStateOf(false) }
    var showSettingsCard by remember { mutableStateOf(false) }
    var activeLegalDoc by remember { mutableStateOf<String?>(null) }
    var notifyMilestones by remember { mutableStateOf(true) }
    var notifyDueDates by remember { mutableStateOf(true) }
    var profileMsg by remember { mutableStateOf<String?>(null) }

    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    val pickAvatar = rememberAvatarPickerLauncher(
        onImageSelected = { base64 ->
            avatarInput = base64
            if (user != null) {
                scope.launch {
                    loading = true
                    error = null
                    profileMsg = null
                    if (authToken.startsWith("demo-otp:")) {
                        val updated = user.copy(avatarUrl = base64)
                        val tail = user.phone.filter { it.isDigit() }.takeLast(10)
                        if (tail.length == 10) onRegisterLocalClient(tail, updated)
                        onAuthSuccess(authToken, updated)
                        profileMsg = "Profile photo updated cleanly."
                    } else {
                        InstaTaxApi.updateProfile(
                            authToken,
                            ProfileUpdateRequest(
                                name = user.name,
                                email = user.email,
                                gender = user.gender,
                                state = user.state,
                                avatarUrl = base64,
                            )
                        ).onSuccess { resp ->
                            resp.user?.let { onAuthSuccess(resp.token.ifBlank { authToken }, it) }
                            profileMsg = "Profile photo synced cleanly."
                        }.onFailure { err ->
                            error = err.message ?: "Photo upload failed"
                        }
                    }
                    loading = false
                }
            }
        },
        onError = { msg -> error = msg }
    )

    LaunchedEffect(user, authToken) {
        if (user != null) {
            nameInput = user.name
            emailInput = user.email
            genderInput = user.gender.ifBlank { "Male" }
            stateInput = user.state.ifBlank { "Odisha" }
            avatarInput = user.avatarUrl

            if (authToken.startsWith("demo-otp:")) {
                val isSeededDemo = user.phone.contains("9810000000") || user.clientId == "ITX-2026-8492"
                val demoApps = if (isSeededDemo) DefaultServices.DEMO_APPLICATIONS.values.toList() else emptyList()
                purchasesApps = demoApps
                purchasesQuotes = emptyList()
                onOrdersSynced(demoApps, emptyList())
            } else if (authToken.isNotBlank()) {
                purchasesLoading = true
                InstaTaxApi.getPurchases(authToken)
                    .onSuccess { resp ->
                        purchasesApps = resp.applications
                        purchasesQuotes = resp.quotes
                        onOrdersSynced(resp.applications, resp.quotes)
                    }
                    .onFailure {
                        val isSeededDemo = user.phone.contains("9810000000") || user.clientId == "ITX-2026-8492"
                        if (isSeededDemo) {
                            val demoApps = DefaultServices.DEMO_APPLICATIONS.values.toList()
                            purchasesApps = demoApps
                            onOrdersSynced(demoApps, emptyList())
                        }
                    }
                purchasesLoading = false
            }
        }
    }

    LaunchedEffect(step, resendCooldown) {
        if (step == "otp" && resendCooldown > 0) {
            delay(1000)
            resendCooldown -= 1
        }
    }

    LaunchedEffect(step) {
        if (step == "otp") {
            delay(160)
            runCatching { otpFocusRequester.requestFocus() }
        }
    }

    PlatformBackHandler(enabled = user == null && step != "phone") {
        error = null
        step = "phone"
        otpInput = ""
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(InstaColors.CanvasBg)
            .imePadding()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (user == null) {
            // Premium Midnight Navy Login Brand Hero (Zero duplicated titles, Website Hero Backdrop)
            val stepBadge = when (step) {
                "otp" -> "STEP 2 OF 2"
                "onboarding" -> "PROFILE SETUP"
                else -> "STEP 1 OF 2"
            }
            val heroTitle = when (step) {
                "otp" -> "Verify 6-Digit OTP"
                "onboarding" -> "Complete Your Profile"
                else -> "Sign In with Mobile"
            }
            val heroSubtitle = when (step) {
                "otp" -> "Enter the 6-digit verification code sent to +91 $normalizedPhone."
                "onboarding" -> "First-time visit detected — share basic details to open your compliance vault."
                else -> "Passwordless OTP access synced seamlessly with your InstaTax.ai web account."
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(InstaColors.HeaderPurple)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        InstaBrandLogo(onDarkBg = true, iconSize = 24.dp, wordmarkHeight = 21.dp)
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color.White.copy(alpha = 0.18f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f))
                        ) {
                            Text(
                                text = stepBadge,
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.6.sp,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = heroTitle,
                            color = Color.White,
                            fontSize = 23.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = (-0.4).sp
                        )
                        Text(
                            text = heroSubtitle,
                            color = Color(0xFFE7E0FF),
                            fontSize = 12.sp,
                            lineHeight = 18.sp
                        )
                    }
                }
            }
        } else {
            // Unified #673EE5 Purple Profile Header matching the reference UI
            Surface(
                color = InstaColors.HeaderPurple,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 18.dp, vertical = 18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    val avatarBmp = remember(user.avatarUrl) { decodeAvatarImageBitmap(user.avatarUrl) }
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clickable { pickAvatar() },
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(60.dp)
                                .clip(CircleShape)
                                .border(2.5.dp, Color.White, CircleShape)
                                .background(Color.White.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            if (avatarBmp != null) {
                                Image(
                                    bitmap = avatarBmp,
                                    contentDescription = user.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Text(
                                    text = user.name.take(1).uppercase().ifBlank { "I" },
                                    color = Color.White,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(InstaColors.PrimaryNavy),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PhotoCamera,
                                contentDescription = "Change Photo",
                                tint = Color.White,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(user.name, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        Text(user.email, fontSize = 12.sp, color = Color(0xFFEAE3FF))
                        Text(
                            text = "${user.phone.ifBlank { "Linked" }} · ${user.state.ifBlank { "India" }}",
                            fontSize = 11.sp,
                            color = Color(0xFFD9CEFF)
                        )
                    }
                    IconButton(
                        onClick = {
                            editingProfile = !editingProfile
                            profileMsg = null
                        },
                        colors = IconButtonDefaults.iconButtonColors(containerColor = Color.White.copy(alpha = 0.18f)),
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(Icons.Rounded.Edit, contentDescription = "Edit Profile", tint = Color.White, modifier = Modifier.size(17.dp))
                    }
                }
            }
        }

        Column(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (user != null) {

                // Status feedback banner for instant photo upload / edits
                profileMsg?.let { msg ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = InstaColors.MintSoft,
                        border = BorderStroke(1.dp, InstaColors.EmeraldMint.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = InstaColors.EmeraldMint, modifier = Modifier.size(18.dp))
                            Text(msg, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF065F46))
                        }
                    }
                }
                error?.let { errTxt ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFFFEF2F2),
                        border = BorderStroke(1.dp, Color(0xFFFECACA)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(errTxt, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF991B1B), modifier = Modifier.padding(12.dp))
                    }
                }

                // 2. Inline Edit Profile Panel
                if (editingProfile) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = InstaColors.CardWhite,
                        border = BorderStroke(1.dp, InstaColors.Border)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Update Profile Details", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = InstaColors.Ink)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                val editBmp = remember(avatarInput) { decodeAvatarImageBitmap(avatarInput) }
                                Box(
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(CircleShape)
                                        .background(InstaColors.VioletSoft)
                                        .clickable { pickAvatar() },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (editBmp != null) {
                                        Image(bitmap = editBmp, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                                    } else {
                                        Icon(Icons.Rounded.PhotoCamera, contentDescription = null, tint = InstaColors.ElectricViolet)
                                    }
                                }
                                OutlinedButton(
                                    onClick = { pickAvatar() },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(if (avatarInput.isNotBlank()) "Change Photo" else "Upload Photo", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                                if (avatarInput.isNotBlank()) {
                                    TextButton(onClick = { avatarInput = "" }) {
                                        Text("Remove", fontSize = 12.sp, color = InstaColors.RoseAlert)
                                    }
                                }
                            }
                            OutlinedTextField(
                                value = nameInput,
                                onValueChange = { nameInput = it },
                                label = { Text("Full Name") },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = emailInput,
                                onValueChange = { emailInput = it },
                                label = { Text("Email Address") },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                                listOf("Male", "Female", "Other").forEach { g ->
                                    PillSelectorButton(g, genderInput == g, { genderInput = g }, Modifier.weight(1f))
                                }
                            }
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(MOBILE_STATES) { st ->
                                    PillSelectorButton(st, stateInput == st, { stateInput = st })
                                }
                            }
                            profileMsg?.let {
                                Text(it, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = InstaColors.EmeraldMint)
                            }
                            Button(
                                enabled = !loading,
                                onClick = {
                                    scope.launch {
                                        loading = true
                                        if (authToken.startsWith("demo-otp:")) {
                                            val updated = user.copy(
                                                name = nameInput.trim(),
                                                email = emailInput.trim(),
                                                gender = genderInput,
                                                state = stateInput,
                                                avatarUrl = avatarInput
                                            )
                                            val tail = user.phone.filter { it.isDigit() }.takeLast(10)
                                            if (tail.length == 10) onRegisterLocalClient(tail, updated)
                                            onAuthSuccess(authToken, updated)
                                            editingProfile = false
                                            profileMsg = "Saved cleanly."
                                        } else {
                                            InstaTaxApi.updateProfile(
                                                authToken,
                                                ProfileUpdateRequest(nameInput, emailInput, genderInput, stateInput, avatarInput)
                                            ).onSuccess { resp ->
                                                resp.user?.let { onAuthSuccess(resp.token.ifBlank { authToken }, it) }
                                                editingProfile = false
                                                profileMsg = "Saved to account."
                                            }.onFailure { err ->
                                                error = err.message
                                            }
                                        }
                                        loading = false
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = InstaColors.ElectricViolet),
                                modifier = Modifier.fillMaxWidth().height(46.dp)
                            ) {
                                Text(if (loading) "Saving…" else "Save Profile Changes", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // Screen 10 Clean Grouped Menu List
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = InstaColors.CardWhite,
                    border = BorderStroke(1.dp, InstaColors.Border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        ProfileMenuRow(
                            icon = Icons.Rounded.FolderCopy,
                            title = "My Applications",
                            trailingBadge = "${purchasesApps.size}",
                            onClick = {
                                val firstRef = purchasesApps.firstOrNull()?.referenceId ?: "ITX-2026-8492"
                                onTrackApplication(firstRef)
                            }
                        )
                        HorizontalDivider(color = InstaColors.Border)
                        ProfileMenuRow(
                            icon = Icons.Rounded.CalendarMonth,
                            title = "Book Consultation",
                            onClick = onOpenConsultation
                        )
                        HorizontalDivider(color = InstaColors.Border)
                        ProfileMenuRow(
                            icon = Icons.Rounded.PhotoCamera,
                            title = if (user.avatarUrl.isNotBlank()) "Change Profile Photo" else "Upload Profile Photo",
                            onClick = { pickAvatar() }
                        )
                        HorizontalDivider(color = InstaColors.Border)
                        ProfileMenuRow(
                            icon = Icons.Rounded.ManageAccounts,
                            title = if (editingProfile) "Hide Personal Details Editor" else "Edit Personal Details",
                            onClick = {
                                editingProfile = !editingProfile
                                profileMsg = null
                            }
                        )
                        HorizontalDivider(color = InstaColors.Border)
                        ProfileMenuRow(
                            icon = Icons.Rounded.Calculate,
                            title = "Tax & ROC Calculators",
                            onClick = onNavigateTools
                        )
                        HorizontalDivider(color = InstaColors.Border)
                        ProfileMenuRow(
                            icon = Icons.Rounded.HeadsetMic,
                            title = "Help & Support Desk",
                            onClick = { showSupportCard = !showSupportCard }
                        )
                        HorizontalDivider(color = InstaColors.Border)
                        ProfileMenuRow(
                            icon = Icons.Rounded.Security,
                            title = "Settings, Security & Privacy",
                            onClick = { showSettingsCard = !showSettingsCard }
                        )
                        HorizontalDivider(color = InstaColors.Border)
                        ProfileMenuRow(
                            icon = Icons.AutoMirrored.Rounded.Logout,
                            title = "Sign Out",
                            tint = InstaColors.RoseAlert,
                            onClick = {
                                step = "phone"
                                otpInput = ""
                                onLogout()
                            }
                        )
                    }
                }

                if (showSettingsCard) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = InstaColors.CardWhite,
                        border = BorderStroke(1.dp, InstaColors.Border),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Settings & Security", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = InstaColors.Ink)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Application Milestone Alerts", fontSize = 12.sp, color = InstaColors.Ink)
                                Switch(checked = notifyMilestones, onCheckedChange = { notifyMilestones = it })
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Statutory Due Date Reminders", fontSize = 12.sp, color = InstaColors.Ink)
                                Switch(checked = notifyDueDates, onCheckedChange = { notifyDueDates = it })
                            }
                            Text(
                                text = "Protected by OTP verification & encrypted HTTPS transport in compliance with IT Act 2000 & DPDPA 2023.",
                                fontSize = 11.sp,
                                color = InstaColors.Muted,
                                lineHeight = 15.sp
                            )
                            HorizontalDivider(color = InstaColors.Border)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(onClick = { activeLegalDoc = "Privacy Policy" }, shape = RoundedCornerShape(8.dp), modifier = Modifier.weight(1f)) {
                                    Text("Privacy", fontSize = 11.sp)
                                }
                                OutlinedButton(onClick = { activeLegalDoc = "Terms & Conditions" }, shape = RoundedCornerShape(8.dp), modifier = Modifier.weight(1f)) {
                                    Text("Terms", fontSize = 11.sp)
                                }
                                OutlinedButton(onClick = { activeLegalDoc = "Refund Policy" }, shape = RoundedCornerShape(8.dp), modifier = Modifier.weight(1f)) {
                                    Text("Refunds", fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }

                if (showSupportCard) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = InstaColors.VioletSoft,
                        border = BorderStroke(1.dp, InstaColors.ElectricViolet.copy(alpha = 0.25f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("TSMTX Solutions Pvt. Ltd. Desk", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = InstaColors.Ink)
                            Text("Mallick Complex, Plot No. A/69, Kharavela Nagar, Bhubaneswar, Odisha 751001", fontSize = 11.sp, color = InstaColors.Muted)
                            Text("9090607089 · 9583958999 · contact@instatax.ai · Mon–Sat, 10 AM – 6 PM", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = InstaColors.ElectricViolet)
                        }
                    }
                }

                // 3. Purchased Services & Active Filings Section
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("My Purchased Services (${purchasesApps.size})", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = InstaColors.Ink)
                        Text(
                            text = "+ Browse More",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = InstaColors.ElectricViolet,
                            modifier = Modifier.clickable { onNavigateServices() }
                        )
                    }

                    if (purchasesLoading) {
                        Box(modifier = Modifier.fillMaxWidth().padding(20.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = InstaColors.ElectricViolet)
                        }
                    } else if (purchasesApps.isEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = InstaColors.CardWhite,
                            border = BorderStroke(1.dp, InstaColors.Border),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text("No purchased filings yet", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = InstaColors.Ink)
                                Text("Explore GST, Pvt Ltd, Trademark, or Annual ROC services to start your first compliance filing.", fontSize = 12.sp, color = InstaColors.Muted)
                                Button(
                                    onClick = onNavigateServices,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = InstaColors.ElectricViolet)
                                ) {
                                    Text("Explore Services", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    } else {
                        purchasesApps.forEach { app ->
                            val isDone = app.status.equals("Completed", ignoreCase = true)
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = InstaColors.CardWhite,
                                border = BorderStroke(1.dp, InstaColors.Border),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(18.dp))
                                    .clickable { onTrackApplication(app.referenceId) }
                            ) {
                                Column(modifier = Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(app.referenceId, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = InstaColors.ElectricViolet)
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = if (isDone) InstaColors.MintSoft else InstaColors.VioletSoft
                                        ) {
                                            Text(
                                                text = app.status,
                                                color = if (isDone) Color(0xFF065F46) else InstaColors.DeepViolet,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
                                    Text(app.serviceTitle, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = InstaColors.Ink)
                                    if (app.companyProposedName.isNotBlank()) {
                                        Text(app.companyProposedName, fontSize = 12.sp, color = InstaColors.Muted)
                                    }
                                    Text(
                                        text = "Tap to inspect milestones & documents",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = InstaColors.ElectricViolet
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                // Logged Out -> Flagship FinTech Mobile OTP Authentication + 1st-Time Onboarding
                val firebasePhoneReady = remember { FirebasePhoneBridge.isAvailable() }

                fun triggerSendOtp(rawDigits: String) {
                    val digits = normalizeIndianDigits(rawDigits)
                    if (digits.length != 10) {
                        error = "Please enter a valid 10-digit Indian mobile number."
                        return
                    }
                    scope.launch {
                        loading = true
                        error = null
                        if (firebasePhoneReady) {
                            FirebasePhoneBridge.sendOtp("+91$digits")
                                .onSuccess { outcome ->
                                    when (outcome) {
                                        is PhoneSendOutcome.CodeSent -> {
                                            localFallback = false
                                            normalizedPhone = digits
                                            demoOtpBanner = ""
                                            resendCooldown = 30
                                            step = "otp"
                                        }
                                        is PhoneSendOutcome.InstantVerified -> {
                                            InstaTaxApi.verifyFirebasePhone(outcome.idToken)
                                                .onSuccess { res ->
                                                    if (res.exists && res.user != null) {
                                                        onAuthSuccess(res.token, res.user)
                                                    } else if (res.requiresProfile) {
                                                        normalizedPhone = digits
                                                        onboardingToken = res.onboardingToken
                                                        step = "onboarding"
                                                    }
                                                }
                                                .onFailure { err ->
                                                    error = err.message ?: "Firebase login failed."
                                                }
                                        }
                                    }
                                }
                                .onFailure { err ->
                                    error = err.message ?: "Unable to send SMS OTP."
                                }
                            loading = false
                            return@launch
                        }
                        InstaTaxApi.sendOtp(digits)
                            .onSuccess { res ->
                                localFallback = false
                                normalizedPhone = res.phone.ifBlank { digits }
                                demoOtpBanner = res.demoOtp.ifBlank { "123456" }
                                resendCooldown = 30
                                step = "otp"
                            }
                            .onFailure {
                                localFallback = true
                                normalizedPhone = digits
                                demoOtpBanner = "123456"
                                resendCooldown = 30
                                step = "otp"
                            }
                        loading = false
                    }
                }

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = InstaColors.CardWhite,
                    border = BorderStroke(1.dp, InstaColors.Border),
                    shadowElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        when (step) {
                            "phone" -> {
                                val cleanDigits = normalizeIndianDigits(phoneInput)
                                val isValidTen = cleanDigits.length == 10

                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        text = "MOBILE NUMBER",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = InstaColors.SecondaryText,
                                        letterSpacing = 0.6.sp
                                    )
                                    // Custom +91 Country Prefix FinTech Input Box
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = InstaColors.Background,
                                        border = BorderStroke(
                                            width = if (isValidTen) 1.5.dp else 1.dp,
                                            color = if (error != null) InstaColors.RoseAlert
                                            else if (isValidTen) InstaColors.ElectricViolet
                                            else InstaColors.Border
                                        ),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(54.dp)
                                                .padding(horizontal = 14.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = InstaColors.CardWhite,
                                                border = BorderStroke(1.dp, InstaColors.Border)
                                            ) {
                                                Text(
                                                    text = "IN +91",
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = InstaColors.PrimaryNavy,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                                )
                                            }
                                            BasicTextField(
                                                value = phoneInput,
                                                onValueChange = { raw ->
                                                    error = null
                                                    phoneInput = raw.filter { it.isDigit() }.take(10)
                                                },
                                                singleLine = true,
                                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                                cursorBrush = SolidColor(InstaColors.ElectricViolet),
                                                textStyle = TextStyle(
                                                    fontSize = 17.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = InstaColors.Ink,
                                                    letterSpacing = 0.8.sp
                                                ),
                                                modifier = Modifier.weight(1f),
                                                decorationBox = { innerTextField ->
                                                    Box(contentAlignment = Alignment.CenterStart) {
                                                        if (phoneInput.isEmpty()) {
                                                            Text(
                                                                text = "Enter 10-digit number",
                                                                fontSize = 15.sp,
                                                                color = InstaColors.Muted
                                                            )
                                                        }
                                                        innerTextField()
                                                    }
                                                }
                                            )
                                            if (isValidTen) {
                                                Icon(
                                                    imageVector = Icons.Rounded.CheckCircle,
                                                    contentDescription = "Valid number",
                                                    tint = InstaColors.Success,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            } else if (phoneInput.isNotEmpty()) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Close,
                                                    contentDescription = "Clear",
                                                    tint = InstaColors.Muted,
                                                    modifier = Modifier
                                                        .size(19.dp)
                                                        .clickable { phoneInput = "" }
                                                )
                                            }
                                        }
                                    }
                                }

                                if (error != null) {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = Color(0xFFFEF2F2),
                                        border = BorderStroke(1.dp, Color(0xFFFECACA)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = InstaColors.RoseAlert, modifier = Modifier.size(16.dp))
                                            Text(error!!, color = Color(0xFF991B1B), fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                        }
                                    }
                                }

                                Button(
                                    enabled = !loading,
                                    onClick = { triggerSendOtp(phoneInput) },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = InstaColors.ElectricViolet),
                                    modifier = Modifier.fillMaxWidth().height(52.dp)
                                ) {
                                    if (loading) {
                                        CircularProgressIndicator(
                                            color = Color.White,
                                            strokeWidth = 2.dp,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(Modifier.width(8.dp))
                                    }
                                    Text(
                                        text = if (loading) "Sending OTP…" else "Get 6-Digit OTP",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                HorizontalDivider(color = InstaColors.Border)

                                // Compact Quick Demo Access Strip
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = InstaColors.VioletSoft,
                                    border = BorderStroke(1.dp, InstaColors.ElectricViolet.copy(alpha = 0.22f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                            Text("Quick Demo Access", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = InstaColors.DeepViolet)
                                            Text("9810000000 · OTP 123456", fontSize = 11.sp, color = InstaColors.Ink, maxLines = 1)
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = InstaColors.ElectricViolet,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(50))
                                                .clickable {
                                                    phoneInput = "9810000000"
                                                    error = null
                                                    triggerSendOtp("9810000000")
                                                }
                                        ) {
                                            Text(
                                                text = "Try Demo",
                                                color = Color.White,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            "otp" -> {
                                // Mobile Pill + Change Action
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(shape = RoundedCornerShape(50), color = InstaColors.Background) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            Icon(Icons.Rounded.Smartphone, contentDescription = null, tint = InstaColors.PrimaryNavy, modifier = Modifier.size(14.dp))
                                            Text("+91 $normalizedPhone", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = InstaColors.Ink)
                                        }
                                    }
                                    Text(
                                        text = "Change Number",
                                        fontSize = 12.sp,
                                        color = InstaColors.ElectricViolet,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .clickable {
                                                step = "phone"
                                                otpInput = ""
                                                error = null
                                            }
                                            .padding(horizontal = 4.dp, vertical = 2.dp)
                                    )
                                }

                                // 6 Individual OTP Digit Pin Boxes
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        text = "ENTER 6-DIGIT CODE",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = InstaColors.SecondaryText,
                                        letterSpacing = 0.6.sp
                                    )
                                    BasicTextField(
                                        value = otpInput,
                                        onValueChange = { raw ->
                                            error = null
                                            otpInput = raw.filter { it.isDigit() }.take(6)
                                        },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                        singleLine = true,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .focusRequester(otpFocusRequester),
                                        decorationBox = {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                repeat(6) { idx ->
                                                    val char = otpInput.getOrNull(idx)?.toString() ?: ""
                                                    val isCurrent = otpInput.length == idx || (idx == 5 && otpInput.length == 6)
                                                    val isFilled = char.isNotEmpty()
                                                    Box(
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .height(50.dp)
                                                            .clip(RoundedCornerShape(12.dp))
                                                            .background(if (isFilled) InstaColors.VioletSoft else InstaColors.Background)
                                                            .border(
                                                                width = if (isCurrent) 2.dp else 1.dp,
                                                                color = when {
                                                                    error != null -> InstaColors.RoseAlert
                                                                    isCurrent || isFilled -> InstaColors.ElectricViolet
                                                                    else -> InstaColors.Border
                                                                },
                                                                shape = RoundedCornerShape(12.dp)
                                                            ),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Text(
                                                            text = char,
                                                            fontSize = 19.sp,
                                                            fontWeight = FontWeight.ExtraBold,
                                                            color = InstaColors.Ink,
                                                            textAlign = TextAlign.Center
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    )
                                }

                                // Resend Timer + 1-Tap Demo OTP Fill
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (resendCooldown > 0) {
                                        Text(
                                            text = "Resend OTP in ${resendCooldown}s",
                                            fontSize = 12.sp,
                                            color = InstaColors.Muted
                                        )
                                    } else {
                                        Text(
                                            text = "Resend OTP",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = InstaColors.ElectricViolet,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .clickable { triggerSendOtp(normalizedPhone) }
                                                .padding(vertical = 2.dp)
                                        )
                                    }

                                    if (!firebasePhoneReady) {
                                        val activeDemoCode = demoOtpBanner.ifBlank { "123456" }
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = InstaColors.VioletSoft,
                                            border = BorderStroke(1.dp, InstaColors.ElectricViolet.copy(alpha = 0.25f)),
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(50))
                                                .clickable {
                                                    error = null
                                                    otpInput = activeDemoCode
                                                }
                                        ) {
                                            Text(
                                                text = "Fill Demo: $activeDemoCode",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = InstaColors.ElectricViolet,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                            )
                                        }
                                    }
                                }

                                if (error != null) {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = Color(0xFFFEF2F2),
                                        border = BorderStroke(1.dp, Color(0xFFFECACA)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = InstaColors.RoseAlert, modifier = Modifier.size(16.dp))
                                            Text(error!!, color = Color(0xFF991B1B), fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                        }
                                    }
                                }

                                Button(
                                    enabled = !loading && otpInput.length == 6,
                                    onClick = {
                                        scope.launch {
                                            loading = true
                                            error = null
                                            if (firebasePhoneReady) {
                                                FirebasePhoneBridge.verifyOtp(otpInput)
                                                    .onSuccess { idToken ->
                                                        InstaTaxApi.verifyFirebasePhone(idToken)
                                                            .onSuccess { res ->
                                                                if (res.exists && res.user != null) {
                                                                    onAuthSuccess(res.token, res.user)
                                                                } else if (res.requiresProfile) {
                                                                    onboardingToken = res.onboardingToken
                                                                    step = "onboarding"
                                                                }
                                                            }
                                                            .onFailure { err ->
                                                                error = err.message ?: "Verification failed"
                                                            }
                                                    }
                                                    .onFailure { err ->
                                                        error = err.message ?: "Incorrect or expired OTP"
                                                    }
                                                loading = false
                                                return@launch
                                            }
                                            var handled = false
                                            InstaTaxApi.verifyOtp(normalizedPhone, otpInput)
                                                .onSuccess { res ->
                                                    localFallback = false
                                                    handled = true
                                                    if (res.exists && res.user != null) {
                                                        onAuthSuccess(res.token, res.user)
                                                    } else if (res.requiresProfile) {
                                                        onboardingToken = res.onboardingToken
                                                        step = "onboarding"
                                                    }
                                                }
                                                .onFailure { err ->
                                                    if (otpInput != "123456") {
                                                        error = err.message ?: "Incorrect OTP"
                                                        handled = true
                                                    }
                                                }
                                            if (handled) {
                                                loading = false
                                                return@launch
                                            }

                                            if (otpInput != "123456") {
                                                error = "Incorrect OTP. Use Demo OTP 123456."
                                                loading = false
                                                return@launch
                                            }

                                            val seededDemoUser = if (normalizedPhone == "9810000000") {
                                                UserProfile(
                                                    name = "Aarav Mehta",
                                                    email = "founder@technova.in",
                                                    clientId = "ITX-2026-8492",
                                                    phone = "+91 9810000000",
                                                    gender = "Male",
                                                    state = "Karnataka",
                                                    phoneVerified = true
                                                )
                                            } else {
                                                localRegisteredClients[normalizedPhone]
                                            }

                                            if (seededDemoUser != null) {
                                                onAuthSuccess("demo-otp:$normalizedPhone", seededDemoUser)
                                            } else {
                                                onboardingToken = "demo-onboard:$normalizedPhone"
                                                step = "onboarding"
                                            }
                                            loading = false
                                        }
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = InstaColors.ElectricViolet),
                                    modifier = Modifier.fillMaxWidth().height(52.dp)
                                ) {
                                    if (loading) {
                                        CircularProgressIndicator(
                                            color = Color.White,
                                            strokeWidth = 2.dp,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(Modifier.width(8.dp))
                                    }
                                    Text(
                                        text = if (loading) "Verifying…" else "Verify & Continue",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            "onboarding" -> {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(shape = RoundedCornerShape(50), color = InstaColors.MintSoft) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = InstaColors.Success, modifier = Modifier.size(14.dp))
                                            Text(
                                                text = "+91 $normalizedPhone Verified",
                                                color = Color(0xFF065F46),
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                    Text(
                                        text = "Change",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = InstaColors.ElectricViolet,
                                        modifier = Modifier.clickable {
                                            step = "phone"
                                            otpInput = ""
                                            error = null
                                        }
                                    )
                                }

                                // Centered Circular Avatar Upload
                                val onboardBmp = remember(avatarInput) { decodeAvatarImageBitmap(avatarInput) }
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(72.dp)
                                            .clickable { pickAvatar() },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(68.dp)
                                                .clip(CircleShape)
                                                .background(InstaColors.VioletSoft)
                                                .border(1.5.dp, InstaColors.ElectricViolet.copy(alpha = 0.35f), CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (onboardBmp != null) {
                                                Image(
                                                    bitmap = onboardBmp,
                                                    contentDescription = "Profile photo",
                                                    contentScale = ContentScale.Crop,
                                                    modifier = Modifier.fillMaxSize()
                                                )
                                            } else {
                                                Icon(
                                                    Icons.Rounded.Person,
                                                    contentDescription = null,
                                                    tint = InstaColors.ElectricViolet,
                                                    modifier = Modifier.size(32.dp)
                                                )
                                            }
                                        }
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.BottomEnd)
                                                .size(24.dp)
                                                .clip(CircleShape)
                                                .background(InstaColors.ElectricViolet),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                Icons.Rounded.PhotoCamera,
                                                contentDescription = "Upload photo",
                                                tint = Color.White,
                                                modifier = Modifier.size(13.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = if (avatarInput.isNotBlank()) "Change Profile Photo" else "Add Profile Photo (Optional)",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = InstaColors.ElectricViolet,
                                        modifier = Modifier.clickable { pickAvatar() }
                                    )
                                }

                                OutlinedTextField(
                                    value = nameInput,
                                    onValueChange = { nameInput = it },
                                    label = { Text("Full Name *") },
                                    leadingIcon = { Icon(Icons.Rounded.PersonOutline, contentDescription = null) },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = emailInput,
                                    onValueChange = { emailInput = it },
                                    label = { Text("Email Address *") },
                                    leadingIcon = { Icon(Icons.Rounded.MailOutline, contentDescription = null) },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Text("Gender *", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = InstaColors.Ink)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                    listOf("Male", "Female", "Other").forEach { g ->
                                        PillSelectorButton(g, genderInput == g, { genderInput = g }, Modifier.weight(1f))
                                    }
                                }

                                Text("State *", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = InstaColors.Ink)
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(MOBILE_STATES) { st ->
                                        PillSelectorButton(st, stateInput == st, { stateInput = st })
                                    }
                                }

                                if (error != null) {
                                    Text(error!!, color = InstaColors.RoseAlert, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                }

                                Button(
                                    enabled = !loading && nameInput.isNotBlank() && emailInput.contains("@"),
                                    onClick = {
                                        scope.launch {
                                            loading = true
                                            error = null
                                            if (!onboardingToken.startsWith("demo-onboard:") && onboardingToken.isNotBlank()) {
                                                var savedOnline = false
                                                InstaTaxApi.completeOtpProfile(
                                                    OtpOnboardingRequest(onboardingToken, nameInput, emailInput, genderInput, stateInput, avatarInput)
                                                ).onSuccess { resp ->
                                                    resp.user?.let { onAuthSuccess(resp.token, it) }
                                                    savedOnline = true
                                                }.onFailure { err ->
                                                    error = err.message
                                                }
                                                if (savedOnline) {
                                                    loading = false
                                                    return@launch
                                                }
                                                if (error != null) {
                                                    loading = false
                                                    return@launch
                                                }
                                            }

                                            val profile = UserProfile(
                                                name = nameInput.trim(),
                                                email = emailInput.trim().lowercase(),
                                                phone = "+91 $normalizedPhone",
                                                gender = genderInput,
                                                state = stateInput,
                                                avatarUrl = avatarInput,
                                                phoneVerified = true,
                                                clientId = "ITX-2026-${(1000..9999).random()}",
                                                role = "client"
                                            )
                                            onRegisterLocalClient(normalizedPhone, profile)
                                            onAuthSuccess("demo-otp:$normalizedPhone", profile)
                                            loading = false
                                        }
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = InstaColors.ElectricViolet),
                                    modifier = Modifier.fillMaxWidth().height(52.dp)
                                ) {
                                    Text(
                                        text = if (loading) "Creating Profile…" else "Complete Setup & Enter",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                // FinTech Security & Sync Assurances + Legal Links
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = InstaColors.CardWhite,
                    border = BorderStroke(1.dp, InstaColors.Border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AuthTrustRow(
                            icon = Icons.Rounded.Sync,
                            title = "Synced Across Web & Mobile",
                            subtitle = "Existing website accounts open directly with all active filings."
                        )
                        HorizontalDivider(color = InstaColors.Border)
                        AuthTrustRow(
                            icon = Icons.Rounded.VerifiedUser,
                            title = "DPDPA 2023 & Encrypted KYC",
                            subtitle = "PAN, GSTIN & uploaded documents stay encrypted end-to-end."
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("By continuing, you agree to ", fontSize = 11.sp, color = InstaColors.Muted)
                    Text(
                        text = "Terms",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = InstaColors.ElectricViolet,
                        modifier = Modifier.clickable { activeLegalDoc = "Terms & Conditions" }
                    )
                    Text(" & ", fontSize = 11.sp, color = InstaColors.Muted)
                    Text(
                        text = "Privacy Policy",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = InstaColors.ElectricViolet,
                        modifier = Modifier.clickable { activeLegalDoc = "Privacy Policy" }
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }

    activeLegalDoc?.let { docTitle ->
            AlertDialog(
                onDismissRequest = { activeLegalDoc = null },
                containerColor = InstaColors.CardWhite,
                title = { Text(docTitle, fontWeight = FontWeight.Bold, color = InstaColors.Ink) },
                text = {
                    Text(
                        text = when (docTitle) {
                            "Privacy Policy" -> "TSMTX Solutions Private Limited (InstaTax.ai) protects personal, PAN, GSTIN & uploaded KYC data under the Information Technology Act, 2000 and DPDPA 2023. Data is used strictly for requested statutory filings and never sold."
                            "Terms & Conditions" -> "InstaTax.ai is a technology-enabled business facilitation platform connecting founders with independent qualified CAs, CSs & legal professionals. Filings remain subject to regulatory timelines of MCA, GSTN, Income Tax & IP India."
                            else -> "Cancellation & Refund Policy: Refunds are eligible within 24 hours of payment if filing/document processing has not begun. Contact refund@instatax.ai with order ID for review."
                        },
                        fontSize = 12.sp,
                        color = InstaColors.Muted,
                        lineHeight = 18.sp
                    )
                },
                confirmButton = {
                    Button(
                        onClick = { activeLegalDoc = null },
                        colors = ButtonDefaults.buttonColors(containerColor = InstaColors.PrimaryNavy)
                    ) { Text("Close") }
                }
            )
        }
    }

@Composable
private fun AuthTrustRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(InstaColors.VioletSoft),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = InstaColors.ElectricViolet, modifier = Modifier.size(18.dp))
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(title, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = InstaColors.Ink)
            Text(subtitle, fontSize = 11.sp, color = InstaColors.Muted, lineHeight = 15.sp)
        }
    }
}

@Composable
private fun ProfileMenuRow(
    icon: ImageVector,
    title: String,
    trailingBadge: String? = null,
    tint: Color = InstaColors.Ink,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(if (tint == InstaColors.RoseAlert) Color(0xFFFEF2F2) else InstaColors.VioletSoft),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (tint == InstaColors.RoseAlert) InstaColors.RoseAlert else InstaColors.ElectricViolet,
                modifier = Modifier.size(18.dp)
            )
        }
        Text(
            text = title,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = tint,
            modifier = Modifier.weight(1f)
        )
        if (trailingBadge != null) {
            Surface(shape = RoundedCornerShape(50), color = InstaColors.ElectricViolet) {
                Text(
                    text = trailingBadge,
                    color = Color.White,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
        }
    }
}
