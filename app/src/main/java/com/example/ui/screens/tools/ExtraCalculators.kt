package com.example.ui.screens.tools

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.service.CurrencySnapshot
import com.example.domain.CalculatorEngine
import com.example.ui.components.GlassCard
import com.example.ui.theme.AmberPro
import com.example.ui.theme.CoralError
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.NumericFontFamily
import com.example.ui.theme.LocalGlassPalette
import com.example.ui.theme.MintSuccess
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgeCalculatorCard(onInteraction: () -> Unit) {
  val glass = LocalGlassPalette.current
  val defaultBirth = remember {
    Calendar.getInstance().apply { set(1998, Calendar.AUGUST, 15, 0, 0, 0) }.timeInMillis
  }
  var birthMillis by rememberSaveable { mutableLongStateOf(defaultBirth) }
  var targetMillis by rememberSaveable { mutableLongStateOf(System.currentTimeMillis()) }
  var pickingBirth by remember { mutableStateOf(false) }
  var pickingTarget by remember { mutableStateOf(false) }

  val dateFormat = remember { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()) }

  val stats =
    remember(birthMillis, targetMillis) {
      calculateAgeBreakdown(birthMillis, targetMillis)
    }

  if (pickingBirth) {
    val state = rememberDatePickerState(initialSelectedDateMillis = birthMillis)
    DatePickerDialog(
      onDismissRequest = { pickingBirth = false },
      confirmButton = {
        TextButton(
          onClick = {
            state.selectedDateMillis?.let {
              birthMillis = it
              onInteraction()
            }
            pickingBirth = false
          }
        ) { Text("Select") }
      },
      dismissButton = { TextButton(onClick = { pickingBirth = false }) { Text("Cancel") } },
    ) {
      DatePicker(state = state)
    }
  }

  if (pickingTarget) {
    val state = rememberDatePickerState(initialSelectedDateMillis = targetMillis)
    DatePickerDialog(
      onDismissRequest = { pickingTarget = false },
      confirmButton = {
        TextButton(
          onClick = {
            state.selectedDateMillis?.let {
              targetMillis = it
              onInteraction()
            }
            pickingTarget = false
          }
        ) { Text("Select") }
      },
      dismissButton = { TextButton(onClick = { pickingTarget = false }) { Text("Cancel") } },
    ) {
      DatePicker(state = state)
    }
  }

  GlassCard(modifier = Modifier.fillMaxWidth(), elevated = true, accentBorder = true) {
    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
      Text("Age Calculator", style = MaterialTheme.typography.titleLarge, color = glass.textPrimary)

      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedButton(
          onClick = { pickingBirth = true },
          modifier = Modifier.weight(1f).testTag("age_pick_birth"),
        ) {
          Icon(Icons.Filled.CalendarToday, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(Modifier.width(6.dp))
          Column {
            Text("Date of Birth", style = MaterialTheme.typography.labelSmall)
            Text(dateFormat.format(Date(birthMillis)), style = MaterialTheme.typography.labelLarge)
          }
        }
        OutlinedButton(
          onClick = { pickingTarget = true },
          modifier = Modifier.weight(1f).testTag("age_pick_target"),
        ) {
          Icon(Icons.Filled.CalendarToday, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(Modifier.width(6.dp))
          Column {
            Text("Target Date", style = MaterialTheme.typography.labelSmall)
            Text(dateFormat.format(Date(targetMillis)), style = MaterialTheme.typography.labelLarge)
          }
        }
      }

      if (stats == null) {
        Text(
          "Birth date must be earlier than target date.",
          color = MaterialTheme.colorScheme.error,
          style = MaterialTheme.typography.bodyMedium,
        )
      } else {
        GlassCard(modifier = Modifier.fillMaxWidth()) {
          Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("EXACT AGE", style = MaterialTheme.typography.labelSmall, color = glass.accentPrimary)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
              MetricStat("${stats.years}", "Years", glass.accentPrimary)
              MetricStat("${stats.months}", "Months", glass.accentSecondary)
              MetricStat("${stats.days}", "Days", glass.textPrimary)
            }
          }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          GlassCard(modifier = Modifier.weight(1f)) {
            Column(modifier = Modifier.padding(12.dp)) {
              Text("Next Birthday", style = MaterialTheme.typography.labelSmall, color = glass.textSecondary)
              Text(
                "${stats.daysToNextBirthday} days",
                style = MaterialTheme.typography.titleMedium.copy(fontFamily = NumericFontFamily),
                color = glass.accentPrimary,
              )
            }
          }
          GlassCard(modifier = Modifier.weight(1f)) {
            Column(modifier = Modifier.padding(12.dp)) {
              Text("Total Days Lived", style = MaterialTheme.typography.labelSmall, color = glass.textSecondary)
              Text(
                "${stats.totalDays}",
                style = MaterialTheme.typography.titleMedium.copy(fontFamily = NumericFontFamily),
                color = glass.textPrimary,
              )
            }
          }
        }
      }
    }
  }
}

