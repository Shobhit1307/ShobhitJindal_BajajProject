package dev.loanflow.application;

import static java.math.RoundingMode.HALF_UP;

import java.math.*;

final class Finance {
  private Finance() {}

  static final MathContext MC = MathContext.DECIMAL128;

  static BigDecimal monthlyRate(BigDecimal annual) {
    return annual.divide(BigDecimal.valueOf(1200), MC);
  }

  static BigDecimal emi(BigDecimal principal, BigDecimal annual, int months) {
    if (months < 1 || months > 360 || principal.signum() <= 0 || annual.signum() < 0)
      throw new IllegalArgumentException("Invalid loan terms");
    var rate = monthlyRate(annual);
    if (rate.signum() == 0) return principal.divide(BigDecimal.valueOf(months), 2, HALF_UP);
    var growth = BigDecimal.ONE.add(rate, MC).pow(months, MC);
    return principal
        .multiply(rate, MC)
        .multiply(growth, MC)
        .divide(growth.subtract(BigDecimal.ONE), MC)
        .setScale(2, HALF_UP);
  }
}
