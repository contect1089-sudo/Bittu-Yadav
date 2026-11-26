package com.example.data.local

import com.example.domain.AngleUnit
import com.example.domain.AppThemeMode
import com.example.domain.BillingPlan
import com.example.domain.SoundPack
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class CalculatorRepository(
  private val historyDao: HistoryDao,
  private val preferencesRepository: PreferencesRepository,
) {
  companion object {
    const val FREE_HISTORY_LIMIT = 15
  }

  val historyFlow: Flow<List<HistoryEntity>> = historyDao.getAllHistory()
  val preferencesFlow: Flow<UserPreferences> = preferencesRepository.preferencesFlow

  suspend fun saveCalculation(expression: String, result: String, mode: String) {
    historyDao.insert(HistoryEntity(expression = expression, result = result, mode = mode))
    val prefs = preferencesRepository.preferencesFlow.first()
    if (!prefs.isPremium) {
      historyDao.trimToLimit(FREE_HISTORY_LIMIT)
    }
  }

  suspend fun deleteHistoryItem(id: Long) = historyDao.deleteById(id)

  suspend fun clearHistory() = historyDao.clearAll()

  suspend fun setSoundEnabled(enabled: Boolean) = preferencesRepository.setSoundEnabled(enabled)

  suspend fun setHapticEnabled(enabled: Boolean) = preferencesRepository.setHapticEnabled(enabled)

  suspend fun setSoundPack(pack: SoundPack) = preferencesRepository.setSoundPack(pack)

  suspend fun setThemeMode(mode: AppThemeMode) = preferencesRepository.setThemeMode(mode)

  suspend fun setAngleUnit(unit: AngleUnit) = preferencesRepository.setAngleUnit(unit)

  suspend fun setDeveloperTestMode(enabled: Boolean) =
    preferencesRepository.setDeveloperTestMode(enabled)

  suspend fun unlockPremiumAfterVerification(plan: BillingPlan, receiptId: String) =
    preferencesRepository.setPremiumVerified(plan, receiptId)

  suspend fun resetSubscription() = preferencesRepository.resetSubscription()
}
