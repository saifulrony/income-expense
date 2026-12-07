package com.saiful.cashflow.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.saiful.cashflow.ui.PeriodSummary
import com.saiful.cashflow.ui.TimePeriod
import com.saiful.cashflow.ui.i18n.AppStrings
import com.saiful.cashflow.ui.theme.EmeraldPrimary
import com.saiful.cashflow.ui.theme.EmeraldSoftBg
import com.saiful.cashflow.ui.theme.RoseExpense
import com.saiful.cashflow.ui.theme.RoseSoftBg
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
    val cardBg = if (isPositive) EmeraldSoftBg else RoseSoftBg
    val borderColor = if (isPositive) Color(0xFFBBF7D0) else Color(0xFFFECDD3)
    val accentColor = if (isPositive) EmeraldPrimary else RoseExpense

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                for (period in TimePeriod.entries) {
                    val active = period == selectedPeriod
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (active) accentColor else Color.Transparent)
                            .clickable { onPeriodChange(period) }
                            .padding(vertical = 7.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = AppStrings.get(period.labelKey, lang),
                            fontSize = 11.sp,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.SemiBold,
                            color = if (active) Color.White else Color(0xFF334155),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = borderColor.copy(alpha = 0.7f))
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                SummaryMetricColumn(
                    label = AppStrings.get("cashIn", lang),
                    value = "$currencySymbol${formatMoney(summary.totalIncome, lang)}",
                    valueColor = EmeraldPrimary,
                    modifier = Modifier.weight(1f)
                )
                SummaryMetricColumn(
                    label = AppStrings.get("cashOut", lang),
                    value = "$currencySymbol${formatMoney(summary.totalExpense, lang)}",
                    valueColor = RoseExpense,
                    modifier = Modifier.weight(1f)
                )
                SummaryMetricColumn(
                    label = AppStrings.get("balance", lang),
                    value = "${if (summary.netBalance < 0) "-" else ""}$currencySymbol${formatMoney(kotlin.math.abs(summary.netBalance), lang)}",
                    valueColor = if (isPositive) EmeraldPrimary else RoseExpense,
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
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label.uppercase(),
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.6.sp,
            color = Color(0xFF475569),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(3.dp))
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
