package com.saiful.cashflow.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.saiful.cashflow.data.local.TransactionEntity
import com.saiful.cashflow.ui.components.formatMoney
import com.saiful.cashflow.ui.components.parseHexColor
import com.saiful.cashflow.ui.theme.EmeraldPrimary
import com.saiful.cashflow.ui.theme.RoseExpense

@Composable
fun AnalyticsScreen(
    transactions: List<TransactionEntity>,
    currencySymbol: String,
    lang: String
) {
    var selectedType by remember { mutableStateOf("expense") }

    val totalIn = remember(transactions) { transactions.filter { it.type == "income" }.sumOf { it.amount } }
    val totalOut = remember(transactions) { transactions.filter { it.type == "expense" }.sumOf { it.amount } }
    val totalVolume = (totalIn + totalOut).coerceAtLeast(1.0)
    val inRatio = (totalIn / totalVolume).toFloat()

    val breakdown = remember(transactions, selectedType) {
        val list = transactions.filter { it.type == selectedType }
        val total = list.sumOf { it.amount }.coerceAtLeast(1.0)
        list.groupBy { it.categoryName }
            .map { (catName, items) ->
                val sum = items.sumOf { it.amount }
                val col = parseHexColor(items.firstOrNull()?.categoryColor, if (selectedType == "income") EmeraldPrimary else RoseExpense)
                Triple(catName, sum, Pair((sum / total).toFloat(), col))
            }
            .sortedByDescending { it.second }
    }

    val selectedTotal = if (selectedType == "income") totalIn else totalOut

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Cash Flow Ratio", fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(14.dp)
                            .clip(RoundedCornerShape(7.dp))
                            .background(RoseExpense)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(inRatio)
                                .background(EmeraldPrimary)
                        )
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("In: $currencySymbol${formatMoney(totalIn, lang)}", color = EmeraldPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text("Out: $currencySymbol${formatMoney(totalOut, lang)}", color = RoseExpense, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = selectedType == "expense", onClick = { selectedType = "expense" }, label = { Text("Expense Breakdown") })
                FilterChip(selected = selectedType == "income", onClick = { selectedType = "income" }, label = { Text("Income Breakdown") })
            }
        }

        // Native Canvas Donut Chart
        if (breakdown.isNotEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.size(160.dp)) {
                            var startAngle = -90f
                            val strokeW = 28.dp.toPx()
                            for ((_, _, pair) in breakdown) {
                                val (pct, col) = pair
                                val sweep = (pct * 360f).coerceAtLeast(2f)
                                drawArc(
                                    color = col,
                                    startAngle = startAngle,
                                    sweepAngle = sweep - 2f,
                                    useCenter = false,
                                    style = Stroke(width = strokeW, cap = StrokeCap.Butt)
                                )
                                startAngle += sweep
                            }
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = if (selectedType == "income") "TOTAL IN" else "TOTAL OUT",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "$currencySymbol${formatMoney(selectedTotal, lang)}",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }
            }
        }

        if (breakdown.isEmpty()) {
            item {
                Text("No $selectedType records to analyze", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            items(breakdown) { (catName, sum, pair) ->
                val (pct, col) = pair
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(catName, fontWeight = FontWeight.Bold)
                            Text(
                                text = "$currencySymbol${formatMoney(sum, lang)} (${(pct * 100).toInt()}%)",
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = col,
                                fontSize = 13.sp
                            )
                        }
                        LinearProgressIndicator(
                            progress = { pct },
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                            color = col,
                            trackColor = Color.Gray.copy(alpha = 0.15f)
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(92.dp)) }
    }
}
