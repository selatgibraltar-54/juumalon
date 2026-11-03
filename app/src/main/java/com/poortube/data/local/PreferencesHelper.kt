package com.poortube.data.local

import android.content.Context
import android.content.SharedPreferences
import com.poortube.data.model.ParentConfig

class PreferencesHelper(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("poortube_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_PARENT_PIN = "parent_pin"
        private const val KEY_PARENT_EMAIL = "parent_email"
        private const val KEY_BEDTIME_HOUR = "bedtime_hour"
        private const val KEY_BEDTIME_MINUTE = "bedtime_minute"
        private const val KEY_CURFEW_ENABLED = "curfew_enabled"
        private const val KEY_DAILY_LIMIT = "daily_limit_minutes"
        private const val KEY_ACTIVE_PROFILE_ID = "active_profile_id"
        private const val KEY_SETUP_COMPLETED = "setup_completed"
        private const val KEY_CHILD_AGE = "child_age"
        private const val KEY_OVERRIDE_UNTIL = "curfew_override_until"
        private const val KEY_ALLOWED_CATEGORIES = "allowed_categories"
    }

    var isSetupCompleted: Boolean
        get() = prefs.getBoolean(KEY_SETUP_COMPLETED, false)
        set(value) = prefs.edit().putBoolean(KEY_SETUP_COMPLETED, value).apply()

    var childAge: Int
        get() = prefs.getInt(KEY_CHILD_AGE, 6)
        set(value) = prefs.edit().putInt(KEY_CHILD_AGE, value).apply()

    var parentPin: String
        get() = prefs.getString(KEY_PARENT_PIN, "1234") ?: "1234"
        set(value) = prefs.edit().putString(KEY_PARENT_PIN, value).apply()

    var parentEmail: String
        get() = prefs.getString(KEY_PARENT_EMAIL, "aleshazahirasiregar@gmail.com") ?: "aleshazahirasiregar@gmail.com"
        set(value) = prefs.edit().putString(KEY_PARENT_EMAIL, value).apply()

    var bedtimeHour: Int
        get() = prefs.getInt(KEY_BEDTIME_HOUR, 21) // 9:00 PM Bedtime Curfew default
        set(value) = prefs.edit().putInt(KEY_BEDTIME_HOUR, value).apply()

    var bedtimeMinute: Int
        get() = prefs.getInt(KEY_BEDTIME_MINUTE, 0)
        set(value) = prefs.edit().putInt(KEY_BEDTIME_MINUTE, value).apply()

    var isCurfewEnabled: Boolean
        get() = prefs.getBoolean(KEY_CURFEW_ENABLED, true)
        set(value) = prefs.edit().putBoolean(KEY_CURFEW_ENABLED, value).apply()

    var dailyLimitMinutes: Int
        get() = prefs.getInt(KEY_DAILY_LIMIT, 45)
        set(value) = prefs.edit().putInt(KEY_DAILY_LIMIT, value).apply()

    var activeProfileId: String?
        get() = prefs.getString(KEY_ACTIVE_PROFILE_ID, null)
        set(value) = prefs.edit().putString(KEY_ACTIVE_PROFILE_ID, value).apply()

    var curfewOverrideUntil: Long
        get() = prefs.getLong(KEY_OVERRIDE_UNTIL, 0L)
        set(value) = prefs.edit().putLong(KEY_OVERRIDE_UNTIL, value).apply()

    fun getAllowedCategories(): Set<String> {
        return prefs.getStringSet(KEY_ALLOWED_CATEGORIES, null) ?: VideoCatalog.categories.toSet()
    }

    fun setAllowedCategories(categories: Set<String>) {
        prefs.edit().putStringSet(KEY_ALLOWED_CATEGORIES, categories).apply()
    }

    fun getParentConfig(): ParentConfig {
        return ParentConfig(
            parentPin = parentPin,
            parentEmail = parentEmail,
            bedtimeHour = bedtimeHour,
            bedtimeMinute = bedtimeMinute,
            isCurfewEnabled = isCurfewEnabled,
            dailyLimitMinutes = dailyLimitMinutes,
            allowedCategories = getAllowedCategories()
        )
    }

    fun saveParentConfig(config: ParentConfig) {
        prefs.edit()
            .putString(KEY_PARENT_PIN, config.parentPin)
            .putString(KEY_PARENT_EMAIL, config.parentEmail)
            .putInt(KEY_BEDTIME_HOUR, config.bedtimeHour)
            .putInt(KEY_BEDTIME_MINUTE, config.bedtimeMinute)
            .putBoolean(KEY_CURFEW_ENABLED, config.isCurfewEnabled)
            .putInt(KEY_DAILY_LIMIT, config.dailyLimitMinutes)
            .putStringSet(KEY_ALLOWED_CATEGORIES, config.allowedCategories)
            .apply()
    }

    fun grantCurfewOverrideMinutes(minutes: Int) {
        curfewOverrideUntil = System.currentTimeMillis() + (minutes * 60 * 1000L)
    }

    fun isCurfewOverridden(): Boolean {
        return System.currentTimeMillis() < curfewOverrideUntil
    }
}
