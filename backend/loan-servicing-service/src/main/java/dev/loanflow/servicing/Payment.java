package dev.loanflow.servicing;

import jakarta.persistence.*;
import java.math.*;
import java.time.*;

@Entity
@Table(name = "payments")
class Payment {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  Long id;

  Long loanId;
  Long installmentId;
  String requestKey;
  String reference;
  BigDecimal amount;
  LocalDateTime paidAt;
}
