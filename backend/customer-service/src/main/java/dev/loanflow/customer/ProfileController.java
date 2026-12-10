package dev.loanflow.customer;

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
class ProfileController {
  private final ProfileService service;
  private final InternalAccess access;

  ProfileController(ProfileService service, InternalAccess access) {
    this.service = service;
    this.access = access;
  }

  @GetMapping("/api/v1/customers/me")
  @PreAuthorize("hasAuthority('SCOPE_CUSTOMER')")
  ProfileView mine(@AuthenticationPrincipal Jwt jwt) {
    return service.get(Long.parseLong(jwt.getSubject()));
  }

  @PutMapping("/api/v1/customers/me")
  @PreAuthorize("hasAuthority('SCOPE_CUSTOMER')")
  ProfileView save(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody ProfileInput input) {
    return service.save(Long.parseLong(jwt.getSubject()), input);
  }

  @GetMapping("/api/v1/customers/summary")
  @PreAuthorize("hasAuthority('SCOPE_ADMIN')")
  List<ProfileService.Summary> summaries() {
    return service.summaries();
  }

  @GetMapping("/internal/profiles/{id}")
  Map<String, Object> lookup(
      @RequestHeader("X-Service-Token") String token, @PathVariable long id) {
    access.verify(token);
    var p = service.get(id);
    return Map.of(
        "id",
        p.id(),
        "userId",
        p.userId(),
        "name",
        p.firstName() + " " + p.lastName(),
        "monthlyIncome",
        p.monthlyIncome(),
        "dateOfBirth",
        p.dateOfBirth());
  }
}
