package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.AngleUnit
import com.example.domain.AppThemeMode
import com.example.domain.BillingPlan
import com.example.domain.SoundPack
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "anju_calc_prefs")

data class UserPreferences(
  val soundEnabled: Boolean = true,
  val hapticEnabled: Boolean = true,
  val soundPack: SoundPack = SoundPack.CLASSIC,
  val themeMode: AppThemeMode = AppThemeMode.DARK_NEON,
  val angleUnit: AngleUnit = AngleUnit.DEG,
  val isPremium: Boolean = false,
  val activePlan: BillingPlan? = null,
  val verifiedReceiptId: String? = null,
  val developerTestMode: Boolean = false,
)

class PreferencesRepository(private val context: Context) {

  private object Keys {
    val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
    val HAPTIC_ENABLED = booleanPreferencesKey("haptic_enabled")
    val SOUND_PACK = stringPreferencesKey("sound_pack")
    val THEME_MODE = stringPreferencesKey("theme_mode")
    val ANGLE_UNIT = stringPreferencesKey("angle_unit")
    val IS_PREMIUM = booleanPreferencesKey("is_premium")
    val ACTIVE_PLAN = stringPreferencesKey("active_plan")
    val VERIFIED_RECEIPT_ID = stringPreferencesKey("verified_receipt_id")
    val DEVELOPER_TEST_MODE = booleanPreferencesKey("developer_test_mode")
  }

  val preferencesFlow: Flow<UserPreferences> =
    context.dataStore.data.map { prefs ->
      val isPremium = prefs[Keys.IS_PREMIUM] ?: false
      val rawTheme =
        runCatching { AppThemeMode.valueOf(prefs[Keys.THEME_MODE] ?: "") }
          .getOrDefault(AppThemeMode.DARK_NEON)
      val effectiveTheme =
        if (rawTheme.isPremiumOnly && !isPremium) AppThemeMode.DARK_NEON else rawTheme

      val rawSound =
        runCatching { SoundPack.valueOf(prefs[Keys.SOUND_PACK] ?: "") }
          .getOrDefault(SoundPack.CLASSIC)
      val effectiveSound =
        if (rawSound.isPremiumOnly && !isPremium) SoundPack.CLASSIC else rawSound

      UserPreferences(
        soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
        hapticEnabled = prefs[Keys.HAPTIC_ENABLED] ?: true,
        soundPack = effectiveSound,
        themeMode = effectiveTheme,
        angleUnit =
          runCatching { AngleUnit.valueOf(prefs[Keys.ANGLE_UNIT] ?: "") }
            .getOrDefault(AngleUnit.DEG),
        isPremium = isPremium,
        activePlan = prefs[Keys.ACTIVE_PLAN]?.let { runCatching { BillingPlan.valueOf(it) }.getOrNull() },
        verifiedReceiptId = prefs[Keys.VERIFIED_RECEIPT_ID],
        developerTestMode = prefs[Keys.DEVELOPER_TEST_MODE] ?: false,
      )
    }

  suspend fun setSoundEnabled(enabled: Boolean) {
    context.dataStore.edit { it[Keys.SOUND_ENABLED] = enabled }
  }

  suspend fun setHapticEnabled(enabled: Boolean) {
    context.dataStore.edit { it[Keys.HAPTIC_ENABLED] = enabled }
  }

  suspend fun setSoundPack(pack: SoundPack) {
    context.dataStore.edit { it[Keys.SOUND_PACK] = pack.name }
  }

  suspend fun setThemeMode(mode: AppThemeMode) {
    context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
  }

  suspend fun setAngleUnit(unit: AngleUnit) {
    context.dataStore.edit { it[Keys.ANGLE_UNIT] = unit.name }
  }

  suspend fun setDeveloperTestMode(enabled: Boolean) {
    context.dataStore.edit { it[Keys.DEVELOPER_TEST_MODE] = enabled }
  }

  suspend fun setPremiumVerified(plan: BillingPlan, receiptId: String) {
    context.dataStore.edit {
      it[Keys.IS_PREMIUM] = true
      it[Keys.ACTIVE_PLAN] = plan.name
      it[Keys.VERIFIED_RECEIPT_ID] = receiptId
    }
  }

  suspend fun resetSubscription() {
    context.dataStore.edit {
      it[Keys.IS_PREMIUM] = false
      it.remove(Keys.ACTIVE_PLAN)
      it.remove(Keys.VERIFIED_RECEIPT_ID)
    }
  }
}
