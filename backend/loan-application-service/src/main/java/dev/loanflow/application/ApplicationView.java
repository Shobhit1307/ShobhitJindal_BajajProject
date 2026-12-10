package dev.loanflow.application;

import java.math.*;
import java.time.*;

record ApplicationView(
    Long id,
    String applicationNumber,
    Long userId,
    Long customerId,
    Long productId,
    String customerName,
    BigDecimal monthlyIncome,
    String productName,
    BigDecimal annualInterestRate,
    BigDecimal amount,
    Integer tenure,
    String status,
    Long reviewerId,
    String remarks,
    Long accountId,
    LocalDateTime createdAt,
    LocalDateTime updatedAt) {
  static ApplicationView from(LoanRequest x) {
    return new ApplicationView(
        x.id,
        x.applicationNumber,
        x.userId,
        x.customerId,
        x.productId,
        x.customerName,
        x.monthlyIncome,
        x.productName,
        x.annualInterestRate,
        x.amount,
        x.tenure,
        x.status,
        x.reviewerId,
        x.remarks,
        x.accountId,
        x.createdAt,
        x.updatedAt);
  }
}
