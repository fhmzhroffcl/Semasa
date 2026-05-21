package com.example.data

import android.content.Context
import android.content.SharedPreferences
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PreferenceManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("semasa_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_LOGGED_IN = "logged_in"
        private const val KEY_CREDITS = "ai_credits"
        private const val KEY_NEWS_USED = "news_used"
        private const val KEY_NEWS_DATE = "news_date"
        private const val KEY_IS_PAID = "is_paid"
        private const val KEY_SAVED_LOCATIONS = "saved_locations"
        private const val KEY_SAVED_ROUTES = "saved_routes"
        private const val KEY_USER_NAME = "user_name"
        private const val KEY_USER_EMAIL = "user_email"
    }

    var isLoggedIn: Boolean
        get() = prefs.getBoolean(KEY_LOGGED_IN, false)
        set(value) = prefs.edit().putBoolean(KEY_LOGGED_IN, value).apply()

    var userName: String
        get() = prefs.getString(KEY_USER_NAME, "Fahim Zahar") ?: "Fahim Zahar"
        set(value) = prefs.edit().putString(KEY_USER_NAME, value).apply()

    var userEmail: String
        get() = prefs.getString(KEY_USER_EMAIL, "fahimzahar94@gmail.com") ?: "fahimzahar94@gmail.com"
        set(value) = prefs.edit().putString(KEY_USER_EMAIL, value).apply()

    var credits: Int
        get() = prefs.getInt(KEY_CREDITS, 30)
        set(value) = prefs.edit().putInt(KEY_CREDITS, value).apply()

    var isPaid: Boolean
        get() = prefs.getBoolean(KEY_IS_PAID, false)
        set(value) = prefs.edit().putBoolean(KEY_IS_PAID, value).apply()

    private val todayString: String
        get() = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

    fun getNewsCreditsUsedToday(): Int {
        val lastDate = prefs.getString(KEY_NEWS_DATE, "")
        if (lastDate != todayString) {
            // It is a new day! Reset counter
            prefs.edit().putString(KEY_NEWS_DATE, todayString).putInt(KEY_NEWS_USED, 0).apply()
            return 0
        }
        return prefs.getInt(KEY_NEWS_USED, 0)
    }

    fun useNewsCredit() {
        val used = getNewsCreditsUsedToday()
        prefs.edit().putString(KEY_NEWS_DATE, todayString).putInt(KEY_NEWS_USED, used + 1).apply()
    }

    var savedLocations: Set<String>
        get() = prefs.getStringSet(KEY_SAVED_LOCATIONS, setOf("Kuala Lumpur", "Petaling Jaya")) ?: setOf("Kuala Lumpur", "Petaling Jaya")
        set(value) = prefs.edit().putStringSet(KEY_SAVED_LOCATIONS, value).apply()

    var savedRoutes: Set<String>
        get() = prefs.getStringSet(KEY_SAVED_ROUTES, setOf("300")) ?: setOf("300")
        set(value) = prefs.edit().putStringSet(KEY_SAVED_ROUTES, value).apply()

    fun addLocation(loc: String) {
        val set = savedLocations.toMutableSet()
        set.add(loc)
        savedLocations = set
    }

    fun removeLocation(loc: String) {
        val set = savedLocations.toMutableSet()
        set.remove(loc)
        savedLocations = set
    }

    fun addRoute(route: String) {
        val set = savedRoutes.toMutableSet()
        set.add(route)
        savedRoutes = set
    }

    fun removeRoute(route: String) {
        val set = savedRoutes.toMutableSet()
        set.remove(route)
        savedRoutes = set
    }

    fun reset() {
        prefs.edit().clear().apply()
    }
}
