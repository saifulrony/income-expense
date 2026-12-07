package com.saiful.cashflow.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.saiful.cashflow.data.local.TransactionEntity
import com.saiful.cashflow.ui.components.TransactionRow
import com.saiful.cashflow.ui.i18n.AppStrings

@Composable
fun HistoryScreen(
    transactions: List<TransactionEntity>,
    currencySymbol: String,
    lang: String,
    onEditTransaction: (TransactionEntity) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var typeFilter by remember { mutableStateOf("all") }

    val filtered = remember(transactions, query, typeFilter) {
        transactions.filter { tx ->
            val matchesType = typeFilter == "all" || tx.type == typeFilter
            val matchesQuery = query.isBlank() ||
                tx.categoryName.contains(query, ignoreCase = true) ||
                tx.note.contains(query, ignoreCase = true) ||
                tx.paymentMethod.contains(query, ignoreCase = true)
            matchesType && matchesQuery
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("Search category, note, or method...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(10.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = typeFilter == "all",
                onClick = { typeFilter = "all" },
                label = { Text("${AppStrings.get("all", lang)} (${transactions.size})") }
            )
            FilterChip(
                selected = typeFilter == "income",
                onClick = { typeFilter = "income" },
                label = { Text(AppStrings.get("cashIn", lang)) }
            )
            FilterChip(
                selected = typeFilter == "expense",
                onClick = { typeFilter = "expense" },
                label = { Text(AppStrings.get("cashOut", lang)) }
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 84.dp)
        ) {
            if (filtered.isEmpty()) {
                item {
                    Text(
                        text = AppStrings.get("noRecords", lang),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                        modifier = Modifier.padding(top = 24.dp)
                    )
                }
            } else {
                items(filtered, key = { it.id }) { tx ->
                    TransactionRow(
                        tx = tx,
                        currencySymbol = currencySymbol,
                        lang = lang,
                        onClick = { onEditTransaction(tx) }
                    )
                }
            }
        }
    }
}
