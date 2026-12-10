package dev.loanflow.customer;

import java.math.*;
import java.time.*;

record ProfileView(
    Long id,
    Long userId,
    String firstName,
    String lastName,
    LocalDate dateOfBirth,
    String phone,
    String addressLine,
    String city,
    String state,
    String postalCode,
    String employmentType,
    BigDecimal monthlyIncome,
    LocalDateTime createdAt,
    LocalDateTime updatedAt) {
  static ProfileView from(Profile x) {
    return new ProfileView(
        x.id,
        x.userId,
        x.firstName,
        x.lastName,
        x.dateOfBirth,
        x.phone,
        x.addressLine,
        x.city,
        x.state,
        x.postalCode,
        x.employmentType,
        x.monthlyIncome,
        x.createdAt,
        x.updatedAt);
  }
}
