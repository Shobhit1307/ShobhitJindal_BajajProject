package dev.loanflow.application;

import static org.springframework.http.HttpStatus.*;

import jakarta.validation.constraints.*;
import java.math.*;
import java.time.*;
import java.util.*;
import org.springframework.web.bind.annotation.*;

record ApplicationInput(
    @Positive long productId,
    @NotNull @Positive @Digits(integer = 14, fraction = 2) BigDecimal amount,
    @Min(1) @Max(360) int tenure) {}
