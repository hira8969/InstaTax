package ai.instatax.mobile.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ai.instatax.mobile.data.DefaultServices
import ai.instatax.mobile.ui.*
import kotlin.math.ceil
import kotlin.math.roundToLong

private data class StampDutyConfig(
    val moa: Int,
    val aoaBase: Int,
    val perLakh: Int,
    val spice: Int
)

private val STATE_DUTIES = mapOf(
    "Maharashtra" to StampDutyConfig(1000, 1000, 500, 500),
    "Delhi NCR" to StampDutyConfig(200, 150, 0, 10),
    "Karnataka" to StampDutyConfig(1000, 1000, 500, 20),
    "Odisha" to StampDutyConfig(300, 300, 150, 10),
    "Gujarat" to StampDutyConfig(100, 500, 500, 20),
    "Tamil Nadu" to StampDutyConfig(200, 300, 300, 20),
)

@Composable
fun ToolsScreen(
    selectedToolIndex: Int = 0,
    onToolChange: (Int) -> Unit = {},
    showHeader: Boolean = true,
    onRequestService: (String, String) -> Unit,
) {
    val tabs = listOf("GST Calc", "Income Tax", "TDS Calc", "Stamp Duty", "GST Interest", "Due Dates")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(InstaColors.CanvasBg)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (showHeader) {
            InstaPageHeader(
                badge = "UTILITIES",
                title = "Tax & ROC Calculators",
                subtitle = "Compute GST billing slabs, FY 24–25 tax, TDS, stamp duty & due dates.",
                useHeroBg = false,
            )
        } else {
            Spacer(Modifier.height(4.dp))
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            itemsIndexed(tabs) { idx, label ->
                PillSelectorButton(
                    label = label,
                    selected = selectedToolIndex == idx,
                    onClick = { onToolChange(idx) }
                )
            }
        }

        Box(modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 28.dp)) {
            when (selectedToolIndex) {
                0 -> GstCalculatorCard { onRequestService("gst-registration", "GST Registration") }
                1 -> IncomeTaxCalculatorCard { onRequestService("income-tax-return", "Income Tax Return (ITR)") }
                2 -> TdsCalculatorCard { onRequestService("tds-return-filing", "TDS Return Filing") }
                3 -> StampDutyCalculatorCard { onRequestService("private-limited-company", "Private Limited Company") }
                4 -> GstInterestCalculatorCard { onRequestService("gst-return-filing", "GST Return Filing") }
                else -> ComplianceCalendarCard { onRequestService("annual-roc-tax-compliance", "Annual ROC & Tax Compliance") }
            }
        }
    }
}

@Composable
private fun GstCalculatorCard(onAction: () -> Unit) {
    var amountText by remember { mutableStateOf("10000") }
    var rate by remember { mutableStateOf(18) }
    var exclusive by remember { mutableStateOf(true) }

    val raw = amountText.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
    val net = if (exclusive) raw else raw / (1.0 + rate / 100.0)
    val gst = if (exclusive) raw * rate / 100.0 else raw - net
    val gross = if (exclusive) raw + gst else raw

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = InstaColors.CardWhite,
            border = BorderStroke(1.dp, InstaColors.Border)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text("Invoice Amount (INR)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    listOf("10000" to "10K", "50000" to "50K", "100000" to "1L", "500000" to "5L").forEach { (valStr, lbl) ->
                        PillSelectorButton(
                            label = lbl,
                            selected = amountText == valStr,
                            onClick = { amountText = valStr },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Text("GST Rate Slab", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = InstaColors.Ink)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    listOf(5, 12, 18, 28).forEach { slab ->
                        PillSelectorButton(
                            label = "$slab%",
                            selected = rate == slab,
                            onClick = { rate = slab },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    PillSelectorButton("Exclusive (+GST)", exclusive, { exclusive = true }, Modifier.weight(1f))
                    PillSelectorButton("Inclusive", !exclusive, { exclusive = false }, Modifier.weight(1f))
                }
            }
        }

        SummaryDarkCard(
            title = "GST BREAKDOWN ($rate%)",
            rows = listOf(
                "Net Taxable Amount" to formatInr(net),
                "CGST (${rate / 2.0}%)" to formatInr(gst / 2.0),
                "SGST (${rate / 2.0}%)" to formatInr(gst / 2.0),
            ),
            totalLabel = "Gross Invoice Value",
            totalValue = formatInr(gross),
            ctaText = "Request GST Registration / Filing Quote",
            primaryShare = if (gross > 0) (net / gross).toFloat() else 0.85f,
            primaryLegend = "Principal",
            secondaryLegend = "GST Tax",
            onAction = onAction
        )
    }
}

