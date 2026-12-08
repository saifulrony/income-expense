package com.saiful.cashflow.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.saiful.cashflow.data.local.*
import com.saiful.cashflow.data.remote.AdDto
import com.saiful.cashflow.data.repository.CashFlowRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.UUID

enum class TimePeriod(val id: String, val labelKey: String) {
    ALL("all", "all"),
    TODAY("today", "today"),
    WEEK("this_week", "week"),
    MONTH("this_month", "month"),
    YEAR("this_year", "year")
}

data class PeriodSummary(
    val totalIncome: Double = 0.0,
    val totalExpense: Double = 0.0,
    val netBalance: Double = 0.0,
    val count: Int = 0
)

class CashFlowViewModel(application: Application) : AndroidViewModel(application) {
    val prefs = PrefsManager(application)
    private val db = AppDatabase.getInstance(application)
    private val repo = CashFlowRepository(db, prefs)

    private val _isAuthenticated = MutableStateFlow(prefs.isGuestMode || !prefs.accessToken.isNullOrBlank())
    val isAuthenticated: StateFlow<Boolean> = _isAuthenticated.asStateFlow()

    private val _isLocked = MutableStateFlow(!prefs.securityPin.isNullOrBlank())
    val isLocked: StateFlow<Boolean> = _isLocked.asStateFlow()

    private val _selectedPeriod = MutableStateFlow(TimePeriod.ALL)
    val selectedPeriod: StateFlow<TimePeriod> = _selectedPeriod.asStateFlow()

    private val _activeAccountId = MutableStateFlow(prefs.activeAccountId)
    val activeAccountId: StateFlow<String> = _activeAccountId.asStateFlow()

    private val _themeMode = MutableStateFlow(prefs.themeMode)
    val themeMode: StateFlow<String> = _themeMode.asStateFlow()

    private val _bottomBarStyle = MutableStateFlow(prefs.bottomBarStyle)
    val bottomBarStyle: StateFlow<String> = _bottomBarStyle.asStateFlow()

    private val _languageCode = MutableStateFlow(prefs.languageCode)
    val languageCode: StateFlow<String> = _languageCode.asStateFlow()

    private val _currencySymbol = MutableStateFlow(prefs.getCurrencySymbol())
    val currencySymbol: StateFlow<String> = _currencySymbol.asStateFlow()

    private val _isPro = MutableStateFlow(prefs.isPro)
    val isPro: StateFlow<Boolean> = _isPro.asStateFlow()

    private val _isSyncing = MutableStateFlow(false)
    val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val _activeAd = MutableStateFlow<AdDto?>(null)
    val activeAd: StateFlow<AdDto?> = _activeAd.asStateFlow()

    val accounts = repo.observeAccounts().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val allTransactions = repo.observeTransactions().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val deletedTransactions = repo.observeDeletedTransactions().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val categories = repo.observeCategories().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val budgets = repo.observeBudgets().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val recurringList = repo.observeRecurring().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val debts = repo.observeDebts().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val goals = repo.observeGoals().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val reminders = repo.observeReminders().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val notes = repo.observeNotes().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val shoppingItems = repo.observeShopping().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val warranties = repo.observeWarranties().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val pendingSyncCount = repo.observePendingCount().stateIn(viewModelScope, SharingStarted.Eagerly, 0)

    val accountFilteredTransactions: StateFlow<List<TransactionEntity>> =
        combine(allTransactions, _activeAccountId) { list, accId ->
            if (accId == "all") list else list.filter { it.accountId == accId }
        }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val filteredTransactions: StateFlow<List<TransactionEntity>> =
        combine(accountFilteredTransactions, _selectedPeriod) { list, period ->
            filterByPeriod(list, period)
        }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val summary: StateFlow<PeriodSummary> =
        combine(filteredTransactions) { (list) ->
            var income = 0.0
            var expense = 0.0
            for (tx in list) {
                if (tx.type == "income") income += tx.amount else expense += tx.amount
            }
            PeriodSummary(income, expense, income - expense, list.size)
        }.stateIn(viewModelScope, SharingStarted.Eagerly, PeriodSummary())

    init {
        viewModelScope.launch {
            repo.ensureDefaults()
            if (_isAuthenticated.value) {
                syncNow()
            }
            if (!prefs.isPro) {
                _activeAd.value = repo.fetchPublicAd("cashflow_dashboard")
            }
        }
    }

    fun dismissAd() {
        _activeAd.value = null
    }

    fun unlockWithPin(pin: String): Boolean {
        return if (pin == prefs.securityPin) {
            _isLocked.value = false
            true
        } else false
    }

