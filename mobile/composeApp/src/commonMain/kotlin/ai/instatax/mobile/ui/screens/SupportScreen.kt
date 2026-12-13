package ai.instatax.mobile.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ai.instatax.mobile.data.*
import ai.instatax.mobile.ui.*
import kotlinx.coroutines.launch

private data class FaqItem(val category: String, val question: String, val answer: String)
private data class NoticeItem(val id: String, val title: String, val body: String, val time: String, val isUnread: Boolean = true)

private val FAQ_BANK = listOf(
    FaqItem("Business Registration", "How long does Private Limited Company incorporation take?", "MCA SPICe+ approval typically takes 7–12 working days subject to name availability and RoC verification."),
    FaqItem("GST", "Do I need a commercial office for GST Registration?", "No. Residential premises or a virtual office with valid electricity bill, rent agreement, and owner NOC is accepted."),
    FaqItem("Income Tax", "Which ITR form applies to freelancers & founders?", "Salaried individuals use ITR-1/2, business/freelance professionals use ITR-3/4, and Private Limited companies file ITR-6."),
    FaqItem("Legal Services", "Can InstaTax draft NDAs and Founder Agreements?", "Yes. Choose Legal & Agreements in Services or book a Legal Consultation to get lawyer-drafted startup contracts."),
    FaqItem("Payments", "Are government fees included in professional quotes?", "Quotes clearly itemize professional charges separately from actual statutory government fees and state stamp duties."),
    FaqItem("Applications", "How do I upload PAN, Aadhaar, and NOC documents?", "Open the Applications tab, track your Reference ID, and tap Upload next to each pending item in Document Vault."),
    FaqItem("Account & Security", "How is my personal data protected?", "InstaTax.ai stores KYC and tax records in compliance with the Information Technology Act, 2000 and DPDPA 2023."),
)

