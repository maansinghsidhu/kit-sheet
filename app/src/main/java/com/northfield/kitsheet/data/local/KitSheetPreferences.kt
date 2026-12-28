package com.northfield.kitsheet.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.northfield.kitsheet.BuildConfig
import com.northfield.kitsheet.domain.DayRateInput
import com.northfield.kitsheet.domain.DayRateTier
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

private val Context.kitSheetDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "kitsheet_preferences",
)

data class KitSheetUserPrefs(
    val isWrapCheckMode: Boolean = false,
    val useDynamicColor: Boolean = false,
    val debugProPreviewEnabled: Boolean = false,
    val playBillingProActive: Boolean = false,
    val activeCallSheetId: String = "callsheet-active-01",
    val dayRateInput: DayRateInput = DayRateInput(),
    val widgetShootTitle: String = "Northfield Commercial",
    val widgetVerifiedCount: Int = 0,
    val widgetTotalCount: Int = 0,
    val widgetDayTotalUsd: Double = 0.0,
) {
    val isPro: Boolean
        get() = playBillingProActive || (BuildConfig.DEBUG && debugProPreviewEnabled)
}

class KitSheetPreferences(private val context: Context) {

    private object Keys {
        val WRAP_CHECK_MODE = booleanPreferencesKey("wrap_check_mode")
        val USE_DYNAMIC_COLOR = booleanPreferencesKey("use_dynamic_color")
        val DEBUG_PRO_PREVIEW = booleanPreferencesKey("debug_pro_preview")
        val PLAY_BILLING_PRO = booleanPreferencesKey("play_billing_pro")
        val ACTIVE_CALL_SHEET_ID = stringPreferencesKey("active_call_sheet_id")
        val RATE_TIER = stringPreferencesKey("rate_tier")
        val BASE_DAY_RATE = doublePreferencesKey("base_day_rate")
        val HOURS_WORKED = doublePreferencesKey("hours_worked")
        val MEAL_PENALTY_COUNT = intPreferencesKey("meal_penalty_count")
        val MEAL_PENALTY_RATE = doublePreferencesKey("meal_penalty_rate")
        val KIT_FEE_PERCENT = doublePreferencesKey("kit_fee_percent")
        val HAS_FLAT_KIT_FEE = booleanPreferencesKey("has_flat_kit_fee")
        val FLAT_KIT_FEE = doublePreferencesKey("flat_kit_fee")
        val WIDGET_SHOOT_TITLE = stringPreferencesKey("widget_shoot_title")
        val WIDGET_VERIFIED_COUNT = intPreferencesKey("widget_verified_count")
        val WIDGET_TOTAL_COUNT = intPreferencesKey("widget_total_count")
        val WIDGET_DAY_TOTAL = doublePreferencesKey("widget_day_total")
    }

    val prefsFlow: Flow<KitSheetUserPrefs> = context.kitSheetDataStore.data
        .map { prefs -> mapPrefs(prefs) }
        .flowOn(Dispatchers.IO)

    suspend fun getSnapshot(): KitSheetUserPrefs = withContext(Dispatchers.IO) {
        mapPrefs(context.kitSheetDataStore.data.first())
    }

