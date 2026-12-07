package com.saiful.cashflow.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.saiful.cashflow.AppRoute
import com.saiful.cashflow.ui.i18n.AppStrings
import com.saiful.cashflow.ui.theme.EmeraldPrimary
import com.saiful.cashflow.ui.theme.EmeraldVibrant

@Composable
fun FloatingBottomDock(
    currentRoute: AppRoute,
    lang: String,
    onSelectRoute: (AppRoute) -> Unit,
    onQuickAdd: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .shadow(12.dp, RoundedCornerShape(22.dp), ambientColor = Color.Black.copy(alpha = 0.25f)),
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.8f))
        ) {
            Row(
                modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                DockTabItem(
                    label = AppStrings.get("home", lang),
                    icon = Icons.Rounded.Home,
                    selected = currentRoute == AppRoute.HOME,
                    onClick = { onSelectRoute(AppRoute.HOME) },
                    modifier = Modifier.weight(1f)
                )
                DockTabItem(
                    label = AppStrings.get("history", lang),
                    icon = Icons.Rounded.ReceiptLong,
                    selected = currentRoute == AppRoute.HISTORY,
                    onClick = { onSelectRoute(AppRoute.HISTORY) },
                    modifier = Modifier.weight(1f)
                )

                // Center Elevated '+' Action Button
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .shadow(8.dp, CircleShape, ambientColor = EmeraldPrimary)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(EmeraldVibrant, EmeraldPrimary)))
                        .clickable { onQuickAdd() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Add",
                        tint = Color.White,
                        modifier = Modifier.size(26.dp)
                    )
                }

                DockTabItem(
                    label = AppStrings.get("analytics", lang),
                    icon = Icons.Rounded.PieChart,
                    selected = currentRoute == AppRoute.ANALYTICS,
                    onClick = { onSelectRoute(AppRoute.ANALYTICS) },
                    modifier = Modifier.weight(1f)
                )
                DockTabItem(
                    label = AppStrings.get("settings", lang),
                    icon = Icons.Rounded.Tune,
                    selected = currentRoute == AppRoute.SETTINGS,
                    onClick = { onSelectRoute(AppRoute.SETTINGS) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun DockTabItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(21.dp)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = tint,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
