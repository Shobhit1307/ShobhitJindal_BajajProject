package dev.loanflow.product;

import static org.springframework.http.HttpStatus.*;

import jakarta.validation.constraints.*;
import java.math.*;
import java.time.*;
import java.util.*;
import org.springframework.web.bind.annotation.*;

record ProductInput(
    @NotBlank @Pattern(regexp = "[A-Z0-9_-]{2,32}") String productCode,
    @NotBlank @Size(max = 120) String productName,
    @NotBlank @Size(max = 500) String description,
    @NotNull @Pattern(regexp = "Personal Loan|Education Loan|Home Improvement Loan")
        String category,
    @NotNull @DecimalMin("0") @DecimalMax("60") @Digits(integer = 2, fraction = 4)
        BigDecimal annualInterestRate,
    @NotNull @Positive @Digits(integer = 14, fraction = 2) BigDecimal minAmount,
    @NotNull @Positive @Digits(integer = 14, fraction = 2) BigDecimal maxAmount,
    @Min(1) @Max(360) int minTenureMonths,
    @Min(1) @Max(360) int maxTenureMonths,
    @NotNull Boolean active) {}
