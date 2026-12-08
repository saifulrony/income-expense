package com.saiful.cashflow

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.saiful.cashflow.data.local.TransactionEntity
import com.saiful.cashflow.ui.CashFlowViewModel
import com.saiful.cashflow.ui.components.FloatingBottomDock
import com.saiful.cashflow.ui.components.TransactionSheet
import com.saiful.cashflow.ui.components.UpgradeProDialog
import com.saiful.cashflow.ui.i18n.AppStrings
import com.saiful.cashflow.ui.screens.*
import com.saiful.cashflow.ui.theme.CashFlowTheme
import com.saiful.cashflow.ui.theme.EmeraldPrimary
import com.saiful.cashflow.ui.theme.EmeraldVibrant
import kotlinx.coroutines.launch

enum class AppRoute(val title: String, val icon: ImageVector) {
    HOME("Home", Icons.Rounded.Home),
    HISTORY("History", Icons.Rounded.ReceiptLong),
    ANALYTICS("Analytics", Icons.Rounded.PieChart),
    CALENDAR("Calendar", Icons.Rounded.CalendarMonth),
    ACCOUNTS("Accounts", Icons.Rounded.AccountBalanceWallet),
    CATEGORIES("Categories", Icons.Rounded.Category),
    BUDGETS("Budgets", Icons.Rounded.TrackChanges),
    RECURRING("Recurring", Icons.Rounded.Repeat),
    DEBTS("Debts & Loans", Icons.Rounded.Handshake),
    GOALS("Savings Goals", Icons.Rounded.Flag),
    REMINDERS("Reminders", Icons.Rounded.Notifications),
    WARRANTIES("Warranties", Icons.Rounded.VerifiedUser),
    SHOPPING("Shopping List", Icons.Rounded.ShoppingCart),
    NOTES("Notes", Icons.Rounded.EditNote),
    CALCULATOR("Cash Calculator", Icons.Rounded.Calculate),
    TRASH("Trash", Icons.Rounded.Delete),
    SETTINGS("Settings", Icons.Rounded.Tune)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: CashFlowViewModel = viewModel()
            val themeMode by vm.themeMode.collectAsState()
            val isLocked by vm.isLocked.collectAsState()
            val isAuthenticated by vm.isAuthenticated.collectAsState()

            CashFlowTheme(themeMode = themeMode) {
                when {
                    isLocked -> PinLockScreen(onVerifyPin = vm::unlockWithPin)
                    !isAuthenticated -> AuthScreen(
                        onLogin = vm::login,
                        onRegister = vm::register,
                        onContinueGuest = vm::continueAsGuest
                    )
                    else -> CashFlowMainShell(vm)
                }
            }
        }
    }
}

