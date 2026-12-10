package dev.loanflow.servicing;

import static org.springframework.http.HttpStatus.*;

import jakarta.validation.constraints.*;
import java.math.*;
import java.time.*;
import java.util.*;
import org.springframework.web.bind.annotation.*;

record Activation(
    @Positive long userId,
    @Positive long customerId,
    @Positive long productId,
    @NotBlank @Size(max = 120) String productName,
    @NotNull @Positive @Digits(integer = 14, fraction = 2) BigDecimal amount,
    @NotNull @DecimalMin("0") @DecimalMax("60") BigDecimal annualInterestRate,
    @Min(1) @Max(360) int tenure) {}
