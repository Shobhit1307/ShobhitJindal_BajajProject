package dev.loanflow.product;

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

@RestController
class ProductController {
    private final ProductService service;
    private final InternalAccess access;
    ProductController(ProductService service, InternalAccess access) { this.service = service; this.access = access; }

    static final String BASE="/api/v1/loan-products";
    @GetMapping(BASE) List<ProductView> list(@RequestParam(defaultValue="") String q,@RequestParam(defaultValue="") String category,
        @RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="50") int size) { return service.list(q,category,false,page,size); }
    @GetMapping(BASE+"/management/all") @PreAuthorize("hasAuthority('SCOPE_ADMIN')")
    List<ProductView> all(@RequestParam(defaultValue="0") int page) { return service.list("","",true,page,100); }
    @GetMapping(BASE+"/{id}") ProductView get(@PathVariable long id) { return service.get(id); }
    @PostMapping(BASE) @ResponseStatus(CREATED) @PreAuthorize("hasAuthority('SCOPE_ADMIN')")
    ProductView create(@Valid @RequestBody ProductInput input) { return service.save(null,input); }
    @PutMapping(BASE+"/{id}") @PreAuthorize("hasAuthority('SCOPE_ADMIN')")
    ProductView update(@PathVariable long id,@Valid @RequestBody ProductInput input) { return service.save(id,input); }
    @DeleteMapping(BASE+"/{id}") @ResponseStatus(NO_CONTENT) @PreAuthorize("hasAuthority('SCOPE_ADMIN')")
    void delete(@PathVariable long id) { service.delete(id); }
    @PostMapping("/internal/products/{id}/reserve")
    ProductView reserve(@RequestHeader("X-Service-Token") String token,@PathVariable long id,@RequestParam BigDecimal amount,@RequestParam int tenure) {
        access.verify(token); return service.reserve(id,amount,tenure);
    }


    @GetMapping(BASE+"/{id}/quote")
    Map<String,BigDecimal> quote(@PathVariable long id,@RequestParam BigDecimal amount,@RequestParam int tenure) {
        var p = service.get(id);
        if(tenure < p.minTenureMonths() || tenure > p.maxTenureMonths() || amount.scale()>2 ||
            amount.compareTo(p.minAmount())<0 || amount.compareTo(p.maxAmount())>0)
            throw new ResponseStatusException(BAD_REQUEST,"Enter an amount and tenure within the product limits");
        return Map.of("emi",Finance.emi(amount,p.annualInterestRate(),tenure));
    }
}
