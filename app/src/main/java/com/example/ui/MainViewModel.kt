package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.SoundEngine
import com.example.audio.SoundKeyType
import com.example.data.local.AppDatabase
import com.example.data.local.CalculatorRepository
import com.example.data.local.HistoryEntity
import com.example.data.local.PreferencesRepository
import com.example.data.local.UserPreferences
import com.example.data.service.CurrencyService
import com.example.data.service.CurrencySnapshot
import com.example.data.service.PaymentState
import com.example.data.service.PaymentVerificationService
import com.example.domain.AngleUnit
import com.example.domain.AppThemeMode
import com.example.domain.BillingPlan
import com.example.domain.CalculatorEngine
import com.example.domain.EvalResult
import com.example.domain.SoundPack
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CalculatorUiState(
  val expression: String = "",
  val lastEquation: String = "",
  val livePreview: String? = null,
  val errorMessage: String? = null,
  val isScientificMode: Boolean = false,
  val justEvaluated: Boolean = false,
  val proGateMessage: String? = null,
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

  private val database = AppDatabase.getInstance(application)
  private val preferencesRepo = PreferencesRepository(application)
  private val repository = CalculatorRepository(database.historyDao(), preferencesRepo)
  private val soundEngine = SoundEngine(application)
  private val paymentService = PaymentVerificationService()
  private val currencyService = CurrencyService()

  val preferences: StateFlow<UserPreferences> =
    repository.preferencesFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = UserPreferences(),
    )

  val history: StateFlow<List<HistoryEntity>> =
    repository.historyFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = emptyList(),
    )

  private val _calcState = MutableStateFlow(CalculatorUiState())
  val calcState: StateFlow<CalculatorUiState> = _calcState.asStateFlow()

  private val _paymentState = MutableStateFlow<PaymentState>(PaymentState.Idle)
  val paymentState: StateFlow<PaymentState> = _paymentState.asStateFlow()

  private val _currencySnapshot =
    MutableStateFlow(
      CurrencySnapshot(
        currencies = currencyService.fallbackCurrencies,
        isLive = false,
        updatedLabel = "Offline reference rates",
      )
    )
  val currencySnapshot: StateFlow<CurrencySnapshot> = _currencySnapshot.asStateFlow()

  private val _isRefreshingRates = MutableStateFlow(false)
  val isRefreshingRates: StateFlow<Boolean> = _isRefreshingRates.asStateFlow()

  init {
    refreshCurrencyRates()
  }

  fun playFeedback(keyType: SoundKeyType) {
    val prefs = preferences.value
    soundEngine.playKey(
      pack = prefs.soundPack,
      keyType = keyType,
      soundEnabled = prefs.soundEnabled,
      hapticEnabled = prefs.hapticEnabled,
    )
  }

  fun toggleScientificMode(enabled: Boolean) {
    playFeedback(SoundKeyType.FUNCTION)
    _calcState.update { it.copy(isScientificMode = enabled) }
  }

  fun toggleAngleUnit() {
    playFeedback(SoundKeyType.FUNCTION)
    val next = if (preferences.value.angleUnit == AngleUnit.DEG) AngleUnit.RAD else AngleUnit.DEG
    viewModelScope.launch {
      repository.setAngleUnit(next)
      recomputePreview(_calcState.value.expression, next)
    }
  }

  fun onDigit(digit: String) {
    playFeedback(SoundKeyType.NUMBER)
    _calcState.update { state ->
      val base = if (state.justEvaluated || state.errorMessage != null) "" else state.expression
      val next =
        if (digit == ".") {
          val currentToken = base.takeLastWhile { it.isDigit() || it == '.' }
          if (currentToken.contains('.')) base
          else if (currentToken.isEmpty()) "${base}0." else "${base}."
        } else {
          if (base == "0") digit else "$base$digit"
        }
      updateWithExpression(state.copy(justEvaluated = false, errorMessage = null), next)
    }
  }

  fun onOperator(op: String) {
    playFeedback(SoundKeyType.OPERATOR)
    _calcState.update { state ->
      val base =
        if (state.errorMessage != null) ""
        else state.expression
      if (base.isEmpty() && op != "-") return@update state
      val operators = setOf('+', '-', '×', '÷', '^')
      val next =
        if (base.isNotEmpty() && base.last() in operators) {
          base.dropLast(1) + op
        } else {
          "$base$op"
        }
      updateWithExpression(state.copy(justEvaluated = false, errorMessage = null), next)
    }
  }

  fun onSmartBracket() {
    playFeedback(SoundKeyType.OPERATOR)
    _calcState.update { state ->
      val base = if (state.justEvaluated || state.errorMessage != null) "" else state.expression
      val openCount = base.count { it == '(' }
      val closeCount = base.count { it == ')' }
      val lastChar = base.lastOrNull()
      val bracket =
        if (
          openCount > closeCount &&
            lastChar != null &&
            (lastChar.isDigit() || lastChar == ')' || lastChar == 'π' || lastChar == 'e' ||
              lastChar == '%' || lastChar == '!')
        ) {
          ")"
        } else {
          "("
        }
      updateWithExpression(state.copy(justEvaluated = false, errorMessage = null), "$base$bracket")
    }
  }

  fun onPercent() {
    playFeedback(SoundKeyType.OPERATOR)
    _calcState.update { state ->
      val base = if (state.errorMessage != null) "" else state.expression
      val last = base.lastOrNull()
      if (last == null || (!last.isDigit() && last != ')' && last != 'π' && last != 'e')) {
        return@update state
      }
      updateWithExpression(state.copy(justEvaluated = false, errorMessage = null), "$base%")
    }
  }

  fun onScientificAction(action: String, isPremiumFeature: Boolean = false) {
    if (isPremiumFeature && !preferences.value.isPremium) {
      playFeedback(SoundKeyType.CLEAR)
      _calcState.update {
        it.copy(
          proGateMessage =
            "\"$action\" is an Advanced Scientific function included in Anju Bajaranji Cal Pro."
        )
      }
      return
    }
    playFeedback(SoundKeyType.FUNCTION)
    _calcState.update { state ->
      val base = if (state.errorMessage != null) "" else state.expression
      val next =
        when (action) {
          "sin", "cos", "tan", "log", "ln" -> {
            if (state.justEvaluated && base.isNotEmpty()) "$action($base)"
            else "$base$action("
          }
          "√" -> {
            if (state.justEvaluated && base.isNotEmpty()) "√($base)"
            else "${base}√("
          }
          "x²" -> {
            if (base.isEmpty()) base else "$base^2"
          }
          "xʸ" -> {
            if (base.isEmpty()) base else "$base^"
          }
          "π" -> {
            if (state.justEvaluated) "π" else "${base}π"
          }
          "e" -> {
            if (state.justEvaluated) "e" else "${base}e"
          }
          "n!" -> {
            val last = base.lastOrNull()
            if (last != null && (last.isDigit() || last == ')')) "$base!" else base
          }
          "1/x" -> {
            if (base.isEmpty()) "1÷" else "1÷($base)"
          }
          else -> base
        }
      updateWithExpression(state.copy(justEvaluated = false, errorMessage = null), next)
    }
  }

  fun dismissProGate() {
    _calcState.update { it.copy(proGateMessage = null) }
  }

  fun onBackspace() {
    playFeedback(SoundKeyType.CLEAR)
    _calcState.update { state ->
      if (state.errorMessage != null) {
        return@update CalculatorUiState(isScientificMode = state.isScientificMode)
      }
      val expr = state.expression
      if (expr.isEmpty()) return@update state
      val funcs = listOf("sin(", "cos(", "tan(", "log(", "ln(", "√(")
      val matchedFunc = funcs.firstOrNull { expr.endsWith(it) }
      val next = if (matchedFunc != null) expr.dropLast(matchedFunc.length) else expr.dropLast(1)
      updateWithExpression(state.copy(justEvaluated = false), next)
    }
  }

  fun onClear() {
    playFeedback(SoundKeyType.CLEAR)
    _calcState.update { state ->
      CalculatorUiState(isScientificMode = state.isScientificMode)
    }
  }

  fun onEquals() {
    val expr = _calcState.value.expression.trim()
    if (expr.isEmpty()) return
    playFeedback(SoundKeyType.EQUALS)

    val angleUnit = preferences.value.angleUnit
    when (val eval = CalculatorEngine.evaluate(expr, angleUnit)) {
      is EvalResult.Success -> {
        val mode = if (_calcState.value.isScientificMode) "SCIENTIFIC" else "BASIC"
        _calcState.update {
          it.copy(
            expression = eval.formatted,
            lastEquation = expr,
            livePreview = null,
            errorMessage = null,
            justEvaluated = true,
          )
        }
        viewModelScope.launch { repository.saveCalculation(expr, eval.formatted, mode) }
      }
      is EvalResult.Error -> {
        _calcState.update { it.copy(errorMessage = eval.message, livePreview = null) }
      }
    }
  }

  fun reuseHistoryEntry(entry: HistoryEntity, useResultOnly: Boolean) {
    playFeedback(SoundKeyType.NUMBER)
    val value = if (useResultOnly) entry.result else entry.expression
    _calcState.update { state ->
      updateWithExpression(
        state.copy(
          lastEquation = if (useResultOnly) entry.expression else "",
          errorMessage = null,
          justEvaluated = useResultOnly,
          isScientificMode = entry.mode == "SCIENTIFIC" || state.isScientificMode,
        ),
        value,
      )
    }
  }

  fun deleteHistoryItem(id: Long) {
    playFeedback(SoundKeyType.CLEAR)
    viewModelScope.launch { repository.deleteHistoryItem(id) }
  }

  fun clearAllHistory() {
    playFeedback(SoundKeyType.CLEAR)
    viewModelScope.launch { repository.clearHistory() }
  }

  fun setSoundEnabled(enabled: Boolean) {
    viewModelScope.launch {
      repository.setSoundEnabled(enabled)
      if (enabled) {
        soundEngine.previewPack(preferences.value.soundPack)
      }
    }
  }

  fun setHapticEnabled(enabled: Boolean) {
    viewModelScope.launch { repository.setHapticEnabled(enabled) }
    if (enabled) playFeedback(SoundKeyType.OPERATOR)
  }

  fun selectSoundPack(pack: SoundPack, onRequiresPro: () -> Unit) {
    if (pack.isPremiumOnly && !preferences.value.isPremium) {
      playFeedback(SoundKeyType.CLEAR)
      onRequiresPro()
      return
    }
    viewModelScope.launch {
      repository.setSoundPack(pack)
      if (preferences.value.soundEnabled) {
        soundEngine.previewPack(pack)
      }
    }
  }

  fun selectThemeMode(mode: AppThemeMode, onRequiresPro: () -> Unit) {
    if (mode.isPremiumOnly && !preferences.value.isPremium) {
      playFeedback(SoundKeyType.CLEAR)
      onRequiresPro()
      return
    }
    playFeedback(SoundKeyType.FUNCTION)
    viewModelScope.launch { repository.setThemeMode(mode) }
  }

  fun setDeveloperTestMode(enabled: Boolean) {
    playFeedback(SoundKeyType.OPERATOR)
    viewModelScope.launch { repository.setDeveloperTestMode(enabled) }
  }

  fun startRazorpayCheckout(plan: BillingPlan) {
    playFeedback(SoundKeyType.OPERATOR)
    val isTestMode = preferences.value.developerTestMode
    viewModelScope.launch {
      _paymentState.value = PaymentState.CreatingOrder(plan)
      _paymentState.value = paymentService.createOrder(plan, isTestMode)
    }
  }

  fun completeRazorpayCheckoutAndVerify(
    plan: BillingPlan,
    orderId: String,
    isTestMode: Boolean,
    simulateTamperedSignature: Boolean,
  ) {
    playFeedback(SoundKeyType.EQUALS)
    viewModelScope.launch {
      _paymentState.value =
        PaymentState.VerifyingOnServer(plan = plan, orderId = orderId, paymentId = "pending...")
      val (verifying, finalState) =
        paymentService.submitCheckoutAndVerifyOnServer(
          plan = plan,
          orderId = orderId,
          isTestMode = isTestMode,
          simulateTamperedSignature = simulateTamperedSignature,
        )
      _paymentState.value = verifying
      _paymentState.value = finalState
      if (finalState is PaymentState.Verified) {
        repository.unlockPremiumAfterVerification(finalState.plan, finalState.receiptId)
      }
    }
  }

  fun dismissPaymentSheet() {
    _paymentState.value = PaymentState.Idle
  }

  fun resetSubscriptionForDev() {
    playFeedback(SoundKeyType.CLEAR)
    viewModelScope.launch {
      repository.resetSubscription()
      _paymentState.value = PaymentState.Idle
    }
  }

  fun refreshCurrencyRates() {
    if (_isRefreshingRates.value) return
    viewModelScope.launch {
      _isRefreshingRates.value = true
      _currencySnapshot.value = currencyService.fetchLatestRates()
      _isRefreshingRates.value = false
    }
  }

  private fun updateWithExpression(state: CalculatorUiState, nextExpr: String): CalculatorUiState {
    val preview = CalculatorEngine.evaluatePreview(nextExpr, preferences.value.angleUnit)
    return state.copy(expression = nextExpr, livePreview = preview)
  }

  private fun recomputePreview(expression: String, angleUnit: AngleUnit) {
    val preview = CalculatorEngine.evaluatePreview(expression, angleUnit)
    _calcState.update { it.copy(livePreview = preview) }
  }
}
