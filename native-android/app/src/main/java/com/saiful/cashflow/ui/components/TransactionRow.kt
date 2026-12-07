package com.saiful.cashflow.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.saiful.cashflow.data.local.TransactionEntity
import com.saiful.cashflow.ui.theme.EmeraldPrimary
import com.saiful.cashflow.ui.theme.RoseExpense
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionRow(
    tx: TransactionEntity,
    currencySymbol: String,
    lang: String = "en",
    onClick: () -> Unit,
    onSwipeDelete: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val isIncome = tx.type == "income"
    val amountColor = if (isIncome) EmeraldPrimary else RoseExpense
    val catColor = parseHexColor(tx.categoryColor, amountColor)
    val catIcon = categoryIconFor(tx.categoryName, tx.type)
    val timeStr = SimpleDateFormat("hh:mm a", Locale.US).format(Date(tx.dateEpochMs))
    val haptic = LocalHapticFeedback.current

    val rowContent: @Composable () -> Unit = {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .clickable { onClick() },
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(catColor.copy(alpha = 0.13f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = catIcon,
                        contentDescription = null,
                        tint = catColor,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1.4f)) {
                    Text(
                        text = tx.categoryName,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    val subtitle = buildString {
                        if (tx.note.isNotBlank()) {
                            append(tx.note)
                            append(" • ")
                        }
                        append(timeStr)
                    }
                    Text(
                        text = subtitle,
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Dual Column Cash In | Cash Out (matching Next.js RecordLedger)
                Text(
                    text = if (isIncome) "$currencySymbol${formatMoney(tx.amount, lang)}" else "—",
                    fontSize = 12.sp,
                    fontWeight = if (isIncome) FontWeight.Bold else FontWeight.Normal,
                    fontFamily = FontFamily.Monospace,
                    color = if (isIncome) EmeraldPrimary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f),
                    textAlign = TextAlign.End,
                    maxLines = 1,
                    modifier = Modifier.weight(0.8f)
                )

                Spacer(modifier = Modifier.width(6.dp))

                Text(
                    text = if (!isIncome) "$currencySymbol${formatMoney(tx.amount, lang)}" else "—",
                    fontSize = 12.sp,
                    fontWeight = if (!isIncome) FontWeight.Bold else FontWeight.Normal,
                    fontFamily = FontFamily.Monospace,
                    color = if (!isIncome) RoseExpense else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f),
                    textAlign = TextAlign.End,
                    maxLines = 1,
                    modifier = Modifier.weight(0.8f)
                )
            }
        }
    }

    if (onSwipeDelete != null) {
        val dismissState = rememberSwipeToDismissBoxState(
            confirmValueChange = { value ->
                if (value == SwipeToDismissBoxValue.EndToStart) {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onSwipeDelete()
                    true
                } else false
            }
        )
        SwipeToDismissBox(
            state = dismissState,
            modifier = modifier,
            enableDismissFromStartToEnd = false,
            backgroundContent = {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(10.dp))
                        .background(RoseExpense)
                        .padding(horizontal = 18.dp),
                    contentAlignment = Alignment.CenterEnd
                ) {
                    Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = Color.White)
                }
            },
            content = { rowContent() }
        )
    } else {
        Box(modifier = modifier) { rowContent() }
    }
}
