package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.studyDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "study_mission_prefs"
)

class PreferencesRepository(private val context: Context) {
    private val themeModeKey = stringPreferencesKey("theme_mode")
    private val breakIntervalMinutesKey = intPreferencesKey("break_interval_minutes")
    private val notificationsEnabledKey = booleanPreferencesKey("notifications_enabled")
    private val lastAutoSyncEpochKey = longPreferencesKey("last_auto_sync_epoch_ms")
    private val lastAutoSyncDateKey = stringPreferencesKey("last_auto_sync_date_key")
    private val subEnabledKey = booleanPreferencesKey("admin_sub_enabled")
    private val subLaunchLabelKey = stringPreferencesKey("admin_sub_launch_label")
    private val subMonthlyKey = longPreferencesKey("admin_sub_monthly_inr")
    private val subQuarterlyKey = longPreferencesKey("admin_sub_quarterly_inr")
    private val subYearlyKey = longPreferencesKey("admin_sub_yearly_inr")
    private val subTrialDaysKey = longPreferencesKey("admin_sub_trial_days")
    private val subPassCodeKey = stringPreferencesKey("admin_sub_pass_code")
    private val subEwsFreeKey = booleanPreferencesKey("admin_sub_ews_free")
    private val subProModulesKey = stringPreferencesKey("admin_sub_pro_modules")
    private val subBannerKey = stringPreferencesKey("admin_sub_banner")

    val themeModeFlow: Flow<String> = context.studyDataStore.data.map { prefs ->
        prefs[themeModeKey] ?: "light"
    }

    val breakIntervalMinutesFlow: Flow<Int> = context.studyDataStore.data.map { prefs ->
        prefs[breakIntervalMinutesKey] ?: 50
    }

    val notificationsEnabledFlow: Flow<Boolean> = context.studyDataStore.data.map { prefs ->
        prefs[notificationsEnabledKey] ?: true
    }

    val lastAutoSyncEpochFlow: Flow<Long> = context.studyDataStore.data.map { prefs ->
        prefs[lastAutoSyncEpochKey] ?: 0L
    }

    val lastAutoSyncDateFlow: Flow<String> = context.studyDataStore.data.map { prefs ->
        prefs[lastAutoSyncDateKey] ?: ""
    }

    val adminSubscriptionConfigFlow: Flow<AdminSubscriptionConfig> = context.studyDataStore.data.map { prefs ->
        val rawModules = prefs[subProModulesKey]
        val parsedModules = if (rawModules.isNullOrBlank()) {
            AdminSubscriptionConfig().proModules
        } else {
            rawModules.split("|").map { it.trim() }.filter { it.isNotEmpty() }
        }
        AdminSubscriptionConfig(
            subscriptionEnabled = prefs[subEnabledKey] ?: false,
            plannedLaunchLabel = prefs[subLaunchLabelKey] ?: "वर्तमान में 100% निःशुल्क • भविष्य योजना: 2 महीने बाद",
            monthlyPriceInr = prefs[subMonthlyKey] ?: 99L,
            quarterlyPriceInr = prefs[subQuarterlyKey] ?: 249L,
            yearlyPriceInr = prefs[subYearlyKey] ?: 799L,
            freeTrialDays = prefs[subTrialDaysKey] ?: 7L,
            scholarshipPassCode = prefs[subPassCodeKey] ?: "MISSION16FREE",
            ewsScholarshipAlwaysFree = prefs[subEwsFreeKey] ?: true,
            proModules = parsedModules,
            announcementBanner = prefs[subBannerKey] ?: ""
        )
    }

    suspend fun setThemeMode(mode: String) {
        context.studyDataStore.edit { it[themeModeKey] = mode }
    }

    suspend fun setBreakIntervalMinutes(minutes: Int) {
        context.studyDataStore.edit { it[breakIntervalMinutesKey] = minutes.coerceIn(15, 120) }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.studyDataStore.edit { it[notificationsEnabledKey] = enabled }
    }

    suspend fun recordDailyAutoSync(epochMs: Long, dateKey: String) {
        context.studyDataStore.edit {
            it[lastAutoSyncEpochKey] = epochMs
            it[lastAutoSyncDateKey] = dateKey
        }
    }

    suspend fun saveAdminSubscriptionConfig(config: AdminSubscriptionConfig) {
        context.studyDataStore.edit {
            it[subEnabledKey] = config.subscriptionEnabled
            it[subLaunchLabelKey] = config.plannedLaunchLabel.take(140)
            it[subMonthlyKey] = config.monthlyPriceInr.coerceIn(0L, 9999L)
            it[subQuarterlyKey] = config.quarterlyPriceInr.coerceIn(0L, 29999L)
            it[subYearlyKey] = config.yearlyPriceInr.coerceIn(0L, 99999L)
            it[subTrialDaysKey] = config.freeTrialDays.coerceIn(0L, 90L)
            it[subPassCodeKey] = config.scholarshipPassCode.take(40)
            it[subEwsFreeKey] = config.ewsScholarshipAlwaysFree
            it[subProModulesKey] = config.proModules.joinToString("|")
            it[subBannerKey] = config.announcementBanner.take(300)
        }
    }
}
