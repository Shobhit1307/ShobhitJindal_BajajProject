package dev.loanflow.application;

import java.math.*;
import java.time.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "LOAN-SERVICING-SERVICE")
interface ServicingClient {

  record Activation(
      long userId,
      long customerId,
      long productId,
      String productName,
      BigDecimal amount,
      BigDecimal annualInterestRate,
      int tenure) {}

  @com.fasterxml.jackson.annotation.JsonIgnoreProperties(ignoreUnknown = true)
  record Account(long id, long applicationId) {}

  @PutMapping("/internal/accounts/{id}")
  Account activate(@PathVariable("id") long id, @RequestBody Activation activation);
}
