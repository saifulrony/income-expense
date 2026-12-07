package com.saiful.cashflow.ui.screens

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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.saiful.cashflow.data.local.TransactionEntity
import com.saiful.cashflow.ui.components.formatMoney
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
                Triple(catName, sum, (sum / total).toFloat())
            }
            .sortedByDescending { it.second }
    }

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
                        Text(
                            text = "In: $currencySymbol${formatMoney(totalIn, lang)}",
                            color = EmeraldPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                        Text(
                            text = "Out: $currencySymbol${formatMoney(totalOut, lang)}",
                            color = RoseExpense,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = selectedType == "expense",
                    onClick = { selectedType = "expense" },
                    label = { Text("Expense Breakdown") }
                )
                FilterChip(
                    selected = selectedType == "income",
                    onClick = { selectedType = "income" },
                    label = { Text("Income Breakdown") }
                )
            }
        }

        if (breakdown.isEmpty()) {
            item {
                Text(
                    text = "No $selectedType records to analyze",
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }
        } else {
            items(breakdown) { (catName, sum, pct) ->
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
                                color = if (selectedType == "income") EmeraldPrimary else RoseExpense,
                                fontSize = 13.sp
                            )
                        }
                        LinearProgressIndicator(
                            progress = { pct },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = if (selectedType == "income") EmeraldPrimary else RoseExpense,
                            trackColor = Color.Gray.copy(alpha = 0.15f)
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(72.dp)) }
    }
}
