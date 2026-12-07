package com.saiful.cashflow.data.remote

import com.saiful.cashflow.data.local.PrefsManager
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

interface CashFlowApi {
    @POST("auth/login")
    suspend fun login(@Body req: LoginRequest): AuthResponse

    @POST("auth/register")
    suspend fun register(@Body req: RegisterRequest): AuthResponse

    @GET("auth/profile")
    suspend fun getProfile(): ProfileResponse

    @GET("accounts")
    suspend fun getAccounts(): AccountsResponse

    @POST("accounts")
    suspend fun createAccount(@Body req: CreateAccountRequest): Map<String, Any>

    @DELETE("accounts/{id}")
    suspend fun deleteAccount(@Path("id") id: String)

    @GET("categories")
    suspend fun getCategories(): CategoriesResponse

    @POST("categories")
    suspend fun createCategory(@Body req: CreateCategoryRequest): Map<String, Any>

    @DELETE("categories/{id}")
    suspend fun deleteCategory(@Path("id") id: String)

    @GET("transactions")
    suspend fun getTransactions(@Query("limit") limit: Int = 250): TransactionsResponse

    @POST("transactions")
    suspend fun createTransaction(@Body req: CreateOrUpdateTransactionRequest): TransactionSingleResponse

    @PUT("transactions/{id}")
    suspend fun updateTransaction(@Path("id") id: String, @Body req: CreateOrUpdateTransactionRequest): TransactionSingleResponse

    @DELETE("transactions/{id}")
    suspend fun deleteTransaction(@Path("id") id: String)

    @GET("budgets")
    suspend fun getBudgets(): BudgetsResponse

    @POST("budgets")
    suspend fun setBudget(@Body req: SetBudgetRequest): Map<String, Any>

    @DELETE("budgets/{id}")
    suspend fun deleteBudget(@Path("id") id: String)

    @GET("recurring")
    suspend fun getRecurring(): RecurringResponse

    @POST("recurring")
    suspend fun createRecurring(@Body req: CreateRecurringRequest): Map<String, Any>

    @PUT("recurring/{id}/toggle")
    suspend fun toggleRecurring(@Path("id") id: String)

    @DELETE("recurring/{id}")
    suspend fun deleteRecurring(@Path("id") id: String)
}

interface AdServerApi {
    @GET("api/v1/ads/public/{placement}")
    suspend fun getPublicAd(@Path("placement") placement: String): AdDto
}

object ApiClientFactory {
    fun create(prefs: PrefsManager): CashFlowApi {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }
        val client = OkHttpClient.Builder()
            .connectTimeout(8, TimeUnit.SECONDS)
            .readTimeout(12, TimeUnit.SECONDS)
            .writeTimeout(12, TimeUnit.SECONDS)
            .addInterceptor { chain ->
                val original = chain.request()
                val token = prefs.accessToken
                val builder = original.newBuilder().header("Accept", "application/json")
                if (!token.isNullOrBlank()) {
                    builder.header("Authorization", "Bearer $token")
                }
                chain.proceed(builder.build())
            }
            .addInterceptor(logging)
            .build()

        return Retrofit.Builder()
            .baseUrl(prefs.apiBaseUrl)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(CashFlowApi::class.java)
    }

    fun createAdApi(prefs: PrefsManager): AdServerApi {
        val client = OkHttpClient.Builder()
            .connectTimeout(5, TimeUnit.SECONDS)
            .readTimeout(5, TimeUnit.SECONDS)
            .build()
        return Retrofit.Builder()
            .baseUrl(prefs.adServerUrl)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(AdServerApi::class.java)
    }
}
