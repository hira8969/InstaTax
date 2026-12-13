package ai.instatax.mobile.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ai.instatax.mobile.data.*
import ai.instatax.mobile.ui.*
import kotlinx.coroutines.launch

private val MOBILE_STATES = listOf(
    "Odisha", "Karnataka", "Maharashtra", "Delhi", "Gujarat",
    "Tamil Nadu", "Telangana", "West Bengal", "Uttar Pradesh", "Rajasthan",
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(InstaColors.CanvasBg)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        InstaPageHeader(
            badge = if (user != null) "CLIENT PROFILE & PURCHASES" else "CLIENT PORTAL ACCESS",
            title = if (user != null) user.name else "Sign In with Mobile",
            subtitle = if (user != null) "Manage personal details and view all purchased filings" else "Enter your 10-digit mobile number and verify with Demo OTP 123456",
        )

        Column(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (user != null) {
                // 1. Founder Profile Pass Card
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(InstaColors.DeepNight)
                        .padding(18.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                val avatarBmp = remember(user.avatarUrl) { decodeAvatarImageBitmap(user.avatarUrl) }
                                Box(
                                    modifier = Modifier
                                        .size(60.dp)
                                        .clickable { pickAvatar() },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(56.dp)
                                            .clip(CircleShape)
                                            .background(InstaColors.ElectricViolet),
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
                                                fontSize = 20.sp,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                        }
                                    }
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .size(22.dp)
                                            .clip(CircleShape)
                                            .background(InstaColors.DeepNight),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.PhotoCamera,
                                            contentDescription = "Change Photo",
                                            tint = Color.White,
                                            modifier = Modifier.size(13.dp)
                                        )
                                    }
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text(user.name, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                                    Text(user.email, fontSize = 12.sp, color = Color(0xFFD5D1E4))
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = Color.White.copy(alpha = 0.14f),
                                        modifier = Modifier
                                            .padding(top = 2.dp)
                                            .clip(RoundedCornerShape(50))
                                            .clickable { pickAvatar() }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(Icons.Rounded.PhotoCamera, contentDescription = null, tint = Color.White, modifier = Modifier.size(12.dp))
                                            Text(
                                                text = if (user.avatarUrl.isNotBlank()) "Change Photo" else "Upload Photo",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White
                                            )
                                        }
                                    }
                                }
                            }
                            Surface(shape = RoundedCornerShape(50), color = InstaColors.EmeraldMint.copy(alpha = 0.2f)) {
                                Text(
                                    text = "VERIFIED",
                                    color = Color(0xFF6EE7B7),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        HorizontalDivider(color = Color.White.copy(alpha = 0.14f))

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column {
                                Text("MOBILE", fontSize = 10.sp, color = InstaColors.VioletLightText)
                                Text(user.phone.ifBlank { "Linked" }, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                            Column {
                                Text("GENDER", fontSize = 10.sp, color = InstaColors.VioletLightText)
                                Text(user.gender.ifBlank { "—" }, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("STATE", fontSize = 10.sp, color = InstaColors.VioletLightText)
                                Text(user.state.ifBlank { "India" }, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = {
                                    editingProfile = !editingProfile
                                    profileMsg = null
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = InstaColors.ElectricViolet),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(if (editingProfile) "Close Edit" else "Edit Profile", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            Button(
                                onClick = {
                                    step = "phone"
                                    otpInput = ""
                                    onLogout()
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.14f)),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, tint = Color.White, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Sign Out", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }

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
                // Logged Out -> Mobile OTP Authentication + 1st-Time Onboarding
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = InstaColors.CardWhite,
                    border = BorderStroke(1.dp, InstaColors.Border)
                ) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        when (step) {
                            "phone" -> {
                                Text("Enter Mobile Number", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = InstaColors.Ink)
                                Text("Sign in or create your client profile using your 10-digit mobile number.", fontSize = 12.sp, color = InstaColors.Muted)

                                OutlinedTextField(
                                    value = phoneInput,
                                    onValueChange = { phoneInput = it },
                                    label = { Text("10-Digit Mobile Number (+91)") },
                                    placeholder = { Text("9810000000") },
                                    leadingIcon = { Icon(Icons.Rounded.PhoneAndroid, contentDescription = null) },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                // Demo Helper Box
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = InstaColors.VioletSoft,
                                    border = BorderStroke(1.dp, InstaColors.ElectricViolet.copy(alpha = 0.25f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("Demo Test Account", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = InstaColors.DeepViolet)
                                            Text("Mobile: 9810000000 · Demo OTP: 123456", fontSize = 11.sp, color = InstaColors.Ink)
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = InstaColors.ElectricViolet,
                                            modifier = Modifier.clickable {
                                                phoneInput = "9810000000"
                                                error = null
                                            }
                                        ) {
                                            Text(
                                                text = "Fill Demo",
                                                color = Color.White,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                            )
                                        }
                                    }
                                }

                                if (error != null) {
                                    Text(error!!, color = InstaColors.RoseAlert, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                }

                                Button(
                                    enabled = !loading,
                                    onClick = {
                                        val digits = normalizeIndianDigits(phoneInput)
                                        if (digits.length < 10) {
                                            error = "Please enter a valid 10-digit mobile number."
                                            return@Button
                                        }
                                        scope.launch {
                                            loading = true
                                            error = null
                                            InstaTaxApi.sendOtp(digits)
                                                .onSuccess { res ->
                                                    localFallback = false
                                                    normalizedPhone = res.phone.ifBlank { digits }
                                                    demoOtpBanner = res.demoOtp.ifBlank { "123456" }
                                                    step = "otp"
                                                }
                                                .onFailure {
                                                    localFallback = true
                                                    normalizedPhone = digits
                                                    demoOtpBanner = "123456"
                                                    step = "otp"
                                                }
                                            loading = false
                                        }
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = InstaColors.ElectricViolet),
                                    modifier = Modifier.fillMaxWidth().height(50.dp)
                                ) {
                                    Text(if (loading) "Sending OTP…" else "Send 6-Digit OTP", fontWeight = FontWeight.Bold)
                                }
                            }

                            "otp" -> {
                                Text("Verify OTP Code", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = InstaColors.Ink)
                                Text(
                                    text = "Sent to +91 $normalizedPhone · Change Number",
                                    fontSize = 12.sp,
                                    color = InstaColors.ElectricViolet,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.clickable {
                                        step = "phone"
                                        otpInput = ""
                                        error = null
                                    }
                                )

                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = InstaColors.VioletSoft,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text("DEMO OTP", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = InstaColors.DeepViolet)
                                            Text(demoOtpBanner.ifBlank { "123456" }, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = InstaColors.Ink)
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = InstaColors.ElectricViolet,
                                            modifier = Modifier.clickable { otpInput = demoOtpBanner.ifBlank { "123456" } }
                                        ) {
                                            Text(
                                                text = "Auto-Fill",
                                                color = Color.White,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                            )
                                        }
                                    }
                                }

                                OutlinedTextField(
                                    value = otpInput,
                                    onValueChange = { otpInput = it.filter { ch -> ch.isDigit() }.take(6) },
                                    label = { Text("Enter 6-Digit OTP *") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                if (error != null) {
                                    Text(error!!, color = InstaColors.RoseAlert, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                }

                                Button(
                                    enabled = !loading && otpInput.length == 6,
                                    onClick = {
                                        scope.launch {
                                            loading = true
                                            error = null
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
                                                error = "Incorrect Demo OTP. Use 123456."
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
                                    modifier = Modifier.fillMaxWidth().height(50.dp)
                                ) {
                                    Text(if (loading) "Verifying…" else "Verify & Continue", fontWeight = FontWeight.Bold)
                                }
                            }

                            "onboarding" -> {
                                Surface(shape = RoundedCornerShape(50), color = InstaColors.MintSoft) {
                                    Text(
                                        text = "+91 $normalizedPhone Verified",
                                        color = Color(0xFF065F46),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                                Text("Complete Your Profile", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = InstaColors.Ink)
                                Text("First-time setup: enter your basic details to start.", fontSize = 12.sp, color = InstaColors.Muted)

                                val onboardBmp = remember(avatarInput) { decodeAvatarImageBitmap(avatarInput) }
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = InstaColors.CanvasBg,
                                    border = BorderStroke(1.dp, InstaColors.Border),
                                    modifier = Modifier.fillMaxWidth().clickable { pickAvatar() }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(48.dp)
                                                .clip(CircleShape)
                                                .background(InstaColors.VioletSoft),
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
                                                Icon(Icons.Rounded.PhotoCamera, contentDescription = null, tint = InstaColors.ElectricViolet)
                                            }
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("Profile Photo (Optional)", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = InstaColors.Ink)
                                            Text(
                                                text = if (avatarInput.isNotBlank()) "Photo selected · Tap to change" else "Tap to choose photo from gallery",
                                                fontSize = 11.sp,
                                                color = InstaColors.Muted
                                            )
                                        }
                                    }
                                }

                                OutlinedTextField(
                                    value = nameInput,
                                    onValueChange = { nameInput = it },
                                    label = { Text("Full Name *") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = emailInput,
                                    onValueChange = { emailInput = it },
                                    label = { Text("Email Address *") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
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
                                    modifier = Modifier.fillMaxWidth().height(50.dp)
                                ) {
                                    Text(if (loading) "Saving…" else "Save & Enter Profile", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            // Support Office Card
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = InstaColors.CardWhite,
                border = BorderStroke(1.dp, InstaColors.Border),
                modifier = Modifier.padding(bottom = 24.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("TSMTX Solutions Pvt. Ltd. Desk", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = InstaColors.Ink)
                    Text("Mallick Complex, Plot No. A/69, Kharavela Nagar, Bhubaneswar, Odisha 751001", fontSize = 12.sp, color = InstaColors.Muted)
                    Text("9090607089 · 9583958999 · contact@instatax.ai", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = InstaColors.ElectricViolet)
                }
            }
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
