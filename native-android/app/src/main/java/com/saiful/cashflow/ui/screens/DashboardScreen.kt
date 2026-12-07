package com.saiful.cashflow.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.saiful.cashflow.data.local.TransactionEntity
import com.saiful.cashflow.data.remote.AdDto
import com.saiful.cashflow.ui.PeriodSummary
import com.saiful.cashflow.ui.TimePeriod
import com.saiful.cashflow.ui.components.NativeAdSlot
import com.saiful.cashflow.ui.components.SummaryCard
import com.saiful.cashflow.ui.components.TransactionRow
import com.saiful.cashflow.ui.i18n.AppStrings
import com.saiful.cashflow.ui.theme.EmeraldPrimary
import com.saiful.cashflow.ui.theme.RoseExpense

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
    onEditTransaction: (TransactionEntity) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SummaryCard(
                summary = summary,
                currencySymbol = currencySymbol,
                selectedPeriod = selectedPeriod,
                onPeriodChange = onPeriodChange,
                lang = lang
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = { onOpenAdd("income") },
                    modifier = Modifier.weight(1f).height(44.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(AppStrings.get("cashIn", lang), fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = { onOpenAdd("expense") },
                    modifier = Modifier.weight(1f).height(44.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = RoseExpense)
                ) {
                    Icon(Icons.Default.Remove, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(AppStrings.get("cashOut", lang), fontWeight = FontWeight.Bold)
                }
            }
        }

        if (activeAd != null) {
            item {
                NativeAdSlot(ad = activeAd, onDismiss = onDismissAd)
            }
        }

        item {
            Text(
                text = "${AppStrings.get("recentRecords", lang)} (${transactions.size})",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        if (transactions.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.Inbox,
                            contentDescription = null,
                            modifier = Modifier.size(40.dp),
                            tint = Color.Gray.copy(alpha = 0.5f)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = AppStrings.get("noRecords", lang),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        } else {
            items(transactions, key = { it.id }) { tx ->
                TransactionRow(
                    tx = tx,
                    currencySymbol = currencySymbol,
                    lang = lang,
                    onClick = { onEditTransaction(tx) }
                )
            }
        }

        item { Spacer(modifier = Modifier.height(72.dp)) }
    }
}
