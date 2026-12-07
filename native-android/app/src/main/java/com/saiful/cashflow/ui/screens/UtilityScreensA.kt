package com.saiful.cashflow.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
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
import androidx.compose.ui.unit.sp
import com.saiful.cashflow.data.local.*
import com.saiful.cashflow.ui.components.formatMoney
import com.saiful.cashflow.ui.theme.EmeraldPrimary
import com.saiful.cashflow.ui.theme.RoseExpense
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DebtsScreen(
    debts: List<DebtEntity>,
    currencySymbol: String,
    lang: String,
    onAddDebt: (String, Double, String, String) -> Unit,
    onToggleSettled: (DebtEntity) -> Unit,
    onDeleteDebt: (String) -> Unit
) {
    var person by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    var type by remember { mutableStateOf("lent") }
    var note by remember { mutableStateOf("") }

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Track Debt / Loan", fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = type == "lent", onClick = { type = "lent" }, label = { Text("Lent (Receivable)") })
                        FilterChip(selected = type == "borrowed", onClick = { type = "borrowed" }, label = { Text("Borrowed (Payable)") })
                    }
                    OutlinedTextField(value = person, onValueChange = { person = it }, label = { Text("Person Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = amountText, onValueChange = { amountText = it }, label = { Text("Amount ($currencySymbol)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Note") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Button(
                        onClick = {
                            val amt = amountText.toDoubleOrNull() ?: 0.0
                            if (person.isNotBlank() && amt > 0) {
                                onAddDebt(person.trim(), amt, type, note.trim())
                                person = ""; amountText = ""; note = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Add Record") }
                }
            }
        }
        items(debts, key = { it.id }) { d ->
            Card(shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Row(modifier = Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${d.personName} (${d.type.uppercase()})", fontWeight = FontWeight.Bold)
                        Text("$currencySymbol${formatMoney(d.amount, lang)} ${if (d.isSettled) "• SETTLED" else ""}", color = if (d.type == "lent") EmeraldPrimary else RoseExpense)
                    }
                    Row {
                        IconButton(onClick = { onToggleSettled(d) }) {
                            Icon(Icons.Default.CheckCircle, contentDescription = "Settle", tint = if (d.isSettled) EmeraldPrimary else Color.Gray)
                        }
                        IconButton(onClick = { onDeleteDebt(d.id) }) {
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
fun GoalsScreen(
    goals: List<GoalEntity>,
    currencySymbol: String,
    lang: String,
    onAddGoal: (String, Double, Double) -> Unit,
    onContribute: (GoalEntity, Double) -> Unit,
    onDeleteGoal: (String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var targetText by remember { mutableStateOf("") }

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("New Savings Goal", fontWeight = FontWeight.Bold)
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Goal Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = targetText, onValueChange = { targetText = it }, label = { Text("Target Amount ($currencySymbol)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.fillMaxWidth())
                    Button(
                        onClick = {
                            val tgt = targetText.toDoubleOrNull() ?: 0.0
                            if (title.isNotBlank() && tgt > 0) {
                                onAddGoal(title.trim(), tgt, 0.0)
                                title = ""; targetText = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Create Goal") }
                }
            }
        }
        items(goals, key = { it.id }) { g ->
            val pct = (g.savedAmount / g.targetAmount.coerceAtLeast(1.0)).toFloat().coerceIn(0f, 1f)
            Card(shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(g.title, fontWeight = FontWeight.Bold)
                        Row {
                            IconButton(onClick = { onContribute(g, 100.0) }) { Icon(Icons.Default.Add, contentDescription = "+100", tint = EmeraldPrimary) }
                            IconButton(onClick = { onDeleteGoal(g.id) }) { Icon(Icons.Default.Delete, contentDescription = "Delete", tint = RoseExpense) }
                        }
                    }
                    Text("$currencySymbol${formatMoney(g.savedAmount, lang)} / $currencySymbol${formatMoney(g.targetAmount, lang)} (${(pct * 100).toInt()}%)")
                    LinearProgressIndicator(progress = { pct }, modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)))
                }
            }
        }
        item { Spacer(Modifier.height(72.dp)) }
    }
}

@Composable
fun RemindersScreen(
    reminders: List<ReminderEntity>,
    currencySymbol: String,
    lang: String,
    onAddReminder: (String, Double, String, String) -> Unit,
    onToggle: (ReminderEntity) -> Unit,
    onDelete: (String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    var dueDate by remember { mutableStateOf(SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())) }

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Add Bill / Payment Reminder", fontWeight = FontWeight.Bold)
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title (e.g. Internet Bill)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = amountText, onValueChange = { amountText = it }, label = { Text("Amount ($currencySymbol)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = dueDate, onValueChange = { dueDate = it }, label = { Text("Due Date (YYYY-MM-DD)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Button(
                        onClick = {
                            if (title.isNotBlank()) {
                                onAddReminder(title.trim(), amountText.toDoubleOrNull() ?: 0.0, dueDate.trim(), "")
                                title = ""; amountText = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Add Reminder") }
                }
            }
        }
        items(reminders, key = { it.id }) { r ->
            Card(shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Row(modifier = Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(r.title, fontWeight = FontWeight.Bold)
                        Text("Due: ${r.dueDateIso} • $currencySymbol${formatMoney(r.amount, lang)}", fontSize = 12.sp, color = Color.Gray)
                    }
                    Row {
                        Checkbox(checked = r.isCompleted, onCheckedChange = { onToggle(r) })
                        IconButton(onClick = { onDelete(r.id) }) { Icon(Icons.Default.Delete, contentDescription = "Delete", tint = RoseExpense) }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(72.dp)) }
    }
}

@Composable
fun WarrantiesScreen(
    warranties: List<WarrantyEntity>,
    onAddWarranty: (String, String, Int, String) -> Unit,
    onDeleteWarranty: (String) -> Unit
) {
    var product by remember { mutableStateOf("") }
    var store by remember { mutableStateOf("") }
    var monthsText by remember { mutableStateOf("12") }

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Track Product Warranty", fontWeight = FontWeight.Bold)
                    OutlinedTextField(value = product, onValueChange = { product = it }, label = { Text("Product Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = store, onValueChange = { store = it }, label = { Text("Store / Brand") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = monthsText, onValueChange = { monthsText = it }, label = { Text("Duration (Months)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
                    Button(
                        onClick = {
                            if (product.isNotBlank()) {
                                onAddWarranty(product.trim(), store.trim(), monthsText.toIntOrNull() ?: 12, "")
                                product = ""; store = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Save Warranty") }
                }
            }
        }
        items(warranties, key = { it.id }) { w ->
            val expired = w.expiryDateMs < System.currentTimeMillis()
            val expStr = SimpleDateFormat("dd MMM yyyy", Locale.US).format(Date(w.expiryDateMs))
            Card(shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Row(modifier = Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(w.productName, fontWeight = FontWeight.Bold)
                        Text("${if (w.storeName.isNotBlank()) "${w.storeName} • " else ""}Expires: $expStr", fontSize = 12.sp, color = if (expired) RoseExpense else EmeraldPrimary)
                    }
                    IconButton(onClick = { onDeleteWarranty(w.id) }) { Icon(Icons.Default.Delete, contentDescription = "Delete", tint = RoseExpense) }
                }
            }
        }
        item { Spacer(Modifier.height(72.dp)) }
    }
}
