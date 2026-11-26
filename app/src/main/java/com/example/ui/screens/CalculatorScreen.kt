package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.UserPreferences
import com.example.domain.AngleUnit
import com.example.ui.CalculatorUiState
import com.example.ui.MainViewModel
import com.example.ui.components.CalcButtonTone
import com.example.ui.components.CalcKeyButton
import com.example.ui.components.GlassCard
import com.example.ui.components.ProBadge
import com.example.ui.theme.NumericFontFamily
import com.example.ui.theme.LocalGlassPalette

@Composable
fun CalculatorScreen(
  calcState: CalculatorUiState,
  prefs: UserPreferences,
  viewModel: MainViewModel,
  onNavigateToPremium: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val glass = LocalGlassPalette.current
  val exprScroll = rememberScrollState()

  LaunchedEffect(calcState.expression) {
    exprScroll.animateScrollTo(exprScroll.maxValue)
  }

  if (calcState.proGateMessage != null) {
    AlertDialog(
      onDismissRequest = { viewModel.dismissProGate() },
      icon = {
        Icon(
          imageVector = Icons.Filled.AutoAwesome,
          contentDescription = null,
          tint = glass.accentSecondary,
        )
      },
      title = { Text("Premium Scientific Function") },
      text = {
        Text(
          "${calcState.proGateMessage}\n\nUpgrade to unlock log, ln, powers, factorials, custom synth sounds, extra themes, and unlimited history."
        )
      },
      confirmButton = {
        Button(
          onClick = {
            viewModel.dismissProGate()
            onNavigateToPremium()
          }
        ) {
          Text("View Pro Plans")
        }
      },
      dismissButton = {
        TextButton(onClick = { viewModel.dismissProGate() }) { Text("Maybe Later") }
      },
    )
  }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(
      modifier =
        Modifier.widthIn(max = 600.dp)
          .fillMaxSize()
          .padding(horizontal = 14.dp, vertical = 8.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      // Top Mode & Quick Audio Bar
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          modifier =
            Modifier.clip(RoundedCornerShape(16.dp))
              .background(glass.glassCard)
              .border(1.dp, glass.glassBorder, RoundedCornerShape(16.dp))
              .padding(4.dp),
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          ModeChip(
            label = "Basic",
            selected = !calcState.isScientificMode,
            tag = "mode_basic_tab",
            onClick = { viewModel.toggleScientificMode(false) },
          )
          ModeChip(
            label = "Scientific",
            selected = calcState.isScientificMode,
            tag = "mode_scientific_tab",
            onClick = { viewModel.toggleScientificMode(true) },
          )
        }

        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          if (calcState.isScientificMode) {
            Box(
              modifier =
                Modifier.clip(RoundedCornerShape(12.dp))
                  .background(glass.keyFunctionBg)
                  .border(1.dp, glass.accentPrimary.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                  .clickable { viewModel.toggleAngleUnit() }
                  .padding(horizontal = 12.dp, vertical = 8.dp)
                  .testTag("angle_unit_toggle"),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = if (prefs.angleUnit == AngleUnit.DEG) "DEG" else "RAD",
                style = MaterialTheme.typography.labelLarge,
                color = glass.accentPrimary,
              )
            }
          }

          if (!prefs.isPremium) {
            ProBadge(
              label = "FREE",
              modifier = Modifier.clickable { onNavigateToPremium() }.testTag("header_upgrade_pill"),
            )
          } else {
            ProBadge(label = "PRO ACTIVE")
          }

          IconButton(
            onClick = { viewModel.setSoundEnabled(!prefs.soundEnabled) },
            modifier = Modifier.size(40.dp).testTag("quick_sound_toggle"),
          ) {
            Icon(
              imageVector =
                if (prefs.soundEnabled) Icons.Filled.VolumeUp else Icons.Filled.VolumeOff,
              contentDescription = if (prefs.soundEnabled) "Mute sound" else "Enable sound",
              tint = if (prefs.soundEnabled) glass.accentPrimary else glass.textSecondary,
            )
          }
        }
      }

      // Ad-free subtle banner on Free tier (automatically hidden on Premium)
      AnimatedVisibility(visible = !prefs.isPremium) {
        Row(
          modifier =
            Modifier.fillMaxWidth()
              .clip(RoundedCornerShape(14.dp))
              .background(
                Brush.horizontalGradient(
                  listOf(
                    glass.accentSecondary.copy(alpha = 0.16f),
                    glass.accentPrimary.copy(alpha = 0.14f),
                  )
                )
              )
              .border(1.dp, glass.glassBorder, RoundedCornerShape(14.dp))
              .clickable { onNavigateToPremium() }
              .padding(horizontal = 12.dp, vertical = 8.dp)
              .testTag("free_ad_banner"),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(
            text = "Sponsored • Go Ad-Free + Unlock Scientific Pro",
            style = MaterialTheme.typography.bodyMedium,
            color = glass.textSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
          )
          Spacer(Modifier.width(8.dp))
          Text(
            text = "Upgrade",
            style = MaterialTheme.typography.labelLarge,
            color = glass.accentPrimary,
          )
        }
      }

      // Glassmorphism Calculation Display
      GlassCard(
        modifier = Modifier.fillMaxWidth(),
        elevated = true,
        accentBorder = true,
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 14.dp),
          horizontalAlignment = Alignment.End,
        ) {
          Text(
            text = calcState.lastEquation.ifEmpty { "Ready" },
            style =
              MaterialTheme.typography.bodyMedium.copy(
                fontFamily = NumericFontFamily,
                fontFeatureSettings = "tnum",
              ),
            color = glass.textSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Spacer(Modifier.height(6.dp))
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(exprScroll),
            horizontalArrangement = Arrangement.End,
          ) {
            Text(
              text = calcState.expression.ifEmpty { "0" },
              style =
                MaterialTheme.typography.displayLarge.copy(
                  fontSize =
                    when {
                      calcState.expression.length > 16 -> 28.sp
                      calcState.expression.length > 11 -> 34.sp
                      else -> 42.sp
                    }
                ),
              color =
                if (calcState.errorMessage != null) MaterialTheme.colorScheme.error
                else glass.textPrimary,
              textAlign = TextAlign.End,
              maxLines = 1,
              modifier = Modifier.testTag("calculator_display"),
            )
          }
          Spacer(Modifier.height(6.dp))
          val subDisplay =
            when {
              calcState.errorMessage != null -> calcState.errorMessage
              calcState.livePreview != null -> "= ${calcState.livePreview}"
              else -> ""
            }
          Text(
            text = subDisplay,
            style =
              MaterialTheme.typography.titleLarge.copy(
                fontFamily = NumericFontFamily,
                fontFeatureSettings = "tnum",
              ),
            color =
              if (calcState.errorMessage != null) MaterialTheme.colorScheme.error
              else glass.accentPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.height(26.dp).testTag("calculator_preview"),
          )
        }
      }

      // Scientific Keypad Drawer (Animated)
      AnimatedVisibility(
        visible = calcState.isScientificMode,
        enter = expandVertically() + fadeIn(),
        exit = shrinkVertically() + fadeOut(),
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          val sciRows =
            listOf(
              listOf(
                SciKey("sin", false),
                SciKey("cos", false),
                SciKey("tan", false),
                SciKey("√", false),
              ),
              listOf(
                SciKey("log", true),
                SciKey("ln", true),
                SciKey("xʸ", true),
                SciKey("x²", false),
              ),
              listOf(
                SciKey("π", false),
                SciKey("e", true),
                SciKey("n!", true),
                SciKey("1/x", true),
              ),
            )
          sciRows.forEach { row ->
            Row(
              modifier = Modifier.fillMaxWidth().height(48.dp),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              row.forEach { key ->
                CalcKeyButton(
                  label = key.label,
                  tag = "sci_${key.label}",
                  tone = CalcButtonTone.FUNCTION,
                  isProLocked = key.isPro && !prefs.isPremium,
                  modifier = Modifier.weight(1f).fillMaxHeight(),
                  onClick = { viewModel.onScientificAction(key.label, isPremiumFeature = key.isPro) },
                )
              }
            }
          }
        }
      }

      // Main Basic Keypad (fills remaining height cleanly)
      Column(
        modifier = Modifier.weight(1f).fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        // Row 1: C, ( ), %, ÷
        Row(
          modifier = Modifier.weight(1f).fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          CalcKeyButton(
            label = "C",
            tag = "key_clear",
            tone = CalcButtonTone.CLEAR,
            modifier = Modifier.weight(1f).fillMaxHeight(),
            onClick = { viewModel.onClear() },
          )
          CalcKeyButton(
            label = "( )",
            tag = "key_brackets",
            tone = CalcButtonTone.OPERATOR,
            modifier = Modifier.weight(1f).fillMaxHeight(),
            onClick = { viewModel.onSmartBracket() },
          )
          CalcKeyButton(
            label = "%",
            tag = "key_percent",
            tone = CalcButtonTone.OPERATOR,
            modifier = Modifier.weight(1f).fillMaxHeight(),
            onClick = { viewModel.onPercent() },
          )
          CalcKeyButton(
            label = "÷",
            tag = "key_divide",
            tone = CalcButtonTone.OPERATOR,
            modifier = Modifier.weight(1f).fillMaxHeight(),
            onClick = { viewModel.onOperator("÷") },
          )
        }

        // Row 2: 7, 8, 9, ×
        KeypadNumberRow(
          digits = listOf("7", "8", "9"),
          operator = "×",
          opTag = "key_multiply",
          viewModel = viewModel,
          modifier = Modifier.weight(1f),
        )

        // Row 3: 4, 5, 6, -
        KeypadNumberRow(
          digits = listOf("4", "5", "6"),
          operator = "-",
          opTag = "key_minus",
          viewModel = viewModel,
          modifier = Modifier.weight(1f),
        )

        // Row 4: 1, 2, 3, +
        KeypadNumberRow(
          digits = listOf("1", "2", "3"),
          operator = "+",
          opTag = "key_plus",
          viewModel = viewModel,
          modifier = Modifier.weight(1f),
        )

        // Row 5: 0, ., ⌫, =
        Row(
          modifier = Modifier.weight(1f).fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          CalcKeyButton(
            label = "0",
            tag = "key_0",
            tone = CalcButtonTone.NUMBER,
            modifier = Modifier.weight(1f).fillMaxHeight(),
            onClick = { viewModel.onDigit("0") },
          )
          CalcKeyButton(
            label = ".",
            tag = "key_dot",
            tone = CalcButtonTone.NUMBER,
            modifier = Modifier.weight(1f).fillMaxHeight(),
            onClick = { viewModel.onDigit(".") },
          )
          // Backspace button with icon
          Box(
            modifier =
              Modifier.weight(1f)
                .fillMaxHeight()
                .clip(RoundedCornerShape(20.dp))
                .background(glass.keyNumberBg)
                .border(1.dp, glass.glassBorder, RoundedCornerShape(20.dp))
                .clickable { viewModel.onBackspace() }
                .testTag("key_backspace"),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.Backspace,
              contentDescription = "Delete last character",
              tint = glass.textSecondary,
              modifier = Modifier.size(22.dp),
            )
          }
          CalcKeyButton(
            label = "=",
            tag = "key_equals",
            tone = CalcButtonTone.EQUALS,
            modifier = Modifier.weight(1f).fillMaxHeight(),
            onClick = { viewModel.onEquals() },
          )
        }
      }
    }
  }
}