private data class AgeStats(
  val years: Int,
  val months: Int,
  val days: Int,
  val totalDays: Long,
  val daysToNextBirthday: Long,
)

private fun calculateAgeBreakdown(birthMs: Long, targetMs: Long): AgeStats? {
  if (birthMs > targetMs) return null
  val birth = Calendar.getInstance().apply { timeInMillis = birthMs }
  val target = Calendar.getInstance().apply { timeInMillis = targetMs }

  var years = target.get(Calendar.YEAR) - birth.get(Calendar.YEAR)
  var months = target.get(Calendar.MONTH) - birth.get(Calendar.MONTH)
  var days = target.get(Calendar.DAY_OF_MONTH) - birth.get(Calendar.DAY_OF_MONTH)

  if (days < 0) {
    months--
    val prevMonth = (target.clone() as Calendar).apply { add(Calendar.MONTH, -1) }
    days += prevMonth.getActualMaximum(Calendar.DAY_OF_MONTH)
  }
  if (months < 0) {
    years--
    months += 12
  }

  val totalDays = TimeUnit.MILLISECONDS.toDays(targetMs - birthMs).coerceAtLeast(0L)

  val nextBday =
    (birth.clone() as Calendar).apply {
      set(Calendar.YEAR, target.get(Calendar.YEAR))
      if (timeInMillis < targetMs) add(Calendar.YEAR, 1)
    }
  val daysToNext = TimeUnit.MILLISECONDS.toDays(nextBday.timeInMillis - targetMs).coerceAtLeast(0L)

  return AgeStats(years, months, days, totalDays, daysToNext)
}

@Composable
fun PercentageCalculatorCard() {
  val glass = LocalGlassPalette.current
  var mode by rememberSaveable { mutableIntStateOf(0) }
  var inputA by rememberSaveable { mutableStateOf("25") }
  var inputB by rememberSaveable { mutableStateOf("400") }

  val a = inputA.toDoubleOrNull()
  val b = inputB.toDoubleOrNull()

  val (labelA, labelB, answerText) =
    when (mode) {
      0 -> {
        val res = if (a != null && b != null) CalculatorEngine.formatNumber((a / 100.0) * b) else "—"
        Triple("Percentage (%)", "Of Value", "$inputA% of $inputB = $res")
      }
      1 -> {
        val res =
          if (a != null && b != null && b != 0.0) "${CalculatorEngine.formatNumber((a / b) * 100.0)}%"
          else "—"
        Triple("Part Value", "Total Value", "$inputA is $res of $inputB")
      }
      else -> {
        val res =
          if (a != null && b != null && a != 0.0) {
            val pct = ((b - a) / a) * 100.0
            val sign = if (pct >= 0) "+" else ""
            "$sign${CalculatorEngine.formatNumber(pct)}%"
          } else "—"
        Triple("From Value", "To Value", "Change: $res")
      }
    }

  GlassCard(modifier = Modifier.fillMaxWidth(), elevated = true, accentBorder = true) {
    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
      Text("Percentage Calculator", style = MaterialTheme.typography.titleLarge, color = glass.textPrimary)

      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf("X% of Y", "X / Y %", "% Change").forEachIndexed { idx, title ->
          FilterChip(
            selected = mode == idx,
            onClick = { mode = idx },
            label = { Text(title) },
            modifier = Modifier.testTag("pct_mode_$idx"),
          )
        }
      }

      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
          value = inputA,
          onValueChange = { inputA = it },
          label = { Text(labelA) },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
          singleLine = true,
          modifier = Modifier.weight(1f).testTag("pct_input_a"),
        )
        OutlinedTextField(
          value = inputB,
          onValueChange = { inputB = it },
          label = { Text(labelB) },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
          singleLine = true,
          modifier = Modifier.weight(1f).testTag("pct_input_b"),
        )
      }

      GlassCard(modifier = Modifier.fillMaxWidth()) {
        Text(
          text = answerText,
          style = MaterialTheme.typography.headlineMedium.copy(fontFamily = NumericFontFamily),
          color = glass.accentPrimary,
          modifier = Modifier.padding(16.dp).testTag("pct_result"),
        )
      }
    }
  }
}

