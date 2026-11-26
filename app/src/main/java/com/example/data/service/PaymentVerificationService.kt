package com.example.data.service

import com.example.domain.BillingPlan
import java.util.UUID
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec
import kotlinx.coroutines.delay

sealed class PaymentState {
  data object Idle : PaymentState()

  data class CreatingOrder(val plan: BillingPlan) : PaymentState()

  data class RazorpayCheckoutReady(
    val plan: BillingPlan,
    val orderId: String,
    val razorpayKeyPlaceholder: String,
    val isTestMode: Boolean,
  ) : PaymentState()

  data class VerifyingOnServer(
    val plan: BillingPlan,
    val orderId: String,
    val paymentId: String,
  ) : PaymentState()

  data class Verified(
    val plan: BillingPlan,
    val receiptId: String,
    val paymentId: String,
    val isTestMode: Boolean,
  ) : PaymentState()

  data class VerificationFailed(val reason: String) : PaymentState()
}

class PaymentVerificationService {

  // Placeholder Key ID for Razorpay Checkout SDK integration.
  // Production Key Secret MUST ONLY reside on your backend server for HMAC-SHA256 verification.
  private val liveKeyPlaceholder = "rzp_live_CONFIGURED_ON_BACKEND"
  private val testKeyPlaceholder = "rzp_test_sandbox_dev"

  // Used strictly in Developer Test Mode to validate the HMAC-SHA256 verification pipeline.
  private val devSandboxVerificationSecret = "dev_test_hmac_secret_do_not_use_in_prod"

  suspend fun createOrder(plan: BillingPlan, isTestMode: Boolean): PaymentState {
    delay(450)
    val suffix = UUID.randomUUID().toString().take(8).uppercase()
    val orderId = if (isTestMode) "order_test_$suffix" else "order_live_$suffix"
    val key = if (isTestMode) testKeyPlaceholder else liveKeyPlaceholder
    return PaymentState.RazorpayCheckoutReady(
      plan = plan,
      orderId = orderId,
      razorpayKeyPlaceholder = key,
      isTestMode = isTestMode,
    )
  }

  /**
   * Simulates Razorpay Checkout callback producing (paymentId, signature) and immediately
   * delegates to server-side verification. Never grants Premium directly from the checkout tap.
   */
  suspend fun submitCheckoutAndVerifyOnServer(
    plan: BillingPlan,
    orderId: String,
    isTestMode: Boolean,
    simulateTamperedSignature: Boolean,
  ): Pair<PaymentState.VerifyingOnServer, PaymentState> {
    val paymentId = "pay_${UUID.randomUUID().toString().take(10)}"
    val verifyingState =
      PaymentState.VerifyingOnServer(plan = plan, orderId = orderId, paymentId = paymentId)

    delay(750)

    if (!isTestMode) {
      return verifyingState to
        PaymentState.VerificationFailed(
          reason =
            "Live server verification endpoint is not configured. Razorpay live payments require a backend /verify endpoint to validate HMAC-SHA256 signatures before unlocking Premium. Enable Developer Test Mode below to test the full verification flow."
        )
    }

    val payload = "$orderId|$paymentId"
    val expectedSignature = computeHmacSha256(payload, devSandboxVerificationSecret)
    val receivedSignature =
      if (simulateTamperedSignature) "tampered_invalid_signature_0000" else expectedSignature

    val signatureMatches = constantTimeEquals(expectedSignature, receivedSignature)
    val finalState =
      if (signatureMatches) {
        val receiptId = "rcpt_verified_${UUID.randomUUID().toString().take(8)}"
        PaymentState.Verified(
          plan = plan,
          receiptId = receiptId,
          paymentId = paymentId,
          isTestMode = true,
        )
      } else {
        PaymentState.VerificationFailed(
          reason =
            "Server verification rejected payment $paymentId: HMAC-SHA256 signature mismatch. Premium access remains locked."
        )
      }

    return verifyingState to finalState
  }

  private fun computeHmacSha256(data: String, secret: String): String {
    val mac = Mac.getInstance("HmacSHA256")
    mac.init(SecretKeySpec(secret.toByteArray(Charsets.UTF_8), "HmacSHA256"))
    return mac.doFinal(data.toByteArray(Charsets.UTF_8)).joinToString("") { "%02x".format(it) }
  }

  private fun constantTimeEquals(a: String, b: String): Boolean {
    if (a.length != b.length) return false
    var diff = 0
    for (i in a.indices) {
      diff = diff or (a[i].code xor b[i].code)
    }
    return diff == 0
  }
}
