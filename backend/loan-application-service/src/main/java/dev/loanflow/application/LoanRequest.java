package dev.loanflow.application;

import jakarta.persistence.*;
import java.math.*;
import java.time.*;

@Entity
@Table(name = "loan_applications")
class LoanRequest {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  Long id;

  String applicationNumber;
  Long userId;
  Long customerId;
  Long productId;
  String customerName;
  BigDecimal monthlyIncome;
  String productName;
  BigDecimal annualInterestRate;
  BigDecimal amount;
  Integer tenure;
  String status;
  Long reviewerId;
  String remarks;
  Long accountId;
  LocalDateTime createdAt;
  LocalDateTime updatedAt;
}