@Composable
fun DiscountCalculatorCard() {
  val glass = LocalGlassPalette.current
  var originalPrice by rememberSaveable { mutableStateOf("2499") }
  var discountPct by rememberSaveable { mutableStateOf("20") }
  var taxPct by rememberSaveable { mutableStateOf("0") }

  val price = originalPrice.toDoubleOrNull() ?: 0.0
  val disc = (discountPct.toDoubleOrNull() ?: 0.0).coerceIn(0.0, 100.0)
  val tax = (taxPct.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0)

  val savings = price * (disc / 100.0)
  val afterDiscount = (price - savings).coerceAtLeast(0.0)
  val taxAmount = afterDiscount * (tax / 100.0)
  val finalPrice = afterDiscount + taxAmount

  GlassCard(modifier = Modifier.fillMaxWidth(), elevated = true, accentBorder = true) {
    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
      Text("Discount Calculator", style = MaterialTheme.typography.titleLarge, color = glass.textPrimary)

      OutlinedTextField(
        value = originalPrice,
        onValueChange = { originalPrice = it },
        label = { Text("Original Price") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        singleLine = true,
        modifier = Modifier.fillMaxWidth().testTag("discount_price_input"),
      )

      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
          value = discountPct,
          onValueChange = { discountPct = it },
          label = { Text("Discount (%)") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
          singleLine = true,
          modifier = Modifier.weight(1f).testTag("discount_pct_input"),
        )
        OutlinedTextField(
          value = taxPct,
          onValueChange = { taxPct = it },
          label = { Text("Tax / GST (%)") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
          singleLine = true,
          modifier = Modifier.weight(1f).testTag("discount_tax_input"),
        )
      }

      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf("10", "20", "25", "50").forEach { preset ->
          FilterChip(
            selected = discountPct == preset,
            onClick = { discountPct = preset },
            label = { Text("$preset%") },
          )
        }
      }

      GlassCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Final Payable", style = MaterialTheme.typography.labelLarge, color = glass.textSecondary)
            Text(
              CalculatorEngine.formatNumber(finalPrice),
              style = MaterialTheme.typography.headlineMedium.copy(fontFamily = NumericFontFamily),
              color = glass.accentPrimary,
              modifier = Modifier.testTag("discount_final_result"),
            )
          }
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("You Save", style = MaterialTheme.typography.bodyMedium, color = glass.textSecondary)
            Text(
              CalculatorEngine.formatNumber(savings),
              style = MaterialTheme.typography.titleMedium.copy(fontFamily = NumericFontFamily),
              color = MintSuccess,
            )
          }
          if (taxAmount > 0.0) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
              Text("Tax Included", style = MaterialTheme.typography.bodyMedium, color = glass.textSecondary)
              Text(
                CalculatorEngine.formatNumber(taxAmount),
                style = MaterialTheme.typography.bodyMedium.copy(fontFamily = NumericFontFamily),
                color = glass.textPrimary,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
fun BmiCalculatorCard(onInteraction: () -> Unit) {
  val glass = LocalGlassPalette.current
  var isMetric by rememberSaveable { mutableStateOf(true) }
  var heightCm by rememberSaveable { mutableFloatStateOf(170f) }
  var weightKg by rememberSaveable { mutableFloatStateOf(66f) }

  val bmi =
    remember(heightCm, weightKg) {
      val meters = (heightCm / 100f).coerceAtLeast(0.5f)
      weightKg / (meters * meters)
    }

  val (category, catColor) =
    when {
      bmi < 18.5f -> "Underweight" to ElectricBlue
      bmi < 25f -> "Healthy Weight" to MintSuccess
      bmi < 30f -> "Overweight" to AmberPro
      else -> "Obese" to CoralError
    }

  GlassCard(modifier = Modifier.fillMaxWidth(), elevated = true, accentBorder = true) {
    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text("BMI Calculator", style = MaterialTheme.typography.titleLarge, color = glass.textPrimary)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          FilterChip(selected = isMetric, onClick = { isMetric = true }, label = { Text("cm / kg") })
          FilterChip(selected = !isMetric, onClick = { isMetric = false }, label = { Text("in / lbs") })
        }
      }

      Column {
        val heightLabel =
          if (isMetric) "${heightCm.roundToInt()} cm"
          else "${(heightCm / 2.54f).roundToInt()} in"
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
          Text("Height", style = MaterialTheme.typography.labelLarge, color = glass.textSecondary)
          Text(heightLabel, style = MaterialTheme.typography.titleMedium, color = glass.accentPrimary)
        }
        Slider(
          value = heightCm,
          onValueChange = { heightCm = it },
          onValueChangeFinished = onInteraction,
          valueRange = 120f..220f,
          modifier = Modifier.testTag("bmi_height_slider"),
        )
      }

      Column {
        val weightLabel =
          if (isMetric) "${weightKg.roundToInt()} kg"
          else "${(weightKg * 2.20462f).roundToInt()} lbs"
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
          Text("Weight", style = MaterialTheme.typography.labelLarge, color = glass.textSecondary)
          Text(weightLabel, style = MaterialTheme.typography.titleMedium, color = glass.accentSecondary)
        }
        Slider(
          value = weightKg,
          onValueChange = { weightKg = it },
          onValueChangeFinished = onInteraction,
          valueRange = 35f..150f,
          modifier = Modifier.testTag("bmi_weight_slider"),
        )
      }

      GlassCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column {
              Text("YOUR BMI", style = MaterialTheme.typography.labelSmall, color = glass.textSecondary)
              Text(
                String.format(Locale.US, "%.1f", bmi),
                style = MaterialTheme.typography.displayMedium.copy(fontFamily = NumericFontFamily),
                color = catColor,
                modifier = Modifier.testTag("bmi_score"),
              )
            }
            Box(
              modifier =
                Modifier.clip(RoundedCornerShape(12.dp))
                  .background(catColor.copy(alpha = 0.2f))
                  .border(1.dp, catColor.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                  .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
              Text(category, style = MaterialTheme.typography.labelLarge, color = catColor)
            }
          }
          // Visual BMI spectrum bar
          Row(
            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
          ) {
            Box(Modifier.weight(1f).height(8.dp).background(ElectricBlue))
            Box(Modifier.weight(1.4f).height(8.dp).background(MintSuccess))
            Box(Modifier.weight(1f).height(8.dp).background(AmberPro))
            Box(Modifier.weight(1.2f).height(8.dp).background(CoralError))
          }
          Text(
            "Healthy range: 18.5 – 24.9",
            style = MaterialTheme.typography.bodyMedium,
            color = glass.textSecondary,
          )
        }
      }
    }
  }
}

