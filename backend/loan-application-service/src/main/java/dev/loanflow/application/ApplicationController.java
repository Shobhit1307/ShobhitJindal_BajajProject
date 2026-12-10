package dev.loanflow.application;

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

@RestController @RequestMapping("/api/v1/applications")
class ApplicationController {
    private final ApplicationWorkflow workflow;
    private final ApplicationLedger ledger;
    ApplicationController(ApplicationWorkflow workflow, ApplicationLedger ledger) { this.workflow = workflow; this.ledger = ledger; }

    static final String OFFICER="hasAuthority('SCOPE_LOAN_OFFICER')";
    static final String USERS="hasAnyAuthority('SCOPE_CUSTOMER','SCOPE_LOAN_OFFICER','SCOPE_ADMIN')";
    long user(Jwt jwt) { return Long.parseLong(jwt.getSubject()); }
    Long owner(Jwt jwt) { return "CUSTOMER".equals(jwt.getClaimAsString("scope")) ? user(jwt) : null; }
    record Decision(@Size(max=500) String remarks) {}
    @PostMapping @ResponseStatus(CREATED) @PreAuthorize("hasAuthority('SCOPE_CUSTOMER')")
    ApplicationView submit(@AuthenticationPrincipal Jwt jwt,@Valid @RequestBody ApplicationInput input) { return workflow.submit(user(jwt),input); }
    @GetMapping @PreAuthorize(USERS)
    List<ApplicationView> list(@AuthenticationPrincipal Jwt jwt,@RequestParam(defaultValue="") String q,@RequestParam(defaultValue="") String status,
        @RequestParam(defaultValue="false") boolean reviewed,@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="50") int size) {
        return ledger.list(owner(jwt),reviewed ? user(jwt) : null,status,q,page,size);
    }
    @GetMapping("/stats") @PreAuthorize("hasAnyAuthority('SCOPE_ADMIN','SCOPE_LOAN_OFFICER')")
    Map<String,Long> stats() { return ledger.counts(); }
    @GetMapping("/{id}") @PreAuthorize(USERS)
    ApplicationLedger.Detail detail(@PathVariable long id,@AuthenticationPrincipal Jwt jwt) { return ledger.detail(id,owner(jwt)); }
    @PostMapping("/{id}/review") @PreAuthorize(OFFICER)
    ApplicationView review(@PathVariable long id,@AuthenticationPrincipal Jwt jwt) { return ledger.change(id,user(jwt),"SUBMITTED","UNDER_REVIEW",null); }
    @PostMapping("/{id}/reject") @PreAuthorize(OFFICER)
    ApplicationView reject(@PathVariable long id,@AuthenticationPrincipal Jwt jwt,@Valid @RequestBody Decision body) { return ledger.change(id,user(jwt),"UNDER_REVIEW","REJECTED",body.remarks()); }
    @PostMapping("/{id}/approve") @PreAuthorize(OFFICER)
    org.springframework.http.ResponseEntity<ApplicationView> approve(@PathVariable long id,@AuthenticationPrincipal Jwt jwt,@Valid @RequestBody Decision body) { return result(workflow.approve(id,user(jwt),body.remarks())); }
    @PostMapping("/{id}/retry") @PreAuthorize(OFFICER)
    org.springframework.http.ResponseEntity<ApplicationView> retry(@PathVariable long id,@AuthenticationPrincipal Jwt jwt) { return result(workflow.retry(id,user(jwt))); }
    private org.springframework.http.ResponseEntity<ApplicationView> result(ApplicationView x) {
        return org.springframework.http.ResponseEntity.status(x.status().equals("APPROVED") ? OK : ACCEPTED).body(x);
    }

}
