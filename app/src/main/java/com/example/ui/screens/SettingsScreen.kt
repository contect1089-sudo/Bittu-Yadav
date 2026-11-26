package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.UserPreferences
import com.example.domain.AppThemeMode
import com.example.domain.SoundPack
import com.example.ui.MainViewModel
import com.example.ui.components.GlassCard
import com.example.ui.components.ProBadge
import com.example.ui.theme.LocalGlassPalette

@Composable
fun SettingsScreen(
  prefs: UserPreferences,
  viewModel: MainViewModel,
  onNavigateToPremium: () -> Unit,
  onOpenAbout: () -> Unit,
  onOpenPrivacy: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val glass = LocalGlassPalette.current

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(
      modifier =
        Modifier.widthIn(max = 600.dp)
          .fillMaxSize()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 16.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text("Settings", style = MaterialTheme.typography.headlineMedium, color = glass.textPrimary)
        ProBadge(
          label = if (prefs.isPremium) "PRO ACTIVE" else "FREE PLAN",
          modifier = Modifier.clickable { onNavigateToPremium() },
        )
      }

      // Sound & Haptics
      GlassCard(modifier = Modifier.fillMaxWidth(), elevated = true) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(Icons.Filled.VolumeUp, contentDescription = null, tint = glass.accentPrimary)
            Text("Audio & Feedback", style = MaterialTheme.typography.titleMedium, color = glass.textPrimary)
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text("Synthesized Button Sounds", style = MaterialTheme.typography.bodyLarge, color = glass.textPrimary)
              Text(
                "Distinct audio tones for digits, operators & equals",
                style = MaterialTheme.typography.bodyMedium,
                color = glass.textSecondary,
              )
            }
            Switch(
              checked = prefs.soundEnabled,
              onCheckedChange = { viewModel.setSoundEnabled(it) },
              modifier = Modifier.testTag("settings_sound_switch"),
            )
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
              Icon(Icons.Filled.Vibration, contentDescription = null, tint = glass.accentSecondary, modifier = Modifier.size(20.dp))
              Spacer(Modifier.width(8.dp))
              Column {
                Text("Haptic Feedback", style = MaterialTheme.typography.bodyLarge, color = glass.textPrimary)
                Text("Subtle tactile vibration on keypress", style = MaterialTheme.typography.bodyMedium, color = glass.textSecondary)
              }
            }
            Switch(
              checked = prefs.hapticEnabled,
              onCheckedChange = { viewModel.setHapticEnabled(it) },
              modifier = Modifier.testTag("settings_haptic_switch"),
            )
          }
        }
      }

      // Sound Packs
      GlassCard(modifier = Modifier.fillMaxWidth(), elevated = true) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(Icons.Filled.MusicNote, contentDescription = null, tint = glass.accentPrimary)
            Text("Sound Packs", style = MaterialTheme.typography.titleMedium, color = glass.textPrimary)
          }

          SoundPack.entries.forEach { pack ->
            val locked = pack.isPremiumOnly && !prefs.isPremium
            Row(
              modifier =
                Modifier.fillMaxWidth()
                  .clickable { viewModel.selectSoundPack(pack, onNavigateToPremium) }
                  .padding(vertical = 6.dp)
                  .testTag("sound_pack_${pack.name.lowercase()}"),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                RadioButton(
                  selected = prefs.soundPack == pack,
                  onClick = { viewModel.selectSoundPack(pack, onNavigateToPremium) },
                )
                Column {
                  Text(pack.displayName, style = MaterialTheme.typography.bodyLarge, color = glass.textPrimary)
                  Text(pack.description, style = MaterialTheme.typography.bodyMedium, color = glass.textSecondary)
                }
              }
              if (locked) {
                ProBadge(label = "PRO")
              } else if (prefs.soundPack == pack) {
                Icon(Icons.Filled.Check, contentDescription = "Selected", tint = glass.accentPrimary)
              }
            }
          }
        }
      }

      // Themes
      GlassCard(modifier = Modifier.fillMaxWidth(), elevated = true) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(Icons.Filled.Palette, contentDescription = null, tint = glass.accentSecondary)
            Text("Glassmorphism Themes", style = MaterialTheme.typography.titleMedium, color = glass.textPrimary)
          }

          AppThemeMode.entries.forEach { mode ->
            val locked = mode.isPremiumOnly && !prefs.isPremium
            Row(
              modifier =
                Modifier.fillMaxWidth()
                  .clickable { viewModel.selectThemeMode(mode, onNavigateToPremium) }
                  .padding(vertical = 6.dp)
                  .testTag("theme_${mode.name.lowercase()}"),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                RadioButton(
                  selected = prefs.themeMode == mode,
                  onClick = { viewModel.selectThemeMode(mode, onNavigateToPremium) },
                )
                Text(mode.displayName, style = MaterialTheme.typography.bodyLarge, color = glass.textPrimary)
              }
              if (locked) {
                Icon(Icons.Filled.Lock, contentDescription = "Premium theme", tint = glass.textSecondary, modifier = Modifier.size(18.dp))
              } else if (prefs.themeMode == mode) {
                Icon(Icons.Filled.Check, contentDescription = "Active theme", tint = glass.accentPrimary)
              }
            }
          }
        }
      }

      // Legal & Info
      GlassCard(modifier = Modifier.fillMaxWidth(), elevated = true) {
        Column(modifier = Modifier.padding(8.dp)) {
          Row(
            modifier =
              Modifier.fillMaxWidth()
                .clickable(onClick = onOpenAbout)
                .padding(horizontal = 12.dp, vertical = 14.dp)
                .testTag("settings_about_row"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
              Icon(Icons.Filled.Info, contentDescription = null, tint = glass.accentPrimary)
              Text("About Anju Bajaranji Cal", style = MaterialTheme.typography.bodyLarge, color = glass.textPrimary)
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = glass.textSecondary)
          }
          Row(
            modifier =
              Modifier.fillMaxWidth()
                .clickable(onClick = onOpenPrivacy)
                .padding(horizontal = 12.dp, vertical = 14.dp)
                .testTag("settings_privacy_row"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
              Icon(Icons.Filled.Policy, contentDescription = null, tint = glass.accentSecondary)
              Text("Privacy Policy", style = MaterialTheme.typography.bodyLarge, color = glass.textPrimary)
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = glass.textSecondary)
          }
        }
      }

      Spacer(Modifier.height(16.dp))
    }
  }
}

