package dev.loanflow.application;

import java.math.*;
import java.time.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "CUSTOMER-SERVICE")
interface ProfileClient {

  record Snapshot(
      long id, long userId, String name, BigDecimal monthlyIncome, LocalDate dateOfBirth) {}

  @GetMapping("/internal/profiles/{id}")
  Snapshot find(@PathVariable("id") long id);
}
