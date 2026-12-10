package dev.loanflow.product;

import java.math.*;
import java.time.*;

record ProductView(
    Long id,
    String productCode,
    String productName,
    String description,
    String category,
    BigDecimal annualInterestRate,
    BigDecimal minAmount,
    BigDecimal maxAmount,
    Integer minTenureMonths,
    Integer maxTenureMonths,
    boolean active,
    boolean reserved,
    LocalDateTime createdAt,
    LocalDateTime updatedAt) {
  static ProductView from(Product x) {
    return new ProductView(
        x.id,
        x.productCode,
        x.productName,
        x.description,
        x.category,
        x.annualInterestRate,
        x.minAmount,
        x.maxAmount,
        x.minTenureMonths,
        x.maxTenureMonths,
        x.active,
        x.reserved,
        x.createdAt,
        x.updatedAt);
  }
}