    fun setPeriod(period: TimePeriod) { _selectedPeriod.value = period }
    fun selectAccount(accId: String) {
        prefs.activeAccountId = accId
        _activeAccountId.value = accId
    }

    fun clearMessage() { _statusMessage.value = null }

    fun login(email: String, password: String, onDone: (Boolean, String?) -> Unit) {
        viewModelScope.launch {
            val res = repo.login(email, password)
            if (res.isSuccess) {
                _isAuthenticated.value = true
                _currencySymbol.value = prefs.getCurrencySymbol()
                onDone(true, null)
            } else {
                onDone(false, res.exceptionOrNull()?.message ?: "Login failed")
            }
        }
    }

    fun register(fullName: String, email: String, password: String, onDone: (Boolean, String?) -> Unit) {
        viewModelScope.launch {
            val res = repo.register(fullName, email, password, prefs.currencyCode)
            if (res.isSuccess) {
                _isAuthenticated.value = true
                _currencySymbol.value = prefs.getCurrencySymbol()
                onDone(true, null)
            } else {
                onDone(false, res.exceptionOrNull()?.message ?: "Registration failed")
            }
        }
    }

    fun continueAsGuest() {
        viewModelScope.launch {
            repo.enterGuestMode()
            _isAuthenticated.value = true
        }
    }

    fun logout() {
        viewModelScope.launch {
            repo.logout()
            _isAuthenticated.value = false
        }
    }

    // Transactions & Trash
    fun saveTransaction(existing: TransactionEntity?, amount: Double, type: String, category: CategoryEntity, paymentMethod: String, note: String, dateEpochMs: Long) {
        viewModelScope.launch {
            if (existing == null) {
                repo.addTransaction(amount, type, category, _activeAccountId.value, paymentMethod, note, dateEpochMs)
            } else {
                repo.updateTransaction(existing, amount, type, category, _activeAccountId.value, paymentMethod, note, dateEpochMs)
            }
        }
    }

    fun deleteTransaction(id: String) {
        viewModelScope.launch {
            repo.moveToTrash(id)
            _statusMessage.value = "Moved to Trash"
        }
    }

    fun restoreTrash(item: DeletedTransactionEntity) {
        viewModelScope.launch {
            repo.restoreFromTrash(item)
            _statusMessage.value = "Transaction restored"
        }
    }

    fun permanentDeleteTrash(id: String) = viewModelScope.launch { repo.permanentDeleteTrash(id) }
    fun emptyTrash() = viewModelScope.launch { repo.emptyTrash() }

    // Accounts, Categories, Budgets, Recurring
    fun addAccount(name: String, type: String, color: String) = viewModelScope.launch { repo.addAccount(name, type, color) }
    fun deleteAccount(id: String) = viewModelScope.launch {
        if (_activeAccountId.value == id) selectAccount("all")
        repo.deleteAccount(id)
    }

    fun addCategory(name: String, type: String, color: String) = viewModelScope.launch { repo.addCategory(name, type, color) }
    fun deleteCategory(id: String) = viewModelScope.launch { repo.deleteCategory(id) }

    fun setBudget(category: CategoryEntity, amount: Double, month: String) = viewModelScope.launch { repo.setBudget(category, amount, month) }
    fun deleteBudget(id: String) = viewModelScope.launch { repo.deleteBudget(id) }

    fun addRecurring(amount: Double, type: String, category: CategoryEntity, frequency: String, note: String) =
        viewModelScope.launch { repo.addRecurring(amount, type, category, frequency, note) }
    fun toggleRecurring(item: RecurringEntity) = viewModelScope.launch { repo.toggleRecurring(item) }
    fun deleteRecurring(id: String) = viewModelScope.launch { repo.deleteRecurring(id) }

    // Debts, Goals, Reminders, Notes, Shopping, Warranties
    fun saveDebt(person: String, amount: Double, type: String, note: String) = viewModelScope.launch {
        repo.upsertDebt(DebtEntity(UUID.randomUUID().toString(), person, amount, 0.0, type, note))
    }
    fun toggleDebtSettled(item: DebtEntity) = viewModelScope.launch {
        repo.upsertDebt(item.copy(isSettled = !item.isSettled, paidAmount = if (!item.isSettled) item.amount else 0.0))
    }
    fun deleteDebt(id: String) = viewModelScope.launch { repo.deleteDebt(id) }

