package com.saiful.cashflow.data.remote

import com.google.gson.annotations.SerializedName

data class LoginRequest(
    val email: String,
    val password: String
)

data class RegisterRequest(
    val email: String,
    val password: String,
    @SerializedName("full_name") val fullName: String,
    val currency: String = "USD"
)

data class UserDto(
    val id: String,
    val email: String,
    @SerializedName("full_name") val fullName: String?,
    val currency: String?
)

data class AuthResponse(
    val message: String? = null,
    @SerializedName("access_token") val accessToken: String,
    @SerializedName("refresh_token") val refreshToken: String,
    val user: UserDto
)

data class ProfileResponse(
    val user: UserDto
)

data class AccountDto(
    val id: String,
    @SerializedName("user_id") val userId: String? = null,
    val name: String,
    val type: String? = "personal",
    val color: String? = "#10B981",
    @SerializedName("is_default") val isDefault: Boolean = false
)

data class AccountsResponse(
    val accounts: List<AccountDto>
)

data class CreateAccountRequest(
    val name: String,
    val type: String = "personal",
    val color: String = "#10B981"
)

data class CategoryDto(
    val id: String,
    @SerializedName("user_id") val userId: String? = null,
    val name: String,
    val type: String,
    val icon: String? = "Tag",
    val color: String? = "#3B82F6",
    @SerializedName("is_default") val isDefault: Boolean = false
)

data class CategoriesResponse(
    val categories: List<CategoryDto>
)

data class CreateCategoryRequest(
    val name: String,
    val type: String,
    val icon: String = "Tag",
    val color: String = "#3B82F6"
)

data class TransactionDto(
    val id: String,
    @SerializedName("user_id") val userId: String? = null,
    @SerializedName("account_id") val accountId: String? = null,
    val amount: Double,
    val type: String,
    @SerializedName("category_id") val categoryId: String,
    val category: CategoryDto? = null,
    @SerializedName("payment_method") val paymentMethod: String? = "Cash",
    val note: String? = "",
    val date: String,
    @SerializedName("created_at") val createdAt: String? = null,
    @SerializedName("updated_at") val updatedAt: String? = null
)

data class TransactionsResponse(
    val transactions: List<TransactionDto>
)

data class TransactionSingleResponse(
    val message: String? = null,
    val transaction: TransactionDto
)

data class CreateOrUpdateTransactionRequest(
    @SerializedName("account_id") val accountId: String? = null,
    val amount: Double,
    val type: String,
    @SerializedName("category_id") val categoryId: String,
    @SerializedName("payment_method") val paymentMethod: String = "Cash",
    val note: String = "",
    val date: String
)

data class BudgetDto(
    @SerializedName("budget_id") val budgetId: String? = null,
    val id: String? = null,
    @SerializedName("category_id") val categoryId: String,
    @SerializedName("category_name") val categoryName: String? = null,
    @SerializedName("category_color") val categoryColor: String? = "#10B981",
    @SerializedName("budget_limit") val budgetLimit: Double? = null,
    val amount: Double? = null,
    val month: String
)

data class BudgetsResponse(
    val month: String? = null,
    val budgets: List<BudgetDto> = emptyList()
)

data class SetBudgetRequest(
    @SerializedName("category_id") val categoryId: String,
    val amount: Double,
    val month: String
)

data class RecurringDto(
    val id: String,
    val amount: Double,
    val type: String,
    @SerializedName("category_id") val categoryId: String,
    val category: CategoryDto? = null,
    @SerializedName("payment_method") val paymentMethod: String? = "Cash",
    val note: String? = "",
    val frequency: String = "monthly",
    @SerializedName("next_run") val nextRun: String,
    @SerializedName("is_active") val isActive: Boolean = true
)

data class RecurringResponse(
    val recurring: List<RecurringDto> = emptyList()
)

data class CreateRecurringRequest(
    val amount: Double,
    val type: String,
    @SerializedName("category_id") val categoryId: String,
    @SerializedName("payment_method") val paymentMethod: String = "Cash",
    val note: String = "",
    val frequency: String = "monthly",
    @SerializedName("next_run") val nextRun: String
)

data class AdDto(
    val id: String? = null,
    val name: String? = null,
    val type: String? = "banner",
    @SerializedName("image_url") val imageUrl: String? = null,
    @SerializedName("target_url") val targetUrl: String? = null,
    val headline: String? = null,
    val description: String? = null,
    @SerializedName("button_text") val buttonText: String? = null,
    @SerializedName("display_format") val displayFormat: String? = "standard",
    @SerializedName("auto_close_seconds") val autoCloseSeconds: Int? = 0,
    @SerializedName("close_delay_seconds") val closeDelaySeconds: Int? = 0,
    @SerializedName("show_close_button") val showCloseButton: Boolean? = true
)
