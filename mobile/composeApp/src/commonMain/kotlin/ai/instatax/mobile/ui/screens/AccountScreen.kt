package ai.instatax.mobile.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ai.instatax.mobile.data.InstaTaxApi
import ai.instatax.mobile.data.UserProfile
import ai.instatax.mobile.ui.InstaColors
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
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(InstaColors.CanvasBg)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (user != null) {
            // Logged-in Founder Member Pass Card
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = InstaColors.DeepNight),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("INSTATAX FOUNDER PASS", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFFB49DFF))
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
                    Text(user.name, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                    Text(user.email, fontSize = 13.sp, color = Color(0xFFD5D1E4))
                    HorizontalDivider(color = Color.White.copy(alpha = 0.14f))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text("CLIENT ID", fontSize = 10.sp, color = Color(0xFF9F99B5))
                            Text(user.clientId, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                        if (user.phone.isNotBlank()) {
                            Column(horizontalAlignment = Alignment.End) {
                                Text("MOBILE", fontSize = 10.sp, color = Color(0xFF9F99B5))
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
                        Icon(Icons.Rounded.Logout, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Sign Out", color = Color.White, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        } else {
            Text("Client Portal Account", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = InstaColors.Ink)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = !isRegister, onClick = { isRegister = false; error = null }, label = { Text("Sign In") })
                FilterChip(selected = isRegister, onClick = { isRegister = true; error = null }, label = { Text("Create Account") })
            }

            Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = InstaColors.CardWhite)) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (isRegister) {
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text("Full Name") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = phone,
                            onValueChange = { phone = it },
                            label = { Text("Mobile / WhatsApp") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email Address") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Password") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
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
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text(
                            text = if (loading) "Please wait..." else if (isRegister) "Create Founder Account" else "Sign In",
                            fontWeight = FontWeight.Bold
                        )
                    }

                    if (!isRegister) {
                        OutlinedButton(
                            onClick = {
                                email = "founder@technova.in"
                                password = "InstaTax@2026"
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Fill Demo Founder Account", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }

        // Official TSMTX Helpline Card
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = InstaColors.CardWhite),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("TSMTX Advisor Helpline", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = InstaColors.Ink)
                Text(
                    "Mallick Complex, Plot No. A/69, Kharavela Nagar, Unit 3, Bhubaneswar, Odisha 751001",
                    fontSize = 12.sp,
                    color = InstaColors.Muted
                )
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Rounded.Phone, contentDescription = null, tint = InstaColors.ElectricViolet, modifier = Modifier.size(16.dp))
                    Text("9090607089 · 9583958999 · 0674-2917699", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Rounded.Email, contentDescription = null, tint = InstaColors.ElectricViolet, modifier = Modifier.size(16.dp))
                    Text("contact@instatax.ai · Mon–Sat, 10 AM – 6 PM", fontSize = 12.sp, color = InstaColors.Muted)
                }
            }
        }
    }
}

