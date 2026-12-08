package com.saiful.cashflow.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.saiful.cashflow.AppRoute
import com.saiful.cashflow.ui.i18n.AppStrings
import com.saiful.cashflow.ui.theme.EmeraldPrimary
import com.saiful.cashflow.ui.theme.EmeraldVibrant
import com.saiful.cashflow.ui.theme.RoseExpense

@Composable
fun FloatingBottomDock(
    currentRoute: AppRoute,
    style: String = "floating",
    lang: String,
    onSelectRoute: (AppRoute) -> Unit,
    onQuickAdd: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    // Style 7: Dual Cash In / Cash Out Dock ('inout')
    if (style == "inout") {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth().shadow(10.dp, RoundedCornerShape(18.dp)),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.8f))
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { onQuickAdd("income") },
                        modifier = Modifier.weight(1f).height(46.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(AppStrings.get("cashIn", lang), fontWeight = FontWeight.Bold, color = Color.White)
                    }
                    Button(
                        onClick = { onQuickAdd("expense") },
                        modifier = Modifier.weight(1f).height(46.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = RoseExpense)
                    ) {
                        Icon(Icons.Rounded.Remove, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(AppStrings.get("cashOut", lang), fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }
        return
    }

    val isFloating = style == "floating" || style == "pill"
    val isRaisedOrb = style == "fab" || style == "curved_hole"
    val barHeight = if (style == "compact") 52.dp else 64.dp
    val surfaceColor = MaterialTheme.colorScheme.surface

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(
                horizontal = if (isFloating) 16.dp else 0.dp,
                vertical = if (isFloating) 10.dp else 0.dp
            ),
        contentAlignment = Alignment.BottomCenter
    ) {
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.BottomCenter) {
            if (style == "curved_hole") {
                // Organic Curved Cutout Hole cradling center (+) orb
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(barHeight)
                        .shadow(10.dp, RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
                ) {
                    val w = size.width
                    val h = size.height
                    val center = w / 2f
                    val holeR = 36.dp.toPx()
                    val path = Path().apply {
                        moveTo(0f, 0f)
                        lineTo(center - holeR - 18f, 0f)
                        cubicTo(
                            center - holeR + 4f, 0f,
                            center - holeR + 6f, holeR * 0.95f,
                            center, holeR * 0.95f
                        )
                        cubicTo(
                            center + holeR - 6f, holeR * 0.95f,
                            center + holeR - 4f, 0f,
                            center + holeR + 18f, 0f
                        )
                        lineTo(w, 0f)
                        lineTo(w, h)
                        lineTo(0f, h)
                        close()
                    }
                    drawPath(path = path, color = surfaceColor)
                }
            } else {
                val shape = if (isFloating) RoundedCornerShape(22.dp) else RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp)
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(barHeight)
                        .shadow(12.dp, shape, ambientColor = Color.Black.copy(alpha = 0.2f)),
                    shape = shape,
                    color = surfaceColor,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.75f))
                ) {}
            }

            // Tab Items Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(barHeight)
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                DockTabItem(
                    label = AppStrings.get("home", lang),
                    icon = Icons.Rounded.Home,
                    selected = currentRoute == AppRoute.HOME,
                    style = style,
                    onClick = { onSelectRoute(AppRoute.HOME) },
                    modifier = Modifier.weight(1f)
                )
                DockTabItem(
                    label = AppStrings.get("history", lang),
                    icon = Icons.Rounded.ReceiptLong,
                    selected = currentRoute == AppRoute.HISTORY,
                    style = style,
                    onClick = { onSelectRoute(AppRoute.HISTORY) },
                    modifier = Modifier.weight(1f)
                )

                if (isRaisedOrb) {
                    Spacer(modifier = Modifier.width(64.dp))
                } else {
                    Box(
                        modifier = Modifier
                            .size(if (style == "compact") 40.dp else 46.dp)
                            .shadow(6.dp, CircleShape, ambientColor = EmeraldPrimary)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(EmeraldVibrant, EmeraldPrimary)))
                            .clickable { onQuickAdd("expense") },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "Add", tint = Color.White, modifier = Modifier.size(24.dp))
                    }
                }

                DockTabItem(
                    label = AppStrings.get("analytics", lang),
                    icon = Icons.Rounded.PieChart,
                    selected = currentRoute == AppRoute.ANALYTICS,
                    style = style,
                    onClick = { onSelectRoute(AppRoute.ANALYTICS) },
                    modifier = Modifier.weight(1f)
                )
                DockTabItem(
                    label = AppStrings.get("settings", lang),
                    icon = Icons.Rounded.Tune,
                    selected = currentRoute == AppRoute.SETTINGS,
                    style = style,
                    onClick = { onSelectRoute(AppRoute.SETTINGS) },
                    modifier = Modifier.weight(1f)
                )
            }

            // Raised Floating (+) Orb for 'fab' and 'curved_hole'
            if (isRaisedOrb) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .offset(y = (-22).dp)
                        .size(54.dp)
                        .shadow(12.dp, CircleShape, ambientColor = EmeraldPrimary)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(EmeraldVibrant, EmeraldPrimary)))
                        .clickable { onQuickAdd("expense") },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "Add", tint = Color.White, modifier = Modifier.size(28.dp))
                }
            }
        }
    }
}

@Composable
private fun DockTabItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    style: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
    val bgMod = if (selected && style == "pill") {
        Modifier.background(MaterialTheme.colorScheme.primary.copy(alpha = 0.13f), RoundedCornerShape(14.dp))
    } else Modifier

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .then(bgMod)
            .clickable { onClick() }
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        if (selected && style == "indicator") {
            Box(
                modifier = Modifier
                    .width(20.dp)
                    .height(3.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(MaterialTheme.colorScheme.primary)
            )
            Spacer(Modifier.height(2.dp))
        }
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(if (style == "compact") 19.dp else 21.dp)
        )
        if (style != "compact" && style != "dot") {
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
        if (selected && style == "dot") {
            Spacer(Modifier.height(3.dp))
            Box(Modifier.size(5.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary))
        }
    }
}
