package com.saiful.cashflow.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.saiful.cashflow.data.local.CategoryEntity
import com.saiful.cashflow.data.local.TransactionEntity
import com.saiful.cashflow.ui.theme.EmeraldPrimary
import com.saiful.cashflow.ui.theme.RoseExpense

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionSheet(
    existing: TransactionEntity?,
    initialType: String,
    categories: List<CategoryEntity>,
    currencySymbol: String,
    onDismiss: () -> Unit,
    onSave: (amount: Double, type: String, category: CategoryEntity, paymentMethod: String, note: String, dateMs: Long) -> Unit,
    onDelete: ((String) -> Unit)? = null
) {
    var type by remember { mutableStateOf(existing?.type ?: initialType) }
    var amountText by remember { mutableStateOf(existing?.amount?.toString() ?: "") }
    var note by remember { mutableStateOf(existing?.note ?: "") }
    var paymentMethod by remember { mutableStateOf(existing?.paymentMethod ?: "Cash") }
    val dateMs = remember { existing?.dateEpochMs ?: System.currentTimeMillis() }

    val filteredCategories = remember(categories, type) {
        categories.filter { it.type == type }
    }
    var selectedCategory by remember(filteredCategories, existing) {
        mutableStateOf(
            filteredCategories.find { it.id == existing?.categoryId }
                ?: filteredCategories.firstOrNull()
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (existing == null) "Record Transaction" else "Edit Transaction",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                if (existing != null && onDelete != null) {
                    IconButton(onClick = {
                        onDelete(existing.id)
                        onDismiss()
                    }) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete",
                            tint = RoseExpense
                        )
                    }
                }
            }

            // Cash In / Cash Out Switch
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = { type = "income" },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (type == "income") EmeraldPrimary else MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = if (type == "income") Color.White else MaterialTheme.colorScheme.onSurface
                    )
                ) {
                    Text("Cash In (+)", fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = { type = "expense" },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (type == "expense") RoseExpense else MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = if (type == "expense") Color.White else MaterialTheme.colorScheme.onSurface
                    )
                ) {
                    Text("Cash Out (-)", fontWeight = FontWeight.Bold)
                }
            }

            OutlinedTextField(
                value = amountText,
                onValueChange = { input ->
                    if (input.isEmpty() || input.matches(Regex("^\\d*\\.?\\d{0,2}$"))) {
                        amountText = input
                    }
                },
                label = { Text("Amount ($currencySymbol)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            // Category selector
            Text("Category", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(filteredCategories, key = { it.id }) { cat ->
                    FilterChip(
                        selected = selectedCategory?.id == cat.id,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat.name) }
                    )
                }
            }

            // Payment Method
            Text("Payment Method", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Cash", "Bank", "Mobile Wallet").forEach { method ->
                    FilterChip(
                        selected = paymentMethod == method,
                        onClick = { paymentMethod = method },
                        label = { Text(method) }
                    )
                }
            }

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Note (optional)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            val parsedAmount = amountText.toDoubleOrNull() ?: 0.0
            Button(
                onClick = {
                    val cat = selectedCategory ?: return@Button
                    if (parsedAmount > 0) {
                        onSave(parsedAmount, type, cat, paymentMethod, note.trim(), dateMs)
                        onDismiss()
                    }
                },
                enabled = parsedAmount > 0 && selectedCategory != null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (type == "income") EmeraldPrimary else RoseExpense
                )
            ) {
                Text(
                    text = if (existing == null) "Save Record" else "Update Record",
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }
}
