package com.saiful.cashflow.data.local

import android.content.Context
import android.content.SharedPreferences

class PrefsManager(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("cashflow_native_prefs", Context.MODE_PRIVATE)

    var accessToken: String?
        get() = prefs.getString("access_token", null)
        set(value) = prefs.edit().putString("access_token", value).apply()

    var refreshToken: String?
        get() = prefs.getString("refresh_token", null)
        set(value) = prefs.edit().putString("refresh_token", value).apply()

    var isGuestMode: Boolean
        get() = prefs.getBoolean("is_guest_mode", false)
        set(value) = prefs.edit().putBoolean("is_guest_mode", value).apply()

    var hasSignedOut: Boolean
        get() = prefs.getBoolean("has_signed_out", false)
        set(value) = prefs.edit().putBoolean("has_signed_out", value).apply()

    var userId: String
        get() = prefs.getString("user_id", "guest_user") ?: "guest_user"
        set(value) = prefs.edit().putString("user_id", value).apply()

    var userEmail: String
        get() = prefs.getString("user_email", "guest@cashflow.local") ?: "guest@cashflow.local"
        set(value) = prefs.edit().putString("user_email", value).apply()

    var userFullName: String
        get() = prefs.getString("user_full_name", "Guest User") ?: "Guest User"
        set(value) = prefs.edit().putString("user_full_name", value).apply()

    var currencyCode: String
        get() = prefs.getString("currency_code", "USD") ?: "USD"
        set(value) = prefs.edit().putString("currency_code", value).apply()

    var activeAccountId: String
        get() = prefs.getString("active_account_id", "all") ?: "all"
        set(value) = prefs.edit().putString("active_account_id", value).apply()

    var languageCode: String
        get() = prefs.getString("app_language", "en") ?: "en"
        set(value) = prefs.edit().putString("app_language", value).apply()

    var isPro: Boolean
        get() = prefs.getBoolean("is_pro", false)
        set(value) = prefs.edit().putBoolean("is_pro", value).apply()

    var apiBaseUrl: String
        get() = prefs.getString("api_base_url", "http://192.168.10.54:18080/api/")
            ?: "http://192.168.10.54:18080/api/"
        set(value) {
            val normalized = if (value.endsWith("/")) value else "$value/"
            prefs.edit().putString("api_base_url", normalized).apply()
        }

    var adServerUrl: String
        get() = prefs.getString("ad_server_url", "http://192.168.10.54:8001/")
            ?: "http://192.168.10.54:8001/"
        set(value) {
            val normalized = if (value.endsWith("/")) value else "$value/"
            prefs.edit().putString("ad_server_url", normalized).apply()
        }

    var securityPin: String?
        get() = prefs.getString("security_pin", null)
        set(value) = prefs.edit().putString("security_pin", value).apply()

    var themeMode: String
        get() = prefs.getString("theme_mode", "system") ?: "system"
        set(value) = prefs.edit().putString("theme_mode", value).apply()

    var bottomBarStyle: String
        get() = prefs.getString("bottom_bar_style", "floating") ?: "floating"
        set(value) = prefs.edit().putString("bottom_bar_style", value).apply()

    fun getCurrencySymbol(): String = when (currencyCode.uppercase()) {
        "BDT" -> "৳"
        "INR" -> "₹"
        "EUR" -> "€"
        "GBP" -> "£"
        "JPY", "CNY" -> "¥"
        "PKR" -> "₨"
        "SAR" -> "﷼"
        "AED" -> "د.إ"
        else -> "$"
    }

    fun clearSession() {
        prefs.edit()
            .remove("access_token")
            .remove("refresh_token")
            .putBoolean("is_guest_mode", false)
            .putBoolean("has_signed_out", true)
            .apply()
    }
}
