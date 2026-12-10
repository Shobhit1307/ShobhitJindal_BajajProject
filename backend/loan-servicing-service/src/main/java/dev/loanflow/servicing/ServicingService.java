package dev.loanflow.servicing;

import static org.springframework.http.HttpStatus.*;

import jakarta.validation.constraints.*;
import java.math.*;
import java.time.*;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@Service
class ServicingService {
  private final LoanRepository loans;
  private final InstallmentRepository installments;
  private final PaymentRepository payments;

  ServicingService(
      LoanRepository loans, InstallmentRepository installments, PaymentRepository payments) {
    this.loans = loans;
    this.installments = installments;
    this.payments = payments;
  }

  @Transactional
  LoanView activate(long id, Activation a) {
    var opened = LocalDate.now(Schedule.ZONE);
    var emi = Finance.emi(a.amount(), a.annualInterestRate(), a.tenure());
    // MySQL holds the unique application key until the complete schedule commits.
    loans.ensure(
        id,
        "LF-" + id,
        a.userId(),
        a.customerId(),
        a.productId(),
        a.productName(),
        a.amount(),
        a.annualInterestRate(),
        a.tenure(),
        emi,
        opened);
    var loan = loans.findByApplicationId(id).orElseThrow();
    if (loan.userId != a.userId()
        || loan.principal.compareTo(a.amount()) != 0
        || loan.productId != a.productId()
        || loan.customerId != a.customerId()
        || loan.tenure != a.tenure()
        || loan.annualInterestRate.compareTo(a.annualInterestRate()) != 0)
      throw new ResponseStatusException(
          CONFLICT, "Activation terms differ from the existing account");
    if (!installments.existsByLoanId(loan.id)) {
      for (var row : Schedule.build(a.amount(), a.annualInterestRate(), a.tenure(), opened)) {
        var x = new Installment();
        x.loanId = loan.id;
        x.installmentNumber = row.number();
        x.dueDate = row.dueDate();
        x.principalPart = row.principal();
        x.interestPart = row.interest();
        x.amount = row.total();
        installments.save(x);
      }
    }
    return LoanView.from(loan);
  }

  private Loan owned(long id, long user, boolean lock) {
    return (lock ? loans.locked(id) : loans.findById(id))
        .filter(x -> x.userId == user)
        .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Loan not found"));
  }

  List<LoanView> list(long user) {
    return loans.findByUserIdOrderByIdDesc(user).stream().map(LoanView::from).toList();
  }

  record Due(
      long id,
      int number,
      LocalDate dueDate,
      BigDecimal principal,
      BigDecimal interest,
      BigDecimal amount,
      String status) {}

  record Detail(LoanView loan, List<Due> installments, List<PaymentView> payments) {}

  @Transactional(readOnly = true)
  Detail detail(long id, long user) {
    var loan = owned(id, user, false);
    var today = LocalDate.now(Schedule.ZONE);
    return new Detail(
        LoanView.from(loan),
        installments.findByLoanIdOrderByInstallmentNumber(id).stream()
            .map(
                x ->
                    new Due(
                        x.id,
                        x.installmentNumber,
                        x.dueDate,
                        x.principalPart,
                        x.interestPart,
                        x.amount,
                        x.paid ? "PAID" : x.dueDate.isBefore(today) ? "OVERDUE" : "UNPAID"))
            .toList(),
        payments.findByLoanIdOrderByIdDesc(id).stream().map(PaymentView::from).toList());
  }

  @Transactional
  PaymentView pay(long id, long user, String key, long installmentId, BigDecimal amount) {
    var loan = owned(id, user, true);
    var prior = payments.findByLoanIdAndRequestKey(id, key);
    if (prior.isPresent()) {
      var p = prior.get();
      if (p.installmentId != installmentId || p.amount.compareTo(amount) != 0)
        throw new ResponseStatusException(CONFLICT, "Key belongs to another payment");
      return PaymentView.from(p);
    }
    var next =
        installments
            .findFirstByLoanIdAndPaidFalseOrderByInstallmentNumber(id)
            .orElseThrow(() -> new ResponseStatusException(CONFLICT, "Loan already closed"));
    if (next.id != installmentId || next.amount.compareTo(amount) != 0)
      throw new ResponseStatusException(CONFLICT, "Pay the next installment in full");
    var p = new Payment();
    p.loanId = id;
    p.installmentId = next.id;
    p.requestKey = key;
    p.amount = next.amount;
    p.reference = "SIM-" + UUID.randomUUID();
    p.paidAt = LocalDateTime.now(ZoneOffset.UTC);
    next.paid = true;
    loan.outstanding = loan.outstanding.subtract(next.principalPart);
    if (next.installmentNumber.equals(loan.tenure)) loan.status = "CLOSED";
    return PaymentView.from(payments.saveAndFlush(p));
  }
}
