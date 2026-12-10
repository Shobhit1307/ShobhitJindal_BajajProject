package dev.loanflow.servicing;

import java.math.*;
import java.time.*;

record LoanView(
    Long id,
    Long applicationId,
    String accountNumber,
    Long userId,
    Long customerId,
    Long productId,
    String productName,
    BigDecimal principal,
    BigDecimal annualInterestRate,
    Integer tenure,
    BigDecimal emi,
    BigDecimal outstanding,
    String status,
    LocalDate openedOn) {
  static LoanView from(Loan x) {
    return new LoanView(
        x.id,
        x.applicationId,
        x.accountNumber,
        x.userId,
        x.customerId,
        x.productId,
        x.productName,
        x.principal,
        x.annualInterestRate,
        x.tenure,
        x.emi,
        x.outstanding,
        x.status,
        x.openedOn);
  }
}