@Composable
fun SupportScreen(
    user: UserProfile?,
    selectedSubTab: Int = 0,
    onSubTabChange: (Int) -> Unit = {},
    onOpenQuickQuote: (String, String) -> Unit,
    onOpenTracker: () -> Unit,
) {
    val subTabs = listOf("Consult & Desk", "Calculators", "Notifications", "Help & FAQ")
    var selectedToolIdx by remember { mutableStateOf(0) }

    // Support / Consultation ticket state
    var subjectInput by remember { mutableStateOf("Tax & Compliance Consultation") }
    var messageInput by remember { mutableStateOf("") }
    var phoneInput by remember(user) { mutableStateOf(user?.phone ?: "") }
    var submittingTicket by remember { mutableStateOf(false) }
    var ticketSuccess by remember { mutableStateOf<String?>(null) }
    var ticketError by remember { mutableStateOf<String?>(null) }

    // Notifications state
    var notifications by remember {
        mutableStateOf(
            listOf(
                NoticeItem("n1", "GSTR-3B Statutory Reminder", "Ensure purchase & sales invoices are reconciled before the 20th monthly filing cycle.", "Today", true),
                NoticeItem("n2", "KYC Document Vault Active", "Upload PAN, Aadhaar & NOC directly inside Applications to speed up filing review.", "Active", true),
                NoticeItem("n3", "Expert CA Desk Hours", "Advisors are available Mon–Sat, 10:00 AM – 6:00 PM IST on +91 90906 07089.", "Info", false),
            )
        )
    }

    // Searchable FAQ state
    var faqQuery by remember { mutableStateOf("") }
    var faqCategory by remember { mutableStateOf("All") }
    var expandedFaqQuestion by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(InstaColors.Background)
    ) {
        InstaPageHeader(
            badge = "SUPPORT & TOOLS",
            title = "Expert Support",
            subtitle = "Book consultations, compute taxes, read alerts & browse FAQs",
            useHeroBg = false,
            bottomContent = {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(subTabs.indices.toList()) { idx ->
                        PillSelectorButton(
                            label = if (idx == 2) {
                                val unread = notifications.count { it.isUnread }
                                if (unread > 0) "Alerts ($unread)" else "Notifications"
                            } else subTabs[idx],
                            selected = selectedSubTab == idx,
                            onClick = { onSubTabChange(idx) }
                        )
                    }
                }
            }
        )

        when (selectedSubTab) {
            // 0: Consultation Booking & Support Ticket Desk
            0 -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(InstaSpacing.md),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = InstaColors.PrimaryNavy,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("EXPERT CONSULTATION DESK", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = InstaColors.VioletLightText, letterSpacing = 0.6.sp)
                            Text("Book a CA, CS or Legal Advisor", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            Text("Get entity guidance, GST/ITR planning, or contract review.", fontSize = 12.sp, color = Color(0xFFD6E2F5))
                            Button(
                                onClick = { onOpenQuickQuote("private-limited-company", "Expert Consultation") },
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = InstaColors.AccentOrange),
                                modifier = Modifier.fillMaxWidth().padding(top = 4.dp).height(44.dp)
                            ) {
                                Text("Schedule Appointment", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                        }
                    }
                }

                item {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = InstaColors.White,
                        border = BorderStroke(1.dp, InstaColors.Border),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Submit Support Request", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = InstaColors.PrimaryText)
                            OutlinedTextField(
                                value = subjectInput,
                                onValueChange = { subjectInput = it },
                                label = { Text("Topic / Service") },
                                singleLine = true,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = phoneInput,
                                onValueChange = { phoneInput = it },
                                label = { Text("Mobile / WhatsApp *") },
                                singleLine = true,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = messageInput,
                                onValueChange = { messageInput = it },
                                label = { Text("Describe your query or Reference ID") },
                                minLines = 2,
                                maxLines = 4,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            if (ticketSuccess != null) {
                                Text(ticketSuccess!!, color = InstaColors.Success, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            if (ticketError != null) {
                                Text(ticketError!!, color = InstaColors.Error, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                            Button(
                                enabled = !submittingTicket && phoneInput.isNotBlank(),
                                onClick = {
                                    scope.launch {
                                        submittingTicket = true
                                        ticketSuccess = null
                                        ticketError = null
                                        InstaTaxApi.submitQuote(
                                            QuoteSubmitRequest(
                                                serviceSlug = "legal-agreements",
                                                serviceTitle = "Support: ${subjectInput.ifBlank { "General Query" }}",
                                                estimatedFeeDisplay = "Support Ticket",
                                                fullName = user?.name ?: "Client Support Inquiry",
                                                email = user?.email ?: "",
                                                phone = phoneInput,
                                                cityState = messageInput.ifBlank { user?.state ?: "India" },
                                                createTrackableApp = false,
                                            )
                                        ).onSuccess { res ->
                                            ticketSuccess = "Ticket logged cleanly (${res.referenceId}). Our team will reach out."
                                            messageInput = ""
                                        }.onFailure { err ->
                                            ticketError = err.message ?: "Unable to submit request."
                                        }
                                        submittingTicket = false
                                    }
                                },
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = InstaColors.PrimaryNavy),
                                modifier = Modifier.fillMaxWidth().height(46.dp)
                            ) {
                                Text(if (submittingTicket) "Submitting…" else "Send Support Request", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                item {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = InstaColors.White,
                        border = BorderStroke(1.dp, InstaColors.Border),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Direct Support Channels", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = InstaColors.PrimaryText)
                            Text("Phone: +91 90906 07089 / 95839 58999", fontSize = 12.sp, color = InstaColors.SecondaryText)
                            Text("Telephone: 0674-2917699", fontSize = 12.sp, color = InstaColors.SecondaryText)
                            Text("Email: contact@instatax.ai", fontSize = 12.sp, color = InstaColors.SecondaryBlue, fontWeight = FontWeight.SemiBold)
                            Text("Office: Mallick Complex, Plot No. A/69, Kharavela Nagar, Bhubaneswar, Odisha 751001", fontSize = 11.sp, color = InstaColors.SecondaryText)
                        }
                    }
                }
            }

            // 1: Calculators & Due Dates
            1 -> Box(modifier = Modifier.fillMaxSize()) {
                ToolsScreen(
                    selectedToolIndex = selectedToolIdx,
                    onToolChange = { selectedToolIdx = it },
                    showHeader = false,
                    onRequestService = onOpenQuickQuote
                )
            }

            // 2: Notifications Center
            2 -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(InstaSpacing.md),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    SectionHeader(
                        overline = "ALERTS & REMINDERS",
                        title = "Notification Center",
                        actionLabel = "Mark all read",
                        onAction = {
                            notifications = notifications.map { it.copy(isUnread = false) }
                        }
                    )
                }
                items(notifications, key = { it.id }) { item ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (item.isUnread) InstaColors.NavySoft else InstaColors.White,
                        border = BorderStroke(1.dp, if (item.isUnread) InstaColors.SecondaryBlue.copy(alpha = 0.35f) else InstaColors.Border),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                notifications = notifications.map { n ->
                                    if (n.id == item.id) n.copy(isUnread = false) else n
                                }
                                if (item.id == "n2") onOpenTracker()
                            }
                    ) {
                        Row(modifier = Modifier.padding(14.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Box(
                                modifier = Modifier
                                    .padding(top = 4.dp)
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(if (item.isUnread) InstaColors.AccentOrange else InstaColors.Border)
                            )
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(item.title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = InstaColors.PrimaryText)
                                    Text(item.time, fontSize = 10.sp, color = InstaColors.SecondaryText)
                                }
                                Text(item.body, fontSize = 12.sp, color = InstaColors.SecondaryText, lineHeight = 16.sp)
                            }
                        }
                    }
                }
            }

            // 3: Searchable Help & FAQ
            else -> {
                val categories = listOf("All") + FAQ_BANK.map { it.category }.distinct()
                val filteredFaqs = remember(faqQuery, faqCategory) {
                    val q = faqQuery.trim().lowercase()
                    FAQ_BANK.filter { f ->
                        val catOk = faqCategory == "All" || f.category == faqCategory
                        val qOk = q.isEmpty() || f.question.lowercase().contains(q) || f.answer.lowercase().contains(q)
                        catOk && qOk
                    }
                }
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(InstaSpacing.md),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        OutlinedTextField(
                            value = faqQuery,
                            onValueChange = { faqQuery = it },
                            placeholder = { Text("Search GST, ITR, Incorporation, Documents...", fontSize = 13.sp) },
                            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                            singleLine = true,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(categories) { cat ->
                                PillSelectorButton(cat, faqCategory == cat, { faqCategory = cat })
                            }
                        }
                    }
                    items(filteredFaqs, key = { it.question }) { faq ->
                        val open = expandedFaqQuestion == faq.question
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = InstaColors.White,
                            border = BorderStroke(1.dp, if (open) InstaColors.SecondaryBlue else InstaColors.Border),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { expandedFaqQuestion = if (open) null else faq.question }
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(faq.category.uppercase(), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = InstaColors.SecondaryBlue)
                                Text(faq.question, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = InstaColors.PrimaryText)
                                if (open) {
                                    HorizontalDivider(color = InstaColors.Border)
                                    Text(faq.answer, fontSize = 12.sp, color = InstaColors.SecondaryText, lineHeight = 18.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