private data class SciKey(val label: String, val isPro: Boolean)

@Composable
private fun KeypadNumberRow(
  digits: List<String>,
  operator: String,
  opTag: String,
  viewModel: MainViewModel,
  modifier: Modifier = Modifier,
) {
  Row(modifier = modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
    digits.forEach { d ->
      CalcKeyButton(
        label = d,
        tag = "key_$d",
        tone = CalcButtonTone.NUMBER,
        modifier = Modifier.weight(1f).fillMaxHeight(),
        onClick = { viewModel.onDigit(d) },
      )
    }
    CalcKeyButton(
      label = operator,
      tag = opTag,
      tone = CalcButtonTone.OPERATOR,
      modifier = Modifier.weight(1f).fillMaxHeight(),
      onClick = { viewModel.onOperator(operator) },
    )
  }
}

@Composable
private fun ModeChip(
  label: String,
  selected: Boolean,
  tag: String,
  onClick: () -> Unit,
) {
  val glass = LocalGlassPalette.current
  val shape = RoundedCornerShape(12.dp)
  Box(
    modifier =
      Modifier.clip(shape)
        .then(
          if (selected) {
            Modifier.background(
              Brush.horizontalGradient(listOf(glass.keyEqualsStart, glass.keyEqualsEnd))
            )
          } else {
            Modifier
          }
        )
        .clickable(onClick = onClick)
        .padding(horizontal = 14.dp, vertical = 7.dp)
        .testTag(tag),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelLarge,
      color = if (selected) androidx.compose.ui.graphics.Color.White else glass.textSecondary,
      fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
    )
  }
}
