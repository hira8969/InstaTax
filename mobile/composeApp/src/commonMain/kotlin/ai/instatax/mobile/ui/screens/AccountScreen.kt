package ai.instatax.mobile.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ai.instatax.mobile.data.InstaTaxApi
import ai.instatax.mobile.data.UserProfile
import ai.instatax.mobile.ui.*
import kotlinx.coroutines.launch

@Composable
fun AccountScreen(
    user: UserProfile?,
    onAuthSuccess: (String, UserProfile) -> Unit,
    onLogout: () -> Unit,
) {
    var isRegister by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(InstaColors.CanvasBg)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        InstaPageHeader(
            badge = "INSTATAX CLIENT DESK",
            title = if (user != null) "Founder Profile" else "Client Portal Sign-In",
            subtitle = if (user != null) "Manage your filings, credentials & advisor support" else "Sign in or register to link filings across web & mobile",
        )

        Column(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (user != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(Brush.linearGradient(listOf(InstaColors.DeepNight, InstaColors.HeroGlow)))
                        .padding(20.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(InstaColors.ElectricViolet),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = user.name.take(1).uppercase(),
                                        color = Color.White,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                                Column {
                                    Text(user.name, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                                    Text(user.email, fontSize = 12.sp, color = Color(0xFFD5D1E4))
                                }
                            }
                            Surface(shape = RoundedCornerShape(50), color = InstaColors.ElectricViolet) {
                                Text(
                                    text = user.role.uppercase(),
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        HorizontalDivider(color = Color.White.copy(alpha = 0.14f))

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column {
                                Text("CLIENT ID", fontSize = 10.sp, color = InstaColors.VioletLightText)
                                Text(user.clientId, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                            if (user.phone.isNotBlank()) {
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("MOBILE", fontSize = 10.sp, color = InstaColors.VioletLightText)
                                    Text(user.phone, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                }
                            }
                        }

                        Button(
                            onClick = onLogout,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.14f)),
                            modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Sign Out", color = Color.White, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    PillSelectorButton("Sign In", !isRegister, { isRegister = false; error = null }, Modifier.weight(1f))
                    PillSelectorButton("Create Account", isRegister, { isRegister = true; error = null }, Modifier.weight(1f))
                }

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = InstaColors.CardWhite,
                    border = BorderStroke(1.dp, InstaColors.Border)
                ) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        if (isRegister) {
                            OutlinedTextField(
                                value = name,
                                onValueChange = { name = it },
                                label = { Text("Full Name") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = phone,
                                onValueChange = { phone = it },
                                label = { Text("Mobile / WhatsApp") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it },
                            label = { Text("Email Address") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it },
                            label = { Text("Password") },
                            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                            trailingIcon = {
                                IconButton(onClick = { showPassword = !showPassword }) {
                                    Icon(
                                        if (showPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                        contentDescription = "Toggle password visibility"
                                    )
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        if (error != null) {
                            Text(error!!, color = InstaColors.RoseAlert, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        }

                        Button(
                            enabled = !loading,
                            onClick = {
                                scope.launch {
                                    loading = true
                                    error = null
                                    val result = if (isRegister) {
                                        InstaTaxApi.register(name, email, phone, password)
                                    } else {
                                        InstaTaxApi.login(email, password)
                                    }
                                    result
                                        .onSuccess { resp ->
                                            onAuthSuccess(resp.token, resp.user!!)
                                        }
                                        .onFailure { err ->
                                            error = err.message ?: "Authentication failed"
                                        }
                                    loading = false
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = InstaColors.ElectricViolet),
                            modifier = Modifier.fillMaxWidth().height(50.dp)
                        ) {
                            Text(
                                text = when {
                                    loading -> "Authenticating…"
                                    isRegister -> "Create Founder Account"
                                    else -> "Sign In to InstaTax"
                                },
                                fontWeight = FontWeight.Bold
                            )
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
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("TSMTX Solutions Pvt. Ltd. Desk", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = InstaColors.Ink)
                    Text("Kharavela Nagar, Unit 3, Bhubaneswar, Odisha 751001", fontSize = 12.sp, color = InstaColors.Muted)
                    Text("9090607089 · 9583958999 · contact@instatax.ai", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = InstaColors.ElectricViolet)
                }
            }
        }
    }
}
