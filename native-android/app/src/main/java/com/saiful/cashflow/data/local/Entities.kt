package com.saiful.cashflow.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "accounts")
data class AccountEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val name: String,
    val type: String = "personal", // personal, family, business, savings
    val color: String = "#10B981",
    val isDefault: Boolean = false
)

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val name: String,
    val type: String, // "income" or "expense"
    val icon: String,
    val color: String,
    val isDefault: Boolean = false
)

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val accountId: String? = null,
    val amount: Double,
    val type: String, // "income" or "expense"
    val categoryId: String,
    val categoryName: String,
    val categoryColor: String,
    val paymentMethod: String = "Cash",
    val note: String = "",
    val dateIso: String,
    val dateEpochMs: Long,
    val createdAt: String,
    val updatedAt: String,
    val isSynced: Boolean = true
)

@Entity(tableName = "deleted_transactions")
data class DeletedTransactionEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val accountId: String? = null,
    val amount: Double,
    val type: String,
    val categoryId: String,
    val categoryName: String,
    val categoryColor: String,
    val paymentMethod: String,
    val note: String,
    val dateIso: String,
    val dateEpochMs: Long,
    val deletedAtMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "budgets")
data class BudgetEntity(
    @PrimaryKey val id: String,
    val categoryId: String,
    val categoryName: String,
    val categoryColor: String,
    val amount: Double,
    val month: String // "YYYY-MM"
)

@Entity(tableName = "recurring_transactions")
data class RecurringEntity(
    @PrimaryKey val id: String,
    val amount: Double,
    val type: String,
    val categoryId: String,
    val categoryName: String,
    val paymentMethod: String = "Cash",
    val note: String = "",
    val frequency: String = "monthly", // daily, weekly, monthly
    val nextRunIso: String,
    val isActive: Boolean = true
)

@Entity(tableName = "debts")
data class DebtEntity(
    @PrimaryKey val id: String,
    val personName: String,
    val amount: Double,
    val paidAmount: Double = 0.0,
    val type: String, // "lent" or "borrowed"
    val note: String = "",
    val dueDateIso: String = "",
    val isSettled: Boolean = false,
    val createdAtMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "goals")
data class GoalEntity(
    @PrimaryKey val id: String,
    val title: String,
    val targetAmount: Double,
    val savedAmount: Double = 0.0,
    val deadlineIso: String = "",
    val color: String = "#10B981",
    val createdAtMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "reminders")
data class ReminderEntity(
    @PrimaryKey val id: String,
    val title: String,
    val amount: Double = 0.0,
    val dueDateIso: String,
    val note: String = "",
    val isCompleted: Boolean = false,
    val createdAtMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey val id: String,
    val title: String,
    val content: String,
    val isPinned: Boolean = false,
    val updatedAtMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "shopping_items")
data class ShoppingItemEntity(
    @PrimaryKey val id: String,
    val name: String,
    val quantity: String = "1",
    val estimatedPrice: Double = 0.0,
    val isChecked: Boolean = false,
    val createdAtMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "warranties")
data class WarrantyEntity(
    @PrimaryKey val id: String,
    val productName: String,
    val storeName: String = "",
    val purchaseDateMs: Long,
    val durationMonths: Int = 12,
    val expiryDateMs: Long,
    val note: String = ""
)

@Entity(tableName = "pending_ops")
data class PendingOpEntity(
    @PrimaryKey(autoGenerate = true) val opId: Long = 0,
    val entityId: String,
    val opType: String, // "CREATE", "UPDATE", "DELETE"
    val payloadJson: String,
    val createdAtMs: Long = System.currentTimeMillis()
)
