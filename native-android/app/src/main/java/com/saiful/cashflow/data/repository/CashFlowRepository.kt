package com.saiful.cashflow.data.repository

import com.google.gson.Gson
import com.saiful.cashflow.data.local.*
import com.saiful.cashflow.data.remote.*
import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.UUID

class CashFlowRepository(
    private val db: AppDatabase,
    private val prefs: PrefsManager
) {
    private val gson = Gson()
    private val accDao = db.accountDao()
    private val txDao = db.transactionDao()
    private val deletedDao = db.deletedTransactionDao()
    private val catDao = db.categoryDao()
    private val budgetDao = db.budgetDao()
    private val recurringDao = db.recurringDao()
    private val debtDao = db.debtDao()
    private val goalDao = db.goalDao()
    private val reminderDao = db.reminderDao()
    private val noteDao = db.noteDao()
    private val shoppingDao = db.shoppingDao()
    private val warrantyDao = db.warrantyDao()
    private val pendingDao = db.pendingOpDao()

    fun observeAccounts(): Flow<List<AccountEntity>> = accDao.observeAccounts()
    fun observeTransactions(): Flow<List<TransactionEntity>> = txDao.observeTransactions()
    fun observeDeletedTransactions(): Flow<List<DeletedTransactionEntity>> = deletedDao.observeAll()
    fun observeCategories(): Flow<List<CategoryEntity>> = catDao.observeCategories()
    fun observeBudgets(): Flow<List<BudgetEntity>> = budgetDao.observeBudgets()
    fun observeRecurring(): Flow<List<RecurringEntity>> = recurringDao.observeAll()
    fun observeDebts(): Flow<List<DebtEntity>> = debtDao.observeAll()
    fun observeGoals(): Flow<List<GoalEntity>> = goalDao.observeAll()
    fun observeReminders(): Flow<List<ReminderEntity>> = reminderDao.observeAll()
    fun observeNotes(): Flow<List<NoteEntity>> = noteDao.observeAll()
    fun observeShopping(): Flow<List<ShoppingItemEntity>> = shoppingDao.observeAll()
    fun observeWarranties(): Flow<List<WarrantyEntity>> = warrantyDao.observeAll()
    fun observePendingCount(): Flow<Int> = pendingDao.observePendingCount()

    suspend fun ensureDefaults() {
        val uid = prefs.userId
        if (accDao.getAll().isEmpty()) {
            accDao.insertAll(
                listOf(
                    AccountEntity("acc_personal", uid, "Personal", "personal", "#10B981", true),
                    AccountEntity("acc_business", uid, "Business", "business", "#3B82F6", false)
                )
            )
        }
        if (catDao.getAll().isEmpty()) {
            catDao.insertAll(
                listOf(
                    CategoryEntity("cat_salary", uid, "Salary", "income", "Wallet", "#10B981", true),
                    CategoryEntity("cat_freelance", uid, "Freelance", "income", "Laptop", "#059669", true),
                    CategoryEntity("cat_business", uid, "Business", "income", "Briefcase", "#14B8A6", true),
                    CategoryEntity("cat_other_in", uid, "Other Income", "income", "PlusCircle", "#34D399", true),
                    CategoryEntity("cat_food", uid, "Food & Dining", "expense", "Utensils", "#F43F5E", true),
                    CategoryEntity("cat_transport", uid, "Transport", "expense", "Car", "#F97316", true),
                    CategoryEntity("cat_shopping", uid, "Shopping", "expense", "ShoppingBag", "#EC4899", true),
                    CategoryEntity("cat_bills", uid, "Bills & Utilities", "expense", "Zap", "#EAB308", true),
                    CategoryEntity("cat_health", uid, "Health", "expense", "Heart", "#EF4444", true),
                    CategoryEntity("cat_other_out", uid, "Other Expense", "expense", "Tag", "#64748B", true)
                )
            )
        }
    }

    suspend fun login(email: String, password: String): Result<Unit> = runCatching {
        val api = ApiClientFactory.create(prefs)
        val res = api.login(LoginRequest(email.trim(), password))
        prefs.accessToken = res.accessToken
        prefs.refreshToken = res.refreshToken
        prefs.isGuestMode = false
        prefs.hasSignedOut = false
        prefs.userId = res.user.id
        prefs.userEmail = res.user.email
        prefs.userFullName = res.user.fullName ?: email.substringBefore("@")
        prefs.currencyCode = res.user.currency ?: "USD"
        syncWithCloud()
    }

    suspend fun register(fullName: String, email: String, password: String, currency: String): Result<Unit> = runCatching {
        val api = ApiClientFactory.create(prefs)
        val res = api.register(RegisterRequest(email.trim(), password, fullName.trim(), currency))
        prefs.accessToken = res.accessToken
        prefs.refreshToken = res.refreshToken
        prefs.isGuestMode = false
        prefs.hasSignedOut = false
        prefs.userId = res.user.id
        prefs.userEmail = res.user.email
        prefs.userFullName = res.user.fullName ?: fullName
        prefs.currencyCode = res.user.currency ?: currency
        syncWithCloud()
    }

    suspend fun enterGuestMode() {
        prefs.isGuestMode = true
        prefs.hasSignedOut = false
        prefs.userId = "guest_user"
        prefs.userEmail = "guest@cashflow.local"
        prefs.userFullName = "Guest User"
        ensureDefaults()
    }

    suspend fun logout() {
        prefs.clearSession()
        accDao.clearAll()
        txDao.clearAll()
        catDao.clearAll()
        budgetDao.clearAll()
        recurringDao.clearAll()
        pendingDao.clearAll()
    }

    // Accounts
    suspend fun addAccount(name: String, type: String, color: String) {
        val id = UUID.randomUUID().toString()
        accDao.upsert(AccountEntity(id, prefs.userId, name, type, color, false))
        if (!prefs.isGuestMode && !prefs.accessToken.isNullOrBlank()) {
            runCatching { ApiClientFactory.create(prefs).createAccount(CreateAccountRequest(name, type, color)) }
        }
    }

    suspend fun deleteAccount(id: String) {
        accDao.deleteById(id)
        if (!prefs.isGuestMode && !prefs.accessToken.isNullOrBlank()) {
            runCatching { ApiClientFactory.create(prefs).deleteAccount(id) }
        }
    }

    // Categories
    suspend fun addCategory(name: String, type: String, color: String) {
        val id = UUID.randomUUID().toString()
        catDao.upsert(CategoryEntity(id, prefs.userId, name, type, "Tag", color, false))
        if (!prefs.isGuestMode && !prefs.accessToken.isNullOrBlank()) {
            runCatching { ApiClientFactory.create(prefs).createCategory(CreateCategoryRequest(name, type, "Tag", color)) }
        }
    }

    suspend fun deleteCategory(id: String) {
        catDao.deleteById(id)
        if (!prefs.isGuestMode && !prefs.accessToken.isNullOrBlank()) {
            runCatching { ApiClientFactory.create(prefs).deleteCategory(id) }
        }
    }

    // Transactions & Trash
    suspend fun addTransaction(
        amount: Double,
        type: String,
        category: CategoryEntity,
        accountId: String?,
        paymentMethod: String,
        note: String,
        dateEpochMs: Long
    ) {
        val id = UUID.randomUUID().toString()
        val nowIso = formatIsoUtc(System.currentTimeMillis())
        val dateIso = formatIsoUtc(dateEpochMs)
        val resolvedAcc = if (accountId == "all") null else accountId
        val entity = TransactionEntity(
            id = id,
            userId = prefs.userId,
            accountId = resolvedAcc,
            amount = amount,
            type = type,
            categoryId = category.id,
            categoryName = category.name,
            categoryColor = category.color,
            paymentMethod = paymentMethod,
            note = note,
            dateIso = dateIso,
            dateEpochMs = dateEpochMs,
            createdAt = nowIso,
            updatedAt = nowIso,
            isSynced = prefs.isGuestMode
        )
        txDao.upsert(entity)

        if (!prefs.isGuestMode && !prefs.accessToken.isNullOrBlank()) {
            val req = CreateOrUpdateTransactionRequest(resolvedAcc, amount, type, category.id, paymentMethod, note, dateIso)
            try {
                val res = ApiClientFactory.create(prefs).createTransaction(req)
                txDao.deleteById(id)
                txDao.upsert(res.transaction.toEntity(prefs.userId))
            } catch (_: Exception) {
                pendingDao.insert(PendingOpEntity(entityId = id, opType = "CREATE", payloadJson = gson.toJson(req)))
            }
        }
    }

    suspend fun updateTransaction(
        existing: TransactionEntity,
        amount: Double,
        type: String,
        category: CategoryEntity,
        accountId: String?,
        paymentMethod: String,
        note: String,
        dateEpochMs: Long
    ) {
        val nowIso = formatIsoUtc(System.currentTimeMillis())
        val dateIso = formatIsoUtc(dateEpochMs)
        val resolvedAcc = if (accountId == "all") existing.accountId else accountId
        val updated = existing.copy(
            accountId = resolvedAcc,
            amount = amount,
            type = type,
            categoryId = category.id,
            categoryName = category.name,
            categoryColor = category.color,
            paymentMethod = paymentMethod,
            note = note,
            dateIso = dateIso,
            dateEpochMs = dateEpochMs,
            updatedAt = nowIso,
            isSynced = prefs.isGuestMode
        )
        txDao.upsert(updated)

        if (!prefs.isGuestMode && !prefs.accessToken.isNullOrBlank()) {
            val req = CreateOrUpdateTransactionRequest(resolvedAcc, amount, type, category.id, paymentMethod, note, dateIso)
            try {
                val res = ApiClientFactory.create(prefs).updateTransaction(existing.id, req)
                txDao.upsert(res.transaction.toEntity(prefs.userId))
            } catch (_: Exception) {
                pendingDao.insert(PendingOpEntity(entityId = existing.id, opType = "UPDATE", payloadJson = gson.toJson(req)))
            }
        }
    }

    suspend fun moveToTrash(id: String) {
        val tx = txDao.getById(id)
        if (tx != null) {
            deletedDao.insert(
                DeletedTransactionEntity(
                    id = tx.id,
                    userId = tx.userId,
                    accountId = tx.accountId,
                    amount = tx.amount,
                    type = tx.type,
                    categoryId = tx.categoryId,
                    categoryName = tx.categoryName,
                    categoryColor = tx.categoryColor,
                    paymentMethod = tx.paymentMethod,
                    note = tx.note,
                    dateIso = tx.dateIso,
                    dateEpochMs = tx.dateEpochMs
                )
            )
        }
        txDao.deleteById(id)
        if (!prefs.isGuestMode && !prefs.accessToken.isNullOrBlank()) {
            try {
                ApiClientFactory.create(prefs).deleteTransaction(id)
            } catch (_: Exception) {
                pendingDao.insert(PendingOpEntity(entityId = id, opType = "DELETE", payloadJson = "{}"))
            }
        }
    }

    suspend fun restoreFromTrash(item: DeletedTransactionEntity) {
        deletedDao.deleteById(item.id)
        val cat = catDao.getAll().find { it.id == item.categoryId }
            ?: CategoryEntity(item.categoryId, prefs.userId, item.categoryName, item.type, "Tag", item.categoryColor)
        addTransaction(item.amount, item.type, cat, item.accountId, item.paymentMethod, item.note, item.dateEpochMs)
    }

    suspend fun permanentDeleteTrash(id: String) = deletedDao.deleteById(id)
    suspend fun emptyTrash() = deletedDao.clearAll()

    // Budgets
    suspend fun setBudget(category: CategoryEntity, amount: Double, month: String) {
        val id = UUID.randomUUID().toString()
        budgetDao.upsert(BudgetEntity(id, category.id, category.name, category.color, amount, month))
        if (!prefs.isGuestMode && !prefs.accessToken.isNullOrBlank()) {
            runCatching { ApiClientFactory.create(prefs).setBudget(SetBudgetRequest(category.id, amount, month)) }
        }
    }

    suspend fun deleteBudget(id: String) {
        budgetDao.deleteById(id)
        if (!prefs.isGuestMode && !prefs.accessToken.isNullOrBlank()) {
            runCatching { ApiClientFactory.create(prefs).deleteBudget(id) }
        }
    }

    // Recurring
    suspend fun addRecurring(amount: Double, type: String, category: CategoryEntity, frequency: String, note: String) {
        val id = UUID.randomUUID().toString()
        val nextRun = formatIsoUtc(System.currentTimeMillis())
        recurringDao.upsert(RecurringEntity(id, amount, type, category.id, category.name, "Cash", note, frequency, nextRun, true))
        if (!prefs.isGuestMode && !prefs.accessToken.isNullOrBlank()) {
            runCatching { ApiClientFactory.create(prefs).createRecurring(CreateRecurringRequest(amount, type, category.id, "Cash", note, frequency, nextRun)) }
        }
    }

    suspend fun toggleRecurring(item: RecurringEntity) {
        recurringDao.upsert(item.copy(isActive = !item.isActive))
        if (!prefs.isGuestMode && !prefs.accessToken.isNullOrBlank()) {
            runCatching { ApiClientFactory.create(prefs).toggleRecurring(item.id) }
        }
    }

    suspend fun deleteRecurring(id: String) {
        recurringDao.deleteById(id)
        if (!prefs.isGuestMode && !prefs.accessToken.isNullOrBlank()) {
            runCatching { ApiClientFactory.create(prefs).deleteRecurring(id) }
        }
    }

    // Debts, Goals, Reminders, Notes, Shopping, Warranties
    suspend fun upsertDebt(item: DebtEntity) = debtDao.upsert(item)
    suspend fun deleteDebt(id: String) = debtDao.deleteById(id)

    suspend fun upsertGoal(item: GoalEntity) = goalDao.upsert(item)
    suspend fun deleteGoal(id: String) = goalDao.deleteById(id)

    suspend fun upsertReminder(item: ReminderEntity) = reminderDao.upsert(item)
    suspend fun deleteReminder(id: String) = reminderDao.deleteById(id)

    suspend fun upsertNote(item: NoteEntity) = noteDao.upsert(item)
    suspend fun deleteNote(id: String) = noteDao.deleteById(id)

    suspend fun upsertShopping(item: ShoppingItemEntity) = shoppingDao.upsert(item)
    suspend fun deleteShopping(id: String) = shoppingDao.deleteById(id)
    suspend fun clearCheckedShopping() = shoppingDao.clearChecked()

    suspend fun upsertWarranty(item: WarrantyEntity) = warrantyDao.upsert(item)
    suspend fun deleteWarranty(id: String) = warrantyDao.deleteById(id)

    suspend fun exportBackupJson(): String {
        val payload = mapOf(
            "exported_at" to formatIsoUtc(System.currentTimeMillis()),
            "transactions" to txDao.getAll(),
            "categories" to catDao.getAll(),
            "accounts" to accDao.getAll()
        )
        return gson.toJson(payload)
    }

    suspend fun fetchPublicAd(placement: String = "cashflow_dashboard"): AdDto? {
        if (prefs.isPro) return null
        return runCatching { ApiClientFactory.createAdApi(prefs).getPublicAd(placement) }.getOrNull()
    }

    suspend fun syncWithCloud(): Result<Int> = runCatching {
        if (prefs.isGuestMode || prefs.accessToken.isNullOrBlank()) {
            ensureDefaults()
            return@runCatching 0
        }

        val api = ApiClientFactory.create(prefs)
        var syncedOps = 0

        val ops = pendingDao.getAll()
        for (op in ops) {
            try {
                when (op.opType) {
                    "CREATE" -> {
                        val req = gson.fromJson(op.payloadJson, CreateOrUpdateTransactionRequest::class.java)
                        val res = api.createTransaction(req)
                        txDao.deleteById(op.entityId)
                        txDao.upsert(res.transaction.toEntity(prefs.userId))
                    }
                    "UPDATE" -> {
                        val req = gson.fromJson(op.payloadJson, CreateOrUpdateTransactionRequest::class.java)
                        val res = api.updateTransaction(op.entityId, req)
                        txDao.upsert(res.transaction.toEntity(prefs.userId))
                    }
                    "DELETE" -> api.deleteTransaction(op.entityId)
                }
                pendingDao.deleteById(op.opId)
                syncedOps++
            } catch (_: Exception) {
            }
        }

        runCatching { api.getAccounts() }.getOrNull()?.accounts?.let { list ->
            if (list.isNotEmpty()) {
                accDao.insertAll(list.map {
                    AccountEntity(it.id, it.userId ?: prefs.userId, it.name, it.type ?: "personal", it.color ?: "#10B981", it.isDefault)
                })
            }
        }

        val catRes = api.getCategories()
        if (catRes.categories.isNotEmpty()) {
            catDao.insertAll(catRes.categories.map {
                CategoryEntity(it.id, it.userId ?: prefs.userId, it.name, it.type, it.icon ?: "Tag", it.color ?: "#3B82F6", it.isDefault)
            })
        }

        runCatching { api.getBudgets() }.getOrNull()?.budgets?.let { list ->
            budgetDao.clearAll()
            budgetDao.insertAll(list.map {
                BudgetEntity(
                    id = it.budgetId ?: it.id ?: UUID.randomUUID().toString(),
                    categoryId = it.categoryId,
                    categoryName = it.categoryName ?: "Category",
                    categoryColor = it.categoryColor ?: "#10B981",
                    amount = it.budgetLimit ?: it.amount ?: 0.0,
                    month = it.month
                )
            })
        }

        runCatching { api.getRecurring() }.getOrNull()?.recurring?.let { list ->
            recurringDao.clearAll()
            recurringDao.insertAll(list.map {
                RecurringEntity(
                    id = it.id,
                    amount = it.amount,
                    type = it.type,
                    categoryId = it.categoryId,
                    categoryName = it.category?.name ?: "Recurring",
                    paymentMethod = it.paymentMethod ?: "Cash",
                    note = it.note ?: "",
                    frequency = it.frequency,
                    nextRunIso = it.nextRun,
                    isActive = it.isActive
                )
            })
        }

        ensureDefaults()

        val txRes = api.getTransactions(limit = 250)
        val cloudEntities = txRes.transactions.map { it.toEntity(prefs.userId) }
        if (pendingDao.getAll().isEmpty()) {
            txDao.clearAll()
        }
        txDao.upsertAll(cloudEntities)
        syncedOps
    }

    private fun TransactionDto.toEntity(fallbackUid: String): TransactionEntity {
        val epoch = parseIsoToEpochMs(date)
        return TransactionEntity(
            id = id,
            userId = userId ?: fallbackUid,
            accountId = accountId,
            amount = amount,
            type = type,
            categoryId = categoryId,
            categoryName = category?.name ?: if (type == "income") "Income" else "Expense",
            categoryColor = category?.color ?: if (type == "income") "#10B981" else "#F43F5E",
            paymentMethod = paymentMethod ?: "Cash",
            note = note ?: "",
            dateIso = date,
            dateEpochMs = epoch,
            createdAt = createdAt ?: date,
            updatedAt = updatedAt ?: date,
            isSynced = true
        )
    }

    companion object {
        fun formatIsoUtc(epochMs: Long): String {
            val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US)
            sdf.timeZone = TimeZone.getTimeZone("UTC")
            return sdf.format(Date(epochMs))
        }

        fun parseIsoToEpochMs(iso: String): Long {
            val patterns = listOf(
                "yyyy-MM-dd'T'HH:mm:ss.SSSSSS'Z'",
                "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
                "yyyy-MM-dd'T'HH:mm:ss'Z'",
                "yyyy-MM-dd'T'HH:mm:ssXXX",
                "yyyy-MM-dd'T'HH:mm:ss",
                "yyyy-MM-dd HH:mm:ss",
                "yyyy-MM-dd"
            )
            for (pattern in patterns) {
                try {
                    val sdf = SimpleDateFormat(pattern, Locale.US)
                    if (pattern.endsWith("'Z'")) {
                        sdf.timeZone = TimeZone.getTimeZone("UTC")
                    }
                    val parsed = sdf.parse(iso)
                    if (parsed != null) return parsed.time
                } catch (_: Exception) {
                }
            }
            return System.currentTimeMillis()
        }
    }
}