    fun saveGoal(title: String, target: Double, saved: Double) = viewModelScope.launch {
        repo.upsertGoal(GoalEntity(UUID.randomUUID().toString(), title, target, saved))
    }
    fun addGoalContribution(item: GoalEntity, addAmount: Double) = viewModelScope.launch {
        repo.upsertGoal(item.copy(savedAmount = item.savedAmount + addAmount))
    }
    fun deleteGoal(id: String) = viewModelScope.launch { repo.deleteGoal(id) }

    fun saveReminder(title: String, amount: Double, dueDateIso: String, note: String) = viewModelScope.launch {
        repo.upsertReminder(ReminderEntity(UUID.randomUUID().toString(), title, amount, dueDateIso, note))
    }
    fun toggleReminder(item: ReminderEntity) = viewModelScope.launch {
        repo.upsertReminder(item.copy(isCompleted = !item.isCompleted))
    }
    fun deleteReminder(id: String) = viewModelScope.launch { repo.deleteReminder(id) }

    fun saveNote(existing: NoteEntity?, title: String, content: String) = viewModelScope.launch {
        repo.upsertNote(
            existing?.copy(title = title, content = content, updatedAtMs = System.currentTimeMillis())
                ?: NoteEntity(UUID.randomUUID().toString(), title, content)
        )
    }
    fun toggleNotePin(item: NoteEntity) = viewModelScope.launch {
        repo.upsertNote(item.copy(isPinned = !item.isPinned))
    }
    fun deleteNote(id: String) = viewModelScope.launch { repo.deleteNote(id) }

    fun addShoppingItem(name: String, qty: String, price: Double) = viewModelScope.launch {
        repo.upsertShopping(ShoppingItemEntity(UUID.randomUUID().toString(), name, qty, price))
    }
    fun toggleShoppingItem(item: ShoppingItemEntity) = viewModelScope.launch {
        repo.upsertShopping(item.copy(isChecked = !item.isChecked))
    }
    fun deleteShoppingItem(id: String) = viewModelScope.launch { repo.deleteShopping(id) }
    fun clearCheckedShopping() = viewModelScope.launch { repo.clearCheckedShopping() }

    fun saveWarranty(product: String, store: String, months: Int, note: String) = viewModelScope.launch {
        val now = System.currentTimeMillis()
        val cal = Calendar.getInstance().apply {
            timeInMillis = now
            add(Calendar.MONTH, months)
        }
        repo.upsertWarranty(WarrantyEntity(UUID.randomUUID().toString(), product, store, now, months, cal.timeInMillis, note))
    }
    fun deleteWarranty(id: String) = viewModelScope.launch { repo.deleteWarranty(id) }

    suspend fun getBackupJson(): String = repo.exportBackupJson()

    fun syncNow() {
        viewModelScope.launch {
            _isSyncing.value = true
            val res = repo.syncWithCloud()
            _isSyncing.value = false
            if (res.isFailure) {
                _statusMessage.value = "Offline mode — saved locally"
            }
        }
    }

    fun updateTheme(mode: String) {
        prefs.themeMode = mode
        _themeMode.value = mode
    }

    fun updateBottomBarStyle(style: String) {
        prefs.bottomBarStyle = style
        _bottomBarStyle.value = style
    }

    fun updateLanguage(lang: String) {
        prefs.languageCode = lang
        _languageCode.value = lang
    }

    fun updateCurrency(code: String) {
        prefs.currencyCode = code
        _currencySymbol.value = prefs.getCurrencySymbol()
    }

    fun updateApiUrl(url: String) {
        prefs.apiBaseUrl = url
        _statusMessage.value = "Server URL updated"
    }

    fun setSecurityPin(pin: String?) {
        prefs.securityPin = pin
        _statusMessage.value = if (pin == null) "PIN Lock disabled" else "4-digit PIN Lock enabled"
    }

    fun activateProDemo() {
        prefs.isPro = true
        _isPro.value = true
        _activeAd.value = null
        _statusMessage.value = "CashFlow Pro Activated!"
    }

    private fun filterByPeriod(list: List<TransactionEntity>, period: TimePeriod): List<TransactionEntity> {
        if (period == TimePeriod.ALL) return list
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val startMs = when (period) {
            TimePeriod.TODAY -> cal.timeInMillis
            TimePeriod.WEEK -> { cal.set(Calendar.DAY_OF_WEEK, cal.firstDayOfWeek); cal.timeInMillis }
            TimePeriod.MONTH -> { cal.set(Calendar.DAY_OF_MONTH, 1); cal.timeInMillis }
            TimePeriod.YEAR -> { cal.set(Calendar.DAY_OF_YEAR, 1); cal.timeInMillis }
            TimePeriod.ALL -> 0L
        }
        return list.filter { it.dateEpochMs >= startMs }
    }
}