@Composable
private fun IncomeTaxCalculatorCard(onAction: () -> Unit) {
    var incomeText by remember { mutableStateOf("1200000") }
    var salaried by remember { mutableStateOf(true) }

    val gross = incomeText.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
    val stdDed = if (salaried) minOf(75000.0, gross) else 0.0
    val taxable = (gross - stdDed).coerceAtLeast(0.0)

    val baseTax = remember(taxable) {
        if (taxable <= 700_000.0) {
            0.0
        } else {
            val slabs = listOf(
                300_000.0 to 0.0,
                400_000.0 to 0.05,
                300_000.0 to 0.10,
                200_000.0 to 0.15,
                300_000.0 to 0.20,
                Double.MAX_VALUE to 0.30
            )
            var rem = taxable
            var t = 0.0
            for ((limit, r) in slabs) {
                if (rem <= 0.0) break
                val chunk = minOf(rem, limit)
                t += chunk * r
                rem -= chunk
            }
            t
        }
    }
    val cess = baseTax * 0.04
    val total = baseTax + cess

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = InstaColors.CardWhite,
            shadowElevation = 2.dp,
            border = BorderStroke(1.dp, InstaColors.Border)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = incomeText,
                    onValueChange = { incomeText = it },
                    label = { Text("Gross Annual Income (INR)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    listOf("800000" to "8L", "1200000" to "12L", "1800000" to "18L", "2500000" to "25L").forEach { (valStr, lbl) ->
                        PillSelectorButton(
                            label = lbl,
                            selected = incomeText == valStr,
                            onClick = { incomeText = valStr },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    PillSelectorButton("Salaried (75K Ded.)", salaried, { salaried = true }, Modifier.weight(1f))
                    PillSelectorButton("Business / Freelance", !salaried, { salaried = false }, Modifier.weight(1f))
                }
            }
        }

        SummaryDarkCard(
            title = "NEW REGIME ESTIMATE (FY 2024–25)",
            rows = listOf(
                "Standard Deduction" to formatInr(stdDed),
                "Net Taxable Income" to formatInr(taxable),
                "Slab Tax + 4% Cess" to "${formatInr(baseTax)} + ${formatInr(cess)}"
            ),
            totalLabel = "Estimated Total Tax",
            totalValue = formatInr(total),
            ctaText = "Request CA ITR Filing Quote",
            primaryShare = if (gross > 0) ((gross - total) / gross).toFloat() else 0.9f,
            primaryLegend = "In-Hand Income",
            secondaryLegend = "Total Tax",
            onAction = onAction
        )
    }
}

@Composable
private fun StampDutyCalculatorCard(onAction: () -> Unit) {
    var selectedState by remember { mutableStateOf("Maharashtra") }
    var capital by remember { mutableStateOf(100_000) }
    var directors by remember { mutableStateOf(2) }

    val cfg = STATE_DUTIES[selectedState] ?: STATE_DUTIES.getValue("Maharashtra")
    val extraLakhs = ceil(((capital - 100_000).coerceAtLeast(0)) / 100_000.0).toInt()
    val stampDuty = cfg.moa + cfg.aoaBase + cfg.spice + extraLakhs * cfg.perLakh
    val dscCost = directors * 1500
    val statutoryRunPan = 1131
    val statutoryTotal = stampDuty + dscCost + statutoryRunPan

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = InstaColors.CardWhite,
            border = BorderStroke(1.dp, InstaColors.Border)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Select State of Registration", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = InstaColors.Ink)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    STATE_DUTIES.keys.take(3).forEach { st ->
                        PillSelectorButton(st, selectedState == st, { selectedState = st }, Modifier.weight(1f))
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    STATE_DUTIES.keys.drop(3).forEach { st ->
                        PillSelectorButton(st, selectedState == st, { selectedState = st }, Modifier.weight(1f))
                    }
                }

                Text("Directors (Class-3 DSC Tokens)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = InstaColors.Ink)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    listOf(2, 3, 4).forEach { d ->
                        PillSelectorButton("$d Directors", directors == d, { directors = d }, Modifier.weight(1f))
                    }
                }

                Text("Authorized Share Capital", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = InstaColors.Ink)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    listOf(100_000 to "1 Lakh", 500_000 to "5 Lakhs", 1_000_000 to "10 Lakhs").forEach { (amt, lbl) ->
                        PillSelectorButton(lbl, capital == amt, { capital = amt }, Modifier.weight(1f))
                    }
                }
            }
        }

        SummaryDarkCard(
            title = "STATUTORY GOVT COST ($selectedState)",
            rows = listOf(
                "State Stamp Duty (MoA + AoA + SPICe+)" to formatInr(stampDuty.toDouble()),
                "${directors}x Class-3 DSC Tokens" to formatInr(dscCost.toDouble()),
                "RUN + PAN + TAN Govt Challan" to formatInr(statutoryRunPan.toDouble()),
            ),
            totalLabel = "Estimated Statutory Total",
            totalValue = formatInr(statutoryTotal.toDouble()),
            ctaText = "Request Complete Incorporation Quote",
            onAction = onAction
        )
    }
}

