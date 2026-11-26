package com.example

import com.example.data.service.PaymentState
import com.example.data.service.PaymentVerificationService
import com.example.domain.AngleUnit
import com.example.domain.BillingPlan
import com.example.domain.CalculatorEngine
import com.example.domain.EvalResult
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CalculatorAndPaymentUnitTest {

  @Test
  fun basicArithmetic_evaluatesCorrectly() {
    val r1 = CalculatorEngine.evaluate("2+3×4") as EvalResult.Success
    assertEquals("14", r1.formatted)

    val r2 = CalculatorEngine.evaluate("(10+5)÷3") as EvalResult.Success
    assertEquals("5", r2.formatted)

    val r3 = CalculatorEngine.evaluate("200+10%") as EvalResult.Success
    assertEquals("220", r3.formatted)

    val divZero = CalculatorEngine.evaluate("10÷0")
    assertTrue(divZero is EvalResult.Error)
  }

  @Test
  fun scientificFunctions_evaluateCorrectly() {
    val sin30 = CalculatorEngine.evaluate("sin(30)", AngleUnit.DEG) as EvalResult.Success
    assertEquals(0.5, sin30.value, 1e-9)

    val log100 = CalculatorEngine.evaluate("log(100)") as EvalResult.Success
    assertEquals("2", log100.formatted)

    val fact5 = CalculatorEngine.evaluate("5!") as EvalResult.Success
    assertEquals("120", fact5.formatted)

    val pow = CalculatorEngine.evaluate("2^10") as EvalResult.Success
    assertEquals("1024", pow.formatted)

    val root = CalculatorEngine.evaluate("√(144)") as EvalResult.Success
    assertEquals("12", root.formatted)
  }

  @Test
  fun livePreview_handlesIncompleteParensAndSingleNumbers() {
    assertNull(CalculatorEngine.evaluatePreview("42"))
    assertEquals("5", CalculatorEngine.evaluatePreview("(2+3"))
    assertEquals("100", CalculatorEngine.evaluatePreview("25×4"))
  }

  @Test
  fun paymentVerification_neverUnlocksWithoutServerVerification() = runTest {
    val service = PaymentVerificationService()

    // Live mode without backend verification endpoint must fail
    val (_, liveResult) =
      service.submitCheckoutAndVerifyOnServer(
        plan = BillingPlan.MONTHLY,
        orderId = "order_live_123",
        isTestMode = false,
        simulateTamperedSignature = false,
      )
    assertTrue(liveResult is PaymentState.VerificationFailed)

    // Test mode with tampered signature must fail
    val (_, tamperedResult) =
      service.submitCheckoutAndVerifyOnServer(
        plan = BillingPlan.YEARLY,
        orderId = "order_test_123",
        isTestMode = true,
        simulateTamperedSignature = true,
      )
    assertTrue(tamperedResult is PaymentState.VerificationFailed)

    // Test mode with valid HMAC signature succeeds
    val (_, verifiedResult) =
      service.submitCheckoutAndVerifyOnServer(
        plan = BillingPlan.YEARLY,
        orderId = "order_test_123",
        isTestMode = true,
        simulateTamperedSignature = false,
      )
    assertTrue(verifiedResult is PaymentState.Verified)
  }
}
