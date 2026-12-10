package dev.loanflow.servicing;

import jakarta.persistence.*;
import java.math.*;
import java.time.*;

@Entity
@Table(name = "installments")
class Installment {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  Long id;

  Long loanId;
  Integer installmentNumber;
  LocalDate dueDate;
  BigDecimal principalPart;
  BigDecimal interestPart;
  BigDecimal amount;
  boolean paid;
}
