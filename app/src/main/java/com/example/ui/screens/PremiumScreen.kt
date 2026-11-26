package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.UserPreferences
import com.example.data.service.PaymentState
import com.example.domain.BillingPlan
import com.example.ui.MainViewModel
import com.example.ui.components.GlassCard
import com.example.ui.components.ProBadge
import com.example.ui.theme.AmberPro
import com.example.ui.theme.CoralError
import com.example.ui.theme.NumericFontFamily
import com.example.ui.theme.LocalGlassPalette
import com.example.ui.theme.MintSuccess

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PremiumScreen(
  prefs: UserPreferences,
  paymentState: PaymentState,
  viewModel: MainViewModel,
  modifier: Modifier = Modifier,
) {
  val glass = LocalGlassPalette.current
  var selectedPlan by rememberSaveable { mutableStateOf(BillingPlan.YEARLY) }
  var selectedMethod by rememberSaveable { mutableStateOf("UPI") }
  var simulateTampered by rememberSaveable { mutableStateOf(false) }

  if (paymentState !is PaymentState.Idle) {
    ModalBottomSheet(
      onDismissRequest = {
        if (paymentState !is PaymentState.CreatingOrder && paymentState !is PaymentState.VerifyingOnServer) {
          viewModel.dismissPaymentSheet()
        }
      }
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text("Razorpay Checkout", style = MaterialTheme.typography.titleLarge)
          ProBadge(label = if (prefs.developerTestMode) "TEST MODE" else "LIVE")
        }

        when (paymentState) {
          is PaymentState.CreatingOrder -> {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
              CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.5.dp)
              Text("Creating Razorpay order for ${paymentState.plan.title}…")
            }
          }
          is PaymentState.RazorpayCheckoutReady -> {
            GlassCard(modifier = Modifier.fillMaxWidth(), accentBorder = true) {
              Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Merchant: Anju Bajaranji Cal", style = MaterialTheme.typography.titleMedium)
                Text(
                  "Plan: ${paymentState.plan.title} (${paymentState.plan.priceDisplay})",
                  style = MaterialTheme.typography.bodyMedium,
                  color = glass.accentPrimary,
                )
                Text(
                  "Order ID: ${paymentState.orderId}",
                  style = MaterialTheme.typography.labelSmall.copy(fontFamily = NumericFontFamily),
                  color = glass.textSecondary,
                )
                Text(
                  "Key Placeholder: ${paymentState.razorpayKeyPlaceholder}",
                  style = MaterialTheme.typography.labelSmall.copy(fontFamily = NumericFontFamily),
                  color = glass.textSecondary,
                )
              }
            }

            Text("Select Payment Method", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              listOf("UPI", "Card", "Netbanking").forEach { method ->
                FilterChip(
                  selected = selectedMethod == method,
                  onClick = { selectedMethod = method },
                  label = { Text(method) },
                )
              }
            }

            if (paymentState.isTestMode) {
              Row(
                modifier =
                  Modifier.fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(AmberPro.copy(alpha = 0.12f))
                    .clickable { simulateTampered = !simulateTampered }
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Checkbox(
                  checked = simulateTampered,
                  onCheckedChange = { simulateTampered = it },
                )
                Text(
                  "Dev: Simulate tampered signature (tests server rejection)",
                  style = MaterialTheme.typography.bodyMedium,
                )
              }
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              Icon(Icons.Filled.Security, contentDescription = null, tint = glass.accentPrimary, modifier = Modifier.size(16.dp))
              Text(
                "Premium unlocks ONLY after server-side HMAC-SHA256 verification.",
                style = MaterialTheme.typography.labelSmall,
                color = glass.textSecondary,
              )
            }

            Button(
              onClick = {
                viewModel.completeRazorpayCheckoutAndVerify(
                  plan = paymentState.plan,
                  orderId = paymentState.orderId,
                  isTestMode = paymentState.isTestMode,
                  simulateTamperedSignature = simulateTampered,
                )
              },
              modifier = Modifier.fillMaxWidth().testTag("razorpay_authorize_btn"),
            ) {
              Text("Pay ${paymentState.plan.priceDisplay} via $selectedMethod")
            }
          }
          is PaymentState.VerifyingOnServer -> {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
              CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.5.dp)
              Column {
                Text("Verifying Payment Signature on Server…", style = MaterialTheme.typography.titleMedium)
                Text(
                  "Order ${paymentState.orderId}",
                  style = MaterialTheme.typography.labelSmall,
                  color = glass.textSecondary,
                )
              }
            }
          }
          is PaymentState.Verified -> {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
              Icon(Icons.Filled.VerifiedUser, contentDescription = null, tint = MintSuccess, modifier = Modifier.size(28.dp))
              Column {
                Text("Server Verification Passed!", style = MaterialTheme.typography.titleMedium, color = MintSuccess)
                Text(
                  "Receipt: ${paymentState.receiptId} • ${paymentState.plan.title} unlocked.",
                  style = MaterialTheme.typography.bodyMedium,
                )
              }
            }
            Button(
              onClick = { viewModel.dismissPaymentSheet() },
              modifier = Modifier.fillMaxWidth().testTag("payment_done_btn"),
            ) {
              Text("Start Using Pro")
            }
          }
          is PaymentState.VerificationFailed -> {
            Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
              Icon(Icons.Filled.ErrorOutline, contentDescription = null, tint = CoralError, modifier = Modifier.size(28.dp))
              Column {
                Text("Verification Failed — Pro Locked", style = MaterialTheme.typography.titleMedium, color = CoralError)
                Text(paymentState.reason, style = MaterialTheme.typography.bodyMedium)
              }
            }
            OutlinedButton(
              onClick = { viewModel.dismissPaymentSheet() },
              modifier = Modifier.fillMaxWidth().testTag("payment_close_btn"),
            ) {
              Text("Close")
            }
          }
          PaymentState.Idle -> {}
        }

        Spacer(Modifier.height(16.dp))
      }
    }
  }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(
      modifier =
        Modifier.widthIn(max = 600.dp)
          .fillMaxSize()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 16.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // Hero Banner with generated Aurora art
      GlassCard(modifier = Modifier.fillMaxWidth(), accentBorder = true) {
        Box(modifier = Modifier.fillMaxWidth().height(155.dp)) {
          Image(
            painter = painterResource(id = R.drawable.img_premium_aurora),
            contentDescription = "Anju Bajaranji Cal Pro banner",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
          )
          Box(
            modifier =
              Modifier.fillMaxSize()
                .background(
                  Brush.verticalGradient(
                    listOf(Color.Black.copy(alpha = 0.25f), Color.Black.copy(alpha = 0.78f))
                  )
                )
                .padding(18.dp)
          ) {
            Column(modifier = Modifier.align(Alignment.BottomStart)) {
              ProBadge(label = if (prefs.isPremium) "PRO ACTIVE" else "ANJU BAJARANJI CAL PRO")
              Spacer(Modifier.height(6.dp))
              Text(
                text =
                  if (prefs.isPremium) "You're on ${prefs.activePlan?.title ?: "Pro"}"
                  else "Unlock Full Scientific Power",
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White,
              )
              Text(
                text =
                  if (prefs.isPremium) "Verified receipt: ${prefs.verifiedReceiptId ?: "Active"}"
                  else "Ad-free interface, custom synth sounds, extra themes & unlimited history",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.85f),
              )
            }
          }
        }
      }

      // Free vs Premium Comparison
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        GlassCard(modifier = Modifier.weight(1f)) {
          Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Free Plan", style = MaterialTheme.typography.titleMedium, color = glass.textPrimary)
            PlanFeatureRow("Basic calculator", included = true)
            PlanFeatureRow("Basic sounds", included = true)
            PlanFeatureRow("15 history items", included = true)
            PlanFeatureRow("Adv. scientific", included = false)
            PlanFeatureRow("Custom sounds", included = false)
            PlanFeatureRow("Extra themes", included = false)
          }
        }
        GlassCard(modifier = Modifier.weight(1f), elevated = true, accentBorder = true) {
          Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              Text("Pro Plan", style = MaterialTheme.typography.titleMedium, color = glass.accentPrimary)
            }
            PlanFeatureRow("Adv. scientific", included = true)
            PlanFeatureRow("Custom sounds", included = true)
            PlanFeatureRow("Unlimited history", included = true)
            PlanFeatureRow("Extra themes", included = true)
            PlanFeatureRow("Ad-free interface", included = true)
            PlanFeatureRow("All extra tools", included = true)
          }
        }
      }

      // Pricing Plans
      if (!prefs.isPremium) {
        Text("Choose Your Plan", style = MaterialTheme.typography.titleLarge, color = glass.textPrimary)
        BillingPlan.entries.forEach { plan ->
          val isSelected = plan == selectedPlan
          GlassCard(
            modifier = Modifier.fillMaxWidth().testTag("plan_${plan.id}"),
            elevated = isSelected,
            accentBorder = isSelected,
            onClick = { selectedPlan = plan },
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(16.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                  Text(plan.title, style = MaterialTheme.typography.titleMedium, color = glass.textPrimary)
                  if (plan.badge != null) ProBadge(label = plan.badge)
                }
                Text(plan.subtitle, style = MaterialTheme.typography.bodyMedium, color = glass.textSecondary)
              }
              Text(
                plan.priceDisplay,
                style = MaterialTheme.typography.titleMedium.copy(fontFamily = NumericFontFamily),
                color = if (isSelected) glass.accentPrimary else glass.textPrimary,
              )
            }
          }
        }

        Button(
          onClick = { viewModel.startRazorpayCheckout(selectedPlan) },
          modifier = Modifier.fillMaxWidth().height(52.dp).testTag("subscribe_razorpay_btn"),
        ) {
          Icon(Icons.Filled.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(8.dp))
          Text("Continue to Razorpay (${selectedPlan.priceDisplay})")
        }
      } else {
        OutlinedButton(
          onClick = { viewModel.resetSubscriptionForDev() },
          modifier = Modifier.fillMaxWidth().testTag("reset_pro_dev_btn"),
        ) {
          Text("Reset Subscription (Return to Free Tier)")
        }
      }

      // Developer Test Mode Card
      GlassCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text("Developer Test Mode", style = MaterialTheme.typography.titleMedium, color = glass.textPrimary)
              Text(
                "Simulates Razorpay test order + server-side HMAC-SHA256 verification without live merchant charges.",
                style = MaterialTheme.typography.bodyMedium,
                color = glass.textSecondary,
              )
            }
            Spacer(Modifier.width(10.dp))
            Switch(
              checked = prefs.developerTestMode,
              onCheckedChange = { viewModel.setDeveloperTestMode(it) },
              modifier = Modifier.testTag("dev_test_mode_switch"),
            )
          }
        }
      }

      Spacer(Modifier.height(16.dp))
    }
  }
}

@Composable
private fun PlanFeatureRow(text: String, included: Boolean) {
  val glass = LocalGlassPalette.current
  Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
    Icon(
      imageVector = if (included) Icons.Filled.CheckCircle else Icons.Filled.Close,
      contentDescription = null,
      tint = if (included) MintSuccess else glass.textSecondary.copy(alpha = 0.5f),
      modifier = Modifier.size(15.dp),
    )
    Text(
      text = text,
      style = MaterialTheme.typography.bodyMedium,
      color = if (included) glass.textPrimary else glass.textSecondary.copy(alpha = 0.6f),
    )
  }
}
