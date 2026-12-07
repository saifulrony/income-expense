package com.saiful.cashflow.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.saiful.cashflow.data.local.*
import com.saiful.cashflow.ui.components.formatMoney
import com.saiful.cashflow.ui.theme.EmeraldPrimary
import com.saiful.cashflow.ui.theme.RoseExpense

@Composable
fun ShoppingScreen(
    items: List<ShoppingItemEntity>,
    currencySymbol: String,
    lang: String,
    onAdd: (String, String, Double) -> Unit,
    onToggle: (ShoppingItemEntity) -> Unit,
    onDelete: (String) -> Unit,
    onClearChecked: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var priceText by remember { mutableStateOf("") }
    val totalEst = remember(items) { items.filter { !it.isChecked }.sumOf { it.estimatedPrice } }

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Shopping List", fontWeight = FontWeight.Bold)
                        Text("Est: $currencySymbol${formatMoney(totalEst, lang)}", fontWeight = FontWeight.Bold, color = EmeraldPrimary)
                    }
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Item Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = priceText, onValueChange = { priceText = it }, label = { Text("Est. Price ($currencySymbol)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                if (name.isNotBlank()) {
                                    onAdd(name.trim(), "1", priceText.toDoubleOrNull() ?: 0.0)
                                    name = ""; priceText = ""
                                }
                            },
                            modifier = Modifier.weight(1f)
                        ) { Text("Add Item") }
                        OutlinedButton(onClick = onClearChecked) { Text("Clear Done") }
                    }
                }
            }
        }
        items(items, key = { it.id }) { item ->
            Card(shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Row(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = item.isChecked, onCheckedChange = { onToggle(item) })
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.name,
                            fontWeight = FontWeight.SemiBold,
                            textDecoration = if (item.isChecked) TextDecoration.LineThrough else TextDecoration.None
                        )
                        if (item.estimatedPrice > 0) {
                            Text("$currencySymbol${formatMoney(item.estimatedPrice, lang)}", fontSize = 12.sp, color = Color.Gray)
                        }
                    }
                    IconButton(onClick = { onDelete(item.id) }) { Icon(Icons.Default.Delete, contentDescription = "Delete", tint = RoseExpense) }
                }
            }
        }
        item { Spacer(Modifier.height(72.dp)) }
    }
}

@Composable
fun NotesScreen(
    notes: List<NoteEntity>,
    onSaveNote: (NoteEntity?, String, String) -> Unit,
    onTogglePin: (NoteEntity) -> Unit,
    onDeleteNote: (String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Quick Financial Note", fontWeight = FontWeight.Bold)
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = content, onValueChange = { content = it }, label = { Text("Write note...") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                    Button(
                        onClick = {
                            if (title.isNotBlank() || content.isNotBlank()) {
                                onSaveNote(null, title.ifBlank { "Note" }.trim(), content.trim())
                                title = ""; content = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Save Note") }
                }
            }
        }
        items(notes, key = { it.id }) { n ->
            Card(shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(n.title, fontWeight = FontWeight.Bold)
                        Row {
                            IconButton(onClick = { onTogglePin(n) }) {
                                Icon(Icons.Default.PushPin, contentDescription = "Pin", tint = if (n.isPinned) EmeraldPrimary else Color.Gray)
                            }
                            IconButton(onClick = { onDeleteNote(n.id) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = RoseExpense)
                            }
                        }
                    }
                    if (n.content.isNotBlank()) {
                        Text(n.content, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
        item { Spacer(Modifier.height(72.dp)) }
    }
}

@Composable
fun CashCalculatorScreen(
    currencySymbol: String,
    lang: String
) {
    val denoms = remember { listOf(1000, 500, 200, 100, 50, 20, 10, 5, 2, 1) }
    val counts = remember { mutableStateMapOf<Int, Int>() }
    val grandTotal = denoms.sumOf { d -> d.toDouble() * (counts[d] ?: 0) }

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f))) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Total Cash Count", fontWeight = FontWeight.Bold)
                        Text("$currencySymbol${formatMoney(grandTotal, lang)}", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, fontFamily = FontFamily.Monospace, color = EmeraldPrimary)
                    }
                    OutlinedButton(onClick = { counts.clear() }) { Text("Reset") }
                }
            }
        }
        items(denoms) { d ->
            val c = counts[d] ?: 0
            Card(shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("$currencySymbol$d", fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace, fontSize = 15.sp)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { if (c > 0) counts[d] = c - 1 }, contentPadding = PaddingValues(horizontal = 12.dp)) { Text("-") }
                        Text("$c", fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                        OutlinedButton(onClick = { counts[d] = c + 1 }, contentPadding = PaddingValues(horizontal = 12.dp)) { Text("+") }
                    }
                    Text("$currencySymbol${formatMoney(d.toDouble() * c, lang)}", fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                }
            }
        }
        item { Spacer(Modifier.height(72.dp)) }
    }
}

@Composable
fun TrashScreen(
    deletedItems: List<DeletedTransactionEntity>,
    currencySymbol: String,
    lang: String,
    onRestore: (DeletedTransactionEntity) -> Unit,
    onDeletePermanent: (String) -> Unit,
    onEmptyTrash: () -> Unit
) {
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (deletedItems.isNotEmpty()) {
            item {
                OutlinedButton(
                    onClick = onEmptyTrash,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = RoseExpense)
                ) { Text("Empty Trash (${deletedItems.size})") }
            }
        }
        if (deletedItems.isEmpty()) {
            item {
                Text("Trash is empty", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f), modifier = Modifier.padding(16.dp))
            }
        } else {
            items(deletedItems, key = { it.id }) { item ->
                Card(shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Row(modifier = Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.categoryName, fontWeight = FontWeight.Bold)
                            Text("$currencySymbol${formatMoney(item.amount, lang)} • ${item.note}", fontSize = 12.sp, color = Color.Gray)
                        }
                        Row {
                            IconButton(onClick = { onRestore(item) }) { Icon(Icons.Default.Restore, contentDescription = "Restore", tint = EmeraldPrimary) }
                            IconButton(onClick = { onDeletePermanent(item.id) }) { Icon(Icons.Default.Delete, contentDescription = "Delete Forever", tint = RoseExpense) }
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(72.dp)) }
    }
}
