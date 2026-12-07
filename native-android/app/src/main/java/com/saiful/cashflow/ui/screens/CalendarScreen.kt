package com.saiful.cashflow.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.saiful.cashflow.data.local.TransactionEntity
import com.saiful.cashflow.ui.components.TransactionRow
import com.saiful.cashflow.ui.theme.EmeraldPrimary
import com.saiful.cashflow.ui.theme.RoseExpense
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun CalendarScreen(
    transactions: List<TransactionEntity>,
    currencySymbol: String,
    lang: String,
    onEditTransaction: (TransactionEntity) -> Unit
) {
    val todayCal = remember { Calendar.getInstance() }
    var currentYear by remember { mutableIntStateOf(todayCal.get(Calendar.YEAR)) }
    var currentMonth by remember { mutableIntStateOf(todayCal.get(Calendar.MONTH)) }
    var selectedDay by remember { mutableIntStateOf(todayCal.get(Calendar.DAY_OF_MONTH)) }

    val monthLabel = remember(currentYear, currentMonth) {
        val c = Calendar.getInstance().apply { set(currentYear, currentMonth, 1) }
        SimpleDateFormat("MMMM yyyy", Locale.US).format(c.time)
    }

    val dayMap = remember(transactions, currentYear, currentMonth) {
        val map = mutableMapOf<Int, MutableList<TransactionEntity>>()
        val c = Calendar.getInstance()
        for (tx in transactions) {
            c.timeInMillis = tx.dateEpochMs
            if (c.get(Calendar.YEAR) == currentYear && c.get(Calendar.MONTH) == currentMonth) {
                val d = c.get(Calendar.DAY_OF_MONTH)
                map.getOrPut(d) { mutableListOf() }.add(tx)
            }
        }
        map
    }

    val daysInMonth = remember(currentYear, currentMonth) {
        val c = Calendar.getInstance().apply { set(currentYear, currentMonth, 1) }
        c.getActualMaximum(Calendar.DAY_OF_MONTH)
    }

    val firstDayOffset = remember(currentYear, currentMonth) {
        val c = Calendar.getInstance().apply { set(currentYear, currentMonth, 1) }
        c.get(Calendar.DAY_OF_WEEK) - 1
    }

    val selectedTxs = dayMap[selectedDay] ?: emptyList()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = {
                            if (currentMonth == 0) {
                                currentMonth = 11; currentYear--
                            } else currentMonth--
                            selectedDay = 1
                        }) {
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Prev")
                        }
                        Text(monthLabel, fontWeight = FontWeight.Bold)
                        IconButton(onClick = {
                            if (currentMonth == 11) {
                                currentMonth = 0; currentYear++
                            } else currentMonth++
                            selectedDay = 1
                        }) {
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Next")
                        }
                    }

                    Row(modifier = Modifier.fillMaxWidth()) {
                        listOf("S", "M", "T", "W", "T", "F", "S").forEach { d ->
                            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                                Text(d, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    val totalCells = firstDayOffset + daysInMonth
                    val rows = (totalCells + 6) / 7
                    for (r in 0 until rows) {
                        Row(modifier = Modifier.fillMaxWidth()) {
                            for (c in 0 until 7) {
                                val cellIndex = r * 7 + c
                                val dayNum = cellIndex - firstDayOffset + 1
                                if (dayNum in 1..daysInMonth) {
                                    val txs = dayMap[dayNum]
                                    val hasIn = txs?.any { it.type == "income" } == true
                                    val hasOut = txs?.any { it.type == "expense" } == true
                                    val isSelected = dayNum == selectedDay

                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(2.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(
                                                if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                                                else Color.Transparent
                                            )
                                            .border(
                                                width = if (isSelected) 1.dp else 0.dp,
                                                color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                                shape = RoundedCornerShape(8.dp)
                                            )
                                            .clickable { selectedDay = dayNum }
                                            .padding(vertical = 6.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = dayNum.toString(),
                                            fontSize = 12.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                        )
                                        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                            if (hasIn) Box(Modifier.size(4.dp).background(EmeraldPrimary, RoundedCornerShape(2.dp)))
                                            if (hasOut) Box(Modifier.size(4.dp).background(RoseExpense, RoundedCornerShape(2.dp)))
                                        }
                                    }
                                } else {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "Records on $selectedDay $monthLabel (${selectedTxs.size})",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
        }

        items(selectedTxs, key = { it.id }) { tx ->
            TransactionRow(tx = tx, currencySymbol = currencySymbol, lang = lang, onClick = { onEditTransaction(tx) })
        }

        item { Spacer(modifier = Modifier.height(72.dp)) }
    }
}
