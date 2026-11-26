package com.example.ui.screens

import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.CalculatorRepository
import com.example.data.local.HistoryEntity
import com.example.data.local.UserPreferences
import com.example.ui.MainViewModel
import com.example.ui.components.GlassCard
import com.example.ui.components.ProBadge
import com.example.ui.theme.NumericFontFamily
import com.example.ui.theme.LocalGlassPalette
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HistoryScreen(
  history: List<HistoryEntity>,
  prefs: UserPreferences,
  viewModel: MainViewModel,
  onReuseCalculation: (HistoryEntity, Boolean) -> Unit,
  onNavigateToPremium: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val glass = LocalGlassPalette.current
  var showClearConfirm by remember { mutableStateOf(false) }
  val timeFormat = remember { SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()) }

  if (showClearConfirm) {
    AlertDialog(
      onDismissRequest = { showClearConfirm = false },
      title = { Text("Clear History?") },
      text = { Text("This will permanently remove all saved calculations from this device.") },
      confirmButton = {
        Button(
          onClick = {
            viewModel.clearAllHistory()
            showClearConfirm = false
          }
        ) {
          Text("Clear All")
        }
      },
      dismissButton = {
        TextButton(onClick = { showClearConfirm = false }) { Text("Cancel") }
      },
    )
  }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(
      modifier = Modifier.widthIn(max = 600.dp).fillMaxSize().padding(horizontal = 16.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column {
          Text("History", style = MaterialTheme.typography.headlineMedium, color = glass.textPrimary)
          Text(
            if (prefs.isPremium) "${history.size} saved • Unlimited Pro"
            else "${history.size} / ${CalculatorRepository.FREE_HISTORY_LIMIT} Free slots used",
            style = MaterialTheme.typography.bodyMedium,
            color = glass.textSecondary,
          )
        }
        if (history.isNotEmpty()) {
          IconButton(
            onClick = { showClearConfirm = true },
            modifier = Modifier.testTag("history_clear_all_btn"),
          ) {
            Icon(
              imageVector = Icons.Filled.DeleteSweep,
              contentDescription = "Clear all history",
              tint = MaterialTheme.colorScheme.error,
            )
          }
        }
      }

      if (!prefs.isPremium) {
        GlassCard(
          modifier = Modifier.fillMaxWidth(),
          accentBorder = true,
          onClick = onNavigateToPremium,
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                "Unlock Unlimited History",
                style = MaterialTheme.typography.titleMedium,
                color = glass.textPrimary,
              )
              Text(
                "Free plan keeps your latest ${CalculatorRepository.FREE_HISTORY_LIMIT} calculations.",
                style = MaterialTheme.typography.bodyMedium,
                color = glass.textSecondary,
              )
            }
            Spacer(Modifier.width(10.dp))
            ProBadge(label = "PRO")
          }
        }
      }

      if (history.isEmpty()) {
        Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
          GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(28.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.History,
                contentDescription = null,
                tint = glass.accentPrimary,
                modifier = Modifier.size(48.dp),
              )
              Text(
                "No Calculations Yet",
                style = MaterialTheme.typography.titleLarge,
                color = glass.textPrimary,
              )
              Text(
                "Press = in the Basic or Scientific calculator to automatically save calculations here.",
                style = MaterialTheme.typography.bodyMedium,
                color = glass.textSecondary,
              )
            }
          }
        }
      } else {
        LazyColumn(
          modifier = Modifier.weight(1f).fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          items(history, key = { it.id }) { item ->
            GlassCard(
              modifier = Modifier.fillMaxWidth().testTag("history_item_${item.id}"),
              elevated = true,
            ) {
              Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Text(
                    text = "${item.mode} • ${timeFormat.format(Date(item.timestamp))}",
                    style = MaterialTheme.typography.labelSmall,
                    color = glass.accentSecondary,
                  )
                  IconButton(
                    onClick = { viewModel.deleteHistoryItem(item.id) },
                    modifier = Modifier.size(32.dp).testTag("history_delete_${item.id}"),
                  ) {
                    Icon(
                      imageVector = Icons.Filled.Delete,
                      contentDescription = "Delete calculation",
                      tint = glass.textSecondary,
                      modifier = Modifier.size(18.dp),
                    )
                  }
                }

                Text(
                  text = item.expression,
                  style =
                    MaterialTheme.typography.bodyLarge.copy(
                      fontFamily = NumericFontFamily,
                      fontFeatureSettings = "tnum",
                    ),
                  color = glass.textSecondary,
                  maxLines = 2,
                  overflow = TextOverflow.Ellipsis,
                )
                Text(
                  text = "= ${item.result}",
                  style =
                    MaterialTheme.typography.headlineMedium.copy(
                      fontFamily = NumericFontFamily,
                      fontFeatureSettings = "tnum",
                      fontWeight = FontWeight.Bold,
                    ),
                  color = glass.accentPrimary,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )

                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  OutlinedButton(
                    onClick = { onReuseCalculation(item, false) },
                    modifier = Modifier.weight(1f).testTag("history_reuse_expr_${item.id}"),
                  ) {
                    Icon(Icons.Filled.Replay, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Reuse Expr")
                  }
                  OutlinedButton(
                    onClick = { onReuseCalculation(item, true) },
                    modifier = Modifier.weight(1f).testTag("history_reuse_res_${item.id}"),
                  ) {
                    Text("Use Result")
                  }
                }
              }
            }
          }
        }
      }
    }
  }
}
