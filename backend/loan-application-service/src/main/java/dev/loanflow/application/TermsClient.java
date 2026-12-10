package dev.loanflow.application;

import java.time.*;
import java.math.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name="LOAN-PRODUCT-SERVICE")
interface TermsClient {

    @com.fasterxml.jackson.annotation.JsonIgnoreProperties(ignoreUnknown=true)
    record Terms(long id,String productName,BigDecimal annualInterestRate) {}
    @PostMapping("/internal/products/{id}/reserve")
    Terms reserve(@PathVariable("id") long id,@RequestParam("amount") BigDecimal amount,@RequestParam("tenure") int tenure);
}
