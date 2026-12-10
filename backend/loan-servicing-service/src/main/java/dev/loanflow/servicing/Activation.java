package dev.loanflow.servicing;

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

record Activation(@Positive long userId,@Positive long customerId,@Positive long productId,@NotBlank @Size(max=120) String productName,
    @NotNull @Positive @Digits(integer=14,fraction=2) BigDecimal amount,
    @NotNull @DecimalMin("0") @DecimalMax("60") BigDecimal annualInterestRate,@Min(1) @Max(360) int tenure) {}
