package dev.loanflow.customer;

import java.time.*;
import java.math.*;
import jakarta.persistence.*;

@Entity
@Table(name="customers")
class Profile {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    Long userId;
    String firstName;
    String lastName;
    LocalDate dateOfBirth;
    String phone;
    String addressLine;
    String city;
    String state;
    String postalCode;
    String employmentType;
    BigDecimal monthlyIncome;
    LocalDateTime createdAt;
    LocalDateTime updatedAt;
}