@Composable
private fun CashFlowMainShell(vm: CashFlowViewModel) {
    var currentRoute by remember { mutableStateOf(AppRoute.HOME) }
    var showSheet by remember { mutableStateOf(false) }
    var showProModal by remember { mutableStateOf(false) }
    var sheetInitialType by remember { mutableStateOf("expense") }
    var editingTx by remember { mutableStateOf<TransactionEntity?>(null) }

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    val summary by vm.summary.collectAsState()
    val filteredTxs by vm.filteredTransactions.collectAsState()
    val accountTxs by vm.accountFilteredTransactions.collectAsState()
    val accounts by vm.accounts.collectAsState()
    val activeAccountId by vm.activeAccountId.collectAsState()
    val deletedTxs by vm.deletedTransactions.collectAsState()
    val categories by vm.categories.collectAsState()
    val budgets by vm.budgets.collectAsState()
    val recurringList by vm.recurringList.collectAsState()
    val debts by vm.debts.collectAsState()
    val goals by vm.goals.collectAsState()
    val reminders by vm.reminders.collectAsState()
    val notes by vm.notes.collectAsState()
    val shoppingItems by vm.shoppingItems.collectAsState()
    val warranties by vm.warranties.collectAsState()
    val selectedPeriod by vm.selectedPeriod.collectAsState()
    val currencySymbol by vm.currencySymbol.collectAsState()
    val themeMode by vm.themeMode.collectAsState()
    val bottomBarStyle by vm.bottomBarStyle.collectAsState()
    val lang by vm.languageCode.collectAsState()
    val isPro by vm.isPro.collectAsState()
    val activeAd by vm.activeAd.collectAsState()
    val pendingCount by vm.pendingSyncCount.collectAsState()
    val isSyncing by vm.isSyncing.collectAsState()
    val statusMsg by vm.statusMessage.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(statusMsg) {
        if (statusMsg != null) {
            snackbarHostState.showSnackbar(statusMsg!!)
            vm.clearMessage()
        }
    }

    val activeAccountName = remember(accounts, activeAccountId) {
        if (activeAccountId == "all") "All"
        else accounts.find { it.id == activeAccountId }?.name ?: "Personal"
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Column(
                    modifier = Modifier
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(9.dp))
                                .background(Brush.linearGradient(listOf(EmeraldVibrant, EmeraldPrimary))),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.AccountBalanceWallet, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                        Column {
                            Text("CashFlow", style = MaterialTheme.typography.titleMedium)
                            Text("Pure Native v2.0", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                    Spacer(Modifier.height(6.dp))
                    for (route in AppRoute.entries) {
                        NavigationDrawerItem(
                            label = { Text(route.title, fontSize = 13.sp, fontWeight = FontWeight.Medium) },
                            selected = currentRoute == route,
                            icon = { Icon(route.icon, contentDescription = null, modifier = Modifier.size(19.dp)) },
                            onClick = {
                                currentRoute = route
                                scope.launch { drawerState.close() }
                            },
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 1.dp)
                        )
                    }
                }
            }
        }
    ) {
        Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Sleek Fintech Seamless Header (matching Next.js Header.tsx)
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            IconButton(
                                onClick = { scope.launch { drawerState.open() } },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(Icons.Rounded.Menu, contentDescription = "Menu")
                            }

                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Brush.linearGradient(listOf(EmeraldVibrant, EmeraldPrimary))),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.AccountBalanceWallet, contentDescription = null, tint = Color.White, modifier = Modifier.size(15.dp))
                            }

                            Text(
                                text = when (currentRoute) {
                                    AppRoute.HOME -> "CashFlow"
                                    AppRoute.HISTORY -> AppStrings.get("history", lang)
                                    AppRoute.ANALYTICS -> AppStrings.get("analytics", lang)
                                    AppRoute.SETTINGS -> AppStrings.get("settings", lang)
                                    else -> currentRoute.title
                                },
                                fontSize = 17.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            // Account Switcher Pill
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { currentRoute = AppRoute.ACCOUNTS },
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(activeAccountName, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = null, modifier = Modifier.size(14.dp))
                                }
                            }

                            IconButton(
                                onClick = { currentRoute = AppRoute.CALENDAR },
                                modifier = Modifier.size(34.dp)
                            ) {
                                Icon(Icons.Rounded.CalendarMonth, contentDescription = "Calendar", modifier = Modifier.size(19.dp))
                            }

                            IconButton(
                                onClick = vm::syncNow,
                                enabled = !isSyncing,
                                modifier = Modifier.size(34.dp)
                            ) {
                                if (isSyncing) {
                                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                } else {
                                    Icon(Icons.Rounded.Refresh, contentDescription = "Sync", modifier = Modifier.size(19.dp))
                                }
                            }
                        }
                    }
                }

                // Main Content Area
                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    when (currentRoute) {
                        AppRoute.HOME -> DashboardScreen(
                            summary = summary,
                            transactions = filteredTxs,
                            currencySymbol = currencySymbol,
                            lang = lang,
                            selectedPeriod = selectedPeriod,
                            activeAd = activeAd,
                            onDismissAd = vm::dismissAd,
                            onPeriodChange = vm::setPeriod,
                            onOpenAdd = { type -> editingTx = null; sheetInitialType = type; showSheet = true },
                            onEditTransaction = { tx -> editingTx = tx; sheetInitialType = tx.type; showSheet = true },
                            onDeleteTransaction = vm::deleteTransaction
                        )
                        AppRoute.HISTORY -> HistoryScreen(
                            transactions = accountTxs,
                            currencySymbol = currencySymbol,
                            lang = lang,
                            onEditTransaction = { tx -> editingTx = tx; sheetInitialType = tx.type; showSheet = true }
                        )
                        AppRoute.ANALYTICS -> AnalyticsScreen(accountTxs, currencySymbol, lang)
                        AppRoute.CALENDAR -> CalendarScreen(
                            transactions = accountTxs,
                            currencySymbol = currencySymbol,
                            lang = lang,
                            onEditTransaction = { tx -> editingTx = tx; sheetInitialType = tx.type; showSheet = true }
                        )
                        AppRoute.ACCOUNTS -> AccountsScreen(accounts, activeAccountId, vm::selectAccount, vm::addAccount, vm::deleteAccount)
                        AppRoute.CATEGORIES -> CategoriesScreen(categories, vm::addCategory, vm::deleteCategory)
                        AppRoute.BUDGETS -> BudgetsScreen(budgets, categories, accountTxs, currencySymbol, lang, vm::setBudget, vm::deleteBudget)
                        AppRoute.RECURRING -> RecurringScreen(recurringList, categories, currencySymbol, lang, vm::addRecurring, vm::toggleRecurring, vm::deleteRecurring)
                        AppRoute.DEBTS -> DebtsScreen(debts, currencySymbol, lang, vm::saveDebt, vm::toggleDebtSettled, vm::deleteDebt)
                        AppRoute.GOALS -> GoalsScreen(goals, currencySymbol, lang, vm::saveGoal, vm::addGoalContribution, vm::deleteGoal)
                        AppRoute.REMINDERS -> RemindersScreen(reminders, currencySymbol, lang, vm::saveReminder, vm::toggleReminder, vm::deleteReminder)
                        AppRoute.WARRANTIES -> WarrantiesScreen(warranties, vm::saveWarranty, vm::deleteWarranty)
                        AppRoute.SHOPPING -> ShoppingScreen(shoppingItems, currencySymbol, lang, vm::addShoppingItem, vm::toggleShoppingItem, vm::deleteShoppingItem, vm::clearCheckedShopping)
                        AppRoute.NOTES -> NotesScreen(notes, vm::saveNote, vm::toggleNotePin, vm::deleteNote)
                        AppRoute.CALCULATOR -> CashCalculatorScreen(currencySymbol, lang)
                        AppRoute.TRASH -> TrashScreen(deletedTxs, currencySymbol, lang, vm::restoreTrash, vm::permanentDeleteTrash, vm::emptyTrash)
                        AppRoute.SETTINGS -> SettingsScreen(
                            prefs = vm.prefs,
                            themeMode = themeMode,
                            bottomBarStyle = bottomBarStyle,
                            languageCode = lang,
                            isPro = isPro,
                            pendingSyncCount = pendingCount,
                            isSyncing = isSyncing,
                            onThemeChange = vm::updateTheme,
                            onBottomBarStyleChange = vm::updateBottomBarStyle,
                            onLanguageChange = vm::updateLanguage,
                            onCurrencyChange = vm::updateCurrency,
                            onApiUrlChange = vm::updateApiUrl,
                            onSetPin = vm::setSecurityPin,
                            onSyncNow = vm::syncNow,
                            onOpenProModal = { showProModal = true },
                            onExportJson = vm::getBackupJson,
                            onLogout = vm::logout
                        )
                    }
                }
            }

            // Floating Dribbble Bottom Dock
            FloatingBottomDock(
                currentRoute = currentRoute,
                style = bottomBarStyle,
                lang = lang,
                onSelectRoute = { currentRoute = it },
                onQuickAdd = { type ->
                    editingTx = null
                    sheetInitialType = type
                    showSheet = true
                },
                modifier = Modifier.align(Alignment.BottomCenter)
            )

            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 84.dp)
            )
        }
    }

    if (showSheet) {
        TransactionSheet(
            existing = editingTx,
            initialType = sheetInitialType,
            categories = categories,
            currencySymbol = currencySymbol,
            onDismiss = { showSheet = false },
            onSave = { amount, type, category, method, note, dateMs ->
                vm.saveTransaction(editingTx, amount, type, category, method, note, dateMs)
            },
            onDelete = { id -> vm.deleteTransaction(id) }
        )
    }

    if (showProModal) {
        UpgradeProDialog(
            isPro = isPro,
            onActivatePro = vm::activateProDemo,
            onDismiss = { showProModal = false }
        )
    }
}
