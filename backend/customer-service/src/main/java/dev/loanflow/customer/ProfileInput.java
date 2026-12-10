package dev.loanflow.customer;

import static org.springframework.http.HttpStatus.*;

import jakarta.validation.constraints.*;
import java.math.*;
import java.time.*;
import java.util.*;
import org.springframework.web.bind.annotation.*;

record ProfileInput(
    @NotBlank @Size(max = 80) String firstName,
    @NotBlank @Size(max = 80) String lastName,
    @NotNull @Past LocalDate dateOfBirth,
    @NotBlank @Pattern(regexp = "[+]?[0-9]{10,15}") String phone,
    @NotBlank @Size(max = 200) String addressLine,
    @NotBlank @Size(max = 80) String city,
    @NotBlank @Size(max = 80) String state,
    @NotBlank @Pattern(regexp = "[0-9]{6}") String postalCode,
    @NotBlank @Size(max = 60) String employmentType,
    @NotNull @Positive @Digits(integer = 14, fraction = 2) BigDecimal monthlyIncome) {}