@Composable
fun AboutScreen(onBack: () -> Unit, modifier: Modifier = Modifier) {
  BackHandler(onBack = onBack)
  val glass = LocalGlassPalette.current
  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(
      modifier =
        Modifier.widthIn(max = 600.dp)
          .fillMaxSize()
          .verticalScroll(rememberScrollState())
          .padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onBack, modifier = Modifier.testTag("about_back_btn")) {
          Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = glass.textPrimary)
        }
        Text("About", style = MaterialTheme.typography.headlineMedium, color = glass.textPrimary)
      }

      GlassCard(modifier = Modifier.fillMaxWidth(), elevated = true, accentBorder = true) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text("Anju Bajaranji Cal", style = MaterialTheme.typography.titleLarge, color = glass.accentPrimary)
          Text("Developer: AiTricker • Version 1.0.0", style = MaterialTheme.typography.labelLarge, color = glass.textSecondary)
          Text(
            "Package: com.aistudio.anjubajaranjical.kxmpzq",
            style = MaterialTheme.typography.bodyMedium,
            color = glass.textSecondary,
          )
          Text(
            "Anju Bajaranji Cal is a modern Android calculator crafted with a dark glassmorphism aesthetic, precision real-time math parsing, synthesized zero-asset sound effects, and practical everyday utility calculators.",
            style = MaterialTheme.typography.bodyLarge,
            color = glass.textPrimary,
          )
          Text(
            "Features include Basic & Scientific arithmetic, Age, Percentage, Discount, BMI, and Currency conversion, backed by on-device Room storage and DataStore preferences.",
            style = MaterialTheme.typography.bodyMedium,
            color = glass.textSecondary,
          )
        }
      }
    }
  }
}

@Composable
fun PrivacyPolicyScreen(onBack: () -> Unit, modifier: Modifier = Modifier) {
  BackHandler(onBack = onBack)
  val glass = LocalGlassPalette.current
  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(
      modifier =
        Modifier.widthIn(max = 600.dp)
          .fillMaxSize()
          .verticalScroll(rememberScrollState())
          .padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onBack, modifier = Modifier.testTag("privacy_back_btn")) {
          Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = glass.textPrimary)
        }
        Text("Privacy Policy", style = MaterialTheme.typography.headlineMedium, color = glass.textPrimary)
      }

      GlassCard(modifier = Modifier.fillMaxWidth(), elevated = true, accentBorder = true) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Text(
            "Developer: AiTricker • Package: com.aistudio.anjubajaranjical.kxmpzq",
            style = MaterialTheme.typography.labelLarge,
            color = glass.textSecondary,
          )
          Text("1. Local-First Data Storage", style = MaterialTheme.typography.titleMedium, color = glass.accentPrimary)
          Text(
            "All calculation history, theme choices, sound preferences, and haptic settings are stored locally on your device using Room SQLite and Jetpack DataStore. We do not upload your personal calculations to external servers.",
            style = MaterialTheme.typography.bodyMedium,
            color = glass.textPrimary,
          )
          Text("2. Advertising & Ad-Free Pro", style = MaterialTheme.typography.titleMedium, color = glass.accentPrimary)
          Text(
            "The free version displays advertisements. Ad partners may use device Advertising ID and non-personal telemetry for ad delivery and fraud prevention. Upgrading to Pro removes all ads.",
            style = MaterialTheme.typography.bodyMedium,
            color = glass.textPrimary,
          )
          Text("3. Currency Exchange Rates", style = MaterialTheme.typography.titleMedium, color = glass.accentPrimary)
          Text(
            "When you open or refresh the Currency Converter, the app fetches public market exchange rates over HTTPS. No personally identifiable information is included in rate requests.",
            style = MaterialTheme.typography.bodyMedium,
            color = glass.textPrimary,
          )
          Text("4. Subscription & Payment Security", style = MaterialTheme.typography.titleMedium, color = glass.accentPrimary)
          Text(
            "Premium subscriptions use Razorpay checkout integration with mandatory server-side HMAC-SHA256 signature verification before unlocking entitlements. Card or UPI credentials are never stored by AiTricker.",
            style = MaterialTheme.typography.bodyMedium,
            color = glass.textPrimary,
          )
          Text("5. Contact", style = MaterialTheme.typography.titleMedium, color = glass.accentPrimary)
          Text(
            "For privacy questions, contact AiTricker at contect1089@gmail.com.",
            style = MaterialTheme.typography.bodyMedium,
            color = glass.textPrimary,
          )
        }
      }
    }
  }
}
