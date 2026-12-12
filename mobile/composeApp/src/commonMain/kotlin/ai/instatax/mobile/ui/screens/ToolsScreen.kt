package ai.instatax.mobile.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ai.instatax.mobile.ui.InstaColors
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
fun ToolsScreen(onRequestService: (String, String) -> Unit) {
    var toolTab by remember { mutableStateOf(0) } // 0=GST, 1=Income Tax, 2=Stamp Duty

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(InstaColors.CanvasBg)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Business Calculators", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = InstaColors.Ink)
        Text("Instant GST, Income Tax (FY 24-25), and State Stamp Duty estimates", fontSize = 12.sp, color = InstaColors.Muted)

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("GST Calc", "Income Tax", "Stamp Duty").forEachIndexed { idx, label ->
                FilterChip(
                    selected = toolTab == idx,
                    onClick = { toolTab = idx },
                    label = { Text(label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold) }
                )
            }
        }

        when (toolTab) {
            0 -> GstCalculatorCard { onRequestService("gst-registration", "GST Registration") }
            1 -> IncomeTaxCalculatorCard { onRequestService("income-tax-return", "Income Tax Return (ITR)") }
            else -> StampDutyCalculatorCard { onRequestService("private-limited-company", "Private Limited Company") }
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

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = InstaColors.CardWhite)) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text("Amount (INR)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("GST Slab", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = InstaColors.Ink)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(5, 12, 18, 28).forEach { slab ->
                        FilterChip(
                            selected = rate == slab,
                            onClick = { rate = slab },
                            label = { Text("$slab%") }
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = exclusive, onClick = { exclusive = true }, label = { Text("Exclusive (+GST)") })
                    FilterChip(selected = !exclusive, onClick = { exclusive = false }, label = { Text("Inclusive") })
                }
            }
        }

        SummaryDarkCard(
            title = "GST Breakdown ($rate%)",
            rows = listOf(
                "Taxable Value" to formatInr(net),
                "CGST (${rate / 2.0}%)" to formatInr(gst / 2.0),
                "SGST (${rate / 2.0}%)" to formatInr(gst / 2.0),
            ),
            totalLabel = "Total Invoice",
            totalValue = formatInr(gross),
            ctaText = "Book GST Registration / Filing",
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

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = InstaColors.CardWhite)) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = incomeText,
                    onValueChange = { incomeText = it },
                    label = { Text("Gross Annual Income (INR)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = salaried, onClick = { salaried = true }, label = { Text("Salaried (₹75k Ded.)") })
                    FilterChip(selected = !salaried, onClick = { salaried = false }, label = { Text("Business / Freelance") })
                }
            }
        }

        SummaryDarkCard(
            title = "New Regime Tax (FY 2024–25)",
            rows = listOf(
                "Standard Deduction" to formatInr(stdDed),
                "Taxable Income" to formatInr(taxable),
                "Slab Tax + 4% Cess" to "${formatInr(baseTax)} + ${formatInr(cess)}"
            ),
            totalLabel = "Estimated Tax",
            totalValue = formatInr(total),
            ctaText = "File ITR with Qualified CA",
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
    val profFee = 2899
    val total = stampDuty + dscCost + statutoryRunPan + profFee

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = InstaColors.CardWhite)) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Select State", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    STATE_DUTIES.keys.take(3).forEach { st ->
                        FilterChip(selected = selectedState == st, onClick = { selectedState = st }, label = { Text(st, fontSize = 11.sp) })
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    STATE_DUTIES.keys.drop(3).forEach { st ->
                        FilterChip(selected = selectedState == st, onClick = { selectedState = st }, label = { Text(st, fontSize = 11.sp) })
                    }
                }

                Text("Directors (DSC Tokens)", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(2, 3, 4).forEach { d ->
                        FilterChip(selected = directors == d, onClick = { directors = d }, label = { Text("$d Directors") })
                    }
                }

                Text("Authorized Capital", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(100_000 to "₹1L", 500_000 to "₹5L", 1_000_000 to "₹10L").forEach { (amt, lbl) ->
                        FilterChip(selected = capital == amt, onClick = { capital = amt }, label = { Text(lbl) })
                    }
                }
            }
        }

        SummaryDarkCard(
            title = "Pvt Ltd Cost ($selectedState)",
            rows = listOf(
                "State Stamp Duty" to formatInr(stampDuty.toDouble()),
                "${directors}x Class-3 DSC" to formatInr(dscCost.toDouble()),
                "PAN / TAN / RUN" to formatInr(statutoryRunPan.toDouble()),
                "InstaTax Facilitation" to formatInr(profFee.toDouble()),
            ),
            totalLabel = "All-In Estimate",
            totalValue = formatInr(total.toDouble()),
            ctaText = "Start Pvt Ltd Incorporation",
            onAction = onAction
        )
    }
}

@Composable
private fun SummaryDarkCard(
    title: String,
    rows: List<Pair<String, String>>,
    totalLabel: String,
    totalValue: String,
    ctaText: String,
    onAction: () -> Unit,
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = InstaColors.DeepNight),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(title, color = Color(0xFFB49DFF), fontSize = 12.sp, fontWeight = FontWeight.Bold)
            rows.forEach { (k, v) ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(k, color = Color(0xFFCFCBE0), fontSize = 13.sp)
                    Text(v, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }
            HorizontalDivider(color = Color.White.copy(alpha = 0.14f))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(totalLabel, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Text(totalValue, color = Color(0xFF34D399), fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
            }
            Button(
                onClick = onAction,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = InstaColors.ElectricViolet),
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
            ) {
                Text(ctaText, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
        }
    }
}

private fun formatInr(value: Double): String {
    val rounded = value.roundToLong()
    val s = rounded.toString()
    if (s.length <= 3) return "₹$s"
    val lastThree = s.takeLast(3)
    val rest = s.dropLast(3)
    val grouped = rest.reversed().chunked(2).joinToString(",").reversed()
    return "₹$grouped,$lastThree"
}

