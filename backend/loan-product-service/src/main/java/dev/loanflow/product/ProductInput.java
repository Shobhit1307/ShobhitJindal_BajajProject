package dev.loanflow.product;

import java.time.*;
import java.math.*;
import java.util.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import static org.springframework.http.HttpStatus.*;

record ProductInput(@NotBlank @Pattern(regexp="[A-Z0-9_-]{2,32}") String productCode,
    @NotBlank @Size(max=120) String productName, @NotBlank @Size(max=500) String description,
    @NotNull @Pattern(regexp="Personal Loan|Education Loan|Home Improvement Loan") String category,
    @NotNull @DecimalMin("0") @DecimalMax("60") @Digits(integer=2,fraction=4) BigDecimal annualInterestRate,
    @NotNull @Positive @Digits(integer=14,fraction=2) BigDecimal minAmount,
    @NotNull @Positive @Digits(integer=14,fraction=2) BigDecimal maxAmount,
    @Min(1) @Max(360) int minTenureMonths, @Min(1) @Max(360) int maxTenureMonths, @NotNull Boolean active) {}
