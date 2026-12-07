package com.saiful.cashflow.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.saiful.cashflow.data.local.*
import com.saiful.cashflow.ui.components.formatMoney
import com.saiful.cashflow.ui.theme.EmeraldPrimary
import com.saiful.cashflow.ui.theme.RoseExpense
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AccountsScreen(
    accounts: List<AccountEntity>,
    activeAccountId: String,
    onSelectAccount: (String) -> Unit,
    onAddAccount: (String, String, String) -> Unit,
    onDeleteAccount: (String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var type by remember { mutableStateOf("personal") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Add New Wallet / Ledger", fontWeight = FontWeight.Bold)
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Account Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("personal", "family", "business", "savings").forEach { t ->
                            FilterChip(selected = type == t, onClick = { type = t }, label = { Text(t.replaceFirstChar { it.uppercase() }) })
                        }
                    }
                    Button(
                        onClick = { if (name.isNotBlank()) { onAddAccount(name.trim(), type, "#10B981"); name = "" } },
                        enabled = name.isNotBlank(),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Create Account")
                    }
                }
            }
        }

        item {
            FilterChip(
                selected = activeAccountId == "all",
                onClick = { onSelectAccount("all") },
                label = { Text("All Accounts Combined") }
            )
        }

        items(accounts, key = { it.id }) { acc ->
            Card(shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(acc.name, fontWeight = FontWeight.Bold)
                        Text(acc.type.uppercase(), style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        FilterChip(
                            selected = activeAccountId == acc.id,
                            onClick = { onSelectAccount(acc.id) },
                            label = { Text(if (activeAccountId == acc.id) "Active" else "Select") }
                        )
                        if (!acc.isDefault) {
                            IconButton(onClick = { onDeleteAccount(acc.id) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = RoseExpense)
                            }
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(72.dp)) }
    }
}

@Composable
fun CategoriesScreen(
    categories: List<CategoryEntity>,
    onAddCategory: (String, String, String) -> Unit,
    onDeleteCategory: (String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var type by remember { mutableStateOf("expense") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Add Category", fontWeight = FontWeight.Bold)
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Category Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = type == "expense", onClick = { type = "expense" }, label = { Text("Expense") })
                        FilterChip(selected = type == "income", onClick = { type = "income" }, label = { Text("Income") })
                    }
                    Button(
                        onClick = {
                            if (name.isNotBlank()) {
                                onAddCategory(name.trim(), type, if (type == "income") "#10B981" else "#F43F5E")
                                name = ""
                            }
                        },
                        enabled = name.isNotBlank(),
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Add Category") }
                }
            }
        }

        items(categories, key = { it.id }) { cat ->
            Card(shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(cat.name, fontWeight = FontWeight.Bold)
                        Text(cat.type.uppercase(), style = MaterialTheme.typography.labelSmall, color = if (cat.type == "income") EmeraldPrimary else RoseExpense)
                    }
                    if (!cat.isDefault) {
                        IconButton(onClick = { onDeleteCategory(cat.id) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = RoseExpense)
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(72.dp)) }
    }
}

@Composable
fun BudgetsScreen(
    budgets: List<BudgetEntity>,
    categories: List<CategoryEntity>,
    transactions: List<TransactionEntity>,
    currencySymbol: String,
    lang: String,
    onSetBudget: (CategoryEntity, Double, String) -> Unit,
    onDeleteBudget: (String) -> Unit
) {
    val expenseCats = remember(categories) { categories.filter { it.type == "expense" } }
    var selectedCat by remember(expenseCats) { mutableStateOf(expenseCats.firstOrNull()) }
    var limitText by remember { mutableStateOf("") }
    val currentMonth = remember { SimpleDateFormat("yyyy-MM", Locale.US).format(Date()) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Set Monthly Budget ($currentMonth)", fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        expenseCats.take(4).forEach { cat ->
                            FilterChip(selected = selectedCat?.id == cat.id, onClick = { selectedCat = cat }, label = { Text(cat.name) })
                        }
                    }
                    OutlinedTextField(
                        value = limitText,
                        onValueChange = { limitText = it },
                        label = { Text("Limit ($currencySymbol)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            val amt = limitText.toDoubleOrNull() ?: 0.0
                            val cat = selectedCat
                            if (amt > 0 && cat != null) {
                                onSetBudget(cat, amt, currentMonth)
                                limitText = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Save Budget") }
                }
            }
        }

        items(budgets, key = { it.id }) { b ->
            val spent = transactions.filter { it.type == "expense" && it.categoryId == b.categoryId }.sumOf { it.amount }
            val pct = (spent / b.amount.coerceAtLeast(1.0)).toFloat().coerceIn(0f, 1f)
            Card(shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("${b.categoryName} (${b.month})", fontWeight = FontWeight.Bold)
                        IconButton(onClick = { onDeleteBudget(b.id) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = RoseExpense)
                        }
                    }
                    Text("$currencySymbol${formatMoney(spent, lang)} / $currencySymbol${formatMoney(b.amount, lang)}")
                    LinearProgressIndicator(
                        progress = { pct },
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                        color = if (spent > b.amount) RoseExpense else EmeraldPrimary
                    )
                }
            }
        }
        item { Spacer(Modifier.height(72.dp)) }
    }
}

@Composable
fun RecurringScreen(
    items: List<RecurringEntity>,
    categories: List<CategoryEntity>,
    currencySymbol: String,
    lang: String,
    onAddRecurring: (Double, String, CategoryEntity, String, String) -> Unit,
    onToggle: (RecurringEntity) -> Unit,
    onDelete: (String) -> Unit
) {
    var amountText by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var freq by remember { mutableStateOf("monthly") }
    var type by remember { mutableStateOf("expense") }
    val filteredCats = remember(categories, type) { categories.filter { it.type == type } }
    var selectedCat by remember(filteredCats) { mutableStateOf(filteredCats.firstOrNull()) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Add Recurring Rule", fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = type == "expense", onClick = { type = "expense" }, label = { Text("Expense") })
                        FilterChip(selected = type == "income", onClick = { type = "income" }, label = { Text("Income") })
                    }
                    OutlinedTextField(
                        value = amountText,
                        onValueChange = { amountText = it },
                        label = { Text("Amount ($currencySymbol)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Note / Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("daily", "weekly", "monthly").forEach { f ->
                            FilterChip(selected = freq == f, onClick = { freq = f }, label = { Text(f.replaceFirstChar { it.uppercase() }) })
                        }
                    }
                    Button(
                        onClick = {
                            val amt = amountText.toDoubleOrNull() ?: 0.0
                            val cat = selectedCat
                            if (amt > 0 && cat != null) {
                                onAddRecurring(amt, type, cat, freq, note.trim())
                                amountText = ""; note = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Save Recurring Rule") }
                }
            }
        }

        items(items, key = { it.id }) { item ->
            Card(shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Row(modifier = Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${item.categoryName} • ${item.frequency.uppercase()}", fontWeight = FontWeight.Bold)
                        Text("$currencySymbol${formatMoney(item.amount, lang)} ${if (item.note.isNotBlank()) "• ${item.note}" else ""}")
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Switch(checked = item.isActive, onCheckedChange = { onToggle(item) })
                        IconButton(onClick = { onDelete(item.id) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = RoseExpense)
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(72.dp)) }
    }
}
