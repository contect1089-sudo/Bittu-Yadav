package com.example.domain

enum class AppThemeMode(val displayName: String, val isPremiumOnly: Boolean) {
  DARK_NEON("Dark Neon", false),
  LIGHT_GLASS("Light Glass", false),
  CYBER_AMETHYST("Cyber Amethyst", true),
  AURORA_MIDNIGHT("Aurora Midnight", true),
}

enum class SoundPack(val displayName: String, val description: String, val isPremiumOnly: Boolean) {
  CLASSIC("Classic Pulse", "Crisp dual-tone digital taps", false),
  CYBER_SYNTH("Cyber Synth", "Neon synth harmonics", true),
  CRYSTAL_GLASS("Crystal Glass", "Resonant crystalline chimes", true),
  MECHANICAL("Mechanical Tactile", "Precision key switch click", true),
}

enum class AngleUnit {
  DEG,
  RAD,
}

enum class BillingPlan(
  val id: String,
  val title: String,
  val priceDisplay: String,
  val amountInPaise: Int,
  val subtitle: String,
  val badge: String?,
) {
  MONTHLY(
    id = "pro_monthly",
    title = "Monthly Pro",
    priceDisplay = "₹99 / month",
    amountInPaise = 9900,
    subtitle = "Flexible monthly billing",
    badge = null,
  ),
  YEARLY(
    id = "pro_yearly",
    title = "Yearly Pro",
    priceDisplay = "₹799 / year",
    amountInPaise = 79900,
    subtitle = "₹66.5/mo • Billed annually",
    badge = "SAVE 33%",
  ),
}

enum class ExtraToolType(val title: String, val subtitle: String) {
  AGE("Age", "Exact years, months & countdown"),
  PERCENTAGE("Percent", "Ratios, shares & % change"),
  DISCOUNT("Discount", "Final price, savings & tax"),
  BMI("BMI", "Body mass index & health range"),
  CURRENCY("Currency", "Multi-currency live converter"),
}