    suspend fun setWrapCheckMode(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            context.kitSheetDataStore.edit { it[Keys.WRAP_CHECK_MODE] = enabled }
        }
    }

    suspend fun toggleWrapCheckMode(): Boolean = withContext(Dispatchers.IO) {
        var newState = false
        context.kitSheetDataStore.edit { prefs ->
            newState = !(prefs[Keys.WRAP_CHECK_MODE] ?: false)
            prefs[Keys.WRAP_CHECK_MODE] = newState
        }
        newState
    }

    suspend fun setDynamicColor(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            context.kitSheetDataStore.edit { it[Keys.USE_DYNAMIC_COLOR] = enabled }
        }
    }

    suspend fun setDebugProPreview(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            context.kitSheetDataStore.edit { it[Keys.DEBUG_PRO_PREVIEW] = enabled }
        }
    }

    suspend fun setPlayBillingPro(active: Boolean) {
        withContext(Dispatchers.IO) {
            context.kitSheetDataStore.edit { it[Keys.PLAY_BILLING_PRO] = active }
        }
    }

    suspend fun setActiveCallSheetId(id: String) {
        withContext(Dispatchers.IO) {
            context.kitSheetDataStore.edit { it[Keys.ACTIVE_CALL_SHEET_ID] = id }
        }
    }

    suspend fun saveDayRateInput(input: DayRateInput) {
        withContext(Dispatchers.IO) {
            context.kitSheetDataStore.edit { prefs ->
                prefs[Keys.RATE_TIER] = input.tier.name
                prefs[Keys.BASE_DAY_RATE] = input.baseDayRateUsd
                prefs[Keys.HOURS_WORKED] = input.hoursWorked
                prefs[Keys.MEAL_PENALTY_COUNT] = input.mealPenaltyCount
                prefs[Keys.MEAL_PENALTY_RATE] = input.mealPenaltyRateUsd
                prefs[Keys.KIT_FEE_PERCENT] = input.kitFeePercentOfOwnedValue
                prefs[Keys.HAS_FLAT_KIT_FEE] = input.flatKitFeeOverrideUsd != null
                prefs[Keys.FLAT_KIT_FEE] = input.flatKitFeeOverrideUsd ?: 0.0
            }
        }
    }

    suspend fun updateWidgetSnapshot(
        shootTitle: String,
        verifiedCount: Int,
        totalCount: Int,
        dayTotalUsd: Double,
    ) {
        withContext(Dispatchers.IO) {
            context.kitSheetDataStore.edit { prefs ->
                prefs[Keys.WIDGET_SHOOT_TITLE] = shootTitle
                prefs[Keys.WIDGET_VERIFIED_COUNT] = verifiedCount
                prefs[Keys.WIDGET_TOTAL_COUNT] = totalCount
                prefs[Keys.WIDGET_DAY_TOTAL] = dayTotalUsd
            }
        }
    }

    private fun mapPrefs(prefs: Preferences): KitSheetUserPrefs = KitSheetUserPrefs(
        isWrapCheckMode = prefs[Keys.WRAP_CHECK_MODE] ?: false,
        useDynamicColor = prefs[Keys.USE_DYNAMIC_COLOR] ?: false,
        debugProPreviewEnabled = prefs[Keys.DEBUG_PRO_PREVIEW] ?: false,
        playBillingProActive = prefs[Keys.PLAY_BILLING_PRO] ?: false,
        activeCallSheetId = prefs[Keys.ACTIVE_CALL_SHEET_ID] ?: "callsheet-active-01",
        dayRateInput = mapDayRateInput(prefs),
        widgetShootTitle = prefs[Keys.WIDGET_SHOOT_TITLE] ?: "Northfield Commercial",
        widgetVerifiedCount = prefs[Keys.WIDGET_VERIFIED_COUNT] ?: 0,
        widgetTotalCount = prefs[Keys.WIDGET_TOTAL_COUNT] ?: 0,
        widgetDayTotalUsd = prefs[Keys.WIDGET_DAY_TOTAL] ?: 0.0,
    )

    private fun mapDayRateInput(prefs: Preferences): DayRateInput {
        val tierName = prefs[Keys.RATE_TIER] ?: DayRateTier.UNION_10HR.name
        val tier = DayRateTier.entries.firstOrNull { it.name == tierName } ?: DayRateTier.UNION_10HR
        val flatKit = if (prefs[Keys.HAS_FLAT_KIT_FEE] == true) prefs[Keys.FLAT_KIT_FEE] ?: 0.0 else null
        return DayRateInput(
            tier = tier,
            baseDayRateUsd = prefs[Keys.BASE_DAY_RATE] ?: 750.0,
            hoursWorked = prefs[Keys.HOURS_WORKED] ?: 10.0,
            mealPenaltyCount = prefs[Keys.MEAL_PENALTY_COUNT] ?: 0,
            mealPenaltyRateUsd = prefs[Keys.MEAL_PENALTY_RATE] ?: 45.0,
            kitFeePercentOfOwnedValue = prefs[Keys.KIT_FEE_PERCENT] ?: 2.5,
            flatKitFeeOverrideUsd = flatKit,
        )
    }
}
