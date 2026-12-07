package com.saiful.cashflow.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Inbox
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.saiful.cashflow.data.local.TransactionEntity
import com.saiful.cashflow.data.remote.AdDto
import com.saiful.cashflow.ui.PeriodSummary
import com.saiful.cashflow.ui.TimePeriod
import com.saiful.cashflow.ui.components.NativeAdSlot
import com.saiful.cashflow.ui.components.SummaryCard
import com.saiful.cashflow.ui.components.TransactionRow
import com.saiful.cashflow.ui.components.formatMoney
import com.saiful.cashflow.ui.i18n.AppStrings
import com.saiful.cashflow.ui.theme.EmeraldPrimary
import com.saiful.cashflow.ui.theme.RoseExpense
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun DashboardScreen(
    summary: PeriodSummary,
    transactions: List<TransactionEntity>,
    currencySymbol: String,
    lang: String,
    selectedPeriod: TimePeriod,
    activeAd: AdDto?,
    onDismissAd: () -> Unit,
    onPeriodChange: (TimePeriod) -> Unit,
    onOpenAdd: (String) -> Unit,
    onEditTransaction: (TransactionEntity) -> Unit,
    onDeleteTransaction: (String) -> Unit
) {
    val grouped = remember(transactions) {
        val df = SimpleDateFormat("EEE, dd MMM yyyy", Locale.US)
        val todayStr = df.format(Date())
        val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }
        val yestStr = df.format(cal.time)

        transactions.groupBy { df.format(Date(it.dateEpochMs)) }
            .entries.map { (dateStr, items) ->
                val label = when (dateStr) {
                    todayStr -> "Today • $dateStr"
                    yestStr -> "Yesterday • $dateStr"
                    else -> dateStr
                }
                val dayIn = items.filter { it.type == "income" }.sumOf { it.amount }
                val dayOut = items.filter { it.type == "expense" }.sumOf { it.amount }
                Triple(label, dayIn - dayOut, items)
            }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            SummaryCard(
                summary = summary,
                transactions = transactions,
                currencySymbol = currencySymbol,
                selectedPeriod = selectedPeriod,
                onPeriodChange = onPeriodChange,
                lang = lang
            )
        }

        // Sleek Dual Quick Action Pills
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onOpenAdd("income") },
                    shape = RoundedCornerShape(10.dp),
                    color = EmeraldPrimary.copy(alpha = 0.11f),
                    border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.3f))
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(AppStrings.get("cashIn", lang), color = EmeraldPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }

                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onOpenAdd("expense") },
                    shape = RoundedCornerShape(10.dp),
                    color = RoseExpense.copy(alpha = 0.11f),
                    border = BorderStroke(1.dp, RoseExpense.copy(alpha = 0.3f))
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Remove, contentDescription = null, tint = RoseExpense, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(AppStrings.get("cashOut", lang), color = RoseExpense, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }
        }

        if (activeAd != null) {
            item {
                NativeAdSlot(ad = activeAd, onDismiss = onDismissAd)
            }
        }

        if (transactions.isEmpty()) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f))
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Inbox,
                            contentDescription = null,
                            modifier = Modifier.size(40.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = AppStrings.get("noRecords", lang),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = "Tap Cash In or Cash Out above to start tracking.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            // Dual Column Ledger Header (matching Next.js RecordLedger.tsx)
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "RECORD",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1.4f)
                        )
                        Text(
                            text = AppStrings.get("cashIn", lang).uppercase(),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldPrimary,
                            textAlign = TextAlign.End,
                            modifier = Modifier.weight(0.8f)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = AppStrings.get("cashOut", lang).uppercase(),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = RoseExpense,
                            textAlign = TextAlign.End,
                            modifier = Modifier.weight(0.8f)
                        )
                    }
                }
            }

            for ((dateLabel, netDay, dayItems) in grouped) {
                item(key = "hdr_$dateLabel") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp, bottom = 1.dp, start = 2.dp, end = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = dateLabel.uppercase(),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${if (netDay >= 0) "+" else "-"}$currencySymbol${formatMoney(kotlin.math.abs(netDay), lang)}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            color = if (netDay >= 0) EmeraldPrimary else RoseExpense
                        )
                    }
                }
                items(dayItems, key = { it.id }) { tx ->
                    TransactionRow(
                        tx = tx,
                        currencySymbol = currencySymbol,
                        lang = lang,
                        onClick = { onEditTransaction(tx) },
                        onSwipeDelete = { onDeleteTransaction(tx.id) }
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(92.dp)) }
    }
}
