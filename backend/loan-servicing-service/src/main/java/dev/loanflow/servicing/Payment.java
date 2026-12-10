package dev.loanflow.servicing;

import java.time.*;
import java.math.*;
import jakarta.persistence.*;

@Entity
@Table(name="payments")
class Payment {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    Long loanId;
    Long installmentId;
    String requestKey;
    String reference;
    BigDecimal amount;
    LocalDateTime paidAt;
}
