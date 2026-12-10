package dev.loanflow.servicing;

import jakarta.persistence.*;
import java.math.*;
import java.time.*;

@Entity
@Table(name = "loan_accounts")
class Loan {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  Long id;

  Long applicationId;
  String accountNumber;
  Long userId;
  Long customerId;
  Long productId;
  String productName;
  BigDecimal principal;
  BigDecimal annualInterestRate;
  Integer tenure;
  BigDecimal emi;
  BigDecimal outstanding;
  String status;
  LocalDate openedOn;
}
