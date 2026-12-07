package com.saiful.cashflow.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.saiful.cashflow.ui.PeriodSummary
import com.saiful.cashflow.ui.TimePeriod
import com.saiful.cashflow.ui.i18n.AppStrings
import com.saiful.cashflow.ui.theme.*
import java.text.NumberFormat
import java.util.Locale

@Composable
fun SummaryCard(
    summary: PeriodSummary,
    currencySymbol: String,
    selectedPeriod: TimePeriod,
    onPeriodChange: (TimePeriod) -> Unit,
    lang: String = "en",
    modifier: Modifier = Modifier
) {
    val isPositive = summary.netBalance >= 0
    val isDark = MaterialTheme.colorScheme.background.red < 0.2f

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
            // Precision Segmented Period Pill Track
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

            // 3-Column Summary Cockpit with vertical hairline dividers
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
                    modifier = Modifier.weight(1f)
                )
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
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(horizontal = 4.dp, vertical = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label.uppercase(),
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.6.sp,
            color = labelColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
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
