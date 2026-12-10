package dev.loanflow.customer;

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

record ProfileInput(@NotBlank @Size(max=80) String firstName, @NotBlank @Size(max=80) String lastName,
    @NotNull @Past LocalDate dateOfBirth, @NotBlank @Pattern(regexp="[+]?[0-9]{10,15}") String phone,
    @NotBlank @Size(max=200) String addressLine, @NotBlank @Size(max=80) String city,
    @NotBlank @Size(max=80) String state, @NotBlank @Pattern(regexp="[0-9]{6}") String postalCode,
    @NotBlank @Size(max=60) String employmentType, @NotNull @Positive @Digits(integer=14,fraction=2) BigDecimal monthlyIncome) {}