@Composable
private fun GstInterestCalculatorCard(onAction: () -> Unit) {
    var taxCash by remember { mutableStateOf("25000") }
    var daysLate by remember { mutableStateOf("15") }

    val amt = taxCash.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
    val days = daysLate.toIntOrNull()?.coerceAtLeast(0) ?: 0
    val interest = (amt * 0.18 * days) / 365.0

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = InstaColors.CardWhite,
            border = BorderStroke(1.dp, InstaColors.Border)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = taxCash,
                    onValueChange = { taxCash = it },
                    label = { Text("Net GST Tax Liability in Cash (INR)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = daysLate,
                    onValueChange = { daysLate = it },
                    label = { Text("Days Delayed After Due Date") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        SummaryDarkCard(
            title = "SECTION 50(1) INTEREST @ 18% P.A.",
            rows = listOf(
                "Principal Net Tax" to formatInr(amt),
                "Delay Duration" to "$days Days",
                "Accrued Interest" to formatInr(interest),
            ),
            totalLabel = "Total Tax + Interest",
            totalValue = formatInr(amt + interest),
            ctaText = "File Pending GSTR-3B With Expert",
            onAction = onAction
        )
    }
}

private data class TdsSectionOption(val code: String, val label: String, val rate: Double)

private val TDS_SECTIONS = listOf(
    TdsSectionOption("194J", "194J · Professional / Technical (10%)", 0.10),
    TdsSectionOption("194C", "194C · Contractor Co. / Firm (2%)", 0.02),
    TdsSectionOption("194I", "194I(b) · Land / Building Rent (10%)", 0.10),
    TdsSectionOption("194H", "194H · Commission / Brokerage (5%)", 0.05),
)

@Composable
private fun TdsCalculatorCard(onRequestService: () -> Unit) {
    var paymentStr by remember { mutableStateOf("75000") }
    var selectedIdx by remember { mutableStateOf(0) }
    val payment = paymentStr.toDoubleOrNull() ?: 0.0
    val sec = TDS_SECTIONS[selectedIdx]
    val tdsAmount = payment * sec.rate
    val netPayable = (payment - tdsAmount).coerceAtLeast(0.0)

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = InstaColors.CardWhite,
            shadowElevation = 2.dp,
            border = BorderStroke(1.dp, InstaColors.Border),
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Gross Payment / Invoice Amount (INR)", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = InstaColors.Ink)
                OutlinedTextField(
                    value = paymentStr,
                    onValueChange = { if (it.length <= 12) paymentStr = it.filter { c -> c.isDigit() } },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    listOf("25000" to "25K", "75000" to "75K", "200000" to "2L", "500000" to "5L").forEach { (valStr, lbl) ->
                        PillSelectorButton(
                            label = lbl,
                            selected = paymentStr == valStr,
                            onClick = { paymentStr = valStr },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Text("Select TDS Section", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = InstaColors.Ink)
                TDS_SECTIONS.forEachIndexed { idx, opt ->
                    val active = selectedIdx == idx
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (active) InstaColors.VioletSoft else InstaColors.CanvasBg,
                        border = BorderStroke(1.dp, if (active) InstaColors.ElectricViolet else InstaColors.Border),
                        onClick = { selectedIdx = idx },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = opt.label,
                            fontSize = 12.sp,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                            color = if (active) InstaColors.DeepViolet else InstaColors.Ink,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                        )
                    }
                }
            }
        }

        SummaryDarkCard(
            title = "TDS DEDUCTION SUMMARY · SEC ${sec.code}",
            rows = listOf(
                "Gross Invoice" to formatInr(payment),
                "TDS Deducted (${(sec.rate * 100).toInt()}%)" to formatInr(tdsAmount),
            ),
            totalLabel = "Net Vendor Payable",
            totalValue = formatInr(netPayable),
            ctaText = "Request Quarterly TDS Return (24Q/26Q)",
            primaryShare = (1.0 - sec.rate).toFloat(),
            primaryLegend = "Vendor Payout",
            secondaryLegend = "TDS Held",
            onAction = onRequestService,
        )
    }
}

