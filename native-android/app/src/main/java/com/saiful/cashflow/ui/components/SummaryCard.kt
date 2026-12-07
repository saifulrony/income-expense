package com.saiful.cashflow.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.saiful.cashflow.data.local.TransactionEntity
import com.saiful.cashflow.ui.PeriodSummary
import com.saiful.cashflow.ui.TimePeriod
import com.saiful.cashflow.ui.i18n.AppStrings
import com.saiful.cashflow.ui.theme.*
import java.text.NumberFormat
import java.util.Locale

@Composable
fun SummaryCard(
    summary: PeriodSummary,
    transactions: List<TransactionEntity>,
    currencySymbol: String,
    selectedPeriod: TimePeriod,
    onPeriodChange: (TimePeriod) -> Unit,
    lang: String = "en",
    modifier: Modifier = Modifier
) {
    val isPositive = summary.netBalance >= 0
    val isDark = MaterialTheme.colorScheme.background.red < 0.2f
    var activeDrilldown by remember { mutableStateOf<String?>(null) }

    val gradientColors = if (isDark) {
        if (isPositive) listOf(Color(0xFF062E22), Color(0xFF0B1F1B))
        else listOf(Color(0xFF330D19), Color(0xFF1F0C14))
    } else {
        if (isPositive) listOf(Color(0xFFECFDF5), Color(0xFFF0FDF4))
        else listOf(Color(0xFFFFF1F2), Color(0xFFFFF5F6))
    }

    val borderColor = if (isDark) {
        if (isPositive) Color(0xFF065F46) else Color(0xFF881337)
    } else {
        if (isPositive) EmeraldBorder else RoseBorder
    }

    val accentColor = if (isPositive) EmeraldPrimary else RoseExpense
    val labelMuted = if (isDark) Color(0xFF94A3B8) else Color(0xFF475569)

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        border = BorderStroke(1.dp, borderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .background(Brush.verticalGradient(gradientColors))
                .padding(horizontal = 12.dp, vertical = 12.dp)
        ) {
            // Segmented Period Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (isDark) Color.Black.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.65f))
                    .padding(3.dp),
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                for (period in TimePeriod.entries) {
                    val active = period == selectedPeriod
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(7.dp))
                            .background(if (active) accentColor else Color.Transparent)
                            .clickable { onPeriodChange(period) }
                            .padding(vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = AppStrings.get(period.labelKey, lang),
                            fontSize = 11.sp,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.SemiBold,
                            color = if (active) Color.White else labelMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 3-Column Interactive Cockpit
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SummaryMetricColumn(
                    label = AppStrings.get("cashIn", lang),
                    value = "$currencySymbol${formatMoney(summary.totalIncome, lang)}",
                    valueColor = if (isDark) EmeraldVibrant else EmeraldPrimary,
                    labelColor = labelMuted,
                    isExpanded = activeDrilldown == "income",
                    onClick = { activeDrilldown = if (activeDrilldown == "income") null else "income" },
                    modifier = Modifier.weight(1f)
                )

                VerticalDivider(
                    modifier = Modifier.fillMaxHeight().padding(vertical = 4.dp),
                    thickness = 1.dp,
                    color = borderColor.copy(alpha = 0.6f)
                )

                SummaryMetricColumn(
                    label = AppStrings.get("cashOut", lang),
                    value = "$currencySymbol${formatMoney(summary.totalExpense, lang)}",
                    valueColor = if (isDark) Color(0xFFFB7185) else RoseExpense,
                    labelColor = labelMuted,
                    isExpanded = activeDrilldown == "expense",
                    onClick = { activeDrilldown = if (activeDrilldown == "expense") null else "expense" },
                    modifier = Modifier.weight(1f)
                )

                VerticalDivider(
                    modifier = Modifier.fillMaxHeight().padding(vertical = 4.dp),
                    thickness = 1.dp,
                    color = borderColor.copy(alpha = 0.6f)
                )

                SummaryMetricColumn(
                    label = AppStrings.get("balance", lang),
                    value = "${if (summary.netBalance < 0) "-" else ""}$currencySymbol${formatMoney(kotlin.math.abs(summary.netBalance), lang)}",
                    valueColor = if (isPositive) {
                        if (isDark) EmeraldVibrant else EmeraldPrimary
                    } else {
                        if (isDark) Color(0xFFFB7185) else RoseExpense
                    },
                    labelColor = labelMuted,
                    isExpanded = activeDrilldown == "balance",
                    onClick = { activeDrilldown = if (activeDrilldown == "balance") null else "balance" },
                    modifier = Modifier.weight(1f)
                )
            }

            // Interactive Drilldown Panel (matching Next.js SummaryCard tap charts)
            AnimatedVisibility(
                visible = activeDrilldown != null,
                enter = expandVertically(),
                exit = shrinkVertically()
            ) {
                val drillType = activeDrilldown
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isDark) Color.Black.copy(alpha = 0.25f) else Color.White.copy(alpha = 0.8f))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (drillType == "income" || drillType == "expense") {
                        val list = transactions.filter { it.type == drillType }
                        val sum = list.sumOf { it.amount }.coerceAtLeast(1.0)
                        val cats = list.groupBy { it.categoryName }
                            .map { (name, txs) -> name to txs.sumOf { it.amount } }
                            .sortedByDescending { it.second }
                            .take(4)

                        val barColor = if (drillType == "income") EmeraldPrimary else RoseExpense
                        Text(
                            text = if (drillType == "income") "Top Income Sources" else "Top Expense Categories",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = labelMuted
                        )
                        if (cats.isEmpty()) {
                            Text("No records in this period", fontSize = 11.sp, color = labelMuted)
                        } else {
                            for ((catName, amt) in cats) {
                                val pct = (amt / sum).toFloat().coerceIn(0f, 1f)
                                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(catName, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                        Text("$currencySymbol${formatMoney(amt, lang)} (${(pct * 100).toInt()}%)", fontSize = 11.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, color = barColor)
                                    }
                                    LinearProgressIndicator(
                                        progress = { pct },
                                        modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(3.dp)),
                                        color = barColor,
                                        trackColor = barColor.copy(alpha = 0.15f)
                                    )
                                }
                            }
                        }
                    } else if (drillType == "balance") {
                        val retention = if (summary.totalIncome > 0) {
                            (((summary.totalIncome - summary.totalExpense) / summary.totalIncome) * 100).toInt()
                        } else 0
                        Text("Financial Health & Volume", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = labelMuted)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Savings Retention", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                            Text(
                                text = "$retention%",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                fontFamily = FontFamily.Monospace,
                                color = if (retention >= 0) EmeraldPrimary else RoseExpense
                            )
                        }
                        // Mini 7-bar activity sparkline
                        val recentAmounts = transactions.take(7).reversed().map { it.amount.toFloat() }
                        val maxAmt = (recentAmounts.maxOrNull() ?: 1f).coerceAtLeast(1f)
                        if (recentAmounts.isNotEmpty()) {
                            Canvas(modifier = Modifier.fillMaxWidth().height(34.dp)) {
                                val barW = (size.width / recentAmounts.size.coerceAtLeast(1)) * 0.6f
                                val gap = size.width / recentAmounts.size.coerceAtLeast(1)
                                recentAmounts.forEachIndexed { idx, v ->
                                    val h = (v / maxAmt) * size.height
                                    drawRoundRect(
                                        color = accentColor.copy(alpha = 0.75f),
                                        topLeft = Offset(idx * gap + (gap - barW) / 2f, size.height - h),
                                        size = Size(barW, h.coerceAtLeast(4f)),
                                        cornerRadius = CornerRadius(4f, 4f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryMetricColumn(
    label: String,
    value: String,
    valueColor: Color,
    labelColor: Color,
    isExpanded: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable { onClick() }
            .padding(horizontal = 4.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = label.uppercase(),
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.6.sp,
                color = labelColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Icon(
                imageVector = if (isExpanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
                contentDescription = null,
                tint = labelColor.copy(alpha = 0.7f),
                modifier = Modifier.size(13.dp)
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            fontSize = 14.sp,
            fontWeight = FontWeight.ExtraBold,
            fontFamily = FontFamily.Monospace,
            color = valueColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

fun formatMoney(amount: Double, lang: String = "en"): String {
    val nf = NumberFormat.getNumberInstance(Locale.US).apply {
        minimumFractionDigits = 2
        maximumFractionDigits = 2
    }
    return AppStrings.localizeDigits(nf.format(amount), lang)
}
