package com.example.data.service

import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject

data class CurrencyInfo(
  val code: String,
  val name: String,
  val symbol: String,
  val rateFromUsd: Double,
)

data class CurrencySnapshot(
  val currencies: List<CurrencyInfo>,
  val isLive: Boolean,
  val updatedLabel: String,
)

class CurrencyService {

  private val client =
    OkHttpClient.Builder()
      .connectTimeout(5, TimeUnit.SECONDS)
      .readTimeout(5, TimeUnit.SECONDS)
      .build()

  val fallbackCurrencies: List<CurrencyInfo> =
    listOf(
      CurrencyInfo("INR", "Indian Rupee", "₹", 84.45),
      CurrencyInfo("USD", "US Dollar", "$", 1.0),
      CurrencyInfo("EUR", "Euro", "€", 0.94),
      CurrencyInfo("GBP", "British Pound", "£", 0.79),
      CurrencyInfo("JPY", "Japanese Yen", "¥", 154.2),
      CurrencyInfo("AED", "UAE Dirham", "د.إ", 3.67),
      CurrencyInfo("CAD", "Canadian Dollar", "C$", 1.40),
      CurrencyInfo("AUD", "Australian Dollar", "A$", 1.54),
      CurrencyInfo("SGD", "Singapore Dollar", "S$", 1.34),
      CurrencyInfo("CHF", "Swiss Franc", "CHF", 0.88),
      CurrencyInfo("CNY", "Chinese Yuan", "¥", 7.24),
      CurrencyInfo("SAR", "Saudi Riyal", "﷼", 3.75),
      CurrencyInfo("KRW", "South Korean Won", "₩", 1398.0),
      CurrencyInfo("BRL", "Brazilian Real", "R$", 5.80),
      CurrencyInfo("ZAR", "South African Rand", "R", 18.10),
    )

  suspend fun fetchLatestRates(): CurrencySnapshot =
    withContext(Dispatchers.IO) {
      try {
        val request = Request.Builder().url("https://open.er-api.com/v6/latest/USD").build()
        client.newCall(request).execute().use { response ->
          if (!response.isSuccessful) throw IllegalStateException("HTTP ${response.code}")
          val body = response.body?.string() ?: throw IllegalStateException("Empty body")
          val json = JSONObject(body)
          if (json.optString("result") != "success") {
            throw IllegalStateException("API error")
          }
          val ratesObj = json.getJSONObject("rates")
          val updated =
            fallbackCurrencies.map { info ->
              val liveRate = ratesObj.optDouble(info.code, info.rateFromUsd)
              info.copy(rateFromUsd = if (liveRate > 0) liveRate else info.rateFromUsd)
            }
          CurrencySnapshot(
            currencies = updated,
            isLive = true,
            updatedLabel = "Live market rates",
          )
        }
      } catch (_: Throwable) {
        CurrencySnapshot(
          currencies = fallbackCurrencies,
          isLive = false,
          updatedLabel = "Offline reference rates",
        )
      }
    }
}
