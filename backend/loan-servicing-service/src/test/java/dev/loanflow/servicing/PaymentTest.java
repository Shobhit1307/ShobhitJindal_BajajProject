package dev.loanflow.servicing;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.http.HttpStatus.*;

import jakarta.validation.constraints.*;
import java.math.*;
import java.time.*;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

class PaymentTest {
  @Test
  void partialPaymentDoesNotMutateBalance() {
    var loans = mock(LoanRepository.class);
    var schedule = mock(InstallmentRepository.class);
    var payments = mock(PaymentRepository.class);
    var loan = new Loan();
    loan.userId = 3L;
    loan.outstanding = BigDecimal.TEN;
    var next = new Installment();
    next.id = 1L;
    next.amount = BigDecimal.TEN;
    when(loans.locked(5)).thenReturn(Optional.of(loan));
    when(schedule.findFirstByLoanIdAndPaidFalseOrderByInstallmentNumber(5))
        .thenReturn(Optional.of(next));
    var service = new ServicingService(loans, schedule, payments);
    assertThrows(
        ResponseStatusException.class, () -> service.pay(5, 3, "payment-001", 1, BigDecimal.ONE));
    assertEquals(BigDecimal.TEN, loan.outstanding);
    assertFalse(next.paid);
    verify(payments, never()).saveAndFlush(any());
  }
}
