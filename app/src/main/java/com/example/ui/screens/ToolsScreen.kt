package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.CurrencyExchange
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.Percent
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.audio.SoundKeyType
import com.example.data.service.CurrencySnapshot
import com.example.domain.ExtraToolType
import com.example.ui.MainViewModel
import com.example.ui.screens.tools.AgeCalculatorCard
import com.example.ui.screens.tools.BmiCalculatorCard
import com.example.ui.screens.tools.CurrencyConverterCard
import com.example.ui.screens.tools.DiscountCalculatorCard
import com.example.ui.screens.tools.PercentageCalculatorCard
import com.example.ui.theme.LocalGlassPalette

@Composable
fun ToolsScreen(
  currencySnapshot: CurrencySnapshot,
  isRefreshingRates: Boolean,
  viewModel: MainViewModel,
  modifier: Modifier = Modifier,
) {
  val glass = LocalGlassPalette.current
  var selectedTool by rememberSaveable { mutableStateOf(ExtraToolType.AGE) }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(
      modifier =
        Modifier.widthIn(max = 600.dp)
          .fillMaxSize()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 16.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Column {
        Text(
          text = "Smart Utility Calculators",
          style = MaterialTheme.typography.headlineMedium,
          color = glass.textPrimary,
        )
        Spacer(Modifier.height(2.dp))
        Text(
          text = selectedTool.subtitle,
          style = MaterialTheme.typography.bodyMedium,
          color = glass.textSecondary,
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        ExtraToolType.entries.forEach { tool ->
          val isSelected = tool == selectedTool
          val shape = RoundedCornerShape(16.dp)
          Row(
            modifier =
              Modifier.clip(shape)
                .then(
                  if (isSelected) {
                    Modifier.background(
                      Brush.horizontalGradient(listOf(glass.keyEqualsStart, glass.keyEqualsEnd))
                    )
                  } else {
                    Modifier.background(glass.glassCard).border(1.dp, glass.glassBorder, shape)
                  }
                )
                .clickable {
                  viewModel.playFeedback(SoundKeyType.FUNCTION)
                  selectedTool = tool
                }
                .padding(horizontal = 14.dp, vertical = 10.dp)
                .testTag("tool_tab_${tool.name.lowercase()}"),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = toolIcon(tool),
              contentDescription = null,
              tint = if (isSelected) Color.White else glass.accentPrimary,
              modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(6.dp))
            Text(
              text = tool.title,
              style = MaterialTheme.typography.labelLarge,
              fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
              color = if (isSelected) Color.White else glass.textPrimary,
            )
          }
        }
      }

      when (selectedTool) {
        ExtraToolType.AGE -> AgeCalculatorCard(onInteraction = { viewModel.playFeedback(SoundKeyType.NUMBER) })
        ExtraToolType.PERCENTAGE -> PercentageCalculatorCard()
        ExtraToolType.DISCOUNT -> DiscountCalculatorCard()
        ExtraToolType.BMI -> BmiCalculatorCard(onInteraction = { viewModel.playFeedback(SoundKeyType.NUMBER) })
        ExtraToolType.CURRENCY ->
          CurrencyConverterCard(
            snapshot = currencySnapshot,
            isRefreshing = isRefreshingRates,
            onRefresh = {
              viewModel.playFeedback(SoundKeyType.OPERATOR)
              viewModel.refreshCurrencyRates()
            },
            onSwap = { viewModel.playFeedback(SoundKeyType.FUNCTION) },
          )
      }

      Spacer(Modifier.height(16.dp))
    }
  }
}

private fun toolIcon(tool: ExtraToolType): ImageVector =
  when (tool) {
    ExtraToolType.AGE -> Icons.Filled.Cake
    ExtraToolType.PERCENTAGE -> Icons.Filled.Percent
    ExtraToolType.DISCOUNT -> Icons.Filled.LocalOffer
    ExtraToolType.BMI -> Icons.Filled.MonitorWeight
    ExtraToolType.CURRENCY -> Icons.Filled.CurrencyExchange
  }
