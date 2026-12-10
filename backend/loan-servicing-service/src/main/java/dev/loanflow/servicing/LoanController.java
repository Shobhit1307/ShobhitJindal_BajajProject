package dev.loanflow.servicing;

import static org.springframework.http.HttpStatus.*;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.*;
import java.time.*;
import java.util.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
class LoanController {
  private final ServicingService service;
  private final InternalAccess access;

  LoanController(ServicingService service, InternalAccess access) {
    this.service = service;
    this.access = access;
  }

  @PutMapping("/internal/accounts/{id}")
  LoanView activate(
      @RequestHeader("X-Service-Token") String token,
      @PathVariable long id,
      @Valid @RequestBody Activation a) {
    access.verify(token);
    return service.activate(id, a);
  }

  static final String CUSTOMER = "hasAuthority('SCOPE_CUSTOMER')";

  @GetMapping("/api/v1/loans")
  @PreAuthorize(CUSTOMER)
  List<LoanView> mine(@AuthenticationPrincipal Jwt jwt) {
    return service.list(Long.parseLong(jwt.getSubject()));
  }

  @GetMapping("/api/v1/loans/{id}")
  @PreAuthorize(CUSTOMER)
  ServicingService.Detail detail(@AuthenticationPrincipal Jwt jwt, @PathVariable long id) {
    return service.detail(id, Long.parseLong(jwt.getSubject()));
  }

  record Pay(
      @Positive long installmentId,
      @NotNull @Positive @Digits(integer = 14, fraction = 2) BigDecimal amount,
      @NotBlank @Pattern(regexp = "[A-Za-z0-9_-]{8,64}") String idempotencyKey) {}

  @PostMapping("/api/v1/loans/{id}/payments")
  @PreAuthorize(CUSTOMER)
  PaymentView pay(
      @AuthenticationPrincipal Jwt jwt, @PathVariable long id, @Valid @RequestBody Pay p) {
    return service.pay(
        id, Long.parseLong(jwt.getSubject()), p.idempotencyKey(), p.installmentId(), p.amount());
  }
}
