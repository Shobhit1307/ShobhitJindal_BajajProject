package dev.loanflow.servicing;

import java.math.*;
import java.time.*;

record PaymentView(
    Long id,
    Long loanId,
    Long installmentId,
    String requestKey,
    String reference,
    BigDecimal amount,
    LocalDateTime paidAt) {
  static PaymentView from(Payment x) {
    return new PaymentView(
        x.id, x.loanId, x.installmentId, x.requestKey, x.reference, x.amount, x.paidAt);
  }
}
