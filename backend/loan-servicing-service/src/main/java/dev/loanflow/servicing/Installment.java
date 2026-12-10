package dev.loanflow.servicing;

import java.time.*;
import java.math.*;
import jakarta.persistence.*;

@Entity
@Table(name="installments")
class Installment {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    Long loanId;
    Integer installmentNumber;
    LocalDate dueDate;
    BigDecimal principalPart;
    BigDecimal interestPart;
    BigDecimal amount;
    boolean paid;
}
