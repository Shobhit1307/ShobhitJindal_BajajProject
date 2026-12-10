package dev.loanflow.product;

import jakarta.persistence.*;
import java.math.*;
import java.time.*;

@Entity
@Table(name = "loan_products")
class Product {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  Long id;

  String productCode;
  String productName;
  String description;
  String category;
  BigDecimal annualInterestRate;
  BigDecimal minAmount;
  BigDecimal maxAmount;
  Integer minTenureMonths;
  Integer maxTenureMonths;
  boolean active;
  boolean reserved;
  LocalDateTime createdAt;
  LocalDateTime updatedAt;
}