@Composable
private fun ComplianceCalendarCard(onRequestService: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = InstaColors.CardWhite,
            border = BorderStroke(1.dp, InstaColors.Border),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Statutory Due Dates (GST · TDS · MCA · ITR)",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = InstaColors.Ink
                )
                DefaultServices.COMPLIANCE_DATES.forEach { (dueDate, title, applicability) ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = InstaColors.CanvasBg,
                        border = BorderStroke(1.dp, InstaColors.Border),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(shape = RoundedCornerShape(10.dp), color = InstaColors.VioletSoft) {
                                Text(
                                    text = dueDate,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = InstaColors.ElectricViolet,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = InstaColors.Ink)
                                Text(applicability, fontSize = 11.sp, color = InstaColors.Muted)
                            }
                        }
                    }
                }
            }
        }

        Button(
            onClick = onRequestService,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = InstaColors.ElectricViolet),
            modifier = Modifier.fillMaxWidth().height(50.dp)
        ) {
            Text("Automate Annual ROC & Tax Filings", fontWeight = FontWeight.Bold, fontSize = 13.sp)
        }
    }
}

@Composable
private fun SummaryDarkCard(
    title: String,
    rows: List<Pair<String, String>>,
    totalLabel: String,
    totalValue: String,
    ctaText: String,
    primaryShare: Float? = null,
    primaryLegend: String = "",
    secondaryLegend: String = "",
    onAction: () -> Unit,
) {
    val animatedShare by animateFloatAsState(
        targetValue = (primaryShare ?: 1f).coerceIn(0.05f, 0.98f),
        animationSpec = tween(400),
        label = "breakdown_bar"
    )
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = InstaColors.DeepNight,
                shape = RoundedCornerShape(16.dp)
            )
    ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(title, color = InstaColors.VioletLightText, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.6.sp)
            if (primaryShare != null) {
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(50))
                            .background(InstaColors.ElectricViolet)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(animatedShare)
                                .clip(RoundedCornerShape(50))
                                .background(InstaColors.EmeraldMint)
                        )
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(
                            text = "$primaryLegend · ${(animatedShare * 100).toInt()}%",
                            fontSize = 10.sp,
                            color = Color(0xFF6EE7B7),
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "$secondaryLegend · ${100 - (animatedShare * 100).toInt()}%",
                            fontSize = 10.sp,
                            color = InstaColors.VioletLightText,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
            rows.forEach { (k, v) ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(k, color = Color(0xFFD5D1E4), fontSize = 12.sp, modifier = Modifier.weight(1f))
                    Text(v, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }
            HorizontalDivider(color = Color.White.copy(alpha = 0.14f))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(totalLabel, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Text(totalValue, color = Color(0xFF34D399), fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
            }
            Button(
                onClick = onAction,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = InstaColors.ElectricViolet),
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp).height(46.dp)
            ) {
                Text(ctaText, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
        }
    }
}

private fun formatInr(value: Double): String {
    val rounded = value.roundToLong()
    val s = rounded.toString()
    if (s.length <= 3) return "INR $s"
    val lastThree = s.takeLast(3)
    val rest = s.dropLast(3)
    val grouped = rest.reversed().chunked(2).joinToString(",").reversed()
    return "INR $grouped,$lastThree"
}
