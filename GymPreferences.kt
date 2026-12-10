package com.example.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class GymPreferences(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("nova_cobro_prefs", Context.MODE_PRIVATE)

    private val _gymName = MutableStateFlow(
        prefs.getString(KEY_GYM_NAME, "Nova Cobro") ?: "Nova Cobro"
    )
    val gymName: StateFlow<String> = _gymName.asStateFlow()

    private val _isDarkMode = MutableStateFlow(
        prefs.getBoolean(KEY_IS_DARK_MODE, true) // Deep blue dark mode default
    )
    val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

    private val _defaultMonthlyFee = MutableStateFlow(
        prefs.getFloat(KEY_DEFAULT_MONTHLY, 500.0f).toDouble()
    )
    val defaultMonthlyFee: StateFlow<Double> = _defaultMonthlyFee.asStateFlow()

    private val _defaultBiweeklyFee = MutableStateFlow(
        prefs.getFloat(KEY_DEFAULT_BIWEEKLY, 300.0f).toDouble()
    )
    val defaultBiweeklyFee: StateFlow<Double> = _defaultBiweeklyFee.asStateFlow()

    val hasCleanedDemoData: Boolean
        get() = prefs.getBoolean(KEY_HAS_CLEANED_DEMO, false)

    fun setDemoDataCleaned(cleaned: Boolean) {
        prefs.edit().putBoolean(KEY_HAS_CLEANED_DEMO, cleaned).apply()
    }

    fun setGymName(name: String) {
        val trimmed = name.trim().ifBlank { "Nova Cobro" }
        prefs.edit().putString(KEY_GYM_NAME, trimmed).apply()
        _gymName.value = trimmed
    }

    fun setDarkMode(isDark: Boolean) {
        prefs.edit().putBoolean(KEY_IS_DARK_MODE, isDark).apply()
        _isDarkMode.value = isDark
    }

    fun toggleTheme() {
        setDarkMode(!_isDarkMode.value)
    }

    fun setDefaultFees(monthly: Double, biweekly: Double) {
        prefs.edit()
            .putFloat(KEY_DEFAULT_MONTHLY, monthly.toFloat())
            .putFloat(KEY_DEFAULT_BIWEEKLY, biweekly.toFloat())
            .apply()
        _defaultMonthlyFee.value = monthly
        _defaultBiweeklyFee.value = biweekly
    }

    private val _lastBackupTimestamp = MutableStateFlow(
        prefs.getLong(KEY_LAST_BACKUP_TIME, 0L)
    )
    val lastBackupTimestamp: StateFlow<Long> = _lastBackupTimestamp.asStateFlow()

    private val _lastBackupStatus = MutableStateFlow(
        prefs.getString(KEY_LAST_BACKUP_STATUS, "Sin copias previas") ?: "Sin copias previas"
    )
    val lastBackupStatus: StateFlow<String> = _lastBackupStatus.asStateFlow()

    fun setLastBackup(timestamp: Long, status: String) {
        prefs.edit()
            .putLong(KEY_LAST_BACKUP_TIME, timestamp)
            .putString(KEY_LAST_BACKUP_STATUS, status)
            .apply()
        _lastBackupTimestamp.value = timestamp
        _lastBackupStatus.value = status
    }

    private val _lastLocalBackupTimestamp = MutableStateFlow(
        prefs.getLong(KEY_LAST_LOCAL_BACKUP_TIME, 0L)
    )
    val lastLocalBackupTimestamp: StateFlow<Long> = _lastLocalBackupTimestamp.asStateFlow()

    private val _lastLocalBackupLocation = MutableStateFlow(
        prefs.getString(KEY_LAST_LOCAL_BACKUP_LOCATION, "") ?: ""
    )
    val lastLocalBackupLocation: StateFlow<String> = _lastLocalBackupLocation.asStateFlow()

    private val _lastLocalBackupSummary = MutableStateFlow(
        prefs.getString(KEY_LAST_LOCAL_BACKUP_SUMMARY, "") ?: ""
    )
    val lastLocalBackupSummary: StateFlow<String> = _lastLocalBackupSummary.asStateFlow()

    fun setLastLocalBackup(timestamp: Long, location: String, summary: String) {
        val cleanLocation = location.trim()
        val cleanSummary = summary.trim()
        prefs.edit()
            .putLong(KEY_LAST_LOCAL_BACKUP_TIME, timestamp)
            .putString(KEY_LAST_LOCAL_BACKUP_LOCATION, cleanLocation)
            .putString(KEY_LAST_LOCAL_BACKUP_SUMMARY, cleanSummary)
            .apply()
        _lastLocalBackupTimestamp.value = timestamp
        _lastLocalBackupLocation.value = cleanLocation
        _lastLocalBackupSummary.value = cleanSummary
    }

    var localWorkspaceOwnerUid: String
        get() = prefs.getString(KEY_LOCAL_WORKSPACE_OWNER_UID, "") ?: ""
        set(value) {
            prefs.edit().putString(KEY_LOCAL_WORKSPACE_OWNER_UID, value).apply()
        }

    var lastAuthenticatedUid: String
        get() = prefs.getString(KEY_LAST_AUTHENTICATED_UID, "") ?: ""
        set(value) {
            prefs.edit().putString(KEY_LAST_AUTHENTICATED_UID, value).apply()
        }

    fun clearCloudBackupMetadata() {
        prefs.edit()
            .putLong(KEY_LAST_BACKUP_TIME, 0L)
            .putString(KEY_LAST_BACKUP_STATUS, "Sin copias previas")
            .apply()
        _lastBackupTimestamp.value = 0L
        _lastBackupStatus.value = "Sin copias previas"
    }

    fun resetWorkspaceAfterAccountDeletion(deletedUid: String) {
        val currentOwner = localWorkspaceOwnerUid
        val shouldResetWorkspaceIdentity = currentOwner.isBlank() || currentOwner == deletedUid
        val editor = prefs.edit()
            .putLong(KEY_LAST_BACKUP_TIME, 0L)
            .putString(KEY_LAST_BACKUP_STATUS, "Sin copias previas")
        if (lastAuthenticatedUid == deletedUid) {
            editor.putString(KEY_LAST_AUTHENTICATED_UID, "")
        }
        if (shouldResetWorkspaceIdentity) {
            editor.putString(KEY_LOCAL_WORKSPACE_OWNER_UID, "")
            editor.putString(KEY_GYM_NAME, "Nova Cobro")
            _gymName.value = "Nova Cobro"
        }
        editor.apply()
        _lastBackupTimestamp.value = 0L
        _lastBackupStatus.value = "Sin copias previas"
    }

    companion object {
        private const val KEY_GYM_NAME = "gym_business_name"
        private const val KEY_IS_DARK_MODE = "is_dark_mode"
        private const val KEY_DEFAULT_MONTHLY = "default_monthly_fee"
        private const val KEY_DEFAULT_BIWEEKLY = "default_biweekly_fee"
        private const val KEY_HAS_CLEANED_DEMO = "has_cleaned_demo_data_v2"
        private const val KEY_LAST_BACKUP_TIME = "last_cloud_backup_time"
        private const val KEY_LAST_BACKUP_STATUS = "last_cloud_backup_status"
        private const val KEY_LAST_LOCAL_BACKUP_TIME = "last_local_backup_time"
        private const val KEY_LAST_LOCAL_BACKUP_LOCATION = "last_local_backup_location"
        private const val KEY_LAST_LOCAL_BACKUP_SUMMARY = "last_local_backup_summary"
        private const val KEY_LOCAL_WORKSPACE_OWNER_UID = "local_workspace_owner_uid"
        private const val KEY_LAST_AUTHENTICATED_UID = "last_authenticated_uid"
    }
}