@Composable
fun CurrencyConverterCard(
  snapshot: CurrencySnapshot,
  isRefreshing: Boolean,
  onRefresh: () -> Unit,
  onSwap: () -> Unit,
) {
  val glass = LocalGlassPalette.current
  var amountInput by rememberSaveable { mutableStateOf("1000") }
  var fromCode by rememberSaveable { mutableStateOf("INR") }
  var toCode by rememberSaveable { mutableStateOf("USD") }
  var showFromMenu by remember { mutableStateOf(false) }
  var showToMenu by remember { mutableStateOf(false) }

  val fromCurrency = snapshot.currencies.firstOrNull { it.code == fromCode } ?: snapshot.currencies.first()
  val toCurrency = snapshot.currencies.firstOrNull { it.code == toCode } ?: snapshot.currencies[1]

  val amount = amountInput.toDoubleOrNull() ?: 0.0
  val usdValue = if (fromCurrency.rateFromUsd > 0) amount / fromCurrency.rateFromUsd else 0.0
  val converted = usdValue * toCurrency.rateFromUsd
  val unitRate =
    if (fromCurrency.rateFromUsd > 0) toCurrency.rateFromUsd / fromCurrency.rateFromUsd else 1.0

  GlassCard(modifier = Modifier.fillMaxWidth(), elevated = true, accentBorder = true) {
    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column {
          Text("Currency Converter", style = MaterialTheme.typography.titleLarge, color = glass.textPrimary)
          Text(
            snapshot.updatedLabel,
            style = MaterialTheme.typography.labelSmall,
            color = if (snapshot.isLive) MintSuccess else glass.textSecondary,
          )
        }
        IconButton(onClick = onRefresh, enabled = !isRefreshing) {
          if (isRefreshing) {
            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
          } else {
            Icon(Icons.Filled.Refresh, contentDescription = "Refresh exchange rates", tint = glass.accentPrimary)
          }
        }
      }

      OutlinedTextField(
        value = amountInput,
        onValueChange = { amountInput = it },
        label = { Text("Amount (${fromCurrency.code})") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        singleLine = true,
        modifier = Modifier.fillMaxWidth().testTag("currency_amount_input"),
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Box(modifier = Modifier.weight(1f)) {
          OutlinedButton(
            onClick = { showFromMenu = true },
            modifier = Modifier.fillMaxWidth().testTag("currency_from_btn"),
          ) {
            Text("${fromCurrency.code} (${fromCurrency.symbol})")
          }
          DropdownMenu(expanded = showFromMenu, onDismissRequest = { showFromMenu = false }) {
            snapshot.currencies.forEach { curr ->
              DropdownMenuItem(
                text = { Text("${curr.code} — ${curr.name}") },
                onClick = {
                  fromCode = curr.code
                  showFromMenu = false
                },
              )
            }
          }
        }

        IconButton(
          onClick = {
            onSwap()
            val prevFrom = fromCode
            fromCode = toCode
            toCode = prevFrom
          },
          modifier = Modifier.testTag("currency_swap_btn"),
        ) {
          Icon(Icons.Filled.SwapVert, contentDescription = "Swap currencies", tint = glass.accentPrimary)
        }

        Box(modifier = Modifier.weight(1f)) {
          OutlinedButton(
            onClick = { showToMenu = true },
            modifier = Modifier.fillMaxWidth().testTag("currency_to_btn"),
          ) {
            Text("${toCurrency.code} (${toCurrency.symbol})")
          }
          DropdownMenu(expanded = showToMenu, onDismissRequest = { showToMenu = false }) {
            snapshot.currencies.forEach { curr ->
              DropdownMenuItem(
                text = { Text("${curr.code} — ${curr.name}") },
                onClick = {
                  toCode = curr.code
                  showToMenu = false
                },
              )
            }
          }
        }
      }

      GlassCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text("CONVERTED AMOUNT", style = MaterialTheme.typography.labelSmall, color = glass.textSecondary)
          Text(
            "${toCurrency.symbol} ${String.format(Locale.US, "%,.2f", converted)} ${toCurrency.code}",
            style = MaterialTheme.typography.headlineMedium.copy(fontFamily = NumericFontFamily),
            color = glass.accentPrimary,
            modifier = Modifier.testTag("currency_converted_result"),
          )
          Text(
            "1 ${fromCurrency.code} = ${String.format(Locale.US, "%.4f", unitRate)} ${toCurrency.code}",
            style = MaterialTheme.typography.bodyMedium,
            color = glass.textSecondary,
          )
        }
      }
    }
  }
}

@Composable
private fun MetricStat(value: String, label: String, color: Color) {
  Column(horizontalAlignment = Alignment.CenterHorizontally) {
    Text(
      text = value,
      style = MaterialTheme.typography.displayMedium.copy(fontFamily = NumericFontFamily),
      color = color,
    )
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = LocalGlassPalette.current.textSecondary,
    )
  }
}
